# 0002. `sandbox/` 靶场隔离拓扑、嵌套领域文档与 `.scratch/` 放行约定

状态：accepted

为了既忠实还原上游 `mattpocock/skills`（`v1.3.2`）的本地工程体验，又防止读者在单个实验区动手改造时误伤其他实验或破坏默认构建绿灯，我们对 `sandbox/` 与仓库忽略规则确立以下边界决策：

1. **主仓库单上下文 + `sandbox/` 独立嵌套示范现场**：主仓库根目录保持单上下文（根目录 `GLOSSARY.md` 仅约束教程文档术语），不引入 `GLOSSARY-MAP.md`；`sandbox/` 作为独立演练示范工程，内部自带 `sandbox/GLOSSARY.md`、`sandbox/AGENTS.md` 与 `sandbox/docs/adr/`，用于向读者演示后端真实项目的领域文档与技能接入形态。
2. **四大实验包自治隔离**：`sandbox/` 下的 `order/`（深模块主干）、`coupon/`（TDD 练手区）、`buggy/`（高并发超核销排障区）、`legacy/`（浅模块上帝类重构区）故意设计为四个互相自治的独立业务包，仅共享无状态通用值对象（如 `Money`），严禁跨包共享可变业务状态或后续将其“合并复用”，以确保任意单一实验的改动都不会连带破坏默认 `mvn test` 100% 绿灯底线。
3. **`solutions/` 脱离编译路径**：所有实验参考实现统一存放在 `sandbox/solutions/`（位于 Maven `src/` 之外），避免与实验代码产生重复类名冲突，同时保持默认编译干净。
4. **取消 `.gitignore` 对 `.scratch/` 的忽略**：上游 `v1.3.2` 本地 Markdown 任务追踪器约定工单与探路地图存于 `.scratch/<feature>/`；本仓库放行 `.scratch/`（以承载 `sandbox/.scratch/` 的离线样板文件），避免教学样板被 Git 忽略而无法随仓库分发。

## 权衡与后果

- **被放弃的替代方案**：放弃了“将整个仓库升级为 `GLOSSARY-MAP.md` 多上下文”和“四个靶场包共享一套领域实体”的方案，因为后者虽减少少量样板代码，但会导致读者在 `legacy/` 重构或 `buggy/` 排障时意外破坏 `order/` 基准测试；放弃了“另造 `sandbox/docs/tickets/` 规避 `.gitignore`”的方案，以免与上游 `issue-tracker-local.md` 的真实路径脱节。
- **下游注意**：后续开发者与 AI Agent 严禁以“消除重复代码”为由强行合并 `sandbox/` 的四个实验包，也不要重新将 `.scratch/` 加回 `.gitignore`；同时 Agent 自身的一次性临时排查脚本仍须写入宿主会话隔离区，不得散落在仓库根目录 `.scratch/` 中。
