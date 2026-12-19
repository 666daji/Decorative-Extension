# TW's Decoration Extension（Forge）

![background](https://cdn.modrinth.com/data/2FGjgUh1/images/f2072922792ae0fa018f824514b78e7d27346e96_350.webp)

为 Minecraft 1.20.1 提供椅子、挂钩、野餐篮、鸡蛋盒、木架子与告示牌悬挂等装饰内容。本目录是 Forge 1.20.1 分支。

- Modrinth：<https://modrinth.com/mod/decoration-extension>
- 源码仓库：<https://github.com/Tenacious-Wonder/Decoration-Extension>
- 问题反馈：<https://github.com/Tenacious-Wonder/Decoration-Extension/issues>
- 变更记录：[CHANGELOG.md](CHANGELOG.md)

## 依赖

- Minecraft 1.20.1
- Minecraft Forge 47.x
- [TW's Decorative Food Forge](https://modrinth.com/mod/decorative-food) 1.20.1-2.0.1-forge 或兼容的更新版本
- TW Core Forge 1.20.1-1.0.5-forge 或兼容的更新版本
- Jade（可选提示集成）

## 构建

使用 JDK 17：

```bash
./gradlew build
```

Windows PowerShell：

```powershell
.\gradlew.bat build
```

ForgeGradle 会生成并 reobfuscate 主模组 JAR。默认输出名称为：

```text
build/libs/tw-decoration-extension-1.20.1-1.0.3-forge.jar
```

TW Core Forge 尚未发布到本构建使用的 Maven 仓库时，将对应 round11/正式版开发 JAR 放入 `libs/tw-core-forge-round11.jar`；发布构建应使用已发布的 TW Core Forge 依赖版本。不要把本地依赖 JAR 提交到仓库。

## 许可

本项目采用 MIT License，详见 [LICENSE](LICENSE)。
