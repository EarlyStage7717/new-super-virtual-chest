package afkx.nsvc;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;

import java.util.UUID;

import static net.minecraft.commands.Commands.argument;
import static net.minecraft.commands.Commands.literal;

/**
 * NSvc 命令注册与执行（Minecraft 1.20.1 / Mojang 官方映射）。
 *
 * <p>= 与 1.21.11 版本的差异 =
 * <ul>
 *   <li>1.20.1 用 Mojang 映射（CommandSourceStack / ServerPlayer / Component），
 *       1.21.11 用 Yarn（ServerCommandSource / ServerPlayerEntity / Text）。</li>
 *   <li>1.20.1 判断 OP 用 {@code source.hasPermission(int)}（数值权限等级），
 *       1.21.11 改成了 {@code getPermissions().hasPermission(Permission)}。</li>
 * </ul>
 */
public class VirtualChestCommand {

    private static final long THREE_DAYS_TICKS = 72000L;
    private static final String ADMIN_TAG = "nsvc_admin";

    /** OP 权限等级。4 = OP（server.properties 的 op-permission-level 默认值）。 */
    private static final int OP_PERMISSION_LEVEL = 4;

    // ==================== 参数建议 ====================

    private static final SuggestionProvider<CommandSourceStack> PLAYER_SUGGEST = (ctx, builder) -> {
        ctx.getSource().getServer().getPlayerList().getPlayers()
                .forEach(p -> builder.suggest(p.getGameProfile().getName()));
        builder.suggest("allplayer");
        return builder.buildFuture();
    };

    private static final SuggestionProvider<CommandSourceStack> SIZE_SUGGEST = (ctx, builder) -> {
        builder.suggest("small");
        builder.suggest("large");
        return builder.buildFuture();
    };

