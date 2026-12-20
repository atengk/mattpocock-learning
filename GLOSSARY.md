# mattpocock-learning 统一领域词汇表

本文档统一全站教程中高频出现的 AI 工程化与架构设计术语中文译法，避免不同章节出现割裂表述或与上游 `mattpocock/skills`（`v1.3.2`）原版概念发生漂移。

## 工程工作流与协作术语

**高压追问 / 需求拷打 (Grilling)**:
编码或拍板前，由 Agent 沿设计树前沿（Frontier）逐轮追问模糊点与边界条件，直到全部分支达成共识的交互过程（对应 `/grill-me`、`/grill-with-docs`、`/grilling`）。
_Avoid_: 随便聊聊, 闲聊澄清

**曳光弹工单 (Tracer-bullet Ticket)**:
端到端贯通全层的最小垂直可验收交付切片，每个工单都可独立运行验证并声明前置阻塞依赖（对应 `/to-tickets`）。
_Avoid_: 水平分层任务, 碎片子任务

**统一领域语言 (Ubiquitous Language)**:
开发者与 AI Agent 共同遵守的项目词汇表（记录在 `GLOSSARY.md`），用于统一代码命名、规格描述与对话术语，降低沟通冗长与语义漂移。
_Avoid_: 自造黑话, 多义别名, CONTEXT.md（旧版命名）

**用户显式触发 vs 模型自动调用 (User-invoked vs Model-invoked)**:
`mattpocock/skills` 的核心分层轴：User-invoked 仅在用户主动输入斜杠命令时触发，负责编排阶段与流程；Model-invoked 可由用户显式调用或由 Agent 按上下文自动激活，承载可复用的工程纪律与共享词表。
_Avoid_: 混为一谈

**单向门 vs 双向门 (One-way Door vs Two-way Door)**:
`/pr` 合并风险评估维度：不可逆或高回滚成本的变更（如破坏性数据结构迁移、公开协议变更）为单向门；低成本随时可回滚的变更为双向门。
_Avoid_: 只写“风险低/风险高”不给可逆性判断

**聪明区 (Smart Zone)**:
约 150k tokens 内的上下文高效区间，是决定任务走“单会话直通”还是“多会话拆票”的分水岭。
_Avoid_: 上下文上限, 硬凑单窗口

**阶段边界 (Phase Boundary)**:
两个工程阶段交接时关于上下文去留的显式决策点，严格按 `Continue → /clear → /handoff → Subagent → /compact` 顺序择优（详见 `ask-matt/PHASE-BOUNDARIES.md`）。
_Avoid_: 随便开新对话, 逢步必 compact

**主干流与汇入匝道 (Main Flow & On-ramps)**:
`ask-matt` 确立的工程拓扑：主干流负责从想法到交付，`/triage`、`diagnosing-bugs`、`/wayfinder` 是分别从外部工单、复杂故障或高不确定性迷雾切入的汇入匝道。
_Avoid_: 大一统线性流水线

**决策票 (Decision Ticket)**:
`/wayfinder` 产出的探索性子工单，目标是在编码前收敛一个不确定问题，严禁标记为 `ready-for-agent` 或直接编写业务代码。
_Avoid_: 实施工单, 开发子任务

## 代码设计与测试架构术语（对齐 `/codebase-design`）

**深模块 (Deep Module)**:
通过极小、稳定的对外接口封装大量复杂实现与不变量的模块；深度衡量的是接口处的调用杠杆，而非单纯代码行数比例（对应 `/codebase-design`、`/improve-codebase-architecture`）。
_Avoid_: 肥大接口, 透传胶水层, 浅模块

**接缝 (Seam)**:
代码架构中模块对外接口所落位的位置——可以在不改动调用方的前提下替换行为或接入测试适配器，是测试与解耦的公共观察面（对应 `/codebase-design`、`/tdd`、`/implement`）。
_Avoid_: 边界, boundary（与 DDD 限界上下文重载）, 硬编码耦合点

**适配器 (Adapter)**:
位于某个接缝处、负责满足该模块接口契约的具体实现（例如生产用 `H2/JPA` 实现与测试用 `InMemory` 实现）；按“填补的槽位角色”而非内部体量定义。
_Avoid_: 随便称作工具类或服务层

**调用杠杆 (Leverage)**:
模块深度带给调用方与测试方的收益：学习极小接口即可换取大量可靠能力，一份实现回馈 N 个调用点与 M 个测试。
_Avoid_: 抽象层级高

**维护局部性 (Locality)**:
模块深度带给维护者的收益：变更、缺陷定位、领域知识与验证集中在单一模块内部，修复一处即全局生效，不向调用方扩散。
_Avoid_: 容易维护, 代码更整洁（过于空泛）
