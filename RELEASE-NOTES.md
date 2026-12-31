## 新内容

- 添加 `chunkReloadFixes` 区块重载修复总控规则；总控切换时联动后 10 条重载修复规则，加载 `carpet.conf` 时不触发联动，子规则可独立开关。
- 添加 `scheduledTickTimelineFix` 计划刻时间轴重载修复；保存方块与流体计划刻的绝对到期游戏刻，避免卸载期间倒计时冻结造成跨 tick 相位错位。

## 更改

- 移除 Carpet Org Addition 强制前置，不再要求安装其所需的 Fabric API。
- 全部规则新增 `CBTC` 分类，可在 `/carpet` 中按 `CBTC` 快速筛选。
