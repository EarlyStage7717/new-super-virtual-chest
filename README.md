# New Super Virtual Chest (NSVC)

一个 Fabric 服务端虚拟箱子模组。通过命令创建、打开、管理虚拟箱子，不需要放置任何实体方块。

- **Minecraft**：1.20.1
- **加载器**：Fabric
- **环境**：服务端（客户端无需安装）
- **依赖**：Fabric API ≥ 0.92.2+1.20.1

## 关于本分支

`fabric1.20.1` 是作者自用构建。功能跟 1.21.11 主线一致。

做它不是为了让人多下几次，纯粹是我自己要用。

## 关于 Defile

> **本版本并不是为了 Defile 模组准备的（一定不是）**

**一定不是。**

非常确定。没有任何讨论空间。请不要继续追问。(bushi

如果你从这句话里读出了别的意思 —— 那是你的理解，与本模组无关。😡

~~真的不是在说它能和 Defile 一起用~~

## 功能

- **虚拟箱子**：不依赖方块，纯命令创建
- **私人 / 公共**：`allplayer` 为公共箱关键字
- **两种尺寸**：`small` 27 格 / `large` 54 格（默认）
- **删除保护**：私人箱二次确认，公共箱 3 游戏日冷却
- **持久化**：数据保存于世界目录 `nsvc_virtualchests.dat`
- **纯服务端**：原版客户端可直接连接
- **多语言**：12 种语言（含繁中、日、德、西、意、葡、法、韩、俄、文言文）

## 命令

### 新命令（推荐）

| 命令 | 说明 |
|---|---|
| `/NSvc create <名称> [small\|large]` | 建自己的私人箱（别名 `mcreate`） |
| `/NSvc pcreate <名称> [small\|large]` | 建公共箱（别名 `padd`） |
| `/NSvc open <名称>` | 打开箱子 |
| `/NSvc popen <名称>` | 仅打开公共箱 |
| `/NSvc delete <名称> [close]` | 删除箱子（别名 `remove`） |
| `/NSvc pdelete <名称> [close]` | 删除公共箱（别名 `premove`） |
| `/NSvc list` / `plist` / `mlist` | 列出全部 / 公共 / 自己的箱子 |
| `/NSvc players <玩家> ...` | 管理员操作指定玩家的箱子 |
| `/NSvc save` | 手动保存（管理员） |
| `/NSvc help` / `/NSvc h` | 显示帮助 |

### 旧命令（兼容保留）

`/NSvc <玩家|allplayer> <create|open|delete|remove|list> <箱子> ...`

## 权限

| 身份 | 判定方式 |
|---|---|
| 管理员 | **OP（权限等级 4）** 或 **`nsvc_admin` 标签**，任一即可 |
| 控制台 / 命令方块 | 始终视为管理员 |

```mcfunction
/tag <玩家> add nsvc_admin
