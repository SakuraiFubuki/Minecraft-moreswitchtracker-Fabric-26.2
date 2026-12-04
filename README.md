# moreswitchtracker — Fabric 26.2

「更多开关追踪」1.2.8 从 **Fabric 26.3** 回溯移植到 **Fabric 26.2** 的工程。

## Build

```sh
# Windows
gradlew.bat build

# Linux / macOS
./gradlew build
```

产物：`build/libs/moreswitchtracker-fabric-26.2-1.2.8.jar`

## Install

把上面的 jar 放进 `mods/`。需要 Fabric Loader ≥ 0.20.0、Fabric API、Java 25。
ModMenu 是可选依赖（装了才会在模组列表里出现配置入口）。

## 版本钉选

| 项 | 值 | 说明 |
|---|---|---|
| Minecraft | 26.2 | `fabric.mod.json` 里写 `~26.2` |
| Fabric Loader | 0.20.1 | 原模组要求 `>=0.20.0` |
| Fabric API | 0.161.0+26.2 | 26.2 线 maven 上的最新版本 |
| fabric-loom | 1.17.19 | 1.18+ 要求 Gradle 自身跑在 Java 25 上，故留在 1.17 线 |
| ModMenu | 20.0.4 | compileOnly，可选 |

## Layout

- `src/main/java/com/heishandashu/tracker/` — 主入口 `TrackerMod` / `TrackerClient`，模块与网络层
- `src/main/java/com/heishandashu/moreswitches/` — 开关面板、HUD、光照与窗口等客户端功能
- `src/main/resources/fabric.mod.json` — 模组元数据（4 个 mixin 配置、3 个入口点）
- `src/main/resources/assets/{moreswitchtracker,tracker}/` — 语言文件、图标、提示音

移植过程、26.3→26.2 的 API 差异与验证记录见仓库根目录的 `PORT-REPORT.md`。

## Notes

- 26.x 线用原生 fabric-loom（无 `-remap`）与 `implementation` 依赖配置；26.1 起 Minecraft 不再混淆，无映射行、无 refmap。
- 26.3 把输入层从 GLFW 换成了 SDL、窗口层也换成 SDL、并引入了 `com.mojang.renderpearl` 渲染抽象；这些在 26.2 上都不存在，本移植已按 26.2 的 GLFW/blaze3d 接口改写（见 `PORT-REPORT.md`）。
