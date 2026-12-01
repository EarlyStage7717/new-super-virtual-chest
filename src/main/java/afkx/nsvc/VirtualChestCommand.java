package afkx.nsvc;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.permission.Permission;
import net.minecraft.command.permission.PermissionLevel;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.Map;
import java.util.UUID;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public class VirtualChestCommand {

    private static final long THREE_DAYS_TICKS = 72000L;
    private static final String ADMIN_TAG = "nsvc_admin";

    // ==================== 参数建议 ====================

    private static final SuggestionProvider<ServerCommandSource> PLAYER_SUGGEST = (ctx, builder) -> {
        ctx.getSource().getServer().getPlayerManager().getPlayerList()
                .forEach(p -> builder.suggest(p.getName().getString()));
        builder.suggest("allplayer");
        return builder.buildFuture();
    };

    private static final SuggestionProvider<ServerCommandSource> SIZE_SUGGEST = (ctx, builder) -> {
        builder.suggest("small");
        builder.suggest("large");
        return builder.buildFuture();
    };

    // ==================== 帮助条目映射 ====================
    // 帮助条目 -> 点击后填入聊天框的命令（末尾带空格，方便直接输参数）
    private static final Map<String, String> HELP_SUGGEST_MAP = Map.ofEntries(
        // 新命令
        Map.entry("nsvc.help.new.1", "/NSvc create "),
        Map.entry("nsvc.help.new.2", "/NSvc pcreate "),
        Map.entry("nsvc.help.new.3", "/NSvc open "),
        Map.entry("nsvc.help.new.4", "/NSvc delete "),
        Map.entry("nsvc.help.new.5", "/NSvc pdelete "),
        Map.entry("nsvc.help.new.6", "/NSvc list"),
        Map.entry("nsvc.help.new.7", "/NSvc list "),
        Map.entry("nsvc.help.new.8", "/NSvc mlist"),
        Map.entry("nsvc.help.new.9", "/NSvc players "),
        Map.entry("nsvc.help.new.10", "/NSvc players  open "),
        Map.entry("nsvc.help.new.11", "/NSvc players  delete "),
        Map.entry("nsvc.help.new.12", "/NSvc players  create "),
        Map.entry("nsvc.help.new.13", "/NSvc "),
        Map.entry("nsvc.help.new.14", "/NSvc save"),
        Map.entry("nsvc.help.new.15", "/NSvc plist"),
        Map.entry("nsvc.help.new.16", "/NSvc help"),
        Map.entry("nsvc.help.new.17", "/NSvc transfer "),
        Map.entry("nsvc.help.new.18", "/NSvc players  transfer "),
        // 旧命令
        Map.entry("nsvc.help.old.1", "/NSvc  create "),
        Map.entry("nsvc.help.old.2", "/NSvc  open "),
        Map.entry("nsvc.help.old.3", "/NSvc  delete "),
        Map.entry("nsvc.help.old.4", "/NSvc  list")
    );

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

    // ==================== 命令执行器类型 ====================

    @FunctionalInterface
    private interface SizeExecutor {
        int run(CommandContext<ServerCommandSource> ctx, String size) throws CommandSyntaxException;
    }

    @FunctionalInterface
    private interface DeleteExecutor {
        int run(CommandContext<ServerCommandSource> ctx, boolean cancel) throws CommandSyntaxException;
    }

    // ==================== 注册 ====================

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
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

            // ---- 旧命令兼容：<target> create/open/delete/remove/list ----
            // help 系列词也走这里：作为参数值解析，因此不会出现在 Tab 补全里（隐藏入口），
            // 但手动输入 /NSvc help、/NSvc h、/NSvc newhelp 等仍可执行。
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

    // ==================== 隐藏的 help 入口 ====================

    /**
     * 处理 {@code /NSvc <target>} 这唯一的参数形式。
     *
     * <p>这里同时承担“隐藏式 help 入口”的职责：{@code help} / {@code h} 等词会作为
     * target 参数的值被传进来，然后分发到对应的帮助页。由于 target 节点用的是
     * PLAYER_SUGGEST（只提示在线玩家名和 allplayer），这些 help 词不会出现在
     * Tab 补全里，但玩家手动输入时仍然可以执行。
     *
     * <p>注意：只接受不带横杠的写法。{@code -help} / {@code --help} 这类以 '-' 开头的
     * 输入会被 {@link StringArgumentType#word()} 在解析阶段拒绝，无法作为参数值传入。
     */
    private static int legacyTargetExecutes(CommandContext<ServerCommandSource> ctx) {
        String input = StringArgumentType.getString(ctx, "target").toLowerCase();
        return switch (input) {
            case "help", "h", "newhelp", "nhelp" -> showHelp(ctx, "new");
            case "oldhelp", "ohelp" -> showHelp(ctx, "old");
            // 不是 help 关键词：说明玩家只输入了 /NSvc <名字> 却没给动作，静默失败
            default -> 0;
        };
    }

    // ==================== 命令树构建辅助 ====================

    /** /NSvc <literal> <name> [size] —— create / mcreate / pcreate / padd */
    private static LiteralArgumentBuilder<ServerCommandSource> createWithSize(String literalName, SizeExecutor executor) {
        return literal(literalName)
            .then(argument("name", StringArgumentType.word())
                .executes(ctx -> executor.run(ctx, "large"))
                .then(argument("size", StringArgumentType.word()).suggests(SIZE_SUGGEST)
                    .executes(ctx -> executor.run(ctx, StringArgumentType.getString(ctx, "size")))));
    }

    /** /NSvc name <chest> <literal> [size] —— name 下的 create（chest 参数由外层 argument("chest") 提供） */
    private static LiteralArgumentBuilder<ServerCommandSource> createByName(String literalName, SizeExecutor executor) {
        return literal(literalName)
            .executes(ctx -> executor.run(ctx, "large"))
            .then(argument("size", StringArgumentType.word()).suggests(SIZE_SUGGEST)
                .executes(ctx -> executor.run(ctx, StringArgumentType.getString(ctx, "size"))));
    }

    /** /NSvc <literal> <chest> [close] —— 顶层 delete/remove/premove/pdelete，以及 players <p> delete */
    private static LiteralArgumentBuilder<ServerCommandSource> deleteWithClose(String literalName, DeleteExecutor executor) {
        return literal(literalName)
            .then(argument("chest", StringArgumentType.word())
                .executes(ctx -> executor.run(ctx, false))
                .then(literal("close").executes(ctx -> executor.run(ctx, true))));
    }

    /** /NSvc name <chest> <literal> [close] —— name 下的 delete / remove（chest 参数由外层提供） */
    private static LiteralArgumentBuilder<ServerCommandSource> deleteWithoutChest(String literalName, DeleteExecutor executor) {
        return literal(literalName)
            .executes(ctx -> executor.run(ctx, false))
            .then(literal("close").executes(ctx -> executor.run(ctx, true)));
    }

    // ==================== 工具方法 ====================

    /**
     * 判断命令来源是否具备管理员权限。
     *
     * <p>满足任意一条即为管理员：
     * <ol>
     *   <li>命令来自控制台或命令方块（没有玩家实体）；</li>
     *   <li>玩家拥有 ADMINS 权限等级（即 /op，对应 server.properties 的 op-permission-level = 4）；</li>
     *   <li>玩家带有 {@code nsvc_admin} 标签（兼容旧版本用法）。</li>
     * </ol>
     *
     * <p>注意：Minecraft 1.21.11 移除了 {@code ServerCommandSource.hasPermissionLevel(int)}，
     * 改为 {@code getPermissions().hasPermission(Permission)} 的谓词式 API。
     */
    private static boolean hasAdminPermission(ServerCommandSource source) {
        ServerPlayerEntity p = source.getPlayer();
        // 控制台 / 命令方块：永远拥有管理权限
        if (p == null) {
            return true;
        }
        // 方式一：/op 过的玩家（ADMINS = 权限等级 4）
        if (source.getPermissions().hasPermission(new Permission.Level(PermissionLevel.ADMINS))) {
            return true;
        }
        // 方式二：手动授予的 nsvc_admin 标签
        return p.getCommandTags().contains(ADMIN_TAG);
    }

    private static UUID resolvePlayerUuid(ServerCommandSource source, String name) {
        ServerPlayerEntity p = source.getServer().getPlayerManager().getPlayer(name);
        return p != null ? p.getUuid() : null;
    }

    private static VirtualChest.Size parseSize(String s) {
        return "small".equalsIgnoreCase(s) ? VirtualChest.Size.SMALL : VirtualChest.Size.LARGE;
    }

    // ==================== save ====================

    private static int saveData(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        if (!hasAdminPermission(source)) {
            source.sendError(I18n.translate(source.getPlayer(), "nsvc.error.no_permission_save"));
            return 0;
        }
        VirtualChestData.save(source.getServer());
        source.sendFeedback(() -> I18n.translate(source.getPlayer(), "nsvc.save.success").copy().formatted(Formatting.GREEN), true);
        return 1;
    }

    // ==================== help ====================

    private static int showHelp(CommandContext<ServerCommandSource> ctx, String type) {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayer();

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
            Text lineText;
            String rawLine = I18n.translate(player, k).getString();
            String suggestCmd = HELP_SUGGEST_MAP.getOrDefault(k, "");

            if (k.endsWith(".header")) {
                lineText = I18n.translate(player, k).copy().formatted(Formatting.GOLD);
            } else if (!suggestCmd.isEmpty()) {
                String[] parts = rawLine.split(" - ", 2);
                String cmdPart = parts[0];
                String descPart = parts.length > 1 ? " - " + parts[1] : "";

                Text cmdText = Text.literal(cmdPart)
                        .formatted(Formatting.WHITE)
                        .styled(style -> style
                                .withUnderline(true)
                                .withClickEvent(new ClickEvent.SuggestCommand(suggestCmd)));
                Text descText = Text.literal(descPart).formatted(Formatting.GRAY);
                lineText = Text.empty().append(cmdText).append(descText);
            } else {
                lineText = I18n.translate(player, k).copy().formatted(Formatting.GRAY);
            }

            Text finalLine = lineText;
            source.sendFeedback(() -> finalLine, false);
        }
        return 1;
    }

    // ==================== create ====================

    private static int createOwnChest(CommandContext<ServerCommandSource> ctx, String sizeArg) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity self = source.getPlayerOrThrow();
        String name = StringArgumentType.getString(ctx, "name");
        return doCreate(source, self.getUuid(), name, sizeArg, false);
    }

    /** /NSvc name <箱子名> create [size] —— 用 chest 参数创建属于自己的箱子 */
    private static int createOwnChestByName(CommandContext<ServerCommandSource> ctx, String sizeArg) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity self = source.getPlayerOrThrow();
        String name = StringArgumentType.getString(ctx, "chest");
        return doCreate(source, self.getUuid(), name, sizeArg, false);
    }

    private static int createPublicChest(CommandContext<ServerCommandSource> ctx, String sizeArg) {
        ServerCommandSource source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "name");
        return doCreate(source, null, name, sizeArg, true);
    }

    private static int playersCreateChest(CommandContext<ServerCommandSource> ctx, String sizeArg) {
        ServerCommandSource source = ctx.getSource();
        String target = StringArgumentType.getString(ctx, "player");
        String name = StringArgumentType.getString(ctx, "chest");
        return doPlayerCreate(source, target, name, sizeArg);
    }

    /** 旧命令：<target> create <name> [size] */
    private static int legacyCreateChest(CommandContext<ServerCommandSource> ctx, String sizeArg) {
        ServerCommandSource source = ctx.getSource();
        String target = StringArgumentType.getString(ctx, "target");
        String name = StringArgumentType.getString(ctx, "chest");
        boolean isPublic = target.equalsIgnoreCase("allplayer");
        if (isPublic) {
            return doCreate(source, null, name, sizeArg, true);
        }
        return doPlayerCreate(source, target, name, sizeArg);
    }

    private static int doPlayerCreate(ServerCommandSource source, String target, String name, String sizeArg) {
        ServerPlayerEntity self = source.getPlayer();
        UUID targetUuid = resolvePlayerUuid(source, target);
        if (targetUuid == null) {
            source.sendError(I18n.translate(self, "nsvc.error.player_offline", target));
            return 0;
        }
        if (!hasAdminPermission(source)) {
            if (self == null || !self.getUuid().equals(targetUuid)) {
                source.sendError(I18n.translate(self, "nsvc.error.create.other_player"));
                return 0;
            }
        }
        return doCreate(source, targetUuid, name, sizeArg, false);
    }

    private static int doCreate(ServerCommandSource source, UUID owner, String name, String sizeArg, boolean isPublic) {
        ServerPlayerEntity player = source.getPlayer();
        VirtualChest.Size size = parseSize(sizeArg);
        VirtualChestData data = VirtualChestData.getInstance();
        if (data.getChest(name) != null) {
            source.sendError(I18n.translate(player, "nsvc.error.chest_exists", name));
            return 0;
        }
        if (data.createChest(name, size, owner, isPublic)) {
            String sizeKey = size == VirtualChest.Size.SMALL ? "nsvc.size.small" : "nsvc.size.large";
            String sizeStr = I18n.translate(player, sizeKey).getString();
            source.sendFeedback(() -> I18n.translate(player, "nsvc.create.success", name, sizeStr + " " + size.getSlots()).copy().formatted(Formatting.GREEN), true);
            return 1;
        }
        source.sendError(I18n.translate(player, "nsvc.error.create_failed"));
        return 0;
    }

    // ==================== open ====================

    private static int openChestGeneric(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        String name = StringArgumentType.getString(ctx, "chest");
        return doOpen(source, player, name, false);
    }

    private static int openPublicChest(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        String name = StringArgumentType.getString(ctx, "chest");
        return doOpen(source, player, name, true);
    }

    private static int playersOpenChest(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        String name = StringArgumentType.getString(ctx, "chest");
        return doOpen(source, player, name, false);
    }

    /** 旧命令：<target> open <chest>；也用于 <玩家> open <chest> 简写 */
    private static int legacyOpenChest(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayerOrThrow();
        String name = StringArgumentType.getString(ctx, "chest");
        return doOpen(source, player, name, false);
    }

    private static int doOpen(ServerCommandSource source, ServerPlayerEntity player, String name, boolean requirePublic) {
        VirtualChestData data = VirtualChestData.getInstance();
        VirtualChest chest = data.getChest(name);
        if (chest == null) {
            source.sendError(I18n.translate(player, "nsvc.error.not_exist", name));
            return 0;
        }
        if (requirePublic && !chest.isPublic()) {
            source.sendError(I18n.translate(player, "nsvc.error.not_public", name));
            return 0;
        }
        if (chest.isPendingDeletion()) {
            source.sendError(I18n.translate(player, "nsvc.error.pending_deletion"));
            return 0;
        }
        if (!hasAdminPermission(source)) {
            if (!chest.isPublic() && !player.getUuid().equals(chest.getOwner())) {
                source.sendError(I18n.translate(player, "nsvc.error.no_permission_private"));
                return 0;
            }
        }
        player.openHandledScreen(new NamedScreenHandlerFactory() {
            @Override
            public Text getDisplayName() {
                return I18n.translate(player, "nsvc.chest.title", name);
            }
            @Override
            public ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity p) {
                int rows = chest.getChestSize() == VirtualChest.Size.SMALL ? 3 : 6;
                ScreenHandlerType<?> type = rows == 3 ? ScreenHandlerType.GENERIC_9X3 : ScreenHandlerType.GENERIC_9X6;
                return new GenericContainerScreenHandler(type, syncId, inv, chest, rows);
            }
        });
        VirtualChestData.scheduleAutoSave(source.getServer());
        source.sendFeedback(() -> I18n.translate(player, "nsvc.open.opening", name).copy().formatted(Formatting.GRAY), false);
        return 1;
    }

    // ==================== delete ====================

    private static int deleteChestGeneric(CommandContext<ServerCommandSource> ctx, boolean cancel) {
        ServerCommandSource source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "chest");
        VirtualChest chest = VirtualChestData.getInstance().getChest(name);
        if (chest == null) {
            source.sendError(I18n.translate(source.getPlayer(), "nsvc.error.not_exist", name));
            return 0;
        }
        return performDelete(source, chest, cancel);
    }

    private static int deletePublicChest(CommandContext<ServerCommandSource> ctx, boolean cancel) {
        ServerCommandSource source = ctx.getSource();
        String name = StringArgumentType.getString(ctx, "chest");
        VirtualChest chest = VirtualChestData.getInstance().getChest(name);
        if (chest == null) {
            source.sendError(I18n.translate(source.getPlayer(), "nsvc.error.not_exist", name));
            return 0;
        }
        if (!chest.isPublic()) {
            source.sendError(I18n.translate(source.getPlayer(), "nsvc.error.not_public", name));
            return 0;
        }
        return performDelete(source, chest, cancel);
    }

    private static int playersDeleteChest(CommandContext<ServerCommandSource> ctx, boolean cancel) {
        ServerCommandSource source = ctx.getSource();
        String target = StringArgumentType.getString(ctx, "player");
        String name = StringArgumentType.getString(ctx, "chest");
        UUID targetUuid = resolvePlayerUuid(source, target);
        VirtualChest chest = VirtualChestData.getInstance().getChest(name);
        if (chest == null) {
            source.sendError(I18n.translate(source.getPlayer(), "nsvc.error.not_exist", name));
            return 0;
        }
        if (targetUuid == null || chest.isPublic() || !targetUuid.equals(chest.getOwner())) {
            source.sendError(I18n.translate(source.getPlayer(), "nsvc.error.not_owner_target", target, name));
            return 0;
        }
        return performDelete(source, chest, cancel);
    }

    /** 旧命令：<target> delete/remove <chest> [close] */
    private static int legacyDeleteChest(CommandContext<ServerCommandSource> ctx, boolean cancel) {
        ServerCommandSource source = ctx.getSource();
        String target = StringArgumentType.getString(ctx, "target");
        String name = StringArgumentType.getString(ctx, "chest");
        boolean isPublic = target.equalsIgnoreCase("allplayer");
        VirtualChest chest = VirtualChestData.getInstance().getChest(name);
        if (chest == null) {
            source.sendError(I18n.translate(source.getPlayer(), "nsvc.error.not_exist", name));
            return 0;
        }
        if (!isPublic) {
            UUID targetUuid = resolvePlayerUuid(source, target);
            if (targetUuid == null) {
                source.sendError(I18n.translate(source.getPlayer(), "nsvc.error.player_offline", target));
                return 0;
            }
            if (chest.isPublic() || !targetUuid.equals(chest.getOwner())) {
                source.sendError(I18n.translate(source.getPlayer(), "nsvc.error.not_owner_target", target, name));
                return 0;
            }
        }
        return performDelete(source, chest, cancel);
    }

    private static int performDelete(ServerCommandSource source, VirtualChest chest, boolean cancel) {
        ServerPlayerEntity player = source.getPlayer();
        String name = chest.getName();
        boolean isPublic = chest.isPublic();
        boolean isAdmin = hasAdminPermission(source);

        if (cancel) {
            if (!chest.isPendingDeletion()) {
                source.sendError(I18n.translate(player, "nsvc.error.not_pending"));
                return 0;
            }
            if (!isAdmin && !isPublic && (player == null || !player.getUuid().equals(chest.getOwner()))) {
                source.sendError(I18n.translate(player, "nsvc.error.no_permission_cancel"));
                return 0;
            }
            chest.setPendingDeletion(false, 0);
            source.sendFeedback(() -> I18n.translate(player, "nsvc.delete.cancelled", name).copy().formatted(Formatting.GREEN), true);
            return 1;
        }

        if (isAdmin) {
            chest.setPendingDeletion(false, 0);
            VirtualChestData.getInstance().deleteChest(name);
            source.sendFeedback(() -> I18n.translate(player, "nsvc.delete.admin_success", name).copy().formatted(Formatting.GREEN), true);
            return 1;
        }

        if (isPublic) {
            long currentTime = source.getWorld().getTime();
            if (!chest.isPendingDeletion()) {
                chest.setPendingDeletion(true, currentTime);
                source.sendFeedback(() -> I18n.translate(player, "nsvc.delete.public_pending", name, name).copy().formatted(Formatting.YELLOW), false);
                return 1;
            }
            if (currentTime - chest.getDeletionStartTime() >= THREE_DAYS_TICKS) {
                VirtualChestData.getInstance().deleteChest(name);
                source.sendFeedback(() -> I18n.translate(player, "nsvc.delete.public_done", name).copy().formatted(Formatting.GREEN), true);
                return 1;
            }
            long remaining = THREE_DAYS_TICKS - (currentTime - chest.getDeletionStartTime());
            source.sendError(I18n.translate(player, "nsvc.delete.remaining_days", remaining / 24000));
            return 0;
        } else {
            if (player == null || !player.getUuid().equals(chest.getOwner())) {
                source.sendError(I18n.translate(player, "nsvc.error.no_permission_private"));
                return 0;
            }
            if (!chest.isPendingDeletion()) {
                chest.setPendingDeletion(true, source.getWorld().getTime());
                source.sendFeedback(() -> I18n.translate(player, "nsvc.delete.private_confirm", name).copy().formatted(Formatting.YELLOW), false);
                return 1;
            }
            long confirmTime = source.getWorld().getTime() - chest.getDeletionStartTime();
            if (confirmTime > 1200) {
                chest.setPendingDeletion(false, 0);
                source.sendError(I18n.translate(player, "nsvc.delete.confirm_timeout"));
                return 0;
            }
            chest.setPendingDeletion(false, 0);
            VirtualChestData.getInstance().deleteChest(name);
            source.sendFeedback(() -> I18n.translate(player, "nsvc.delete.private_done", name).copy().formatted(Formatting.GREEN), true);
            return 1;
        }
    }

    // ==================== transfer ====================

    /** /NSvc transfer <chest> <target> —— 转移自己拥有的箱子 */
    private static int transferChestSelf(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity self = source.getPlayerOrThrow();
        String chestName = StringArgumentType.getString(ctx, "chest");
        String targetName = StringArgumentType.getString(ctx, "target");

        VirtualChest chest = VirtualChestData.getInstance().getChest(chestName);
        if (chest == null) {
            source.sendError(I18n.translate(self, "nsvc.error.not_exist", chestName));
            return 0;
        }
        if (!hasAdminPermission(source) && !self.getUuid().equals(chest.getOwner())) {
            source.sendError(I18n.translate(self, "nsvc.error.no_permission_transfer", chestName));
            return 0;
        }
        return doTransfer(source, self, chest, targetName);
    }

    /** /NSvc name <chest> transfer <target> —— 与 transferChestSelf 相同 */
    private static int transferChestByName(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        return transferChestSelf(ctx);
    }

    /** /NSvc players <player> <chest> transfer <target> —— 管理员/本人操作指定玩家箱子 */
    private static int playersTransferChest(CommandContext<ServerCommandSource> ctx) throws CommandSyntaxException {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity self = source.getPlayer();
        String ownerName = StringArgumentType.getString(ctx, "player");
        String chestName = StringArgumentType.getString(ctx, "chest");
        String targetName = StringArgumentType.getString(ctx, "target");

        VirtualChest chest = VirtualChestData.getInstance().getChest(chestName);
        if (chest == null) {
            source.sendError(I18n.translate(self, "nsvc.error.not_exist", chestName));
            return 0;
        }
        UUID ownerUuid = resolvePlayerUuid(source, ownerName);
        if (ownerUuid == null || chest.isPublic() || !ownerUuid.equals(chest.getOwner())) {
            source.sendError(I18n.translate(self, "nsvc.error.not_owner_target", ownerName, chestName));
            return 0;
        }
        if (!hasAdminPermission(source)) {
            if (self == null || !self.getUuid().equals(chest.getOwner())) {
                source.sendError(I18n.translate(self, "nsvc.error.no_permission_transfer", chestName));
                return 0;
            }
        }
        return doTransfer(source, self, chest, targetName);
    }

    private static int doTransfer(ServerCommandSource source, ServerPlayerEntity actor, VirtualChest chest, String targetName) {
        if (chest.isPublic()) {
            source.sendError(I18n.translate(actor, "nsvc.error.cannot_transfer_public", chest.getName()));
            return 0;
        }
        UUID targetUuid = resolvePlayerUuid(source, targetName);
        if (targetUuid == null) {
            source.sendError(I18n.translate(actor, "nsvc.error.player_offline", targetName));
            return 0;
        }
        if (chest.getOwner() != null && chest.getOwner().equals(targetUuid)) {
            source.sendError(I18n.translate(actor, "nsvc.error.transfer_to_self", targetName));
            return 0;
        }
        chest.transferTo(targetUuid);
        VirtualChestData.scheduleAutoSave(source.getServer());
        source.sendFeedback(() -> I18n.translate(actor, "nsvc.transfer.success",
                chest.getName(), targetName).copy().formatted(Formatting.GREEN), true);
        return 1;
    }

    // ==================== list ====================

    /** /NSvc list —— 列出全部箱子 */
    private static int listAllChests(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayer();
        boolean isAdmin = hasAdminPermission(source);
        VirtualChestData data = VirtualChestData.getInstance();
        int count = 0;
        source.sendFeedback(() -> I18n.translate(player, "nsvc.list.all.header").copy().formatted(Formatting.GOLD), false);
        for (VirtualChest chest : data.getAllChests()) {
            count++;
            String status = chest.isPendingDeletion()
                    ? I18n.translate(player, "nsvc.list.pending.name", chest.getName()).getString()
                    : "";
            String slots = chest.getChestSize().getSlots() + "";
            if (isAdmin) {
                String ownerName = chest.isPublic() ? I18n.translate(player, "nsvc.list.owner.public").getString()
                        : (chest.getOwner() != null ? chest.getOwner().toString() : "?");
                source.sendFeedback(() -> I18n.translate(player, "nsvc.list.entry.owner", chest.getName(),
                        slots, ownerName, status)
                        .copy().formatted(Formatting.GRAY), false);
            } else {
                source.sendFeedback(() -> I18n.translate(player, "nsvc.list.entry", chest.getName(),
                        slots, status)
                        .copy().formatted(Formatting.GRAY), false);
            }
        }
        if (count == 0) {
            source.sendFeedback(() -> I18n.translate(player, "nsvc.list.empty").copy().formatted(Formatting.YELLOW), false);
        }
        return count;
    }

    /** /NSvc plist —— 列出所有公共箱子 */
    private static int listPublicChests(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayer();
        return doList(source, player, "allplayer", true, null);
    }

    /** /NSvc list <player> 或 /NSvc players <player> list —— 从 player 参数读取 */
    private static int listFromPlayerArg(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayer();
        String target = StringArgumentType.getString(ctx, "player");
        boolean isPublic = target.equalsIgnoreCase("allplayer");
        UUID targetUuid = isPublic ? null : resolvePlayerUuid(source, target);
        if (!isPublic && targetUuid == null) {
            source.sendError(I18n.translate(player, "nsvc.error.player_offline", target));
            return 0;
        }
        return doList(source, player, target, isPublic, targetUuid);
    }

    /** 旧命令：<target> list —— 从 target 参数读取 */
    private static int listFromTargetArg(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity player = source.getPlayer();
        String target = StringArgumentType.getString(ctx, "target");
        boolean isPublic = target.equalsIgnoreCase("allplayer");
        UUID targetUuid = isPublic ? null : resolvePlayerUuid(source, target);
        if (!isPublic && targetUuid == null) {
            source.sendError(I18n.translate(player, "nsvc.error.player_offline", target));
            return 0;
        }
        return doList(source, player, target, isPublic, targetUuid);
    }

    /** /NSvc mlist —— 自己的所有箱子 */
    private static int listOwnChests(CommandContext<ServerCommandSource> ctx) {
        ServerCommandSource source = ctx.getSource();
        ServerPlayerEntity self = source.getPlayer();
        if (self == null) {
            source.sendError(I18n.translate("nsvc.error.player_only"));
            return 0;
        }
        return doList(source, self, self.getName().getString(), false, self.getUuid());
    }

    private static int doList(ServerCommandSource source, ServerPlayerEntity player, String label, boolean isPublic, UUID targetUuid) {
        VirtualChestData data = VirtualChestData.getInstance();
        boolean isAdmin = hasAdminPermission(source);
        int count = 0;
        source.sendFeedback(() -> I18n.translate(player, "nsvc.list.header", label).copy().formatted(Formatting.GOLD), false);
        for (VirtualChest chest : data.getAllChests()) {
            if (chest.isPublic() != isPublic) continue;
            if (!isPublic) {
                if (targetUuid != null && !targetUuid.equals(chest.getOwner())) continue;
                if (targetUuid == null && !isAdmin && (player == null || !player.getUuid().equals(chest.getOwner()))) continue;
            }
            count++;
            String status = chest.isPendingDeletion()
                    ? I18n.translate(player, "nsvc.list.pending.name", chest.getName()).getString()
                    : "";
            String slots = chest.getChestSize().getSlots() + "";
            source.sendFeedback(() -> I18n.translate(player, "nsvc.list.entry", chest.getName(),
                    slots, status)
                    .copy().formatted(Formatting.GRAY), false);
        }
        if (count == 0) {
            source.sendFeedback(() -> I18n.translate(player, "nsvc.list.empty").copy().formatted(Formatting.YELLOW), false);
        }
        return count;
    }
}
