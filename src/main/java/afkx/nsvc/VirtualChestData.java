package afkx.nsvc;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class VirtualChestData {
    private static final String FILE_NAME = "nsvc_virtualchests.dat";
    private static VirtualChestData INSTANCE;

    private final Map<String, VirtualChest> chests = new HashMap<>();

    // ---------- 自动保存 ----------
    // 注意：这里不能是 final，因为线程池会在服务器停止时关闭，
    // 下次进入世界需要重新创建。
    private static ScheduledExecutorService saverExecutor;
    private static ScheduledFuture<?> autoSaveTask;
    private static MinecraftServer cachedServer;

    private VirtualChestData() {}

    public static VirtualChestData getInstance() {
        if (INSTANCE == null) INSTANCE = new VirtualChestData();
        return INSTANCE;
    }

    public static void load(MinecraftServer server) {
        INSTANCE = new VirtualChestData();
        cachedServer = server;
        Path filePath = getFilePath(server);
        VirtualChestMod.LOGGER.info("尝试从路径加载数据: {}", filePath.toAbsolutePath());
        if (Files.exists(filePath)) {
            try {
                // ✅ 1.20.1 NbtIo 需要 File
                CompoundTag nbt = NbtIo.readCompressed(filePath.toFile());
                ListTag chestList = nbt.getList("chests", 10);
                for (int i = 0; i < chestList.size(); i++) {
                    CompoundTag chestTag = chestList.getCompound(i);
                    VirtualChest chest = VirtualChest.fromNbt(chestTag);
                    INSTANCE.chests.put(chest.getName(), chest);
                }
                VirtualChestMod.LOGGER.info("成功加载虚拟箱子数据，共 {} 个箱子。", INSTANCE.chests.size());
            } catch (IOException e) {
                VirtualChestMod.LOGGER.error("加载虚拟箱子数据失败！", e);
            }
        } else {
            VirtualChestMod.LOGGER.info("未找到数据文件，将创建新数据。");
        }
    }

    public static void save(MinecraftServer server) {
        if (INSTANCE == null) {
            VirtualChestMod.LOGGER.warn("尝试保存时 INSTANCE 为空，跳过保存。");
            return;
        }
        Path filePath = getFilePath(server);
        VirtualChestMod.LOGGER.info("正在保存虚拟箱子数据到: {}", filePath.toAbsolutePath());
        try {
            CompoundTag nbt = new CompoundTag();
            ListTag chestList = new ListTag();
            for (VirtualChest chest : INSTANCE.chests.values()) {
                chestList.add(chest.writeNbt(new CompoundTag()));
            }
            nbt.put("chests", chestList);
            Files.createDirectories(filePath.getParent());
            // ✅ 1.20.1 NbtIo 需要 File
            NbtIo.writeCompressed(nbt, filePath.toFile());
            VirtualChestMod.LOGGER.info("成功保存虚拟箱子数据，共 {} 个箱子。", INSTANCE.chests.size());
        } catch (IOException e) {
            VirtualChestMod.LOGGER.error("保存虚拟箱子数据失败！", e);
        }
    }

    /** 获取或重建自动保存线程池（服务器重启后需要重建）。 */
    private static synchronized ScheduledExecutorService getExecutor() {
        if (saverExecutor == null || saverExecutor.isShutdown() || saverExecutor.isTerminated()) {
            saverExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "VirtualChestAutoSave");
                t.setDaemon(true);   // 设为守护线程，避免阻止 JVM 退出
                return t;
            });
        }
        return saverExecutor;
    }

    // ---------- 30秒自动保存 ----------
    public static void scheduleAutoSave(MinecraftServer server) {
        if (autoSaveTask != null && !autoSaveTask.isDone()) {
            autoSaveTask.cancel(false);
        }
        cachedServer = server;
        broadcastAutoSaveMessage("nsvc.save.auto_start", false);
        try {
            autoSaveTask = getExecutor().schedule(() -> {
                server.execute(() -> {
                    try {
                        VirtualChestData.save(server);
                        broadcastAutoSaveMessage("nsvc.save.auto_success", true);
                    } catch (Exception e) {
                        VirtualChestMod.LOGGER.error("自动保存失败", e);
                        broadcastAutoSaveMessage("nsvc.save.auto_failed", false);
                    } finally {
                        autoSaveTask = null;
                    }
                });
            }, 30, TimeUnit.SECONDS);
        } catch (RejectedExecutionException e) {
            // 极端竞态：调度过程中线程池被关闭，直接忽略
            VirtualChestMod.LOGGER.warn("自动保存任务被拒绝（线程池已关闭），忽略。");
        }
    }

    private static void broadcastAutoSaveMessage(String key, boolean success) {
        if (cachedServer == null) return;
        Component message = I18n.translate(key)
                .copy()
                .withStyle(success ? ChatFormatting.GREEN : ChatFormatting.YELLOW);
        for (ServerPlayer player : cachedServer.getPlayerList().getPlayers()) {
            player.sendSystemMessage(message);
        }
        VirtualChestMod.LOGGER.info(message.getString());
    }

    public static synchronized void shutdown(MinecraftServer server) {
        if (autoSaveTask != null && !autoSaveTask.isDone()) {
            autoSaveTask.cancel(false);
            autoSaveTask = null;
        }
        save(server);
        if (saverExecutor != null) {
            saverExecutor.shutdown();
            saverExecutor = null;   // 置空，下次 scheduleAutoSave 时会重建
        }
    }

    // ---------- 箱子管理 ----------
    public boolean createChest(String name, VirtualChest.Size size, UUID owner, boolean isPublic) {
        if (chests.containsKey(name)) return false;
        VirtualChest chest = isPublic ? new VirtualChest(name, size) : new VirtualChest(name, size, owner);
        chests.put(name, chest);
        VirtualChestMod.LOGGER.info("已创建箱子 '{}'，所有者: {}，公共: {}", name, owner != null ? owner : "公共", isPublic);
        return true;
    }

    public VirtualChest getChest(String name) { return chests.get(name); }
    public int getChestCount() { return chests.size(); }
    public Set<String> getChestNames() { return chests.keySet(); }

    public boolean deleteChest(String name) {
        boolean removed = chests.remove(name) != null;
        if (removed) VirtualChestMod.LOGGER.info("已删除箱子 '{}'", name);
        return removed;
    }

    public Collection<VirtualChest> getAllChests() { return chests.values(); }

    private static Path getFilePath(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve(FILE_NAME).normalize().toAbsolutePath();
    }
}