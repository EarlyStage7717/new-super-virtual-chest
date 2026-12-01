[README.md](https://github.com/user-attachments/files/35688648/README.md)
# \[NSVC\] 新超级虚拟箱子 (New Super Virtual Chest)

> 纯服务端虚拟箱子模组 —— 不占任何方块，用命令创建、打开、持久化保存箱子。

| 项目 | 内容 |
|---|---|
| 模组 ID | `nsvirtualchest`（命令前缀 `/NSvc`） |
| 作者 | EarlyStage7717（`fabric.mod.json` 署名：Acdex、TlinpoT、Cloud Middle Fish、EarlyStage7717） |
| 加载器 | Fabric（兼容 Quilt） |
| 运行环境 | **服务端需装，客户端可选** —— 原版客户端也能正常看到箱子界面 |
| 许可证 | Apache-2.0 |
| 支持的 MC 版本 | 1.21.11 / 1.21.10 / 1.20.1 / 1.19.2 |
| 依赖 | Fabric Loader ≥ 0.15.5、Fabric API ≥ 0.141.1、Java ≥ 25（1.21.11 分支） |

- 源码：<https://github.com/EarlyStage7717/new-super-virtual-chest>
- Modrinth：<https://modrinth.com/plugin/new-super-virtual-chest>
- MC 百科：<https://www.mcmod.cn/class/27467.html>

> 本 README 依据 **`fabric1.21.11` 分支（0.9.3test1）源码**整理，同时覆盖**新命令**与**旧命令**两套语法。旧命令已被完整保留兼容，没有删除。

---

## 一、核心特性

- 🗃️ **虚拟箱子**：创建不依赖任何物理方块的箱子。
- 🌍 **公共 / 私有**：公共箱谁都能开；私有箱只有本人（和管理员）能开。
- ⏳ **延迟删除**：非管理员删除公共箱会进入 **3 个游戏日（72000 tick）** 等待期，期间任何人都能取消。
- ✅ **管理员即时操作**：带 `nsvc_admin` 标签的玩家（或控制台 / 命令方块）可创建、打开、立即删除任意箱子。
- 💾 **持久化存储**：数据存在世界文件夹的 `nsvc_virtualchests.dat`，随世界备份走。
- ⏱️ **自动保存**：打开箱子或转移所有权后，30 秒后自动保存并广播提示；`/NSvc save` 可手动立即保存。
- 🌐 **多语言**：跟随客户端语言，支持英语、简体中文、繁体中文、日语、德语、西班牙语、意大利语、葡萄牙语、法语、韩语、俄语、文言文。
- 🖥️ **纯服务端**：客户端不装模组也能玩。

---

## 二、快速开始

```mcfunction
# 1. 给自己开一个私人箱子（默认大箱子 54 格）
/NSvc create my_storage

# 2. 打开它
/NSvc open my_storage

# 3. 建一个公共箱子给全服共用
/NSvc pcreate community_farm small

# 4. 看看自己有哪些箱子
/NSvc mlist
```

---

## 三、参数速查

| 占位符 | 含义 |
|---|---|
| `<名称>` / `<箱子>` | 箱子的唯一名称，例如 `community_farm` |
| `[small\|large]` | `small` = 27 格（3 行），`large` = 54 格（6 行），**默认 `large`** |
| `<玩家>` | 在线玩家名 |
| `allplayer` | 保留关键字，代表 **公共箱子** |
| `[close]` | 取消待处理的删除 / 表达"关闭"语义 |
| `nsvc_admin` | 管理员标签，控制台和命令方块默认拥有管理员权限 |

> ⚠️ 因为 `allplayer` 是保留字，如果有玩家真的叫 `allplayer`，请改用 `allplayer(playername)` 这种写法（模组内置提示 `nsvc.usage.hint_allplayer_conflict`）。

---

## 四、新命令（推荐，0.9.3+ 引入）

新命令的写法是 **`/NSvc <动作> [参数]`**：不再需要把"目标"放在最前面，普通玩家用起来更直观。

### 4.1 创建

| 命令 | 说明 | 权限 |
|---|---|---|
| `/NSvc create <名称> [small\|large]` | 给自己创建私有箱子 | 任何人 |
| `/NSvc mcreate <名称> [small\|large]` | 同上，`create` 的别名 | 任何人 |
| `/NSvc pcreate <名称> [small\|large]` | 创建公共箱子 | 任何人 |
| `/NSvc padd <名称> [small\|large]` | 同上，`pcreate` 的别名 | 任何人 |
| `/NSvc name <名称> create [small\|large]` | 以 `name` 分支给自己创建 | 任何人 |
| `/NSvc players <玩家> create <名称> [small\|large]` | 为指定玩家创建私有箱子 | **管理员** |

```mcfunction
/NSvc create daily_kit large
/NSvc pcreate spawn_pool small
/NSvc players Steve create SteveVault large
```

### 4.2 打开

| 命令 | 说明 |
|---|---|
| `/NSvc open <名称>` | 打开任意有权限的箱子 |
| `/NSvc popen <名称>` | 只打开**公共**箱子，传私有箱会报"不是公共箱子" |
| `/NSvc name <名称> open` | `name` 分支写法 |
| `/NSvc players <玩家> <箱子> open` | **管理员**：打开指定玩家的私有箱子 |

> 非管理员只能打开：公共箱子，或属于自己的私有箱子。

### 4.3 删除

| 命令 | 说明 |
|---|---|
| `/NSvc delete <名称> [close]` | 删除箱子；带 `close` 表示**取消**待删除 |
| `/NSvc remove <名称> [close]` | `delete` 的别名 |
| `/NSvc name <名称> delete [close]` | `name` 分支写法 |
| `/NSvc pdelete <名称> [close]` | 删除公共箱子，只有公共箱能用 |
| `/NSvc premove <名称> [close]` | `pdelete` 的别名 |
| `/NSvc players <玩家> <箱子> delete [close]` | **管理员**：删除指定玩家的箱子 |

**删除规则：**

- **管理员**：直接删掉，无等待期。
- **公共箱子（非管理员）**：第一次执行进入 **3 游戏日**待删状态；期间执行 `delete <名称> close` 可取消；到期后由服务器自动删除。
- **私有箱子（本人）**：第一次执行需要二次确认；**1 分钟（1200 tick）内**再输入一次相同命令才真正删除，超时自动取消。

```mcfunction
/NSvc delete my_storage          ← 首次：要求确认
/NSvc delete my_storage          ← 1 分钟内再次执行：真正删除

/NSvc pdelete community_farm     ← 公共箱进入 3 天待删
/NSvc pdelete community_farm close ← 取消待删
```

### 4.4 列出

| 命令 | 说明 |
|---|---|
| `/NSvc list` | 列出**所有**箱子（管理员会额外显示拥有者） |
| `/NSvc list <玩家>` | 列出某玩家的私有箱子 |
| `/NSvc mlist` | 列出自己的箱子 |
| `/NSvc plist` | 列出所有公共箱子 |
| `/NSvc players <玩家> list` | 列出某玩家的箱子（与 `list <玩家>` 等价） |

### 4.5 转移所有权

| 命令 | 说明 |
|---|---|
| `/NSvc transfer <箱子> <目标玩家>` | 把自己拥有的箱子转给别人 |
| `/NSvc name <箱子> transfer <目标玩家>` | 同上，`name` 分支写法 |
| `/NSvc players <玩家> <箱子> transfer <目标玩家>` | **管理员**：转移指定玩家名下的箱子 |

- 转移后箱子归属新玩家，且**自动变为私有**。
- 公共箱子无法转移；不能转给本来就是拥有者的人；目标玩家必须在线。

```mcfunction
/NSvc transfer my_storage Alex
/NSvc players Steve SteveVault Alex
```

> 注：`players` 分支的源码结构为 `players <player> <chest> transfer <target>`，箱子名在目标玩家之后、目标玩家之前。

### 4.6 维护

| 命令 | 说明 |
|---|---|
| `/NSvc save` | 立即保存全部箱子数据（**管理员**） |

### 4.7 帮助

帮助命令是**隐藏入口**：Tab 补全里看不到，但输入正确就能用。

| 命令（任选等价写法） | 显示内容 |
|---|---|
| `/NSvc help` · `-help` · `--help` · `h` | 新命令 + 旧命令 |
| `/NSvc newhelp` · `-newhelp` · `--newhelp` · `nhelp` · `-nhelp` · `--nhelp` | 只显示新命令 |
| `/NSvc oldhelp` · `-oldhelp` · `--oldhelp` · `ohelp` · `-ohelp` · `--ohelp` | 只显示旧命令 |

> 💡 帮助里的命令部分带**下划线**，**点击即可填入聊天框**（0.9.3 新增的"提示可点击"功能）。

---

## 五、旧命令（0.9.3 之前的写法，仍然完全可用）

旧命令的写法是 **`/NSvc <目标> <动作> [参数]`**：把"目标"放在最前面。

`<目标>` 的含义：

- `allplayer` → 公共箱子
- `<玩家名>` → 该玩家的私有箱子

| 旧命令 | 说明 |
|---|---|
| `/NSvc <目标> create <名称> [small\|large]` | 创建箱子 |
| `/NSvc <目标> open <名称>` | 打开箱子 |
| `/NSvc <目标> delete <名称> [close]` | 删除箱子（`close` 取消待删） |
| `/NSvc <目标> remove <名称> [close]` | `delete` 的别名 |
| `/NSvc <目标> list` | 列出该目标下的箱子 |

```mcfunction
/NSvc allplayer create PublicStorage large
/NSvc allplayer open PublicStorage
/NSvc Steve create StevePrivate small
/NSvc Steve list
/NSvc allplayer delete PublicStorage
/NSvc allplayer delete PublicStorage close
```

**行为要点：**

- 旧命令同样支持简写：`/NSvc <玩家> open|create|delete|remove <箱子>` 等价于 `players` 分支。
- 非管理员对别人的玩家名执行操作会报"你不能为其他玩家创建/访问"。
- 删除公共箱同样走 3 天等待期，取消方式也是 `delete <名称> close`（提示语中给出的命令为 `/NSvc allplayer delete <名称> close`）。

---

## 六、新旧命令对照表

| 操作 | 旧命令 | 新命令 |
|---|---|---|
| 给自己建箱 | `/NSvc <玩家> create <名称> [size]` | `/NSvc create <名称> [size]` 或 `/NSvc mcreate` |
| 建公共箱 | `/NSvc allplayer create <名称> [size]` | `/NSvc pcreate <名称> [size]` 或 `/NSvc padd` |
| 给他人建箱（管理员） | `/NSvc <玩家> create <名称> [size]` | `/NSvc players <玩家> create <名称> [size]` |
| 打开箱子 | `/NSvc <目标> open <名称>` | `/NSvc open <名称>` |
| 打开公共箱 | `/NSvc allplayer open <名称>` | `/NSvc popen <名称>` |
| 打开他人私箱（管理员） | `/NSvc <玩家> open <名称>` | `/NSvc players <玩家> <箱子> open` |
| 删除箱子 | `/NSvc <目标> delete/remove <名称> [close]` | `/NSvc delete|remove <名称> [close]` |
| 删除公共箱 | `/NSvc allplayer delete <名称> [close]` | `/NSvc pdelete|premove <名称> [close]` |
| 删除他人箱子（管理员） | `/NSvc <玩家> delete <名称> [close]` | `/NSvc players <玩家> <箱子> delete [close]` |
| 列出某目标箱子 | `/NSvc <目标> list` | `/NSvc list <玩家>` / `/NSvc plist` / `/NSvc mlist` |
| 列出全部箱子 | —（旧命令无此能力） | `/NSvc list` |
| 转移所有权 | —（旧命令无此能力） | `/NSvc transfer <箱子> <目标>` |
| 手动保存 | —（旧命令无此能力） | `/NSvc save`（管理员） |

> 一句话总结：**旧命令一个都没废，只是新命令更好用，并且多出了"列出全部箱子""转移所有权""手动保存"这三类能力。**

---

## 七、权限与管理

模组**不使用权限插件配置**，管理员判定只有两条：

1. 玩家的 **scoreboard tag** 中含有 `nsvc_admin`；
2. 或者命令来源是**控制台 / 命令方块**（自动视为管理员）。

```mcfunction
# 在控制台或由现有管理员执行
tag Steve add nsvc_admin

# 撤销
tag Steve remove nsvc_admin
```

> 💡 控制台和命令方块始终拥有完整管理权限，不需要打标签。

---

## 八、数据与存档

- 文件路径：`<世界文件夹>/nsvc_virtualchests.dat`（NBT 压缩格式）。
- 自动创建，**随世界一起备份 / 迁移**，换服或回档都不会丢箱子。
- 保存时机：
  - 服务器正常停止时自动保存；
  - 打开箱子 / 转移所有权后，**30 秒**后自动保存（并广播"即将保存"提示）；
  - `/NSvc save` 手动立即保存（管理员）。
- 公共箱的 3 天倒计时、私有箱的 1 分钟确认窗口，都记录在这个文件里，重启服务器不会重置倒计时。

> ⚠️ 直接删掉该文件等于**清空所有虚拟箱子**，操作前请先备份。

---

## 九、常见问题

**Q：客户端要装模组吗？**
不用。这是纯服务端模组，原版客户端连进来就能看到正常的箱子 GUI。

**Q：箱子里存的东西会不会因为服务器崩了丢失？**
正常停止 / 自动保存 / 手动 `/NSvc save` 都会落盘。极端硬崩可能丢掉最后一次保存之后的改动，重要操作后可以手动执行一次 `/NSvc save`。

**Q：能建多少个箱子？**
没有硬性数量限制，但箱子名必须全局唯一。

**Q：删掉公共箱后原来的物品呢？**
等待期结束、箱子被真正删除后，**里面的物品一起消失**，不可恢复。取消删除用 `delete <名称> close`。

**Q：能改箱子大小吗？**
不行。`small` / `large` 在创建时确定，之后不能改，需要新的大小就重建一个箱子再搬东西。

**Q：为什么帮助里的命令点不了 / Tab 补全搜不到 help？**
帮助是隐藏入口，不参与 Tab 补全；命令部分需要**用鼠标点击**才会填入聊天框。

**Q：1.21.10 和 26.x 能用吗？**
按 0.9.3 预发布说明，**1.21.10 及 26.1+ 无法使用该版本模组**，请选对应版本的构建（作者在仓库中提供 `fabric1.21.11` 与 `fabric1.20.1` 两个分支）。

---

## 十、给整合包 / 服务器管理员的小抄

```mcfunction
# —— 开服初始化 ——
/tag <自己> add nsvc_admin
/NSvc pcreate global_storage large
/NSvc pcreate market_cache small

# —— 给新玩家发一个 27 格私人箱 ——
/NSvc players <新玩家> create <新玩家>_vault small

# —— 日常维护 ——
/NSvc list                 ← 查看全服所有箱子（管理员视角带拥有者）
/NSvc plist                ← 只看公共箱
/NSvc save                 ← 大改动后手动落盘
```

---

## 版权

原模组由 EarlyStage7717 团队开发，以 **Apache License 2.0** 发布。本 README 为第三方整理文档，用于说明命令用法，不改变原模组授权。
