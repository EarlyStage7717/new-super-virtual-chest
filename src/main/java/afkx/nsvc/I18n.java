package afkx.nsvc;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class I18n {

    /**
     * 语言代码映射表：本模组支持的全部语言。
     * 语言代码 -> 字典。语言代码来自 Minecraft，形如 "en_us" / "zh_cn" / "lzh"。
     */
    private static final Map<String, Map<String, String>> LANGUAGES = new HashMap<>();

    /** 匹配 Java 格式串里的 %s / %d 等占位符。 */
    private static final Pattern FORMAT_SPEC =
            Pattern.compile("%(?:\\d+\\$)?[-#+ 0,(]*\\d*(?:\\.\\d+)?([a-zA-Z%])");

    // ==========================================================================
    // 字典。键集合必须完全一致（由 validate() 在类加载时校验）。
    // ==========================================================================
    private static final Map<String, String> EN = new HashMap<>();
    private static final Map<String, String> ZH_CN = new HashMap<>();
    private static final Map<String, String> ZH_TW = new HashMap<>();
    private static final Map<String, String> JA = new HashMap<>();
    private static final Map<String, String> DE = new HashMap<>();
    private static final Map<String, String> ES = new HashMap<>();
    private static final Map<String, String> IT = new HashMap<>();
    private static final Map<String, String> PT = new HashMap<>();
    private static final Map<String, String> FR = new HashMap<>();
    private static final Map<String, String> KO = new HashMap<>();
    private static final Map<String, String> RU = new HashMap<>();
    private static final Map<String, String> LZH = new HashMap<>();

    static {
        LANGUAGES.put("en_us", EN);
        LANGUAGES.put("zh_cn", ZH_CN);
        LANGUAGES.put("zh_tw", ZH_TW);
        LANGUAGES.put("ja_jp", JA);
        LANGUAGES.put("de_de", DE);
        LANGUAGES.put("es_es", ES);
        LANGUAGES.put("it_it", IT);
        LANGUAGES.put("pt_br", PT);
        LANGUAGES.put("fr_fr", FR);
        LANGUAGES.put("ko_kr", KO);
        LANGUAGES.put("ru_ru", RU);
        LANGUAGES.put("lzh", LZH);
    }

    static {
        // 占位符个数一致性：防止某语言多/少 %s 导致 String.format 行为异常。
        validate();
    }

    private I18n() {
        // 工具类，不允许实例化
    }

    static {
        // ======================================================================
        // 英文 (English)
        // ======================================================================
        EN.put("nsvc.size.small", "Small");
        EN.put("nsvc.size.large", "Large");
        EN.put("nsvc.error.create.other_player", "You cannot create private chests for other players!");
        EN.put("nsvc.error.chest_exists", "Virtual chest '%s' already exists!");
        EN.put("nsvc.error.create_failed", "Creation failed!");
        EN.put("nsvc.create.success", "Virtual chest '%s' (%s slots) created successfully!");
        EN.put("nsvc.error.not_exist", "Virtual chest '%s' does not exist!");
        EN.put("nsvc.error.pending_deletion", "This chest is pending deletion and cannot be opened!");
        EN.put("nsvc.error.no_permission_private", "You don't have permission to access this private chest!");
        EN.put("nsvc.chest.title", "Virtual Chest: %s");
        EN.put("nsvc.open.opening", "Opening virtual chest '%s'");
        EN.put("nsvc.error.type_mismatch", "Chest type mismatch!");
        EN.put("nsvc.error.not_pending", "This chest is not pending deletion!");
        EN.put("nsvc.error.no_permission_cancel", "You don't have permission to cancel this deletion!");
        EN.put("nsvc.delete.cancelled", "Deletion of chest '%s' cancelled.");
        EN.put("nsvc.delete.admin_success", "Admin successfully deleted chest '%s'.");
        EN.put("nsvc.delete.public_pending", "Chest '%s' is now scheduled for deletion (3 in-game days). Use '/NSvc allplayer delete %s close' to cancel.");
        EN.put("nsvc.delete.public_done", "Chest '%s' has been deleted after waiting period.");
        EN.put("nsvc.delete.remaining_days", "Chest still pending deletion, approximately %s game days remaining.");
        EN.put("nsvc.delete.private_confirm", "Please re-enter the command to confirm deletion of your private chest '%s'.");
        EN.put("nsvc.delete.confirm_timeout", "Confirmation timed out. Please initiate deletion again.");
        EN.put("nsvc.delete.private_done", "Private chest '%s' has been successfully deleted.");
        EN.put("nsvc.list.header", "=== Virtual Chest List (%s) ===");
        EN.put("nsvc.list.all.header", "=== All Virtual Chests ===");
        EN.put("nsvc.list.pending", " [Pending]");
        EN.put("nsvc.list.pending.name", " [Pending: %s]");
        EN.put("nsvc.list.entry", " - %s (%s slots)%s");
        EN.put("nsvc.list.entry.owner", " - %s (%s slots) [Owner: %s]%s");
        EN.put("nsvc.list.owner.public", "Public");
        EN.put("nsvc.list.empty", "No chests found.");
        EN.put("nsvc.error.no_permission_save", "You don't have permission to save data!");
        EN.put("nsvc.save.success", "All virtual chest data has been saved successfully!");
        EN.put("nsvc.save.failed", "Save failed! Check console for errors.");
        EN.put("nsvc.usage.basic", "Usage: /NSvc <action> [arguments...]");
        EN.put("nsvc.usage.save", "  /NSvc save - Manually save all data (admin)");
        EN.put("nsvc.usage.hint_allplayer", "Hint: 'allplayer' is a reserved keyword for public target.");
        EN.put("nsvc.usage.hint_allplayer_conflict", "       To operate a player named 'allplayer', use 'allplayer(playername)'.");
        EN.put("nsvc.usage.create", "Usage: /NSvc create <name> [small|large]   (public: /NSvc pcreate)");
        EN.put("nsvc.usage.open", "Usage: /NSvc open <name>   (public: /NSvc popen)");
        EN.put("nsvc.usage.delete", "Usage: /NSvc delete <name> [close]   (public: /NSvc pdelete)");
        EN.put("nsvc.error.player_offline", "Player '%s' is not online or does not exist.");
        EN.put("nsvc.error.unknown_action", "Unknown action: %s");
        EN.put("nsvc.error.only_player", "Only players can open chests.");
        EN.put("nsvc.save.auto_start", "Virtual chest data will be auto-saved in 30 seconds.");
        EN.put("nsvc.save.auto_success", "Virtual chest data auto-saved successfully!");
        EN.put("nsvc.save.auto_failed", "Virtual chest data auto-save failed! Check console.");
        EN.put("nsvc.error.not_owner_target", "Chest '%s' does not belong to '%s'!");
        EN.put("nsvc.error.not_public", "Chest '%s' is not a public chest!");
        EN.put("nsvc.error.player_only", "This command can only be used by a player!");
        EN.put("nsvc.help.new.header", "=== NSvc New Commands ===");
        EN.put("nsvc.help.new.1", "/NSvc create|mcreate <name> [small|large] - Create your own chest");
        EN.put("nsvc.help.new.2", "/NSvc pcreate|padd <name> [small|large] - Create a public chest");
        EN.put("nsvc.help.new.3", "/NSvc name <name> open | /NSvc open <name> | /NSvc popen <name> - Open a chest");
        EN.put("nsvc.help.new.4", "/NSvc name <name> delete|remove [close] | /NSvc delete|remove <name> [close] - Delete a chest");
        EN.put("nsvc.help.new.5", "/NSvc premove|pdelete <name> [close] - Delete a public chest (3-day delay)");
        EN.put("nsvc.help.new.6", "/NSvc list - List all chests");
        EN.put("nsvc.help.new.7", "/NSvc list <player> - List a player's chests");
        EN.put("nsvc.help.new.8", "/NSvc mlist - List your own chests");
        EN.put("nsvc.help.new.9", "/NSvc players <player> list - List a player's chests");
        EN.put("nsvc.help.new.10", "/NSvc players <player> <chest> open - Open a player's chest");
        EN.put("nsvc.help.new.11", "/NSvc players <player> <chest> delete - Delete a player's chest");
        EN.put("nsvc.help.new.12", "/NSvc players <player> <chest> create [small|large] - Create a chest for a player");
        EN.put("nsvc.help.new.13", "/NSvc <player> open|create|delete|remove <chest> - Shortcut for players branch");
        EN.put("nsvc.help.new.14", "/NSvc save - Manually save all chest data (admin)");
        EN.put("nsvc.help.new.15", "/NSvc plist - List all public chests | 'allplayer' means public");
        EN.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - Show this help (clickable)");
        EN.put("nsvc.error.no_permission_transfer", "You don't have permission to transfer chest '%s'!");
    EN.put("nsvc.error.cannot_transfer_public", "Chest '%s' is public and cannot be transferred!");
        EN.put("nsvc.error.transfer_to_self", "Chest already belongs to '%s'!");
        EN.put("nsvc.transfer.success", "Chest '%s' has been transferred to '%s'.");
        EN.put("nsvc.help.new.17", "/NSvc transfer <chest> <target> | /NSvc name <chest> transfer <target> - Transfer chest ownership");
        EN.put("nsvc.help.new.18", "/NSvc players <player> <chest> transfer <target> - Transfer a player's chest");
        EN.put("nsvc.help.old.header", "=== NSvc Old Commands ===");
        EN.put("nsvc.help.old.1", "/NSvc <target> create <name> [small|large]");
        EN.put("nsvc.help.old.2", "/NSvc <target> open <name>");
        EN.put("nsvc.help.old.3", "/NSvc <target> delete <name> [close]");
        EN.put("nsvc.help.old.4", "/NSvc <target> list");

        // ======================================================================
        // 简体中文 (Simplified Chinese)
        // ======================================================================
        ZH_CN.put("nsvc.size.small", "小");
        ZH_CN.put("nsvc.size.large", "大");
        ZH_CN.put("nsvc.error.create.other_player", "你不能为其他玩家创建私有箱子！");
        ZH_CN.put("nsvc.error.chest_exists", "名为 '%s' 的虚拟箱子已存在！");
        ZH_CN.put("nsvc.error.create_failed", "创建失败！");
        ZH_CN.put("nsvc.create.success", "虚拟箱子 '%s' (%s 格) 创建成功！");
        ZH_CN.put("nsvc.error.not_exist", "虚拟箱子 '%s' 不存在！");
        ZH_CN.put("nsvc.error.pending_deletion", "该箱子正在等待删除，无法打开！");
        ZH_CN.put("nsvc.error.no_permission_private", "你没有权限打开这个私有箱子！");
        ZH_CN.put("nsvc.chest.title", "虚拟箱子: %s");
        ZH_CN.put("nsvc.open.opening", "正在打开虚拟箱子 '%s'");
        ZH_CN.put("nsvc.error.type_mismatch", "箱子类型与命令目标不符！");
        ZH_CN.put("nsvc.error.not_pending", "该箱子未处于待删除状态！");
        ZH_CN.put("nsvc.error.no_permission_cancel", "你没有权限取消这个箱子的删除！");
        ZH_CN.put("nsvc.delete.cancelled", "已取消删除箱子 '%s'。");
        ZH_CN.put("nsvc.delete.admin_success", "管理员已成功删除箱子 '%s'。");
        ZH_CN.put("nsvc.delete.public_pending", "箱子 '%s' 正在删除中，预计游戏内3天。使用 '/NSvc allplayer delete %s close' 取消。");
        ZH_CN.put("nsvc.delete.public_done", "箱子 '%s' 等待时间已到，已成功删除。");
        ZH_CN.put("nsvc.delete.remaining_days", "箱子还在待删除状态，还需约 %s 游戏天。");
        ZH_CN.put("nsvc.delete.private_confirm", "请再次输入相同命令以确认删除私有箱子 '%s'。");
        ZH_CN.put("nsvc.delete.confirm_timeout", "确认超时，请重新发起删除命令。");
        ZH_CN.put("nsvc.delete.private_done", "私有箱子 '%s' 已成功删除。");
        ZH_CN.put("nsvc.list.header", "=== 虚拟箱子列表 (%s) ===");
        ZH_CN.put("nsvc.list.all.header", "=== 所有虚拟箱子 ===");
        ZH_CN.put("nsvc.list.pending", " [待删除]");
        ZH_CN.put("nsvc.list.pending.name", " [待删除: %s]");
        ZH_CN.put("nsvc.list.entry", " - %s (%s 格)%s");
        ZH_CN.put("nsvc.list.entry.owner", " - %s (%s 格) [拥有者: %s]%s");
        ZH_CN.put("nsvc.list.owner.public", "公共");
        ZH_CN.put("nsvc.list.empty", "没有找到符合条件的箱子。");
        ZH_CN.put("nsvc.error.no_permission_save", "你没有权限保存数据！");
        ZH_CN.put("nsvc.save.success", "所有虚拟箱子数据已成功保存！");
        ZH_CN.put("nsvc.save.failed", "保存失败！请查看控制台日志。");
        ZH_CN.put("nsvc.usage.basic", "用法: /NSvc <操作> [参数...]   （旧写法: /NSvc <目标> <操作> [参数...]）");
        ZH_CN.put("nsvc.usage.save", "  /NSvc save - 手动保存所有数据（管理员）");
        ZH_CN.put("nsvc.usage.hint_allplayer", "提示: 'allplayer' 是保留关键字，表示公共目标。");
        ZH_CN.put("nsvc.usage.hint_allplayer_conflict", "      若要操作名为 'allplayer' 的玩家，请使用 'allplayer(playername)'。");
        ZH_CN.put("nsvc.usage.create", "用法: /NSvc create <名称> [small|large]   （公共箱: /NSvc pcreate）");
        ZH_CN.put("nsvc.usage.open", "用法: /NSvc open <名称>   （公共箱: /NSvc popen）");
        ZH_CN.put("nsvc.usage.delete", "用法: /NSvc delete <名称> [close]   （公共箱: /NSvc pdelete）");
        ZH_CN.put("nsvc.error.player_offline", "玩家 '%s' 不在线或不存在。");
        ZH_CN.put("nsvc.error.unknown_action", "未知操作: %s");
        ZH_CN.put("nsvc.error.only_player", "只有玩家能打开箱子。");
        ZH_CN.put("nsvc.save.auto_start", "虚拟箱子数据将在30秒后自动保存。");
        ZH_CN.put("nsvc.save.auto_success", "虚拟箱子数据自动保存成功！");
        ZH_CN.put("nsvc.save.auto_failed", "虚拟箱子数据自动保存失败！请查看控制台。");
        ZH_CN.put("nsvc.error.not_owner_target", "箱子 '%s' 不属于玩家 '%s'！");
        ZH_CN.put("nsvc.error.not_public", "箱子 '%s' 不是公共箱子！");
        ZH_CN.put("nsvc.error.player_only", "该命令只能由玩家使用！");
        ZH_CN.put("nsvc.help.new.header", "=== NSvc 新命令 ===");
        ZH_CN.put("nsvc.help.new.1", "/NSvc create|mcreate <名称> [small|large] - 给自己创建箱子");
        ZH_CN.put("nsvc.help.new.2", "/NSvc pcreate|padd <名称> [small|large] - 创建公共箱子");
        ZH_CN.put("nsvc.help.new.3", "/NSvc name <名称> open | /NSvc open <名称> | /NSvc popen <名称> - 打开箱子");
        ZH_CN.put("nsvc.help.new.4", "/NSvc name <名称> delete|remove [close] | /NSvc delete|remove <名称> [close] - 删除箱子");
        ZH_CN.put("nsvc.help.new.5", "/NSvc premove|pdelete <名称> [close] - 删除公共箱子（3天延迟）");
        ZH_CN.put("nsvc.help.new.6", "/NSvc list - 列出所有箱子");
        ZH_CN.put("nsvc.help.new.7", "/NSvc list <玩家> - 列出指定玩家的箱子");
        ZH_CN.put("nsvc.help.new.8", "/NSvc mlist - 列出自己的箱子");
        ZH_CN.put("nsvc.help.new.9", "/NSvc players <玩家> list - 列出玩家箱子");
        ZH_CN.put("nsvc.help.new.10", "/NSvc players <玩家> <箱子> open - 打开玩家箱子");
        ZH_CN.put("nsvc.help.new.11", "/NSvc players <玩家> <箱子> delete - 删除玩家箱子");
        ZH_CN.put("nsvc.help.new.12", "/NSvc players <玩家> <箱子> create [small|large] - 给玩家创建箱子");
        ZH_CN.put("nsvc.help.new.13", "/NSvc <玩家> open|create|delete|remove <箱子> - players 分支简写");
        ZH_CN.put("nsvc.help.new.14", "/NSvc save - 手动保存所有箱子数据（管理员）");
        ZH_CN.put("nsvc.help.new.15", "/NSvc plist - 列出所有公共箱子 | 'allplayer' 表示公共");
        ZH_CN.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - 显示本帮助（可点击）");
ZH_CN.put("nsvc.error.no_permission_transfer", "你没有权限转移箱子 '%s'！");
ZH_CN.put("nsvc.error.cannot_transfer_public", "箱子 '%s' 是公共箱子，无法转移！");
ZH_CN.put("nsvc.error.transfer_to_self", "箱子本来就属于 '%s'！");
ZH_CN.put("nsvc.transfer.success", "箱子 '%s' 已转移给 '%s'。");
ZH_CN.put("nsvc.help.new.17", "/NSvc transfer <箱子> <目标> | /NSvc name <箱子> transfer <目标> - 转移箱子所有权");
ZH_CN.put("nsvc.help.new.18", "/NSvc players <玩家> <箱子> transfer <目标> - 转移指定玩家的箱子");
        ZH_CN.put("nsvc.error.no_permission_transfer", "你没有权限转移箱子 '%s'！");
        ZH_CN.put("nsvc.error.cannot_transfer_public", "箱子 '%s' 是公共箱子，无法转移！");
        ZH_CN.put("nsvc.error.transfer_to_self", "箱子本来就属于 '%s'！");
        ZH_CN.put("nsvc.transfer.success", "箱子 '%s' 已转移给 '%s'。");
        ZH_CN.put("nsvc.help.old.header", "=== NSvc 旧命令 ===");
        ZH_CN.put("nsvc.help.old.1", "/NSvc <目标> create <名称> [small|large]");
        ZH_CN.put("nsvc.help.old.2", "/NSvc <目标> open <名称>");
        ZH_CN.put("nsvc.help.old.3", "/NSvc <目标> delete <名称> [close]");
        ZH_CN.put("nsvc.help.old.4", "/NSvc <目标> list");

        // ======================================================================
        // 繁体中文 (Traditional Chinese)
        // ======================================================================
        ZH_TW.put("nsvc.size.small", "小");
        ZH_TW.put("nsvc.size.large", "大");
        ZH_TW.put("nsvc.error.create.other_player", "你不能為其他玩家創建私有箱子！");
        ZH_TW.put("nsvc.error.chest_exists", "名為 '%s' 的虛擬箱子已存在！");
        ZH_TW.put("nsvc.error.create_failed", "創建失敗！");
        ZH_TW.put("nsvc.create.success", "虛擬箱子 '%s' (%s 格) 創建成功！");
        ZH_TW.put("nsvc.error.not_exist", "虛擬箱子 '%s' 不存在！");
        ZH_TW.put("nsvc.error.pending_deletion", "該箱子正在等待刪除，無法打開！");
        ZH_TW.put("nsvc.error.no_permission_private", "你沒有權限打開這個私有箱子！");
        ZH_TW.put("nsvc.chest.title", "虛擬箱子: %s");
        ZH_TW.put("nsvc.open.opening", "正在打開虛擬箱子 '%s'");
        ZH_TW.put("nsvc.error.type_mismatch", "箱子類型與命令目標不符！");
        ZH_TW.put("nsvc.error.not_pending", "該箱子未處於待刪除狀態！");
        ZH_TW.put("nsvc.error.no_permission_cancel", "你沒有權限取消這個箱子的刪除！");
        ZH_TW.put("nsvc.delete.cancelled", "已取消刪除箱子 '%s'。");
        ZH_TW.put("nsvc.delete.admin_success", "管理員已成功刪除箱子 '%s'。");
        ZH_TW.put("nsvc.delete.public_pending", "箱子 '%s' 正在刪除中，預計遊戲內3天。使用 '/NSvc allplayer delete %s close' 取消。");
        ZH_TW.put("nsvc.delete.public_done", "箱子 '%s' 等待時間已到，已成功刪除。");
        ZH_TW.put("nsvc.delete.remaining_days", "箱子還在待刪除狀態，還需約 %s 遊戲天。");
        ZH_TW.put("nsvc.delete.private_confirm", "請再次輸入相同命令以確認刪除私有箱子 '%s'。");
        ZH_TW.put("nsvc.delete.confirm_timeout", "確認超時，請重新發起刪除命令。");
        ZH_TW.put("nsvc.delete.private_done", "私有箱子 '%s' 已成功刪除。");
        ZH_TW.put("nsvc.list.header", "=== 虛擬箱子列表 (%s) ===");
        ZH_TW.put("nsvc.list.all.header", "=== 所有虛擬箱子 ===");
        ZH_TW.put("nsvc.list.pending", " [待刪除]");
        ZH_TW.put("nsvc.list.pending.name", " [待刪除: %s]");
        ZH_TW.put("nsvc.list.entry", " - %s (%s 格)%s");
        ZH_TW.put("nsvc.list.entry.owner", " - %s (%s 格) [擁有者: %s]%s");
        ZH_TW.put("nsvc.list.owner.public", "公共");
        ZH_TW.put("nsvc.list.empty", "沒有找到符合條件的箱子。");
        ZH_TW.put("nsvc.error.no_permission_save", "你沒有權限保存數據！");
        ZH_TW.put("nsvc.save.success", "所有虛擬箱子數據已成功保存！");
        ZH_TW.put("nsvc.save.failed", "保存失敗！請查看控制台日誌。");
        ZH_TW.put("nsvc.usage.basic", "用法: /NSvc <操作> [參數...]   （舊寫法: /NSvc <目標> <操作> [參數...]）");
        ZH_TW.put("nsvc.usage.save", "  /NSvc save - 手動保存所有數據（管理員）");
        ZH_TW.put("nsvc.usage.hint_allplayer", "提示: 'allplayer' 是保留關鍵字，表示公共目標。");
        ZH_TW.put("nsvc.usage.hint_allplayer_conflict", "      若要操作名為 'allplayer' 的玩家，請使用 'allplayer(playername)'。");
        ZH_TW.put("nsvc.usage.create", "用法: /NSvc create <名稱> [small|large]   （公共箱: /NSvc pcreate）");
        ZH_TW.put("nsvc.usage.open", "用法: /NSvc open <名稱>   （公共箱: /NSvc popen）");
        ZH_TW.put("nsvc.usage.delete", "用法: /NSvc delete <名稱> [close]   （公共箱: /NSvc pdelete）");
        ZH_TW.put("nsvc.error.player_offline", "玩家 '%s' 不在線或不存在。");
        ZH_TW.put("nsvc.error.unknown_action", "未知操作: %s");
        ZH_TW.put("nsvc.error.only_player", "只有玩家能打開箱子。");
        ZH_TW.put("nsvc.save.auto_start", "虛擬箱子數據將在30秒後自動保存。");
        ZH_TW.put("nsvc.save.auto_success", "虛擬箱子數據自動保存成功！");
        ZH_TW.put("nsvc.save.auto_failed", "虛擬箱子數據自動保存失敗！請查看控制台。");
        ZH_TW.put("nsvc.error.not_owner_target", "箱子 '%s' 不屬於玩家 '%s'！");
        ZH_TW.put("nsvc.error.not_public", "箱子 '%s' 不是公共箱子！");
        ZH_TW.put("nsvc.error.player_only", "該命令只能由玩家使用！");
        ZH_TW.put("nsvc.help.new.header", "=== NSvc 新命令 ===");
        ZH_TW.put("nsvc.help.new.1", "/NSvc create|mcreate <名稱> [small|large] - 給自己創建箱子");
        ZH_TW.put("nsvc.help.new.2", "/NSvc pcreate|padd <名稱> [small|large] - 創建公共箱子");
        ZH_TW.put("nsvc.help.new.3", "/NSvc name <名稱> open | /NSvc open <名稱> | /NSvc popen <名稱> - 打開箱子");
        ZH_TW.put("nsvc.help.new.4", "/NSvc name <名稱> delete|remove [close] | /NSvc delete|remove <名稱> [close] - 刪除箱子");
        ZH_TW.put("nsvc.help.new.5", "/NSvc premove|pdelete <名稱> [close] - 刪除公共箱子（3天延遲）");
        ZH_TW.put("nsvc.help.new.6", "/NSvc list - 列出所有箱子");
        ZH_TW.put("nsvc.help.new.7", "/NSvc list <玩家> - 列出指定玩家的箱子");
        ZH_TW.put("nsvc.help.new.8", "/NSvc mlist - 列出自己的箱子");
        ZH_TW.put("nsvc.help.new.9", "/NSvc players <玩家> list - 列出玩家箱子");
        ZH_TW.put("nsvc.help.new.10", "/NSvc players <玩家> <箱子> open - 打開玩家箱子");
        ZH_TW.put("nsvc.help.new.11", "/NSvc players <玩家> <箱子> delete - 刪除玩家箱子");
        ZH_TW.put("nsvc.help.new.12", "/NSvc players <玩家> <箱子> create [small|large] - 給玩家創建箱子");
        ZH_TW.put("nsvc.help.new.13", "/NSvc <玩家> open|create|delete|remove <箱子> - players 分支簡寫");
        ZH_TW.put("nsvc.help.new.14", "/NSvc save - 手動保存所有箱子數據（管理員）");
        ZH_TW.put("nsvc.help.new.15", "/NSvc plist - 列出所有公共箱子 | 'allplayer' 表示公共");
        ZH_TW.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - 顯示本幫助（可點擊）");
        ZH_TW.put("nsvc.help.new.17", "/NSvc transfer <箱子> <目標> | /NSvc name <箱子> transfer <目標> - 轉移箱子所有權");
        ZH_TW.put("nsvc.help.new.18", "/NSvc players <玩家> <箱子> transfer <目標> - 轉移指定玩家的箱子");
        ZH_TW.put("nsvc.error.no_permission_transfer", "你沒有權限轉移箱子 '%s'！");
        ZH_TW.put("nsvc.error.cannot_transfer_public", "箱子 '%s' 是公共箱子，無法轉移！");
        ZH_TW.put("nsvc.error.transfer_to_self", "箱子本來就屬於 '%s'！");
        ZH_TW.put("nsvc.transfer.success", "箱子 '%s' 已轉移給 '%s'。");
        ZH_TW.put("nsvc.help.old.header", "=== NSvc 舊命令 ===");
        ZH_TW.put("nsvc.help.old.1", "/NSvc <目標> create <名稱> [small|large]");
        ZH_TW.put("nsvc.help.old.2", "/NSvc <目標> open <名稱>");
        ZH_TW.put("nsvc.help.old.3", "/NSvc <目標> delete <名稱> [close]");
        ZH_TW.put("nsvc.help.old.4", "/NSvc <目標> list");

        // ======================================================================
        // 日语 (Japanese)
        // ======================================================================
        JA.put("nsvc.size.small", "小");
        JA.put("nsvc.size.large", "大");
        JA.put("nsvc.error.create.other_player", "他のプレイヤーのプライベートチェストを作成することはできません！");
        JA.put("nsvc.error.chest_exists", "仮想チェスト '%s' は既に存在します！");
        JA.put("nsvc.error.create_failed", "作成に失敗しました！");
        JA.put("nsvc.create.success", "仮想チェスト '%s' (%s スロット) を作成しました！");
        JA.put("nsvc.error.not_exist", "仮想チェスト '%s' は存在しません！");
        JA.put("nsvc.error.pending_deletion", "このチェストは削除待ちのため、開けません！");
        JA.put("nsvc.error.no_permission_private", "このプライベートチェストにアクセスする権限がありません！");
        JA.put("nsvc.chest.title", "仮想チェスト: %s");
        JA.put("nsvc.open.opening", "仮想チェスト '%s' を開いています");
        JA.put("nsvc.error.type_mismatch", "チェストのタイプがコマンドの対象と一致しません！");
        JA.put("nsvc.error.not_pending", "このチェストは削除待ちではありません！");
        JA.put("nsvc.error.no_permission_cancel", "この削除をキャンセルする権限がありません！");
        JA.put("nsvc.delete.cancelled", "チェスト '%s' の削除をキャンセルしました。");
        JA.put("nsvc.delete.admin_success", "管理者がチェスト '%s' を削除しました。");
        JA.put("nsvc.delete.public_pending", "チェスト '%s' は削除予約されました（ゲーム内3日）。'/NSvc allplayer delete %s close' でキャンセルできます。");
        JA.put("nsvc.delete.public_done", "待機期間後、チェスト '%s' を削除しました。");
        JA.put("nsvc.delete.remaining_days", "チェストはまだ削除待ちです。残り約 %s ゲーム日です。");
        JA.put("nsvc.delete.private_confirm", "プライベートチェスト '%s' の削除を確定するには、コマンドを再入力してください。");
        JA.put("nsvc.delete.confirm_timeout", "確認がタイムアウトしました。削除を再度実行してください。");
        JA.put("nsvc.delete.private_done", "プライベートチェスト '%s' を削除しました。");
        JA.put("nsvc.list.header", "=== 仮想チェスト一覧 (%s) ===");
        JA.put("nsvc.list.all.header", "=== すべての仮想チェスト ===");
        JA.put("nsvc.list.pending", " [削除待ち]");
        JA.put("nsvc.list.pending.name", " [削除待ち: %s]");
        JA.put("nsvc.list.entry", " - %s (%s スロット)%s");
        JA.put("nsvc.list.entry.owner", " - %s (%s スロット) [所有者: %s]%s");
        JA.put("nsvc.list.owner.public", "公開");
        JA.put("nsvc.list.empty", "チェストが見つかりません。");
        JA.put("nsvc.error.no_permission_save", "データ保存の権限がありません！");
        JA.put("nsvc.save.success", "すべての仮想チェストデータを保存しました！");
        JA.put("nsvc.save.failed", "保存に失敗しました！コンソールログを確認してください。");
        JA.put("nsvc.usage.basic", "使い方: /NSvc <操作> [引数...]   （旧形式: /NSvc <対象> <操作> [引数...]）");
        JA.put("nsvc.usage.save", "  /NSvc save - 全データを手動保存（管理者）");
        JA.put("nsvc.usage.hint_allplayer", "ヒント: 'allplayer' は予約語で、パブリック対象を意味します。");
        JA.put("nsvc.usage.hint_allplayer_conflict", "      'allplayer' という名前のプレイヤーを操作するには 'allplayer(playername)' を使用してください。");
        JA.put("nsvc.usage.create", "使い方: /NSvc create <名前> [small|large]   （公開: /NSvc pcreate）");
        JA.put("nsvc.usage.open", "使い方: /NSvc open <名前>   （公開: /NSvc popen）");
        JA.put("nsvc.usage.delete", "使い方: /NSvc delete <名前> [close]   （公開: /NSvc pdelete）");
        JA.put("nsvc.error.player_offline", "プレイヤー '%s' はオフラインまたは存在しません。");
        JA.put("nsvc.error.unknown_action", "未知の操作: %s");
        JA.put("nsvc.error.only_player", "チェストを開けるのはプレイヤーのみです。");
        JA.put("nsvc.save.auto_start", "仮想チェストデータは30秒後に自動保存されます。");
        JA.put("nsvc.save.auto_success", "仮想チェストデータの自動保存に成功しました！");
        JA.put("nsvc.save.auto_failed", "仮想チェストデータの自動保存に失敗しました！コンソールを確認してください。");
        JA.put("nsvc.error.not_owner_target", "チェスト '%s' は '%s' のものではありません！");
        JA.put("nsvc.error.not_public", "チェスト '%s' は公開チェストではありません！");
        JA.put("nsvc.error.player_only", "このコマンドはプレイヤーのみが使用できます！");
        JA.put("nsvc.help.new.header", "=== NSvc 新しいコマンド ===");
        JA.put("nsvc.help.new.1", "/NSvc create|mcreate <名前> [small|large] - 自分のチェストを作成");
        JA.put("nsvc.help.new.2", "/NSvc pcreate|padd <名前> [small|large] - 公開チェストを作成");
        JA.put("nsvc.help.new.3", "/NSvc name <名前> open | /NSvc open <名前> | /NSvc popen <名前> - チェストを開く");
        JA.put("nsvc.help.new.4", "/NSvc name <名前> delete|remove [close] | /NSvc delete|remove <名前> [close] - チェストを削除");
        JA.put("nsvc.help.new.5", "/NSvc premove|pdelete <名前> [close] - 公開チェストを削除（3日遅延）");
        JA.put("nsvc.help.new.6", "/NSvc list - すべてのチェストを一覧表示");
        JA.put("nsvc.help.new.7", "/NSvc list <プレイヤー> - プレイヤーのチェストを一覧表示");
        JA.put("nsvc.help.new.8", "/NSvc mlist - 自分のチェストを一覧表示");
        JA.put("nsvc.help.new.9", "/NSvc players <プレイヤー> list - プレイヤーのチェストを一覧表示");
        JA.put("nsvc.help.new.10", "/NSvc players <プレイヤー> <チェスト> open - プレイヤーのチェストを開く");
        JA.put("nsvc.help.new.11", "/NSvc players <プレイヤー> <チェスト> delete - プレイヤーのチェストを削除");
        JA.put("nsvc.help.new.12", "/NSvc players <プレイヤー> <チェスト> create [small|large] - プレイヤーのチェストを作成");
        JA.put("nsvc.help.new.13", "/NSvc <プレイヤー> open|create|delete|remove <チェスト> - players ブランチの省略形");
        JA.put("nsvc.help.new.14", "/NSvc save - すべてのチェストデータを手動保存（管理者）");
        JA.put("nsvc.help.new.15", "/NSvc plist - 公開チェストを一覧表示 | 'allplayer' は公開を意味します");
        JA.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - このヘルプを表示（クリック可）");
        JA.put("nsvc.help.new.17", "/NSvc transfer <チェスト> <対象> | /NSvc name <チェスト> transfer <対象> - チェストの所有権を譲渡");
        JA.put("nsvc.help.new.18", "/NSvc players <プレイヤー> <チェスト> transfer <対象> - プレイヤーのチェストを譲渡");
        JA.put("nsvc.error.no_permission_transfer", "チェスト '%s' を譲渡する権限がありません！");
        JA.put("nsvc.error.cannot_transfer_public", "チェスト '%s' は公開チェストのため譲渡できません！");
        JA.put("nsvc.error.transfer_to_self", "チェストは既に '%s' のものです！");
        JA.put("nsvc.transfer.success", "チェスト '%s' を '%s' に譲渡しました。");
        JA.put("nsvc.help.old.header", "=== NSvc 古いコマンド ===");
        JA.put("nsvc.help.old.1", "/NSvc <対象> create <名前> [small|large]");
        JA.put("nsvc.help.old.2", "/NSvc <対象> open <名前>");
        JA.put("nsvc.help.old.3", "/NSvc <対象> delete <名前> [close]");
        JA.put("nsvc.help.old.4", "/NSvc <対象> list");

        // ======================================================================
        // 德语 (German)
        // ======================================================================
        DE.put("nsvc.size.small", "Klein");
        DE.put("nsvc.size.large", "Groß");
        DE.put("nsvc.error.create.other_player", "Du kannst keine privaten Truhen für andere Spieler erstellen!");
        DE.put("nsvc.error.chest_exists", "Virtuelle Truhe '%s' existiert bereits!");
        DE.put("nsvc.error.create_failed", "Erstellung fehlgeschlagen!");
        DE.put("nsvc.create.success", "Virtuelle Truhe '%s' (%s Slots) erfolgreich erstellt!");
        DE.put("nsvc.error.not_exist", "Virtuelle Truhe '%s' existiert nicht!");
        DE.put("nsvc.error.pending_deletion", "Diese Truhe wartet auf Löschung und kann nicht geöffnet werden!");
        DE.put("nsvc.error.no_permission_private", "Du hast keine Berechtigung, auf diese private Truhe zuzugreifen!");
        DE.put("nsvc.chest.title", "Virtuelle Truhe: %s");
        DE.put("nsvc.open.opening", "Öffne virtuelle Truhe '%s'");
        DE.put("nsvc.error.type_mismatch", "Truhentyp stimmt nicht mit dem Befehlsziel überein!");
        DE.put("nsvc.error.not_pending", "Diese Truhe wartet nicht auf Löschung!");
        DE.put("nsvc.error.no_permission_cancel", "Du hast keine Berechtigung, diese Löschung abzubrechen!");
        DE.put("nsvc.delete.cancelled", "Löschung der Truhe '%s' abgebrochen.");
        DE.put("nsvc.delete.admin_success", "Admin hat Truhe '%s' erfolgreich gelöscht.");
        DE.put("nsvc.delete.public_pending", "Truhe '%s' ist zur Löschung vorgemerkt (3 In-Game-Tage). Verwende '/NSvc allplayer delete %s close' zum Abbrechen.");
        DE.put("nsvc.delete.public_done", "Truhe '%s' wurde nach der Wartezeit gelöscht.");
        DE.put("nsvc.delete.remaining_days", "Truhe wartet noch auf Löschung, etwa %s Spieltage verbleibend.");
        DE.put("nsvc.delete.private_confirm", "Bitte gib den Befehl erneut ein, um die Löschung deiner privaten Truhe '%s' zu bestätigen.");
        DE.put("nsvc.delete.confirm_timeout", "Bestätigung abgelaufen. Bitte starte die Löschung erneut.");
        DE.put("nsvc.delete.private_done", "Private Truhe '%s' wurde erfolgreich gelöscht.");
        DE.put("nsvc.list.header", "=== Liste virtueller Truhen (%s) ===");
        DE.put("nsvc.list.all.header", "=== Alle virtuellen Truhen ===");
        DE.put("nsvc.list.pending", " [Ausstehend]");
        DE.put("nsvc.list.pending.name", " [Ausstehend: %s]");
        DE.put("nsvc.list.entry", " - %s (%s Slots)%s");
        DE.put("nsvc.list.entry.owner", " - %s (%s Slots) [Besitzer: %s]%s");
        DE.put("nsvc.list.owner.public", "Öffentlich");
        DE.put("nsvc.list.empty", "Keine Truhen gefunden.");
        DE.put("nsvc.error.no_permission_save", "Du hast keine Berechtigung, Daten zu speichern!");
        DE.put("nsvc.save.success", "Alle virtuellen Truhendaten wurden erfolgreich gespeichert!");
        DE.put("nsvc.save.failed", "Speichern fehlgeschlagen! Bitte überprüfe das Konsolenprotokoll.");
        DE.put("nsvc.usage.basic", "Verwendung: /NSvc <Aktion> [Argumente...]   (alt: /NSvc <Ziel> <Aktion> [Argumente...])");
        DE.put("nsvc.usage.save", "  /NSvc save - Alle Daten manuell speichern (Admin)");
        DE.put("nsvc.usage.hint_allplayer", "Hinweis: 'allplayer' ist ein reserviertes Schlüsselwort für öffentliche Ziele.");
        DE.put("nsvc.usage.hint_allplayer_conflict", "      Um einen Spieler namens 'allplayer' anzusprechen, verwende 'allplayer(playername)'.");
        DE.put("nsvc.usage.create", "Verwendung: /NSvc create <Name> [small|large]   (öffentlich: /NSvc pcreate)");
        DE.put("nsvc.usage.open", "Verwendung: /NSvc open <Name>   (öffentlich: /NSvc popen)");
        DE.put("nsvc.usage.delete", "Verwendung: /NSvc delete <Name> [close]   (öffentlich: /NSvc pdelete)");
        DE.put("nsvc.error.player_offline", "Spieler '%s' ist offline oder existiert nicht.");
        DE.put("nsvc.error.unknown_action", "Unbekannte Aktion: %s");
        DE.put("nsvc.error.only_player", "Nur Spieler können Truhen öffnen.");
        DE.put("nsvc.save.auto_start", "Virtuelle Truhendaten werden in 30 Sekunden automatisch gespeichert.");
        DE.put("nsvc.save.auto_success", "Virtuelle Truhendaten wurden automatisch gespeichert!");
        DE.put("nsvc.save.auto_failed", "Automatisches Speichern der virtuellen Truhendaten fehlgeschlagen! Überprüfe die Konsole.");
        DE.put("nsvc.error.not_owner_target", "Truhe '%s' gehört nicht '%s'!");
        DE.put("nsvc.error.not_public", "Truhe '%s' ist keine öffentliche Truhe!");
        DE.put("nsvc.error.player_only", "Dieser Befehl kann nur von einem Spieler verwendet werden!");
        DE.put("nsvc.help.new.header", "=== NSvc Neue Befehle ===");
        DE.put("nsvc.help.new.1", "/NSvc create|mcreate <Name> [small|large] - Eigene Truhe erstellen");
        DE.put("nsvc.help.new.2", "/NSvc pcreate|padd <Name> [small|large] - Öffentliche Truhe erstellen");
        DE.put("nsvc.help.new.3", "/NSvc name <Name> open | /NSvc open <Name> | /NSvc popen <Name> - Truhe öffnen");
        DE.put("nsvc.help.new.4", "/NSvc name <Name> delete|remove [close] | /NSvc delete|remove <Name> [close] - Truhe löschen");
        DE.put("nsvc.help.new.5", "/NSvc premove|pdelete <Name> [close] - Öffentliche Truhe löschen (3 Tage Verzögerung)");
        DE.put("nsvc.help.new.6", "/NSvc list - Alle Truhen auflisten");
        DE.put("nsvc.help.new.7", "/NSvc list <Spieler> - Truhen eines Spielers auflisten");
        DE.put("nsvc.help.new.8", "/NSvc mlist - Eigene Truhen auflisten");
        DE.put("nsvc.help.new.9", "/NSvc players <Spieler> list - Truhen eines Spielers auflisten");
        DE.put("nsvc.help.new.10", "/NSvc players <Spieler> <Truhe> open - Truhe eines Spielers öffnen");
        DE.put("nsvc.help.new.11", "/NSvc players <Spieler> <Truhe> delete - Truhe eines Spielers löschen");
        DE.put("nsvc.help.new.12", "/NSvc players <Spieler> <Truhe> create [small|large] - Truhe für einen Spieler erstellen");
        DE.put("nsvc.help.new.13", "/NSvc <Spieler> open|create|delete|remove <Truhe> - Kurzform für players-Zweig");
        DE.put("nsvc.help.new.14", "/NSvc save - Alle Truhendaten manuell speichern (Admin)");
        DE.put("nsvc.help.new.15", "/NSvc plist - Alle öffentlichen Truhen auflisten | 'allplayer' bedeutet öffentlich");
        DE.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - Diese Hilfe anzeigen (anklickbar)");
        DE.put("nsvc.help.new.17", "/NSvc transfer <Truhe> <Ziel> | /NSvc name <Truhe> transfer <Ziel> - Eigentum übertragen");
        DE.put("nsvc.help.new.18", "/NSvc players <Spieler> <Truhe> transfer <Ziel> - Truhe eines Spielers übertragen");
        DE.put("nsvc.error.no_permission_transfer", "Du hast keine Berechtigung, Truhe '%s' zu übertragen!");
        DE.put("nsvc.error.cannot_transfer_public", "Truhe '%s' ist öffentlich und kann nicht übertragen werden!");
        DE.put("nsvc.error.transfer_to_self", "Truhe gehört bereits '%s'!");
        DE.put("nsvc.transfer.success", "Truhe '%s' wurde an '%s' übertragen.");
        DE.put("nsvc.help.old.header", "=== NSvc Alte Befehle ===");
        DE.put("nsvc.help.old.1", "/NSvc <Ziel> create <Name> [small|large]");
        DE.put("nsvc.help.old.2", "/NSvc <Ziel> open <Name>");
        DE.put("nsvc.help.old.3", "/NSvc <Ziel> delete <Name> [close]");
        DE.put("nsvc.help.old.4", "/NSvc <Ziel> list");

        // ======================================================================
        // 西班牙语 (Spanish)
        // ======================================================================
        ES.put("nsvc.size.small", "Pequeño");
        ES.put("nsvc.size.large", "Grande");
        ES.put("nsvc.error.create.other_player", "¡No puedes crear cofres privados para otros jugadores!");
        ES.put("nsvc.error.chest_exists", "¡El cofre virtual '%s' ya existe!");
        ES.put("nsvc.error.create_failed", "¡Error al crear!");
        ES.put("nsvc.create.success", "¡Cofre virtual '%s' (%s ranuras) creado con éxito!");
        ES.put("nsvc.error.not_exist", "¡El cofre virtual '%s' no existe!");
        ES.put("nsvc.error.pending_deletion", "¡Este cofre está pendiente de eliminación y no se puede abrir!");
        ES.put("nsvc.error.no_permission_private", "¡No tienes permiso para acceder a este cofre privado!");
        ES.put("nsvc.chest.title", "Cofre Virtual: %s");
        ES.put("nsvc.open.opening", "Abriendo cofre virtual '%s'");
        ES.put("nsvc.error.type_mismatch", "¡Tipo de cofre no coincide con el objetivo del comando!");
        ES.put("nsvc.error.not_pending", "¡Este cofre no está pendiente de eliminación!");
        ES.put("nsvc.error.no_permission_cancel", "¡No tienes permiso para cancelar esta eliminación!");
        ES.put("nsvc.delete.cancelled", "Eliminación del cofre '%s' cancelada.");
        ES.put("nsvc.delete.admin_success", "El administrador eliminó con éxito el cofre '%s'.");
        ES.put("nsvc.delete.public_pending", "El cofre '%s' está programado para eliminación (3 días en el juego). Usa '/NSvc allplayer delete %s close' para cancelar.");
        ES.put("nsvc.delete.public_done", "El cofre '%s' se ha eliminado después del período de espera.");
        ES.put("nsvc.delete.remaining_days", "El cofre aún está pendiente de eliminación, quedan aproximadamente %s días de juego.");
        ES.put("nsvc.delete.private_confirm", "Por favor, vuelve a ingresar el comando para confirmar la eliminación de tu cofre privado '%s'.");
        ES.put("nsvc.delete.confirm_timeout", "Tiempo de confirmación agotado. Vuelve a iniciar la eliminación.");
        ES.put("nsvc.delete.private_done", "El cofre privado '%s' se ha eliminado con éxito.");
        ES.put("nsvc.list.header", "=== Lista de Cofres Virtuales (%s) ===");
        ES.put("nsvc.list.all.header", "=== Todos los cofres virtuales ===");
        ES.put("nsvc.list.pending", " [Pendiente]");
        ES.put("nsvc.list.pending.name", " [Pendiente: %s]");
        ES.put("nsvc.list.entry", " - %s (%s ranuras)%s");
        ES.put("nsvc.list.entry.owner", " - %s (%s ranuras) [Propietario: %s]%s");
        ES.put("nsvc.list.owner.public", "Público");
        ES.put("nsvc.list.empty", "No se encontraron cofres.");
        ES.put("nsvc.error.no_permission_save", "¡No tienes permiso para guardar datos!");
        ES.put("nsvc.save.success", "¡Todos los datos de cofres virtuales se guardaron correctamente!");
        ES.put("nsvc.save.failed", "¡Error al guardar! Consulta el registro de la consola.");
        ES.put("nsvc.usage.basic", "Uso: /NSvc <acción> [argumentos...]   (antiguo: /NSvc <objetivo> <acción> [argumentos...])");
        ES.put("nsvc.usage.save", "  /NSvc save - Guardar manualmente todos los datos (admin)");
        ES.put("nsvc.usage.hint_allplayer", "Pista: 'allplayer' es una palabra clave reservada para objetivos públicos.");
        ES.put("nsvc.usage.hint_allplayer_conflict", "      Para apuntar a un jugador llamado 'allplayer', usa 'allplayer(playername)'.");
        ES.put("nsvc.usage.create", "Uso: /NSvc create <nombre> [small|large]   (público: /NSvc pcreate)");
        ES.put("nsvc.usage.open", "Uso: /NSvc open <nombre>   (público: /NSvc popen)");
        ES.put("nsvc.usage.delete", "Uso: /NSvc delete <nombre> [close]   (público: /NSvc pdelete)");
        ES.put("nsvc.error.player_offline", "El jugador '%s' está desconectado o no existe.");
        ES.put("nsvc.error.unknown_action", "Acción desconocida: %s");
        ES.put("nsvc.error.only_player", "Solo los jugadores pueden abrir cofres.");
        ES.put("nsvc.save.auto_start", "Los datos de cofres virtuales se guardarán automáticamente en 30 segundos.");
        ES.put("nsvc.save.auto_success", "¡Datos de cofres virtuales guardados automáticamente con éxito!");
        ES.put("nsvc.save.auto_failed", "¡Error al guardar automáticamente los datos de cofres virtuales! Revisa la consola.");
        ES.put("nsvc.error.not_owner_target", "¡El cofre '%s' no pertenece a '%s'!");
        ES.put("nsvc.error.not_public", "¡El cofre '%s' no es un cofre público!");
        ES.put("nsvc.error.player_only", "¡Este comando solo puede ser usado por un jugador!");
        ES.put("nsvc.help.new.header", "=== Comandos nuevos de NSvc ===");
        ES.put("nsvc.help.new.1", "/NSvc create|mcreate <nombre> [small|large] - Crear tu propio cofre");
        ES.put("nsvc.help.new.2", "/NSvc pcreate|padd <nombre> [small|large] - Crear un cofre público");
        ES.put("nsvc.help.new.3", "/NSvc name <nombre> open | /NSvc open <nombre> | /NSvc popen <nombre> - Abrir un cofre");
        ES.put("nsvc.help.new.4", "/NSvc name <nombre> delete|remove [close] | /NSvc delete|remove <nombre> [close] - Eliminar un cofre");
        ES.put("nsvc.help.new.5", "/NSvc premove|pdelete <nombre> [close] - Eliminar un cofre público (retraso de 3 días)");
        ES.put("nsvc.help.new.6", "/NSvc list - Listar todos los cofres");
        ES.put("nsvc.help.new.7", "/NSvc list <jugador> - Listar los cofres de un jugador");
        ES.put("nsvc.help.new.8", "/NSvc mlist - Listar tus propios cofres");
        ES.put("nsvc.help.new.9", "/NSvc players <jugador> list - Listar los cofres de un jugador");
        ES.put("nsvc.help.new.10", "/NSvc players <jugador> <cofre> open - Abrir el cofre de un jugador");
        ES.put("nsvc.help.new.11", "/NSvc players <jugador> <cofre> delete - Eliminar el cofre de un jugador");
        ES.put("nsvc.help.new.12", "/NSvc players <jugador> <cofre> create [small|large] - Crear un cofre para un jugador");
        ES.put("nsvc.help.new.13", "/NSvc <jugador> open|create|delete|remove <cofre> - Atajo para la rama players");
        ES.put("nsvc.help.new.14", "/NSvc save - Guardar manualmente todos los datos de cofres (admin)");
        ES.put("nsvc.help.new.15", "/NSvc plist - Listar todos los cofres públicos | 'allplayer' significa público");
        ES.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - Mostrar esta ayuda (clicable)");
        ES.put("nsvc.help.new.17", "/NSvc transfer <cofre> <objetivo> | /NSvc name <cofre> transfer <objetivo> - Transferir propiedad del cofre");
        ES.put("nsvc.help.new.18", "/NSvc players <jugador> <cofre> transfer <objetivo> - Transferir el cofre de un jugador");
        ES.put("nsvc.error.no_permission_transfer", "¡No tienes permiso para transferir el cofre '%s'!");
        ES.put("nsvc.error.cannot_transfer_public", "¡El cofre '%s' es público y no se puede transferir!");
        ES.put("nsvc.error.transfer_to_self", "¡El cofre ya pertenece a '%s'!");
        ES.put("nsvc.transfer.success", "El cofre '%s' se ha transferido a '%s'.");
        ES.put("nsvc.help.old.header", "=== Comandos antiguos de NSvc ===");
        ES.put("nsvc.help.old.1", "/NSvc <objetivo> create <nombre> [small|large]");
        ES.put("nsvc.help.old.2", "/NSvc <objetivo> open <nombre>");
        ES.put("nsvc.help.old.3", "/NSvc <objetivo> delete <nombre> [close]");
        ES.put("nsvc.help.old.4", "/NSvc <objetivo> list");

        // ======================================================================
        // 意大利语 (Italian)
        // ======================================================================
        IT.put("nsvc.size.small", "Piccolo");
        IT.put("nsvc.size.large", "Grande");
        IT.put("nsvc.error.create.other_player", "Non puoi creare bauli privati per altri giocatori!");
        IT.put("nsvc.error.chest_exists", "Il baule virtuale '%s' esiste già!");
        IT.put("nsvc.error.create_failed", "Creazione fallita!");
        IT.put("nsvc.create.success", "Baule virtuale '%s' (%s slot) creato con successo!");
        IT.put("nsvc.error.not_exist", "Il baule virtuale '%s' non esiste!");
        IT.put("nsvc.error.pending_deletion", "Questo baule è in attesa di eliminazione e non può essere aperto!");
        IT.put("nsvc.error.no_permission_private", "Non hai i permessi per accedere a questo baule privato!");
        IT.put("nsvc.chest.title", "Baule Virtuale: %s");
        IT.put("nsvc.open.opening", "Apertura del baule virtuale '%s'");
        IT.put("nsvc.error.type_mismatch", "Tipo di baule non corrisponde al bersaglio del comando!");
        IT.put("nsvc.error.not_pending", "Questo baule non è in attesa di eliminazione!");
        IT.put("nsvc.error.no_permission_cancel", "Non hai i permessi per annullare questa eliminazione!");
        IT.put("nsvc.delete.cancelled", "Eliminazione del baule '%s' annullata.");
        IT.put("nsvc.delete.admin_success", "L'amministratore ha eliminato con successo il baule '%s'.");
        IT.put("nsvc.delete.public_pending", "Il baule '%s' è ora programmato per l'eliminazione (3 giorni di gioco). Usa '/NSvc allplayer delete %s close' per annullare.");
        IT.put("nsvc.delete.public_done", "Il baule '%s' è stato eliminato dopo il periodo di attesa.");
        IT.put("nsvc.delete.remaining_days", "Il baule è ancora in attesa di eliminazione, rimangono circa %s giorni di gioco.");
        IT.put("nsvc.delete.private_confirm", "Inserisci nuovamente il comando per confermare l'eliminazione del tuo baule privato '%s'.");
        IT.put("nsvc.delete.confirm_timeout", "Tempo di conferma scaduto. Riavvia l'eliminazione.");
        IT.put("nsvc.delete.private_done", "Il baule privato '%s' è stato eliminato con successo.");
        IT.put("nsvc.list.header", "=== Elenco Bauli Virtuali (%s) ===");
        IT.put("nsvc.list.all.header", "=== Tutti i bauli virtuali ===");
        IT.put("nsvc.list.pending", " [In attesa]");
        IT.put("nsvc.list.pending.name", " [In attesa: %s]");
        IT.put("nsvc.list.entry", " - %s (%s slot)%s");
        IT.put("nsvc.list.entry.owner", " - %s (%s slot) [Proprietario: %s]%s");
        IT.put("nsvc.list.owner.public", "Pubblico");
        IT.put("nsvc.list.empty", "Nessun baule trovato.");
        IT.put("nsvc.error.no_permission_save", "Non hai i permessi per salvare i dati!");
        IT.put("nsvc.save.success", "Tutti i dati dei bauli virtuali sono stati salvati con successo!");
        IT.put("nsvc.save.failed", "Salvataggio fallito! Controlla il registro della console.");
        IT.put("nsvc.usage.basic", "Utilizzo: /NSvc <azione> [argomenti...]   (vecchio: /NSvc <destinazione> <azione> [argomenti...])");
        IT.put("nsvc.usage.save", "  /NSvc save - Salva manualmente tutti i dati (admin)");
        IT.put("nsvc.usage.hint_allplayer", "Suggerimento: 'allplayer' è una parola chiave riservata per bersagli pubblici.");
        IT.put("nsvc.usage.hint_allplayer_conflict", "      Per bersagliare un giocatore chiamato 'allplayer', usa 'allplayer(playername)'.");
        IT.put("nsvc.usage.create", "Utilizzo: /NSvc create <nome> [small|large]   (pubblica: /NSvc pcreate)");
        IT.put("nsvc.usage.open", "Utilizzo: /NSvc open <nome>   (pubblica: /NSvc popen)");
        IT.put("nsvc.usage.delete", "Utilizzo: /NSvc delete <nome> [close]   (pubblica: /NSvc pdelete)");
        IT.put("nsvc.error.player_offline", "Il giocatore '%s' è offline o non esiste.");
        IT.put("nsvc.error.unknown_action", "Azione sconosciuta: %s");
        IT.put("nsvc.error.only_player", "Solo i giocatori possono aprire bauli.");
        IT.put("nsvc.save.auto_start", "I dati dei bauli virtuali verranno salvati automaticamente tra 30 secondi.");
        IT.put("nsvc.save.auto_success", "Dati dei bauli virtuali salvati automaticamente con successo!");
        IT.put("nsvc.save.auto_failed", "Salvataggio automatico dei dati dei bauli virtuali fallito! Controlla la console.");
        IT.put("nsvc.error.not_owner_target", "Il baule '%s' non appartiene a '%s'!");
        IT.put("nsvc.error.not_public", "Il baule '%s' non è un baule pubblico!");
        IT.put("nsvc.error.player_only", "Questo comando può essere usato solo da un giocatore!");
        IT.put("nsvc.help.new.header", "=== Nuovi comandi NSvc ===");
        IT.put("nsvc.help.new.1", "/NSvc create|mcreate <nome> [small|large] - Crea il tuo baule");
        IT.put("nsvc.help.new.2", "/NSvc pcreate|padd <nome> [small|large] - Crea un baule pubblico");
        IT.put("nsvc.help.new.3", "/NSvc name <nome> open | /NSvc open <nome> | /NSvc popen <nome> - Apri un baule");
        IT.put("nsvc.help.new.4", "/NSvc name <nome> delete|remove [close] | /NSvc delete|remove <nome> [close] - Elimina un baule");
        IT.put("nsvc.help.new.5", "/NSvc premove|pdelete <nome> [close] - Elimina un baule pubblico (ritardo di 3 giorni)");
        IT.put("nsvc.help.new.6", "/NSvc list - Elenca tutti i bauli");
        IT.put("nsvc.help.new.7", "/NSvc list <giocatore> - Elenca i bauli di un giocatore");
        IT.put("nsvc.help.new.8", "/NSvc mlist - Elenca i tuoi bauli");
        IT.put("nsvc.help.new.9", "/NSvc players <giocatore> list - Elenca i bauli di un giocatore");
        IT.put("nsvc.help.new.10", "/NSvc players <giocatore> <baule> open - Apri il baule di un giocatore");
        IT.put("nsvc.help.new.11", "/NSvc players <giocatore> <baule> delete - Elimina il baule di un giocatore");
        IT.put("nsvc.help.new.12", "/NSvc players <giocatore> <baule> create [small|large] - Crea un baule per un giocatore");
        IT.put("nsvc.help.new.13", "/NSvc <giocatore> open|create|delete|remove <baule> - Scorciatoia per il ramo players");
        IT.put("nsvc.help.new.14", "/NSvc save - Salva manualmente tutti i dati delle casse (admin)");
        IT.put("nsvc.help.new.15", "/NSvc plist - Elenca tutte le casse pubbliche | 'allplayer' significa pubblica");
        IT.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - Mostra questa guida (cliccabile)");
        IT.put("nsvc.help.new.17", "/NSvc transfer <cassa> <destinazione> | /NSvc name <cassa> transfer <destinazione> - Trasferisci la proprietà");
        IT.put("nsvc.help.new.18", "/NSvc players <giocatore> <cassa> transfer <destinazione> - Trasferisci la cassa di un giocatore");
        IT.put("nsvc.error.no_permission_transfer", "Non hai il permesso di trasferire la cassa '%s'!");
        IT.put("nsvc.error.cannot_transfer_public", "La cassa '%s' è pubblica e non può essere trasferita!");
        IT.put("nsvc.error.transfer_to_self", "La cassa appartiene già a '%s'!");
        IT.put("nsvc.transfer.success", "La cassa '%s' è stata trasferita a '%s'.");
        IT.put("nsvc.help.old.header", "=== Vecchi comandi NSvc ===");
        IT.put("nsvc.help.old.1", "/NSvc <destinazione> create <nome> [small|large]");
        IT.put("nsvc.help.old.2", "/NSvc <destinazione> open <nome>");
        IT.put("nsvc.help.old.3", "/NSvc <destinazione> delete <nome> [close]");
        IT.put("nsvc.help.old.4", "/NSvc <destinazione> list");

        // ======================================================================
        // 葡萄牙语 (Portuguese)
        // ======================================================================
        PT.put("nsvc.size.small", "Pequeno");
        PT.put("nsvc.size.large", "Grande");
        PT.put("nsvc.error.create.other_player", "Você não pode criar baús privados para outros jogadores!");
        PT.put("nsvc.error.chest_exists", "O baú virtual '%s' já existe!");
        PT.put("nsvc.error.create_failed", "Falha na criação!");
        PT.put("nsvc.create.success", "Baú virtual '%s' (%s slots) criado com sucesso!");
        PT.put("nsvc.error.not_exist", "O baú virtual '%s' não existe!");
        PT.put("nsvc.error.pending_deletion", "Este baú está aguardando exclusão e não pode ser aberto!");
        PT.put("nsvc.error.no_permission_private", "Você não tem permissão para acessar este baú privado!");
        PT.put("nsvc.chest.title", "Baú Virtual: %s");
        PT.put("nsvc.open.opening", "Abrindo baú virtual '%s'");
        PT.put("nsvc.error.type_mismatch", "Tipo de baú não corresponde ao alvo do comando!");
        PT.put("nsvc.error.not_pending", "Este baú não está aguardando exclusão!");
        PT.put("nsvc.error.no_permission_cancel", "Você não tem permissão para cancelar esta exclusão!");
        PT.put("nsvc.delete.cancelled", "Exclusão do baú '%s' cancelada.");
        PT.put("nsvc.delete.admin_success", "O administrador excluiu com sucesso o baú '%s'.");
        PT.put("nsvc.delete.public_pending", "O baú '%s' está agendado para exclusão (3 dias no jogo). Use '/NSvc allplayer delete %s close' para cancelar.");
        PT.put("nsvc.delete.public_done", "O baú '%s' foi excluído após o período de espera.");
        PT.put("nsvc.delete.remaining_days", "O baú ainda está aguardando exclusão, aproximadamente %s dias de jogo restantes.");
        PT.put("nsvc.delete.private_confirm", "Por favor, digite novamente o comando para confirmar a exclusão do seu baú privado '%s'.");
        PT.put("nsvc.delete.confirm_timeout", "Tempo de confirmação esgotado. Inicie a exclusão novamente.");
        PT.put("nsvc.delete.private_done", "O baú privado '%s' foi excluído com sucesso.");
        PT.put("nsvc.list.header", "=== Lista de Baús Virtuais (%s) ===");
        PT.put("nsvc.list.all.header", "=== Todos os baús virtuais ===");
        PT.put("nsvc.list.pending", " [Aguardando]");
        PT.put("nsvc.list.pending.name", " [Aguardando: %s]");
        PT.put("nsvc.list.entry", " - %s (%s slots)%s");
        PT.put("nsvc.list.entry.owner", " - %s (%s slots) [Proprietário: %s]%s");
        PT.put("nsvc.list.owner.public", "Público");
        PT.put("nsvc.list.empty", "Nenhum baú encontrado.");
        PT.put("nsvc.error.no_permission_save", "Você não tem permissão para salvar dados!");
        PT.put("nsvc.save.success", "Todos os dados dos baús virtuais foram salvos com sucesso!");
        PT.put("nsvc.save.failed", "Falha ao salvar! Verifique o log do console.");
        PT.put("nsvc.usage.basic", "Uso: /NSvc <ação> [argumentos...]   (antigo: /NSvc <alvo> <ação> [argumentos...])");
        PT.put("nsvc.usage.save", "  /NSvc save - Salvar manualmente todos os dados (admin)");
        PT.put("nsvc.usage.hint_allplayer", "Dica: 'allplayer' é uma palavra reservada para alvos públicos.");
        PT.put("nsvc.usage.hint_allplayer_conflict", "      Para atingir um jogador chamado 'allplayer', use 'allplayer(playername)'.");
        PT.put("nsvc.usage.create", "Uso: /NSvc create <nome> [small|large]   (público: /NSvc pcreate)");
        PT.put("nsvc.usage.open", "Uso: /NSvc open <nome>   (público: /NSvc popen)");
        PT.put("nsvc.usage.delete", "Uso: /NSvc delete <nome> [close]   (público: /NSvc pdelete)");
        PT.put("nsvc.error.player_offline", "O jogador '%s' está offline ou não existe.");
        PT.put("nsvc.error.unknown_action", "Ação desconhecida: %s");
        PT.put("nsvc.error.only_player", "Apenas jogadores podem abrir baús.");
        PT.put("nsvc.save.auto_start", "Os dados dos baús virtuais serão salvos automaticamente em 30 segundos.");
        PT.put("nsvc.save.auto_success", "Dados dos baús virtuais salvos automaticamente com sucesso!");
        PT.put("nsvc.save.auto_failed", "Falha ao salvar automaticamente os dados dos baús virtuais! Verifique o console.");
        PT.put("nsvc.error.not_owner_target", "O baú '%s' não pertence a '%s'!");
        PT.put("nsvc.error.not_public", "O baú '%s' não é um baú público!");
        PT.put("nsvc.error.player_only", "Este comando só pode ser usado por um jogador!");
        PT.put("nsvc.help.new.header", "=== Novos comandos NSvc ===");
        PT.put("nsvc.help.new.1", "/NSvc create|mcreate <nome> [small|large] - Criar seu próprio baú");
        PT.put("nsvc.help.new.2", "/NSvc pcreate|padd <nome> [small|large] - Criar um baú público");
        PT.put("nsvc.help.new.3", "/NSvc name <nome> open | /NSvc open <nome> | /NSvc popen <nome> - Abrir um baú");
        PT.put("nsvc.help.new.4", "/NSvc name <nome> delete|remove [close] | /NSvc delete|remove <nome> [close] - Excluir um baú");
        PT.put("nsvc.help.new.5", "/NSvc premove|pdelete <nome> [close] - Excluir um baú público (atraso de 3 dias)");
        PT.put("nsvc.help.new.6", "/NSvc list - Listar todos os baús");
        PT.put("nsvc.help.new.7", "/NSvc list <jogador> - Listar os baús de um jogador");
        PT.put("nsvc.help.new.8", "/NSvc mlist - Listar seus próprios baús");
        PT.put("nsvc.help.new.9", "/NSvc players <jogador> list - Listar os baús de um jogador");
        PT.put("nsvc.help.new.10", "/NSvc players <jogador> <baú> open - Abrir o baú de um jogador");
        PT.put("nsvc.help.new.11", "/NSvc players <jogador> <baú> delete - Excluir o baú de um jogador");
        PT.put("nsvc.help.new.12", "/NSvc players <jogador> <baú> create [small|large] - Criar um baú para um jogador");
        PT.put("nsvc.help.new.13", "/NSvc <jogador> open|create|delete|remove <baú> - Atalho para o ramo players");
        PT.put("nsvc.help.new.14", "/NSvc save - Salvar manualmente todos os dados dos baús (admin)");
        PT.put("nsvc.help.new.15", "/NSvc plist - Listar todos os baús públicos | 'allplayer' significa público");
        PT.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - Mostrar esta ajuda (clicável)");
        PT.put("nsvc.help.new.17", "/NSvc transfer <baú> <alvo> | /NSvc name <baú> transfer <alvo> - Transferir propriedade do baú");
        PT.put("nsvc.help.new.18", "/NSvc players <jogador> <baú> transfer <alvo> - Transferir o baú de um jogador");
        PT.put("nsvc.error.no_permission_transfer", "Você não tem permissão para transferir o baú '%s'!");
        PT.put("nsvc.error.cannot_transfer_public", "O baú '%s' é público e não pode ser transferido!");
        PT.put("nsvc.error.transfer_to_self", "O baú já pertence a '%s'!");
        PT.put("nsvc.transfer.success", "O baú '%s' foi transferido para '%s'.");
        PT.put("nsvc.help.old.header", "=== Comandos antigos NSvc ===");
        PT.put("nsvc.help.old.1", "/NSvc <alvo> create <nome> [small|large]");
        PT.put("nsvc.help.old.2", "/NSvc <alvo> open <nome>");
        PT.put("nsvc.help.old.3", "/NSvc <alvo> delete <nome> [close]");
        PT.put("nsvc.help.old.4", "/NSvc <alvo> list");

        // ======================================================================
        // 法语 (French)
        // ======================================================================
        FR.put("nsvc.size.small", "Petit");
        FR.put("nsvc.size.large", "Grand");
        FR.put("nsvc.error.create.other_player", "Vous ne pouvez pas créer de coffres privés pour d'autres joueurs !");
        FR.put("nsvc.error.chest_exists", "Le coffre virtuel '%s' existe déjà !");
        FR.put("nsvc.error.create_failed", "Échec de la création !");
        FR.put("nsvc.create.success", "Coffre virtuel '%s' (%s emplacements) créé avec succès !");
        FR.put("nsvc.error.not_exist", "Le coffre virtuel '%s' n'existe pas !");
        FR.put("nsvc.error.pending_deletion", "Ce coffre est en attente de suppression et ne peut pas être ouvert !");
        FR.put("nsvc.error.no_permission_private", "Vous n'avez pas la permission d'accéder à ce coffre privé !");
        FR.put("nsvc.chest.title", "Coffre Virtuel : %s");
        FR.put("nsvc.open.opening", "Ouverture du coffre virtuel '%s'");
        FR.put("nsvc.error.type_mismatch", "Type de coffre incompatible !");
        FR.put("nsvc.error.not_pending", "Ce coffre n'est pas en attente de suppression !");
        FR.put("nsvc.error.no_permission_cancel", "Vous n'avez pas la permission d'annuler cette suppression !");
        FR.put("nsvc.delete.cancelled", "Suppression du coffre '%s' annulée.");
        FR.put("nsvc.delete.admin_success", "L'administrateur a supprimé avec succès le coffre '%s'.");
        FR.put("nsvc.delete.public_pending", "Le coffre '%s' est maintenant programmé pour suppression (3 jours en jeu). Utilisez '/NSvc allplayer delete %s close' pour annuler.");
        FR.put("nsvc.delete.public_done", "Le coffre '%s' a été supprimé après la période d'attente.");
        FR.put("nsvc.delete.remaining_days", "Coffre toujours en attente de suppression, environ %s jours de jeu restants.");
        FR.put("nsvc.delete.private_confirm", "Veuillez ressaisir la commande pour confirmer la suppression de votre coffre privé '%s'.");
        FR.put("nsvc.delete.confirm_timeout", "Confirmation expirée. Veuillez relancer la suppression.");
        FR.put("nsvc.delete.private_done", "Le coffre privé '%s' a été supprimé avec succès.");
        FR.put("nsvc.list.header", "=== Liste des Coffres Virtuels (%s) ===");
        FR.put("nsvc.list.all.header", "=== Tous les coffres virtuels ===");
        FR.put("nsvc.list.pending", " [En attente]");
        FR.put("nsvc.list.pending.name", " [En attente : %s]");
        FR.put("nsvc.list.entry", " - %s (%s emplacements)%s");
        FR.put("nsvc.list.entry.owner", " - %s (%s emplacements) [Propriétaire : %s]%s");
        FR.put("nsvc.list.owner.public", "Public");
        FR.put("nsvc.list.empty", "Aucun coffre trouvé.");
        FR.put("nsvc.error.no_permission_save", "Vous n'avez pas la permission de sauvegarder les données !");
        FR.put("nsvc.save.success", "Toutes les données des coffres virtuels ont été sauvegardées avec succès !");
        FR.put("nsvc.save.failed", "Échec de la sauvegarde ! Veuillez consulter la console.");
        FR.put("nsvc.usage.basic", "Utilisation: /NSvc <action> [arguments...]   (ancien : /NSvc <cible> <action> [arguments...])");
        FR.put("nsvc.usage.save", "  /NSvc save - Sauvegarder manuellement toutes les données (admin)");
        FR.put("nsvc.usage.hint_allplayer", "Astuce: 'allplayer' est un mot-clé réservé pour une cible publique.");
        FR.put("nsvc.usage.hint_allplayer_conflict", "      Pour cibler un joueur nommé 'allplayer', utilisez 'allplayer(playername)'.");
        FR.put("nsvc.usage.create", "Utilisation: /NSvc create <nom> [small|large]   (public : /NSvc pcreate)");
        FR.put("nsvc.usage.open", "Utilisation: /NSvc open <nom>   (public : /NSvc popen)");
        FR.put("nsvc.usage.delete", "Utilisation: /NSvc delete <nom> [close]   (public : /NSvc pdelete)");
        FR.put("nsvc.error.player_offline", "Le joueur '%s' est hors ligne ou n'existe pas.");
        FR.put("nsvc.error.unknown_action", "Action inconnue: %s");
        FR.put("nsvc.error.only_player", "Seuls les joueurs peuvent ouvrir des coffres.");
        FR.put("nsvc.save.auto_start", "Les données des coffres virtuels seront automatiquement sauvegardées dans 30 secondes.");
        FR.put("nsvc.save.auto_success", "Données des coffres virtuels sauvegardées automatiquement avec succès !");
        FR.put("nsvc.save.auto_failed", "Échec de la sauvegarde automatique des données des coffres virtuels ! Vérifiez la console.");
        FR.put("nsvc.error.not_owner_target", "Le coffre '%s' n'appartient pas à '%s' !");
        FR.put("nsvc.error.not_public", "Le coffre '%s' n'est pas un coffre public !");
        FR.put("nsvc.error.player_only", "Cette commande ne peut être utilisée que par un joueur !");
        FR.put("nsvc.help.new.header", "=== Nouvelles commandes NSvc ===");
        FR.put("nsvc.help.new.1", "/NSvc create|mcreate <nom> [small|large] - Créer votre propre coffre");
        FR.put("nsvc.help.new.2", "/NSvc pcreate|padd <nom> [small|large] - Créer un coffre public");
        FR.put("nsvc.help.new.3", "/NSvc name <nom> open | /NSvc open <nom> | /NSvc popen <nom> - Ouvrir un coffre");
        FR.put("nsvc.help.new.4", "/NSvc name <nom> delete|remove [close] | /NSvc delete|remove <nom> [close] - Supprimer un coffre");
        FR.put("nsvc.help.new.5", "/NSvc premove|pdelete <nom> [close] - Supprimer un coffre public (délai de 3 jours)");
        FR.put("nsvc.help.new.6", "/NSvc list - Lister tous les coffres");
        FR.put("nsvc.help.new.7", "/NSvc list <joueur> - Lister les coffres d'un joueur");
        FR.put("nsvc.help.new.8", "/NSvc mlist - Lister vos propres coffres");
        FR.put("nsvc.help.new.9", "/NSvc players <joueur> list - Lister les coffres d'un joueur");
        FR.put("nsvc.help.new.10", "/NSvc players <joueur> <coffre> open - Ouvrir le coffre d'un joueur");
        FR.put("nsvc.help.new.11", "/NSvc players <joueur> <coffre> delete - Supprimer le coffre d'un joueur");
        FR.put("nsvc.help.new.12", "/NSvc players <joueur> <coffre> create [small|large] - Créer un coffre pour un joueur");
        FR.put("nsvc.help.new.13", "/NSvc <joueur> open|create|delete|remove <coffre> - Raccourci pour la branche players");
        FR.put("nsvc.help.new.14", "/NSvc save - Sauvegarder manuellement toutes les données des coffres (admin)");
        FR.put("nsvc.help.new.15", "/NSvc plist - Lister tous les coffres publics | 'allplayer' signifie public");
        FR.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - Afficher cette aide (cliquable)");
        FR.put("nsvc.help.new.17", "/NSvc transfer <coffre> <cible> | /NSvc name <coffre> transfer <cible> - Transférer la propriété du coffre");
        FR.put("nsvc.help.new.18", "/NSvc players <joueur> <coffre> transfer <cible> - Transférer le coffre d'un joueur");
        FR.put("nsvc.error.no_permission_transfer", "Vous n'avez pas la permission de transférer le coffre '%s' !");
        FR.put("nsvc.error.cannot_transfer_public", "Le coffre '%s' est public et ne peut pas être transféré !");
        FR.put("nsvc.error.transfer_to_self", "Le coffre appartient déjà à '%s' !");
        FR.put("nsvc.transfer.success", "Le coffre '%s' a été transféré à '%s'.");
        FR.put("nsvc.help.old.header", "=== Anciennes commandes NSvc ===");
        FR.put("nsvc.help.old.1", "/NSvc <cible> create <nom> [small|large]");
        FR.put("nsvc.help.old.2", "/NSvc <cible> open <nom>");
        FR.put("nsvc.help.old.3", "/NSvc <cible> delete <nom> [close]");
        FR.put("nsvc.help.old.4", "/NSvc <cible> list");

        // ======================================================================
        // 韩语 (Korean)
        // ======================================================================
        KO.put("nsvc.size.small", "작음");
        KO.put("nsvc.size.large", "큼");
        KO.put("nsvc.error.create.other_player", "다른 플레이어를 위한 개인 상자를 생성할 수 없습니다!");
        KO.put("nsvc.error.chest_exists", "가상 상자 '%s'이(가) 이미 존재합니다!");
        KO.put("nsvc.error.create_failed", "생성 실패!");
        KO.put("nsvc.create.success", "가상 상자 '%s' (%s 슬롯) 생성 성공!");
        KO.put("nsvc.error.not_exist", "가상 상자 '%s'이(가) 존재하지 않습니다!");
        KO.put("nsvc.error.pending_deletion", "이 상자는 삭제 대기 중이어서 열 수 없습니다!");
        KO.put("nsvc.error.no_permission_private", "이 개인 상자에 접근할 권한이 없습니다!");
        KO.put("nsvc.chest.title", "가상 상자: %s");
        KO.put("nsvc.open.opening", "가상 상자 '%s' 열는 중");
        KO.put("nsvc.error.type_mismatch", "상자 유형이 명령 대상과 일치하지 않습니다!");
        KO.put("nsvc.error.not_pending", "이 상자는 삭제 대기 상태가 아닙니다!");
        KO.put("nsvc.error.no_permission_cancel", "이 삭제를 취소할 권한이 없습니다!");
        KO.put("nsvc.delete.cancelled", "상자 '%s' 삭제가 취소되었습니다.");
        KO.put("nsvc.delete.admin_success", "관리자가 상자 '%s'을(를) 성공적으로 삭제했습니다.");
        KO.put("nsvc.delete.public_pending", "상자 '%s'이(가) 삭제 예약되었습니다(게임 내 3일). '/NSvc allplayer delete %s close'를 사용하여 취소하세요.");
        KO.put("nsvc.delete.public_done", "대기 기간 후 상자 '%s'이(가) 삭제되었습니다.");
        KO.put("nsvc.delete.remaining_days", "상자가 아직 삭제 대기 중입니다. 약 %s 게임일 남았습니다.");
        KO.put("nsvc.delete.private_confirm", "개인 상자 '%s' 삭제를 확인하려면 명령을 다시 입력하세요.");
        KO.put("nsvc.delete.confirm_timeout", "확인 시간이 초과되었습니다. 삭제를 다시 시작하세요.");
        KO.put("nsvc.delete.private_done", "개인 상자 '%s'이(가) 성공적으로 삭제되었습니다.");
        KO.put("nsvc.list.header", "=== 가상 상자 목록 (%s) ===");
        KO.put("nsvc.list.all.header", "=== 모든 가상 상자 ===");
        KO.put("nsvc.list.pending", " [대기 중]");
        KO.put("nsvc.list.pending.name", " [대기 중: %s]");
        KO.put("nsvc.list.entry", " - %s (%s 슬롯)%s");
        KO.put("nsvc.list.entry.owner", " - %s (%s 슬롯) [소유자: %s]%s");
        KO.put("nsvc.list.owner.public", "공용");
        KO.put("nsvc.list.empty", "상자를 찾을 수 없습니다.");
        KO.put("nsvc.error.no_permission_save", "데이터 저장 권한이 없습니다!");
        KO.put("nsvc.save.success", "모든 가상 상자 데이터가 성공적으로 저장되었습니다!");
        KO.put("nsvc.save.failed", "저장 실패! 콘솔 로그를 확인하세요.");
        KO.put("nsvc.usage.basic", "사용법: /NSvc <작업> [인수...]   (이전: /NSvc <대상> <작업> [인수...])");
        KO.put("nsvc.usage.save", "  /NSvc save - 모든 데이터 수동 저장 (관리자)");
        KO.put("nsvc.usage.hint_allplayer", "힌트: 'allplayer'는 공용 대상을 위한 예약어입니다.");
        KO.put("nsvc.usage.hint_allplayer_conflict", "      'allplayer'라는 이름의 플레이어를 대상으로 하려면 'allplayer(playername)'을 사용하세요.");
        KO.put("nsvc.usage.create", "사용법: /NSvc create <이름> [small|large]   (공용: /NSvc pcreate)");
        KO.put("nsvc.usage.open", "사용법: /NSvc open <이름>   (공용: /NSvc popen)");
        KO.put("nsvc.usage.delete", "사용법: /NSvc delete <이름> [close]   (공용: /NSvc pdelete)");
        KO.put("nsvc.error.player_offline", "플레이어 '%s'이(가) 오프라인 상태이거나 존재하지 않습니다.");
        KO.put("nsvc.error.unknown_action", "알 수 없는 작업: %s");
        KO.put("nsvc.error.only_player", "플레이어만 상자를 열 수 있습니다.");
        KO.put("nsvc.save.auto_start", "가상 상자 데이터가 30초 후에 자동 저장됩니다.");
        KO.put("nsvc.save.auto_success", "가상 상자 데이터가 자동으로 성공적으로 저장되었습니다!");
        KO.put("nsvc.save.auto_failed", "가상 상자 데이터 자동 저장 실패! 콘솔을 확인하세요.");
        KO.put("nsvc.error.not_owner_target", "상자 '%s'은(는) '%s'의 소유가 아닙니다!");
        KO.put("nsvc.error.not_public", "상자 '%s'은(는) 공용 상자가 아닙니다!");
        KO.put("nsvc.error.player_only", "이 명령은 플레이어만 사용할 수 있습니다!");
        KO.put("nsvc.help.new.header", "=== NSvc 새 명령어 ===");
        KO.put("nsvc.help.new.1", "/NSvc create|mcreate <이름> [small|large] - 자신의 상자 생성");
        KO.put("nsvc.help.new.2", "/NSvc pcreate|padd <이름> [small|large] - 공용 상자 생성");
        KO.put("nsvc.help.new.3", "/NSvc name <이름> open | /NSvc open <이름> | /NSvc popen <이름> - 상자 열기");
        KO.put("nsvc.help.new.4", "/NSvc name <이름> delete|remove [close] | /NSvc delete|remove <이름> [close] - 상자 삭제");
        KO.put("nsvc.help.new.5", "/NSvc premove|pdelete <이름> [close] - 공용 상자 삭제 (3일 지연)");
        KO.put("nsvc.help.new.6", "/NSvc list - 모든 상자 목록");
        KO.put("nsvc.help.new.7", "/NSvc list <플레이어> - 플레이어의 상자 목록");
        KO.put("nsvc.help.new.8", "/NSvc mlist - 자신의 상자 목록");
        KO.put("nsvc.help.new.9", "/NSvc players <플레이어> list - 플레이어의 상자 목록");
        KO.put("nsvc.help.new.10", "/NSvc players <플레이어> <상자> open - 플레이어의 상자 열기");
        KO.put("nsvc.help.new.11", "/NSvc players <플레이어> <상자> delete - 플레이어의 상자 삭제");
        KO.put("nsvc.help.new.12", "/NSvc players <플레이어> <상자> create [small|large] - 플레이어를 위한 상자 생성");
        KO.put("nsvc.help.new.13", "/NSvc <플레이어> open|create|delete|remove <상자> - players 분기 단축");
        KO.put("nsvc.help.new.14", "/NSvc save - 모든 상자 데이터 수동 저장 (관리자)");
        KO.put("nsvc.help.new.15", "/NSvc plist - 모든 공용 상자 목록 | 'allplayer'는 공용을 의미");
        KO.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - 이 도움말 표시 (클릭 가능)");
        KO.put("nsvc.help.new.17", "/NSvc transfer <상자> <대상> | /NSvc name <상자> transfer <대상> - 상자 소유권 양도");
        KO.put("nsvc.help.new.18", "/NSvc players <플레이어> <상자> transfer <대상> - 플레이어의 상자 양도");
        KO.put("nsvc.error.no_permission_transfer", "상자 '%s'을(를) 양도할 권한이 없습니다!");
        KO.put("nsvc.error.cannot_transfer_public", "상자 '%s'은(는) 공용 상자라서 양도할 수 없습니다!");
        KO.put("nsvc.error.transfer_to_self", "상자는 이미 '%s'의 소유입니다!");
        KO.put("nsvc.transfer.success", "상자 '%s'을(를) '%s'에게 양도했습니다.");
        KO.put("nsvc.help.old.header", "=== NSvc 이전 명령어 ===");
        KO.put("nsvc.help.old.1", "/NSvc <대상> create <이름> [small|large]");
        KO.put("nsvc.help.old.2", "/NSvc <대상> open <이름>");
        KO.put("nsvc.help.old.3", "/NSvc <대상> delete <이름> [close]");
        KO.put("nsvc.help.old.4", "/NSvc <대상> list");

        // ======================================================================
        // 俄语 (Russian)
        // ======================================================================
        RU.put("nsvc.size.small", "Маленький");
        RU.put("nsvc.size.large", "Большой");
        RU.put("nsvc.error.create.other_player", "Вы не можете создавать приватные сундуки для других игроков!");
        RU.put("nsvc.error.chest_exists", "Виртуальный сундук '%s' уже существует!");
        RU.put("nsvc.error.create_failed", "Создание не удалось!");
        RU.put("nsvc.create.success", "Виртуальный сундук '%s' (%s слотов) успешно создан!");
        RU.put("nsvc.error.not_exist", "Виртуальный сундук '%s' не существует!");
        RU.put("nsvc.error.pending_deletion", "Этот сундук ожидает удаления и не может быть открыт!");
        RU.put("nsvc.error.no_permission_private", "У вас нет разрешения на доступ к этому приватному сундуку!");
        RU.put("nsvc.chest.title", "Виртуальный сундук: %s");
        RU.put("nsvc.open.opening", "Открытие виртуального сундука '%s'");
        RU.put("nsvc.error.type_mismatch", "Несоответствие типа сундука!");
        RU.put("nsvc.error.not_pending", "Этот сундук не ожидает удаления!");
        RU.put("nsvc.error.no_permission_cancel", "У вас нет разрешения отменить это удаление!");
        RU.put("nsvc.delete.cancelled", "Удаление сундука '%s' отменено.");
        RU.put("nsvc.delete.admin_success", "Администратор успешно удалил сундук '%s'.");
        RU.put("nsvc.delete.public_pending", "Сундук '%s' теперь запланирован на удаление (3 игровых дня). Используйте '/NSvc allplayer delete %s close' для отмены.");
        RU.put("nsvc.delete.public_done", "Сундук '%s' был удалён после периода ожидания.");
        RU.put("nsvc.delete.remaining_days", "Сундук всё ещё ожидает удаления, осталось примерно %s игровых дней.");
        RU.put("nsvc.delete.private_confirm", "Пожалуйста, введите команду повторно для подтверждения удаления вашего приватного сундука '%s'.");
        RU.put("nsvc.delete.confirm_timeout", "Время подтверждения истекло. Пожалуйста, начните удаление снова.");
        RU.put("nsvc.delete.private_done", "Приватный сундук '%s' был успешно удалён.");
        RU.put("nsvc.list.header", "=== Список виртуальных сундуков (%s) ===");
        RU.put("nsvc.list.all.header", "=== Все виртуальные сундуки ===");
        RU.put("nsvc.list.pending", " [Ожидает]");
        RU.put("nsvc.list.pending.name", " [Ожидает: %s]");
        RU.put("nsvc.list.entry", " - %s (%s слотов)%s");
        RU.put("nsvc.list.entry.owner", " - %s (%s слотов) [Владелец: %s]%s");
        RU.put("nsvc.list.owner.public", "Публичный");
        RU.put("nsvc.list.empty", "Сундуки не найдены.");
        RU.put("nsvc.error.no_permission_save", "У вас нет разрешения на сохранение данных!");
        RU.put("nsvc.save.success", "Все данные виртуальных сундуков успешно сохранены!");
        RU.put("nsvc.save.failed", "Сохранение не удалось! Проверьте журнал консоли.");
        RU.put("nsvc.usage.basic", "Использование: /NSvc <действие> [аргументы...]   (старый: /NSvc <цель> <действие> [аргументы...])");
        RU.put("nsvc.usage.save", "  /NSvc save - Вручную сохранить все данные (админ)");
        RU.put("nsvc.usage.hint_allplayer", "Подсказка: 'allplayer' — зарезервированное ключевое слово для публичной цели.");
        RU.put("nsvc.usage.hint_allplayer_conflict", "      Чтобы нацелиться на игрока с именем 'allplayer', используйте 'allplayer(playername)'.");
        RU.put("nsvc.usage.create", "Использование: /NSvc create <имя> [small|large]   (публичный: /NSvc pcreate)");
        RU.put("nsvc.usage.open", "Использование: /NSvc open <имя>   (публичный: /NSvc popen)");
        RU.put("nsvc.usage.delete", "Использование: /NSvc delete <имя> [close]   (публичный: /NSvc pdelete)");
        RU.put("nsvc.error.player_offline", "Игрок '%s' не в сети или не существует.");
        RU.put("nsvc.error.unknown_action", "Неизвестное действие: %s");
        RU.put("nsvc.error.only_player", "Только игроки могут открывать сундуки.");
        RU.put("nsvc.save.auto_start", "Данные виртуальных сундуков будут автоматически сохранены через 30 секунд.");
        RU.put("nsvc.save.auto_success", "Данные виртуальных сундуков успешно автоматически сохранены!");
        RU.put("nsvc.save.auto_failed", "Автоматическое сохранение данных виртуальных сундуков не удалось! Проверьте консоль.");
        RU.put("nsvc.error.not_owner_target", "Сундук '%s' не принадлежит '%s'!");
        RU.put("nsvc.error.not_public", "Сундук '%s' не является публичным!");
        RU.put("nsvc.error.player_only", "Эта команда может быть использована только игроком!");
        RU.put("nsvc.help.new.header", "=== Новые команды NSvc ===");
        RU.put("nsvc.help.new.1", "/NSvc create|mcreate <имя> [small|large] - Создать свой сундук");
        RU.put("nsvc.help.new.2", "/NSvc pcreate|padd <имя> [small|large] - Создать публичный сундук");
        RU.put("nsvc.help.new.3", "/NSvc name <имя> open | /NSvc open <имя> | /NSvc popen <имя> - Открыть сундук");
        RU.put("nsvc.help.new.4", "/NSvc name <имя> delete|remove [close] | /NSvc delete|remove <имя> [close] - Удалить сундук");
        RU.put("nsvc.help.new.5", "/NSvc premove|pdelete <имя> [close] - Удалить публичный сундук (задержка 3 дня)");
        RU.put("nsvc.help.new.6", "/NSvc list - Список всех сундуков");
        RU.put("nsvc.help.new.7", "/NSvc list <игрок> - Список сундуков игрока");
        RU.put("nsvc.help.new.8", "/NSvc mlist - Список своих сундуков");
        RU.put("nsvc.help.new.9", "/NSvc players <игрок> list - Список сундуков игрока");
        RU.put("nsvc.help.new.10", "/NSvc players <игрок> <сундук> open - Открыть сундук игрока");
        RU.put("nsvc.help.new.11", "/NSvc players <игрок> <сундук> delete - Удалить сундук игрока");
        RU.put("nsvc.help.new.12", "/NSvc players <игрок> <сундук> create [small|large] - Создать сундук для игрока");
        RU.put("nsvc.help.new.13", "/NSvc <игрок> open|create|delete|remove <сундук> - Сокращение для ветки players");
        RU.put("nsvc.help.new.14", "/NSvc save - Вручную сохранить все данные сундуков (админ)");
        RU.put("nsvc.help.new.15", "/NSvc plist - Список всех публичных сундуков | 'allplayer' означает публичный");
        RU.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - Показать эту справку (с кликом)");
        RU.put("nsvc.help.new.17", "/NSvc transfer <сундук> <цель> | /NSvc name <сундук> transfer <цель> - Передать право владения");
        RU.put("nsvc.help.new.18", "/NSvc players <игрок> <сундук> transfer <цель> - Передать сундук игрока");
        RU.put("nsvc.error.no_permission_transfer", "У вас нет разрешения передать сундук '%s'!");
        RU.put("nsvc.error.cannot_transfer_public", "Сундук '%s' является публичным и не может быть передан!");
        RU.put("nsvc.error.transfer_to_self", "Сундук уже принадлежит '%s'!");
        RU.put("nsvc.transfer.success", "Сундук '%s' передан игроку '%s'.");
        RU.put("nsvc.help.old.header", "=== Старые команды NSvc ===");
        RU.put("nsvc.help.old.1", "/NSvc <цель> create <имя> [small|large]");
        RU.put("nsvc.help.old.2", "/NSvc <цель> open <имя>");
        RU.put("nsvc.help.old.3", "/NSvc <цель> delete <имя> [close]");
        RU.put("nsvc.help.old.4", "/NSvc <цель> list");

        // ======================================================================
        // 文言文 (Classical Chinese)
        // ======================================================================
        LZH.put("nsvc.size.small", "小");
        LZH.put("nsvc.size.large", "大");
        LZH.put("nsvc.error.create.other_player", "汝不可為他人創私箱也！");
        LZH.put("nsvc.error.chest_exists", "虛擬箱 '%s' 已存焉！");
        LZH.put("nsvc.error.create_failed", "創建敗矣！");
        LZH.put("nsvc.create.success", "虛擬箱 '%s' (%s 格) 創建成矣！");
        LZH.put("nsvc.error.not_exist", "虛擬箱 '%s' 未存焉！");
        LZH.put("nsvc.error.pending_deletion", "此箱待刪，不可啟也！");
        LZH.put("nsvc.error.no_permission_private", "汝無權啟此私箱也！");
        LZH.put("nsvc.chest.title", "虛擬箱: %s");
        LZH.put("nsvc.open.opening", "啟虛擬箱 '%s'");
        LZH.put("nsvc.error.type_mismatch", "箱類與令標不符！");
        LZH.put("nsvc.error.not_pending", "此箱未待刪也！");
        LZH.put("nsvc.error.no_permission_cancel", "汝無權廢此刪也！");
        LZH.put("nsvc.delete.cancelled", "已廢刪箱 '%s'。");
        LZH.put("nsvc.delete.admin_success", "管者已刪箱 '%s'。");
        LZH.put("nsvc.delete.public_pending", "箱 '%s' 待刪，期戲內三日。用 '/NSvc allplayer delete %s close' 以廢之。");
        LZH.put("nsvc.delete.public_done", "箱 '%s' 待期至，已刪矣。");
        LZH.put("nsvc.delete.remaining_days", "箱尚待刪，約餘 %s 戲日。");
        LZH.put("nsvc.delete.private_confirm", "請復入同令以確刪私箱 '%s'。");
        LZH.put("nsvc.delete.confirm_timeout", "確時過矣，請重發刪令。");
        LZH.put("nsvc.delete.private_done", "私箱 '%s' 已刪成矣。");
        LZH.put("nsvc.list.header", "=== 虛擬箱錄 (%s) ===");
        LZH.put("nsvc.list.all.header", "=== 所有虛擬箱 ===");
        LZH.put("nsvc.list.pending", " [待刪]");
        LZH.put("nsvc.list.pending.name", " [待刪: %s]");
        LZH.put("nsvc.list.entry", " - %s (%s 格)%s");
        LZH.put("nsvc.list.entry.owner", " - %s (%s 格) [主: %s]%s");
        LZH.put("nsvc.list.owner.public", "公");
        LZH.put("nsvc.list.empty", "未見合箱。");
        LZH.put("nsvc.error.no_permission_save", "汝無權存檔也！");
        LZH.put("nsvc.save.success", "所有虛擬箱檔已存成矣！");
        LZH.put("nsvc.save.failed", "存檔敗矣！請視終端誌。");
        LZH.put("nsvc.usage.basic", "用法: /NSvc <作> [參...]   （舊法: /NSvc <標> <作> [參...]）");
        LZH.put("nsvc.usage.save", "  /NSvc save - 手動存檔（管者）");
        LZH.put("nsvc.usage.hint_allplayer", "提示: 'allplayer' 乃公標之預留詞。");
        LZH.put("nsvc.usage.hint_allplayer_conflict", "      若欲標名 'allplayer' 之玩家，用 'allplayer(playername)'。");
        LZH.put("nsvc.usage.create", "用法: /NSvc create <名> [small|large]   （公箱: /NSvc pcreate）");
        LZH.put("nsvc.usage.open", "用法: /NSvc open <名>   （公箱: /NSvc popen）");
        LZH.put("nsvc.usage.delete", "用法: /NSvc delete <名> [close]   （公箱: /NSvc pdelete）");
        LZH.put("nsvc.error.player_offline", "玩家 '%s' 不在線或未存。");
        LZH.put("nsvc.error.unknown_action", "未知之作: %s");
        LZH.put("nsvc.error.only_player", "唯玩家可啟箱。");
        LZH.put("nsvc.save.auto_start", "虛擬箱檔將於三十秒後自動存。");
        LZH.put("nsvc.save.auto_success", "虛擬箱檔自動存成矣！");
        LZH.put("nsvc.save.auto_failed", "虛擬箱檔自動存敗矣！視終端誌。");
        LZH.put("nsvc.error.not_owner_target", "箱 '%s' 非屬 '%s' 也！");
        LZH.put("nsvc.error.not_public", "箱 '%s' 非公箱也！");
        LZH.put("nsvc.error.player_only", "此令唯玩家可用也！");
        LZH.put("nsvc.help.new.header", "=== NSvc 新令 ===");
        LZH.put("nsvc.help.new.1", "/NSvc create|mcreate <名> [small|large] - 為己創箱");
        LZH.put("nsvc.help.new.2", "/NSvc pcreate|padd <名> [small|large] - 創公箱");
        LZH.put("nsvc.help.new.3", "/NSvc name <名> open | /NSvc open <名> | /NSvc popen <名> - 啟箱");
        LZH.put("nsvc.help.new.4", "/NSvc name <名> delete|remove [close] | /NSvc delete|remove <名> [close] - 刪箱");
        LZH.put("nsvc.help.new.5", "/NSvc premove|pdelete <名> [close] - 刪公箱（三日延）");
        LZH.put("nsvc.help.new.6", "/NSvc list - 列所有箱");
        LZH.put("nsvc.help.new.7", "/NSvc list <玩家> - 列某玩家之箱");
        LZH.put("nsvc.help.new.8", "/NSvc mlist - 列己箱");
        LZH.put("nsvc.help.new.9", "/NSvc players <玩家> list - 列玩家箱");
        LZH.put("nsvc.help.new.10", "/NSvc players <玩家> <箱> open - 啟玩家箱");
        LZH.put("nsvc.help.new.11", "/NSvc players <玩家> <箱> delete - 刪玩家箱");
        LZH.put("nsvc.help.new.12", "/NSvc players <玩家> <箱> create [small|large] - 為玩家創箱");
        LZH.put("nsvc.help.new.13", "/NSvc <玩家> open|create|delete|remove <箱> - players 支簡");
        LZH.put("nsvc.help.new.14", "/NSvc save - 手動存諸箱之檔（管者）");
        LZH.put("nsvc.help.new.15", "/NSvc plist - 列諸公箱 | 'allplayer' 者公也");
        LZH.put("nsvc.help.new.16", "/NSvc help|newhelp|oldhelp - 示此助（可點）");
        LZH.put("nsvc.help.new.17", "/NSvc transfer <箱> <標> | /NSvc name <箱> transfer <標> - 移箱之權");
        LZH.put("nsvc.help.new.18", "/NSvc players <玩家> <箱> transfer <標> - 移玩家之箱");
        LZH.put("nsvc.error.no_permission_transfer", "汝無權移箱 '%s' 也！");
        LZH.put("nsvc.error.cannot_transfer_public", "箱 '%s' 乃公箱，不可移也！");
        LZH.put("nsvc.error.transfer_to_self", "此箱本屬 '%s' 也！");
        LZH.put("nsvc.transfer.success", "箱 '%s' 已移予 '%s'。");
        LZH.put("nsvc.help.old.header", "=== NSvc 舊令 ===");
        LZH.put("nsvc.help.old.1", "/NSvc <標> create <名> [small|large]");
        LZH.put("nsvc.help.old.2", "/NSvc <標> open <名>");
        LZH.put("nsvc.help.old.3", "/NSvc <標> delete <名> [close]");
        LZH.put("nsvc.help.old.4", "/NSvc <標> list");
    }

    /**
     * 根据玩家客户端语言获取翻译文本
     * @param player 目标玩家 (可为 null，此时默认英文)
     * @param key    翻译键
     * @param args   格式化参数
     * @return 带格式的 Text 对象
     */
    public static Text translate(ServerPlayerEntity player, String key, Object... args) {
        String lang = "en_us";
        if (player != null) {
            lang = player.getClientOptions().language().toLowerCase();
        }

        Map<String, String> map = resolveLang(lang);
        String pattern = map.getOrDefault(key, EN.getOrDefault(key, key));
        return Text.literal(format(pattern, args));
    }

    /**
     * 无玩家上下文时使用 (控制台等)
     */
    public static Text translate(String key, Object... args) {
        return translate(null, key, args);
    }

    /**
     * 按语言代码挑选字典。找不到的返回英文。
     * 注意：先做 zh 变体判断（zh_tw / zh_hk / zh_mo 走繁体），其余中文走简体。
     */
    private static Map<String, String> resolveLang(String lang) {
        for (Map.Entry<String, Map<String, String>> e : LANGUAGES.entrySet()) {
            if (lang.startsWith(e.getKey())) {
                return e.getValue();
            }
        }
        // 一些常见的非标准代码兜底
        if (lang.startsWith("zh_hk") || lang.startsWith("zh_mo")) return ZH_TW;
        if (lang.startsWith("zh")) return ZH_CN;
        if (lang.startsWith("ja")) return JA;
        if (lang.startsWith("de")) return DE;
        if (lang.startsWith("es")) return ES;
        if (lang.startsWith("it")) return IT;
        if (lang.startsWith("pt")) return PT;
        if (lang.startsWith("fr")) return FR;
        if (lang.startsWith("ko")) return KO;
        if (lang.startsWith("ru")) return RU;
        if (lang.startsWith("lzh")) return LZH;
        return EN;
    }

    /**
     * 安全的 %s 替换。
     *
     * <p>原实现直接调用 {@code String.format(pattern, args)}，一旦玩家名或箱子名中含有
     * {@code %}（例如 {@code 100%player}），就会抛出 MissingFormatArgumentException /
     * UnknownFormatConversionException，直接让命令报错。这里改为按占位符逐个替换，
     * 文本中多余的 {@code %} 会作为普通字符保留。
     */
    private static String format(String pattern, Object... args) {
        if (args == null || args.length == 0) {
            return pattern;
        }
        java.util.regex.Matcher m = FORMAT_SPEC.matcher(pattern);
        StringBuilder sb = new StringBuilder(pattern.length() + 16);
        int last = 0;
        int index = 0;
        while (m.find()) {
            sb.append(pattern, last, m.start());
            last = m.end();
            String conversion = m.group(1);
            if ("%".equals(conversion)) {
                sb.append('%');
                continue;
            }
            if (("s".equals(conversion) || "S".equals(conversion) || "d".equals(conversion)) && index < args.length) {
                String value = String.valueOf(args[index++]);
                sb.append("S".equals(conversion) ? value.toUpperCase() : value);
                continue;
            }
            // 不支持的占位符或参数不足：原样输出
            sb.append(m.group());
        }
        sb.append(pattern, last, pattern.length());
        return sb.toString();
    }

    /**
     * 启动时校验：每种语言的键集合与英文一致，且每种语言的占位符个数与英文一致。
     * 任何不一致都直接抛异常，避免翻译遗漏在运行时才以原始 key 的形式暴露给玩家。
     */
    private static void validate() {
        for (String code : LANGUAGES.keySet()) {
            if ("en_us".equals(code)) continue;
            Map<String, String> lang = LANGUAGES.get(code);
            for (String key : EN.keySet()) {
                if (!lang.containsKey(key)) {
                    throw new IllegalStateException("I18n: 语言 " + code + " 缺少键 " + key);
                }
            }
            for (String key : lang.keySet()) {
                if (!EN.containsKey(key)) {
                    throw new IllegalStateException("I18n: 语言 " + code + " 有多余键 " + key);
                }
                int want = countSpec(EN.get(key));
                int got = countSpec(lang.get(key));
                if (want != got) {
                    throw new IllegalStateException(
                        "I18n: 语言 " + code + " 的键 " + key + " 占位符数量不一致（英文 " + want + "，该语言 " + got + "）");
                }
            }
        }
    }

    /** 统计格式串里 %s / %d 的个数（%% 不计入）。 */
    private static int countSpec(String pattern) {
        int n = 0;
        java.util.regex.Matcher m = FORMAT_SPEC.matcher(pattern);
        while (m.find()) {
            String c = m.group(1);
            if (!"%".equals(c)) {
                n++;
            }
        }
        return n;
    }
}
