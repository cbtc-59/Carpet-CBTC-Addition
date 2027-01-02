# Carpet CBTC Addition

[![License](https://img.shields.io/github/license/cbtc-59/Carpet-CBTC-Addition)](LICENSE)
[![GitHub](https://img.shields.io/github/stars/cbtc-59/Carpet-CBTC-Addition?color=161616&label=GitHub&logo=github)](https://github.com/cbtc-59/Carpet-CBTC-Addition)
[![GitHub downloads](https://img.shields.io/github/downloads/cbtc-59/Carpet-CBTC-Addition/total?color=161616&label=GitHub%20downloads&logo=github)](https://github.com/cbtc-59/Carpet-CBTC-Addition/releases)

Carpet CBTC Addition 是一个面向 Minecraft 26.1.2 的 Carpet 扩展，提供假人重登地图
内存泄漏修复，以及区块卸载重载后的执行顺序与矿车瞬态状态恢复。

本扩展的 12 条规则安装后不会主动改变游戏行为：10 条重载修复子规则和假人修复
默认关闭，总控默认为 `custom`。重载修复规则恢复
区块重载前后的顺序、到期时刻或状态，不强制按坐标排序。

## 前置要求

| 名称 | 版本/要求 | 说明 |
| --- | --- | --- |
| Minecraft | 26.1.2 | 仅支持 Fabric 26.1.2 |
| Fabric Loader | >=0.18.4 | |
| Java | >=25 | |
| Carpet | 26.1 | 必须，测试版本为 `26.1+v260402` |

## 版本支持

| 游戏版本 | 状态 | 模组版本 |
| --- | --- | --- |
| 26.1.2 | 支持 | v1.2.0 |

## 下载

- [GitHub Releases](https://github.com/cbtc-59/Carpet-CBTC-Addition/releases)

## 安装

1. 为 Minecraft 26.1.2 安装 Fabric Loader（>=0.18.4）和 Java 25。
2. 安装 Carpet 26.1。
3. 从 [GitHub Releases](https://github.com/cbtc-59/Carpet-CBTC-Addition/releases) 下载模组
   jar，或使用本地构建产物，放入实例的 `mods/` 目录。
4. 启动游戏或服务端后，按需通过 `/carpet <规则名> true` 开启需要使用的规则；
   需要跨重启保留的设置使用 `/carpet setDefault <规则名> <值>` 或写入 `carpet.conf`。

## Carpet 规则

扩展共注册 12 条 Carpet 规则：10 条重载修复子规则和假人修复默认关闭，总控默认
`custom`。可在 `carpet.conf` 中配置，或使用 `/carpet <规则名> <值>` 临时开关；
使用 `/carpet setDefault <规则名> <值>` 可将设置写入 `carpet.conf` 并跨重启保留。
全部规则同时归入 `CBTC` 分类，可在 `/carpet` 的分类列表中快速筛选。

### 假人重登地图泄漏修复（默认关闭）

- `fakePlayerReloginMapLeakFix`（假人重登地图泄漏修复）：在 Carpet
  `EntityPlayerMPFake` 完成下线后，从所有已缓存的 `MapItemSavedData` 中移除该假人的
  `carriedByPlayers` 和 `carriedBy` 引用，修复假人高频重登后地图数据持续持有旧假人
  实例导致的内存泄漏。它不修改地图内容，也不改变假人在线期间的行为。

### 区块重载修复总控（默认 `custom`）

- `chunkReloadFixes`（区块重载修复总控，三态）：`true` 强制开启下方全部 10 条重载
  修复规则，`false` 强制关闭全部 10 条，`custom` 不联动、由各子规则独立配置。
  `true` 和 `false` 在运行中切换时立即生效，也会在打开世界时按总控值重新应用；
  `custom` 不改动子规则。`true`/`false` 模式下直接修改子规则会被拒绝，需要先切换到
  `custom`。总控默认值为 `custom`。

### 重载顺序与瞬态状态修复（默认关闭）

- `scheduledTickOrderFix`（计划刻顺序重载修复）：保存并恢复方块与流体计划刻的全局
  `subTickOrder`，维护维度级单调序号，并使重载后的新计划刻排在已恢复任务之后；
  适配 Lithium。用于刷石机、比较器、中继器和计划刻时钟等依赖同刻顺序的机器。
- `scheduledTickTimelineFix`（计划刻时间轴重载修复）：保存方块与流体计划刻的绝对
  到期游戏刻，区块卸载期间倒计时仍按真实游戏时间推进；重载后按原到期时刻恢复，
  避免因卸载冻结倒计时造成跨 tick 相位错位。
- `blockEntityTickOrderFix`（方块实体 tick 顺序重载修复）：保存并恢复漏斗、移动活塞
  等方块实体的全局 tick 顺序。用于普通漏斗链、矿车装卸器和方块实体顺序机器。
- `minecartItemTickOrderFix`（矿车与物品 tick 顺序重载修复）：保存并恢复矿车与物品
  实体的全局 tick 顺序。当前只跟踪 `AbstractMinecart` 及其子类和 `ItemEntity`，避免
  扩大到全部实体。
- `blockEventQueueFix`（方块事件队列重载修复）：保存方块事件队列及保存时的顺序。
  运行中区块卸载后事件本来会保留在内存；服务器重启时队列会直接丢失。开启后可在重启
  后按保存顺序恢复；运行中非 ticking 区块事件仍沿用原版的延后重排规则。
- `movingPistonProgressFix`（移动活塞进度重载修复）：修复移动活塞保存的是上一 tick
  进度而不是当前进度的问题，避免移动方块在区块重载后回退约半格。
- `entityQueryOrderFix`（实体查询顺序重载修复）：保存同一 chunk section 内实体的查询
  顺序，用于漏斗矿车、普通漏斗、活塞推动实体等依赖“查询实体列表顺序”的机器；安装
  Lithium 时同步实体分组缓存。
- `chunkTickOrderFix`（区块 tick 顺序重载修复）：保存区块进入 ticking 状态后的遍历
  顺序，避免重载后同一游戏刻内各区块随机刻的先后顺序变化。
- `gameEventListenerOrderFix`（游戏事件监听顺序重载修复）：恢复方块实体加载时的注册
  顺序，用于稳定幽匿传感器、校准传感器、幽匿尖啸体等游戏事件监听器的响应顺序。
- `minecartTransientStateFix`（矿车瞬态状态重载修复）：保存矿车的水面接触缓存、
  `onRails` 标记和旧矿车行为的 `targetDeltaMovement`，避免区块重载后首 tick 的运动
  状态被重置。该规则不保存 `NewMinecartBehavior` 的客户端插值缓存。

开启全部重载修复（仅本次运行）：

```text
/carpet chunkReloadFixes true
```

跨重启保留全开：

```text
/carpet setDefault chunkReloadFixes true
```

切到自定义模式后，可独立开关子规则：

```text
/carpet setDefault chunkReloadFixes custom
/carpet setDefault scheduledTickOrderFix true
/carpet setDefault scheduledTickTimelineFix false
```

假人修复示例：

```text
/carpet fakePlayerReloginMapLeakFix true
```

## 兼容性与测试

- 原有 9 条重载修复规则已在安装 Lithium 0.24.7 与不安装 Lithium 两种环境下分别验证通过。
- 新增的 `scheduledTickTimelineFix` 已完成编译、服务端加载和 NBT 写入验证，并在小刷石机场景实测通过；更复杂的机器场景仍需单独验证。
- `scheduledTickOrderFix` 和 `entityQueryOrderFix` 包含 Lithium 适配；不安装 Lithium
  时使用原版顺序逻辑。
- 测试环境还额外加载了 Carpet Org Addition、Carpet TIS Addition、Carpet AMS
  Addition、Spark 和 Minecraft Fabric MCP；这些不是运行前置模组。

## 注意事项与范围

- 重载修复规则恢复区块重载前后的执行顺序、到期时刻或瞬态状态，不强制按坐标排序；
  其中 `scheduledTickTimelineFix` 会按真实游戏时间保留已入队计划刻的绝对到期时刻。
- 开启重载修复规则后，原本依赖重载后顺序重置或瞬态状态清空的机器，会恢复为与重载
  前一致的行为；这类机器需要单独验证。
- 不修复跨区块不同时卸载、不同时加载的问题，该问题仍需额外的区域锚点功能。
- 矿车瞬态状态只覆盖水面接触、轨道标记和旧矿车行为的目标速度；不保存
  `NewMinecartBehavior` 的客户端插值缓存，也不覆盖其他实体的攻击冷却、受击无敌帧、
  上下骑冷却等临时状态。
- 本模组不依赖 Carpet Org Addition；如另行安装并需要处理 Fabric API 网络会话泄漏，
  可开启其 `fakePlayerSpawnMemoryLeakFix`。

## 构建

项目自带 Gradle Wrapper 9.2.1，Carpet 编译依赖固定为 Modrinth Maven 上的
`26.1+v260402`（版本 ID：`ygtmLbO3`）。首次构建需要联网下载 Gradle、
Minecraft/Fabric 构建依赖和 Carpet 编译依赖。

```powershell
.\gradlew.bat build
```

平时构建产物位于 `build/libs/`，当前文件名为
`carpet-cbtc-addition-mc26.1.2-v1.2.0.jar`。

发版构建需显式传入 `-Prelease` 和构建时间戳：

```powershell
.\gradlew.bat build -Prelease -PbuildTimestamp=YYMMDDHHmm
```

发版产物为 `build/libs/carpet-cbtc-addition-mc26.1.2-v1.2.0-YYMMDDHHmm.jar`。
在 macOS 或 Linux 上将 `.\gradlew.bat` 替换为 `./gradlew`。

`runClient` 使用的第三方测试模组统一从 `run/mods/` 加载，不再引用正式客户端的
`.minecraft/mods` 目录。`run/` 已被 `.gitignore` 忽略，因此 `run/mods/` 里的 jar 只
保存在本机，不会提交到仓库。不要把自己的 `carpet-cbtc-addition` jar 放进该目录；
本项目仍由 Loom 从源码编译加载。

当前 `run/mods/` 包含以下 9 个测试模组（Carpet Org Addition 仅用于兼容性测试，
不是运行前置），可按需替换为兼容版本：

```text
run/mods/
├── fabric-api-0.155.3+26.1.2.jar
├── fabric-carpet-26.1+v260402.jar
├── carpet-org-addition-mc26.1.x-v1.46.0-2610301237.jar
├── carpet-tis-addition-v1.83.3-mc26.1.2.jar
├── carpet-ams-addition-v26.4-beta.4-mc26.1.2.jar
├── lithium-fabric-0.24.7+mc26.1.2.jar
├── mixinextras-fabric-0.5.5.jar
├── spark-1.10.187-fabric.jar
└── minecraft-fabric-mcp-1.2.0+26.1.2.jar
```

## 许可证

本项目采用 [MIT License](LICENSE)。
