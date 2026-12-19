## 1.20.1-1.0.3-forge

本版本将 Fabric 1.20.1-1.0.3 的主要内容移植到 Forge 1.20.1：木架子与鸡蛋盒加入装饰物品收纳，告示牌支持悬挂物品，并将可放置内容与客户端模型/渲染变换接入 TW Core 配置。

**新增内容**

- 木架子：可放置装饰物品，支持对应物品栏、方块实体、渲染、配方与战利品表。
- 鸡蛋盒：收纳鸡蛋，并显示盒内数量。
- 告示牌悬挂：告示牌正反面可分别悬挂物品，服务端通过 Forge 网络通道同步。
- 挂钩、横杆钩、野餐篮、告示牌、鸡蛋盒与木架子的可放物品列表接入 TW Core 配置。
- 鸡蛋盒、挂钩、横杆钩和告示牌的客户端渲染变换可配置。

**依赖**

- Minecraft 1.20.1
- Minecraft Forge 47.x（本分支构建基准为 47.4.16）
- TW's Decorative Food Forge 1.20.1-2.0.1-forge 或更高兼容版本
- TW Core Forge 1.20.1-1.0.5-forge 或更高兼容版本
- Jade（用于野餐篮提示；未安装时不影响核心方块功能）

**Forge 说明**

- 发布文件为 Forge reobfuscated 主 JAR；`-sources.jar` 仅作为构建附件，不上传为游戏模组文件。
- Forge 配置通过 TW Core Forge API 注册；Fabric API 不属于 Forge 依赖。

---

<!-- 发布工作流提取第一个版本标题至分隔线之前的内容作为 Release changelog。
新增版本请置顶，标题必须与 gradle.properties 的 mod_version 完全一致。 -->