    // ==================== 注册 ====================

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(literal("NSvc")
            // ---- save ----
            .then(literal("save").executes(VirtualChestCommand::saveData))

            // ---- create / mcreate / pcreate / padd ----
            .then(createWithSize("create",  VirtualChestCommand::createOwnChest))
            .then(createWithSize("mcreate", VirtualChestCommand::createOwnChest))
            .then(createWithSize("pcreate", VirtualChestCommand::createPublicChest))
            .then(createWithSize("padd",    VirtualChestCommand::createPublicChest))

            // ---- name <chest> create/open/delete/remove/transfer ----
            .then(literal("name")
                .then(argument("chest", StringArgumentType.word())
                    .then(createByName("create", VirtualChestCommand::createOwnChestByName))
                    .then(literal("open").executes(VirtualChestCommand::openChestGeneric))
                    .then(deleteWithoutChest("delete", VirtualChestCommand::deleteChestGeneric))
                    .then(deleteWithoutChest("remove", VirtualChestCommand::deleteChestGeneric))
                    .then(literal("transfer")
                        .then(argument("target", StringArgumentType.word()).suggests(PLAYER_SUGGEST)
                            .executes(VirtualChestCommand::transferChestByName)))))

            // ---- open / popen ----
            .then(literal("open")
                .then(argument("chest", StringArgumentType.word())
                    .executes(VirtualChestCommand::openChestGeneric)))
            .then(literal("popen")
                .then(argument("chest", StringArgumentType.word())
                    .executes(VirtualChestCommand::openPublicChest)))

            // ---- delete / remove / premove / pdelete ----
            .then(deleteWithClose("delete",  VirtualChestCommand::deleteChestGeneric))
            .then(deleteWithClose("remove",  VirtualChestCommand::deleteChestGeneric))
            .then(deleteWithClose("premove", VirtualChestCommand::deletePublicChest))
            .then(deleteWithClose("pdelete", VirtualChestCommand::deletePublicChest))

            // ---- transfer <chest> <target> ----
            .then(literal("transfer")
                .then(argument("chest", StringArgumentType.word())
                    .then(argument("target", StringArgumentType.word()).suggests(PLAYER_SUGGEST)
                        .executes(VirtualChestCommand::transferChestSelf))))

            // ---- list / plist / mlist ----
            .then(literal("list")
                .executes(VirtualChestCommand::listAllChests)
                .then(argument("player", StringArgumentType.word()).suggests(PLAYER_SUGGEST)
                    .executes(VirtualChestCommand::listFromPlayerArg)))
            .then(literal("plist").executes(VirtualChestCommand::listPublicChests))
            .then(literal("mlist").executes(VirtualChestCommand::listOwnChests))

            // ---- players <player> ... ----
            .then(literal("players")
                .then(argument("player", StringArgumentType.word()).suggests(PLAYER_SUGGEST)
                    .then(literal("list").executes(VirtualChestCommand::listFromPlayerArg))
                    .then(literal("open")
                        .then(argument("chest", StringArgumentType.word())
                            .executes(VirtualChestCommand::playersOpenChest)))
                    .then(literal("create")
                        .then(argument("chest", StringArgumentType.word())
                            .executes(ctx -> playersCreateChest(ctx, "large"))
                            .then(argument("size", StringArgumentType.word()).suggests(SIZE_SUGGEST)
                                .executes(ctx -> playersCreateChest(ctx, StringArgumentType.getString(ctx, "size"))))))
                    .then(deleteWithClose("delete", VirtualChestCommand::playersDeleteChest))
                    .then(deleteWithClose("remove", VirtualChestCommand::playersDeleteChest))
                    .then(literal("transfer")
                        .then(argument("chest", StringArgumentType.word())
                            .then(argument("target", StringArgumentType.word()).suggests(PLAYER_SUGGEST)
                                .executes(VirtualChestCommand::playersTransferChest))))))

            // ---- 旧命令兼容 + 隐藏式 help 入口 ----
            // help 系列词作为 target 参数值解析：不会出现在 Tab 补全里，但手动输入仍可执行。
            // 注意：-help / --help 这类带横杠的写法会被 StringArgumentType.word() 拒绝，故不支持。
            .then(argument("target", StringArgumentType.word()).suggests(PLAYER_SUGGEST)
                .executes(VirtualChestCommand::legacyTargetExecutes)
                .then(literal("create")
                    .then(argument("chest", StringArgumentType.word())
                        .executes(ctx -> legacyCreateChest(ctx, "large"))
                        .then(argument("size", StringArgumentType.word()).suggests(SIZE_SUGGEST)
                            .executes(ctx -> legacyCreateChest(ctx, StringArgumentType.getString(ctx, "size"))))))
                .then(literal("open")
                    .then(argument("chest", StringArgumentType.word())
                        .executes(VirtualChestCommand::legacyOpenChest)))
                .then(deleteWithClose("delete", VirtualChestCommand::legacyDeleteChest))
                .then(deleteWithClose("remove", VirtualChestCommand::legacyDeleteChest))
                .then(literal("list").executes(VirtualChestCommand::listFromTargetArg)))
        );
    }

    // ==================== 命令树构建辅助 ====================

    /** /NSvc <literal> <name> [size] */
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> createWithSize(
            String literalName, SizeExecutor executor) {
        return literal(literalName)
            .then(argument("name", StringArgumentType.word())
                .executes(ctx -> executor.run(ctx, "large"))
                .then(argument("size", StringArgumentType.word()).suggests(SIZE_SUGGEST)
                    .executes(ctx -> executor.run(ctx, StringArgumentType.getString(ctx, "size")))));
    }

    /** /NSvc name <chest> <literal> [size] */
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> createByName(
            String literalName, SizeExecutor executor) {
        return literal(literalName)
            .executes(ctx -> executor.run(ctx, "large"))
            .then(argument("size", StringArgumentType.word()).suggests(SIZE_SUGGEST)
                .executes(ctx -> executor.run(ctx, StringArgumentType.getString(ctx, "size"))));
    }

    /** /NSvc <literal> <chest> [close] */
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> deleteWithClose(
            String literalName, DeleteExecutor executor) {
        return literal(literalName)
            .then(argument("chest", StringArgumentType.word())
                .executes(ctx -> executor.run(ctx, false))
                .then(literal("close").executes(ctx -> executor.run(ctx, true))));
    }

    /** /NSvc name <chest> <literal> [close] */
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> deleteWithoutChest(
            String literalName, DeleteExecutor executor) {
        return literal(literalName)
            .executes(ctx -> executor.run(ctx, false))
            .then(literal("close").executes(ctx -> executor.run(ctx, true)));
    }

    @FunctionalInterface
    private interface SizeExecutor {
        int run(CommandContext<CommandSourceStack> ctx, String size) throws CommandSyntaxException;
    }

    @FunctionalInterface
    private interface DeleteExecutor {
        int run(CommandContext<CommandSourceStack> ctx, boolean cancel) throws CommandSyntaxException;
    }

    // ==================== 工具方法 ====================

    /**
     * 判断命令来源是否具备管理员权限。
     *
     * <p>满足任意一条即为管理员：
     * <ol>
     *   <li>命令来自控制台或命令方块（没有玩家实体）；</li>
     *   <li>玩家拥有 OP 权限等级（hasPermission），或更高；</li>
     *   <li>玩家带有 {@code nsvc_admin} 标签（兼容旧版本用法）。</li>
     * </ol>
     */
    private static boolean hasAdminPermission(CommandSourceStack source) {
        ServerPlayer p = source.getPlayer();
        if (p == null) {
            return true;
        }
        // 1.20.1 用数值权限等级判定
        if (source.hasPermission(OP_PERMISSION_LEVEL)) {
            return true;
        }
        return p.getTags().contains(ADMIN_TAG);
    }

    private static UUID resolvePlayerUuid(CommandSourceStack source, String name) {
        ServerPlayer p = source.getServer().getPlayerList().getPlayerByName(name);
        return p != null ? p.getUUID() : null;
    }

    private static VirtualChest.Size parseSize(String s) {
        return "small".equalsIgnoreCase(s) ? VirtualChest.Size.SMALL : VirtualChest.Size.LARGE;
    }

    // ==================== 隐藏的 help 入口 ====================

    /**
     * 处理 {@code /NSvc <target>} 这一参数形式，同时承担隐藏式 help 入口。
     */
    private static int legacyTargetExecutes(CommandContext<CommandSourceStack> ctx) {
        String input = StringArgumentType.getString(ctx, "target").toLowerCase();
        return switch (input) {
            case "help", "h" -> showHelp(ctx, "all");
            case "newhelp", "nhelp" -> showHelp(ctx, "new");
            case "oldhelp", "ohelp" -> showHelp(ctx, "old");
            default -> 0;
        };
    }

    // ==================== save ====================

    private static int saveData(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        if (!hasAdminPermission(source)) {
            source.sendFailure(I18n.translate(source.getPlayer(), "nsvc.error.no_permission_save"));
            return 0;
        }
        VirtualChestData.save(source.getServer());
        source.sendSuccess(() -> I18n.translate(source.getPlayer(), "nsvc.save.success")
                .copy().withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    // ==================== help ====================

    private static final String[] HELP_NEW_KEYS = {
        "nsvc.help.new.header",
        "nsvc.help.new.1", "nsvc.help.new.2", "nsvc.help.new.3", "nsvc.help.new.4",
        "nsvc.help.new.5", "nsvc.help.new.6", "nsvc.help.new.7", "nsvc.help.new.8",
        "nsvc.help.new.9", "nsvc.help.new.10", "nsvc.help.new.11", "nsvc.help.new.12",
        "nsvc.help.new.13", "nsvc.help.new.14", "nsvc.help.new.15", "nsvc.help.new.16",
        "nsvc.help.new.17", "nsvc.help.new.18"
    };

    private static final String[] HELP_OLD_KEYS = {
        "nsvc.help.old.header",
        "nsvc.help.old.1", "nsvc.help.old.2", "nsvc.help.old.3", "nsvc.help.old.4"
    };

    private static int showHelp(CommandContext<CommandSourceStack> ctx, String type) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();

        String[] keys = switch (type) {
            case "old" -> HELP_OLD_KEYS;
            case "new" -> HELP_NEW_KEYS;
            default -> {
                String[] merged = new String[HELP_NEW_KEYS.length + HELP_OLD_KEYS.length];
                System.arraycopy(HELP_NEW_KEYS, 0, merged, 0, HELP_NEW_KEYS.length);
                System.arraycopy(HELP_OLD_KEYS, 0, merged, HELP_NEW_KEYS.length, HELP_OLD_KEYS.length);
                yield merged;
            }
        };

        for (String k : keys) {
            ChatFormatting color = k.endsWith(".header") ? ChatFormatting.GOLD : ChatFormatting.GRAY;
            Component line = I18n.translate(player, k).copy().withStyle(color);
            source.sendSuccess(() -> line, false);
        }
        return 1;
    }

    // ==================== create ====================

    private static int createOwnChest(CommandContext<CommandSourceStack> ctx, String sizeArg) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer self = source.getPlayerOrException();
        String name = StringArgumentType.getString(ctx, "name");
        return doCreate(source, self.getUUID(), name, sizeArg, false);
    }

    private static int createOwnChestByName(CommandContext<CommandSourceStack> ctx, String sizeArg) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer self = source.getPlayerOrException();
        String name = StringArgumentType.getString(ctx, "chest");
        return doCreate(source, self.getUUID(), name, sizeArg, false);
    }

    private static int createPublicChest(CommandContext<CommandSourceStack> ctx, String sizeArg) {
        CommandSourceStack source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "name");
        return doCreate(source, null, name, sizeArg, true);
    }

    private static int playersCreateChest(CommandContext<CommandSourceStack> ctx, String sizeArg) {
        CommandSourceStack source = ctx.getSource();
        String target = StringArgumentType.getString(ctx, "player");
        String name = StringArgumentType.getString(ctx, "chest");
        return doPlayerCreate(source, target, name, sizeArg);
    }

    private static int legacyCreateChest(CommandContext<CommandSourceStack> ctx, String sizeArg) {
        CommandSourceStack source = ctx.getSource();
        String target = StringArgumentType.getString(ctx, "target");
        String name = StringArgumentType.getString(ctx, "chest");
        if (target.equalsIgnoreCase("allplayer")) {
            return doCreate(source, null, name, sizeArg, true);
        }
        return doPlayerCreate(source, target, name, sizeArg);
    }

    private static int doPlayerCreate(CommandSourceStack source, String target, String name, String sizeArg) {
        ServerPlayer self = source.getPlayer();
        UUID targetUuid = resolvePlayerUuid(source, target);
        if (targetUuid == null) {
            source.sendFailure(I18n.translate(self, "nsvc.error.player_offline", target));
            return 0;
        }
        if (!hasAdminPermission(source)) {
            if (self == null || !self.getUUID().equals(targetUuid)) {
                source.sendFailure(I18n.translate(self, "nsvc.error.create.other_player"));
                return 0;
            }
        }
        return doCreate(source, targetUuid, name, sizeArg, false);
    }

    private static int doCreate(CommandSourceStack source, UUID owner, String name, String sizeArg, boolean isPublic) {
        ServerPlayer player = source.getPlayer();
        VirtualChest.Size size = parseSize(sizeArg);
        VirtualChestData data = VirtualChestData.getInstance();
        if (data.getChest(name) != null) {
            source.sendFailure(I18n.translate(player, "nsvc.error.chest_exists", name));
            return 0;
        }
        if (data.createChest(name, size, owner, isPublic)) {
            String sizeKey = size == VirtualChest.Size.SMALL ? "nsvc.size.small" : "nsvc.size.large";
            String sizeStr = I18n.translate(player, sizeKey).getString();
            source.sendSuccess(() -> I18n.translate(player, "nsvc.create.success", name,
                    sizeStr + " " + size.getSlots()).copy().withStyle(ChatFormatting.GREEN), true);
            return 1;
        }
        source.sendFailure(I18n.translate(player, "nsvc.error.create_failed"));
        return 0;
    }

    // ==================== open ====================

    private static int openChestGeneric(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayerOrException();
        String name = StringArgumentType.getString(ctx, "chest");
        return doOpen(source, player, name, false);
    }

    private static int openPublicChest(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayerOrException();
        String name = StringArgumentType.getString(ctx, "chest");
        return doOpen(source, player, name, true);
    }

    private static int playersOpenChest(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayerOrException();
        String name = StringArgumentType.getString(ctx, "chest");
        return doOpen(source, player, name, false);
    }

    private static int legacyOpenChest(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayerOrException();
        String name = StringArgumentType.getString(ctx, "chest");
        return doOpen(source, player, name, false);
    }

    private static int doOpen(CommandSourceStack source, ServerPlayer player, String name, boolean requirePublic) {
        VirtualChestData data = VirtualChestData.getInstance();
        VirtualChest chest = data.getChest(name);
        if (chest == null) {
            source.sendFailure(I18n.translate(player, "nsvc.error.not_exist", name));
            return 0;
        }
        if (requirePublic && !chest.isPublic()) {
            source.sendFailure(I18n.translate(player, "nsvc.error.not_public", name));
            return 0;
        }
        if (chest.isPendingDeletion()) {
            source.sendFailure(I18n.translate(player, "nsvc.error.pending_deletion"));
            return 0;
        }
        if (!hasAdminPermission(source)) {
            if (!chest.isPublic() && !player.getUUID().equals(chest.getOwner())) {
                source.sendFailure(I18n.translate(player, "nsvc.error.no_permission_private"));
                return 0;
            }
        }
        player.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return I18n.translate(player, "nsvc.chest.title", name);
            }

            @Override
            public AbstractContainerMenu createMenu(int syncId, Inventory inv, Player p) {
                int rows = chest.getChestSize() == VirtualChest.Size.SMALL ? 3 : 6;
                MenuType<ChestMenu> type = rows == 3 ? MenuType.GENERIC_9x3 : MenuType.GENERIC_9x6;
                return new ChestMenu(type, syncId, inv, chest, rows);
            }
        });
        VirtualChestData.scheduleAutoSave(source.getServer());
        source.sendSuccess(() -> I18n.translate(player, "nsvc.open.opening", name)
                .copy().withStyle(ChatFormatting.GRAY), false);
        return 1;
    }

    // ==================== delete ====================

    private static int deleteChestGeneric(CommandContext<CommandSourceStack> ctx, boolean cancel) {
        CommandSourceStack source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "chest");
        VirtualChest chest = VirtualChestData.getInstance().getChest(name);
        if (chest == null) {
            source.sendFailure(I18n.translate(source.getPlayer(), "nsvc.error.not_exist", name));
            return 0;
        }
        return performDelete(source, chest, cancel);
    }

    private static int deletePublicChest(CommandContext<CommandSourceStack> ctx, boolean cancel) {
        CommandSourceStack source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "chest");
        VirtualChest chest = VirtualChestData.getInstance().getChest(name);
        if (chest == null) {
            source.sendFailure(I18n.translate(source.getPlayer(), "nsvc.error.not_exist", name));
            return 0;
        }
        if (!chest.isPublic()) {
            source.sendFailure(I18n.translate(source.getPlayer(), "nsvc.error.not_public", name));
            return 0;
        }
        return performDelete(source, chest, cancel);
    }

    private static int playersDeleteChest(CommandContext<CommandSourceStack> ctx, boolean cancel) {
        CommandSourceStack source = ctx.getSource();
        String target = StringArgumentType.getString(ctx, "player");
        String name = StringArgumentType.getString(ctx, "chest");
        UUID targetUuid = resolvePlayerUuid(source, target);
        VirtualChest chest = VirtualChestData.getInstance().getChest(name);
        if (chest == null) {
            source.sendFailure(I18n.translate(source.getPlayer(), "nsvc.error.not_exist", name));
            return 0;
        }
        if (targetUuid == null || chest.isPublic() || !targetUuid.equals(chest.getOwner())) {
            source.sendFailure(I18n.translate(source.getPlayer(), "nsvc.error.not_owner_target", target, name));
            return 0;
        }
        return performDelete(source, chest, cancel);
    }

    private static int legacyDeleteChest(CommandContext<CommandSourceStack> ctx, boolean cancel) {
        CommandSourceStack source = ctx.getSource();
        String target = StringArgumentType.getString(ctx, "target");
        String name = StringArgumentType.getString(ctx, "chest");
        boolean isPublic = target.equalsIgnoreCase("allplayer");
        VirtualChest chest = VirtualChestData.getInstance().getChest(name);
        if (chest == null) {
            source.sendFailure(I18n.translate(source.getPlayer(), "nsvc.error.not_exist", name));
            return 0;
        }
        if (!isPublic) {
            UUID targetUuid = resolvePlayerUuid(source, target);
            if (targetUuid == null) {
                source.sendFailure(I18n.translate(source.getPlayer(), "nsvc.error.player_offline", target));
                return 0;
            }
            if (chest.isPublic() || !targetUuid.equals(chest.getOwner())) {
                source.sendFailure(I18n.translate(source.getPlayer(), "nsvc.error.not_owner_target", target, name));
                return 0;
            }
        }
        return performDelete(source, chest, cancel);
    }

    private static int performDelete(CommandSourceStack source, VirtualChest chest, boolean cancel) {
        ServerPlayer player = source.getPlayer();
        String name = chest.getName();
        boolean isPublic = chest.isPublic();
        boolean isAdmin = hasAdminPermission(source);

        if (cancel) {
            if (!chest.isPendingDeletion()) {
                source.sendFailure(I18n.translate(player, "nsvc.error.not_pending"));
                return 0;
            }
            if (!isAdmin && !isPublic && (player == null || !player.getUUID().equals(chest.getOwner()))) {
                source.sendFailure(I18n.translate(player, "nsvc.error.no_permission_cancel"));
                return 0;
            }
            chest.setPendingDeletion(false, 0);
            source.sendSuccess(() -> I18n.translate(player, "nsvc.delete.cancelled", name)
                    .copy().withStyle(ChatFormatting.GREEN), true);
            return 1;
        }

        if (isAdmin) {
            chest.setPendingDeletion(false, 0);
            VirtualChestData.getInstance().deleteChest(name);
            source.sendSuccess(() -> I18n.translate(player, "nsvc.delete.admin_success", name)
                    .copy().withStyle(ChatFormatting.GREEN), true);
            return 1;
        }

        if (isPublic) {
            long currentTime = source.getLevel().getGameTime();
            if (!chest.isPendingDeletion()) {
                chest.setPendingDeletion(true, currentTime);
                source.sendSuccess(() -> I18n.translate(player, "nsvc.delete.public_pending", name, name)
                        .copy().withStyle(ChatFormatting.YELLOW), false);
                return 1;
            }
            if (currentTime - chest.getDeletionStartTime() >= THREE_DAYS_TICKS) {
                VirtualChestData.getInstance().deleteChest(name);
                source.sendSuccess(() -> I18n.translate(player, "nsvc.delete.public_done", name)
                        .copy().withStyle(ChatFormatting.GREEN), true);
                return 1;
            }
            long remaining = THREE_DAYS_TICKS - (currentTime - chest.getDeletionStartTime());
            source.sendFailure(I18n.translate(player, "nsvc.delete.remaining_days", remaining / 24000));
            return 0;
        } else {
            if (player == null || !player.getUUID().equals(chest.getOwner())) {
                source.sendFailure(I18n.translate(player, "nsvc.error.no_permission_private"));
                return 0;
            }
            if (!chest.isPendingDeletion()) {
                chest.setPendingDeletion(true, source.getLevel().getGameTime());
                source.sendSuccess(() -> I18n.translate(player, "nsvc.delete.private_confirm", name)
                        .copy().withStyle(ChatFormatting.YELLOW), false);
                return 1;
            }
            long confirmTime = source.getLevel().getGameTime() - chest.getDeletionStartTime();
            if (confirmTime > 1200) {
                chest.setPendingDeletion(false, 0);
                source.sendFailure(I18n.translate(player, "nsvc.delete.confirm_timeout"));
                return 0;
            }
            chest.setPendingDeletion(false, 0);
            VirtualChestData.getInstance().deleteChest(name);
            source.sendSuccess(() -> I18n.translate(player, "nsvc.delete.private_done", name)
                    .copy().withStyle(ChatFormatting.GREEN), true);
            return 1;
        }
    }

    // ==================== transfer ====================

    private static int transferChestSelf(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer self = source.getPlayerOrException();
        String chestName = StringArgumentType.getString(ctx, "chest");
        String targetName = StringArgumentType.getString(ctx, "target");

        VirtualChest chest = VirtualChestData.getInstance().getChest(chestName);
        if (chest == null) {
            source.sendFailure(I18n.translate(self, "nsvc.error.not_exist", chestName));
            return 0;
        }
        if (!hasAdminPermission(source) && !self.getUUID().equals(chest.getOwner())) {
            source.sendFailure(I18n.translate(self, "nsvc.error.no_permission_transfer", chestName));
            return 0;
        }
        return doTransfer(source, self, chest, targetName);
    }

    private static int transferChestByName(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        return transferChestSelf(ctx);
    }

    private static int playersTransferChest(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer self = source.getPlayer();
        String ownerName = StringArgumentType.getString(ctx, "player");
        String chestName = StringArgumentType.getString(ctx, "chest");
        String targetName = StringArgumentType.getString(ctx, "target");

        VirtualChest chest = VirtualChestData.getInstance().getChest(chestName);
        if (chest == null) {
            source.sendFailure(I18n.translate(self, "nsvc.error.not_exist", chestName));
            return 0;
        }
        UUID ownerUuid = resolvePlayerUuid(source, ownerName);
        if (ownerUuid == null || chest.isPublic() || !ownerUuid.equals(chest.getOwner())) {
            source.sendFailure(I18n.translate(self, "nsvc.error.not_owner_target", ownerName, chestName));
            return 0;
        }
        if (!hasAdminPermission(source)) {
            if (self == null || !self.getUUID().equals(chest.getOwner())) {
                source.sendFailure(I18n.translate(self, "nsvc.error.no_permission_transfer", chestName));
                return 0;
            }
        }
        return doTransfer(source, self, chest, targetName);
    }

    private static int doTransfer(CommandSourceStack source, ServerPlayer actor, VirtualChest chest, String targetName) {
        if (chest.isPublic()) {
            source.sendFailure(I18n.translate(actor, "nsvc.error.cannot_transfer_public", chest.getName()));
            return 0;
        }
        UUID targetUuid = resolvePlayerUuid(source, targetName);
        if (targetUuid == null) {
            source.sendFailure(I18n.translate(actor, "nsvc.error.player_offline", targetName));
            return 0;
        }
        if (chest.getOwner() != null && chest.getOwner().equals(targetUuid)) {
            source.sendFailure(I18n.translate(actor, "nsvc.error.transfer_to_self", targetName));
            return 0;
        }
        chest.transferTo(targetUuid);
        VirtualChestData.scheduleAutoSave(source.getServer());
        source.sendSuccess(() -> I18n.translate(actor, "nsvc.transfer.success", chest.getName(), targetName)
                .copy().withStyle(ChatFormatting.GREEN), true);
        return 1;
    }

    // ==================== list ====================

    private static int listAllChests(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();
        boolean isAdmin = hasAdminPermission(source);
        VirtualChestData data = VirtualChestData.getInstance();
        int count = 0;
        source.sendSuccess(() -> I18n.translate(player, "nsvc.list.all.header")
                .copy().withStyle(ChatFormatting.GOLD), false);
        for (VirtualChest chest : data.getAllChests()) {
            count++;
            String status = chest.isPendingDeletion()
                    ? I18n.translate(player, "nsvc.list.pending.name", chest.getName()).getString()
                    : "";
            String slots = chest.getChestSize().getSlots() + "";
            if (isAdmin) {
                String ownerName = chest.isPublic()
                        ? I18n.translate(player, "nsvc.list.owner.public").getString()
                        : (chest.getOwner() != null ? chest.getOwner().toString() : "?");
                source.sendSuccess(() -> I18n.translate(player, "nsvc.list.entry.owner",
                        chest.getName(), slots, ownerName, status)
                        .copy().withStyle(ChatFormatting.GRAY), false);
            } else {
                source.sendSuccess(() -> I18n.translate(player, "nsvc.list.entry",
                        chest.getName(), slots, status)
                        .copy().withStyle(ChatFormatting.GRAY), false);
            }
        }
        if (count == 0) {
            source.sendSuccess(() -> I18n.translate(player, "nsvc.list.empty")
                    .copy().withStyle(ChatFormatting.YELLOW), false);
        }
        return count;
    }

    private static int listPublicChests(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();
        return doList(source, player, "allplayer", true, null);
    }

    private static int listFromPlayerArg(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();
        String target = StringArgumentType.getString(ctx, "player");
        boolean isPublic = target.equalsIgnoreCase("allplayer");
        UUID targetUuid = isPublic ? null : resolvePlayerUuid(source, target);
        if (!isPublic && targetUuid == null) {
            source.sendFailure(I18n.translate(player, "nsvc.error.player_offline", target));
            return 0;
        }
        return doList(source, player, target, isPublic, targetUuid);
    }

    private static int listFromTargetArg(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer player = source.getPlayer();
        String target = StringArgumentType.getString(ctx, "target");
        boolean isPublic = target.equalsIgnoreCase("allplayer");
        UUID targetUuid = isPublic ? null : resolvePlayerUuid(source, target);
        if (!isPublic && targetUuid == null) {
            source.sendFailure(I18n.translate(player, "nsvc.error.player_offline", target));
            return 0;
        }
        return doList(source, player, target, isPublic, targetUuid);
    }

    private static int listOwnChests(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        ServerPlayer self = source.getPlayer();
        if (self == null) {
            source.sendFailure(I18n.translate("nsvc.error.player_only"));
            return 0;
        }
        return doList(source, self, self.getGameProfile().getName(), false, self.getUUID());
    }

    private static int doList(CommandSourceStack source, ServerPlayer player, String label,
                              boolean isPublic, UUID targetUuid) {
        VirtualChestData data = VirtualChestData.getInstance();
        boolean isAdmin = hasAdminPermission(source);
        int count = 0;
        source.sendSuccess(() -> I18n.translate(player, "nsvc.list.header", label)
                .copy().withStyle(ChatFormatting.GOLD), false);
        for (VirtualChest chest : data.getAllChests()) {
            if (chest.isPublic() != isPublic) continue;
            if (!isPublic) {
                if (targetUuid != null && !targetUuid.equals(chest.getOwner())) continue;
                if (targetUuid == null && !isAdmin
                        && (player == null || !player.getUUID().equals(chest.getOwner()))) continue;
            }
            count++;
            String status = chest.isPendingDeletion()
                    ? I18n.translate(player, "nsvc.list.pending.name", chest.getName()).getString()
                    : "";
            String slots = chest.getChestSize().getSlots() + "";
            source.sendSuccess(() -> I18n.translate(player, "nsvc.list.entry",
                    chest.getName(), slots, status)
                    .copy().withStyle(ChatFormatting.GRAY), false);
        }
        if (count == 0) {
            source.sendSuccess(() -> I18n.translate(player, "nsvc.list.empty")
                    .copy().withStyle(ChatFormatting.YELLOW), false);
        }
        return count;
    }
}
