---
title: 27 技能全景导图与统一术语速查
order: 5
description: 使用原生 Markmap 交互导图一图掌握 mattpocock/skills v1.3.2 全部 27 个正式技能、按痛点选技能路由树、源码调用矩阵、in-progress/misc 边界表与全站统一中英术语对照卡。
---

# 27 技能全景导图与统一术语速查

本页是整本实战手册的**高频查表台**：当你记不清某个技能属于主干、匝道还是底层词表，或者想一秒定位某个术语的规范中文译法，直接回到这里即可（右上角工具栏支持放大、缩小与居中适配，点击任意分支圆点可折叠/展开）。

---

## 一、27 个正式技能全景交互导图（`v1.3.2`）

按上游 `/ask-matt` 官方心智分层组织全部 **27 个正式版技能**（`[User]` = 16 个仅用户触发的编排者，`[Model]` = 11 个可复用纪律与自动激活工具）：

```markmap
# mattpocock/skills v1.3.2（27 正式技能）
## 前置与总路由（2）
- `/setup-matt-pocock-skills` [User] · 仓库一次初始化
- `/ask-matt` [User] · 全局路由与阶段边界咨询
## 主干流 Idea → Ship（7）
- `/grill-with-docs` [User] · 仓库内需求拷打 + 沉淀词汇/ADR
- `/to-spec` [User] · 同窗综合规格 + 前置钉死 Seam
- `/to-tickets` [User] · 曳光弹垂直切片 + 原生阻塞边
- `/implement` [User] · 单票干净窗口受控实现
- `/implement-spec` [User] · 任务图前沿多 Worktree 并发编排
- `pr` [Model] · 视觉摘要 + 单/双向门风险评估
- `/retro` [User] · 清窗前环境复盘与反向瘦身
## 三条汇入匝道 On-ramps（3）
- `/wayfinder` [User] · 超单会话迷雾大项目决策地图
- `/triage` [User] · 外来 Issue / 外部 PR 状态机分流
- `diagnosing-bugs` [Model] · 6 阶段强门禁排障闭环
## 周期养护与质量纪律（3）
- `/improve-codebase-architecture` [User] · YAGNI 热点浅模块巡检（不改代码）
- `tdd` [Model] · 公共接缝红→绿循环（无 Refactor 阶段）
- `code-review` [Model] · 双轴并行评审（Standards + Spec + Fowler 12）
## 底层双词汇层 Underneath（2）
- `domain-modeling` [Model] · 业务术语 GLOSSARY.md + 三门禁 ADR
- `codebase-design` [Model] · 深模块 / 接缝 / 适配器词表（严禁单独跑）
## 独立与情境工具 Standalone（10）
- 拷打与沟通（4）
  - `/grill-me` [User] · 无工作目录纯构思拷打
  - `grilling` [Model] · 设计树前沿追问底层原语
  - `/wait-what` [User] · 当场打断黑话重述对齐词表
  - `/to-questionnaire` [User] · 面向他人的异步发现问卷
- 验证与调研（2）
  - `prototype` [Model] · 抛弃式单 HTML 逻辑 / 多变体 UI 原型
  - `research` [Model] · 后台一手信源调研落盘
- 跨界与元能力（4）
  - `/handoff` [User] · 仅限 4 类跨界迁移的便携交接稿
  - `/teach` [User] · 独立目录多会话有状态学习
  - `wizard` [Model] · 遇人工控制台/密钥墙自动生成 Bash 向导
  - `writing-for-agents` [Model] · 上下文指针与 Agent 文档减脂
```

---

## 二、按工程痛点选技能交互路由树

遇到卡点不知喊谁？直接顺着当前痛点展开分支：

```markmap
# 按痛点 5 秒选对技能
## 痛点 1：需求模糊 / 聊不清
- 无代码仓库（商业决策/写文章）
  - `/grill-me`
- 在代码仓库内做新需求（单会话可聊完）
  - `/grill-with-docs`（顺带沉淀 GLOSSARY.md + ADR）
- 纸上谈兵聊不清交互或状态机
  - `/handoff` → 独立目录 `prototype` → 带回结论
- 答案卡在 PM / 客户 / 其他人脑子里
  - `/to-questionnaire`（同会话生成问卷）
- 大项目跨多天充满迷雾
  - `/wayfinder`（逐票消雾 → 清图后 `/to-spec #map`）
## 痛点 2：上下文撑爆 / 任务太大
- 单个聪明区（~150k）能写完
  - 同窗 `Continue` → `/implement`（跳过 Spec 与 Tickets）
- 跨多会话需人逐票把关
  - 同窗 `/to-spec` → `/to-tickets` → `/clear` → 逐票 `/implement`
- 跨多会话想并发推进整张任务图
  - `/clear` → `/implement-spec`（多 Worktree + 单集成支）
- 不确定该清窗还是压缩
  - `/ask-matt`（按 5 选 1 阶段边界树判定）
## 痛点 3：代码浅模块臃肿 / 测试脆弱
- 先找最该深化的热点模块（不改代码）
  - `/improve-codebase-architecture`（出离线 HTML 报告）
- 统一模块/接缝/杠杆术语或对比多套接口
  - `codebase-design`（含 Design It Twice）
- 按公共接缝红→绿写可靠测试
  - `tdd`
- 相对固定点做无偏见双轴评审
  - `code-review`（Standards + Spec）
## 痛点 4：Bug 难复现 / 性能退化
- 先造秒级必红闭环再定位根因
  - `diagnosing-bugs`（6 阶段强门禁）
- 修完防止同类坑再次发生
  - 清窗前同窗跑 `/retro`（升级环境与自动化检查）
## 痛点 5：外来工单堆积 / 沟通跑偏 / 人工墙
- 别人提的原始 Issue / 外部 PR
  - `/triage`（查重 + 复现 + Agent Brief）
- AI 开始造黑话听不懂
  - `/wait-what`（当场打断重述）
- 需查官方 API/规范一手文档
  - `research`（后台子代理不污染主窗）
- 撞上第三方控制台或密钥配置墙
  - `wizard`（生成本地盲输 Bash 向导）
- 发现知识盲区需系统补课
  - `/handoff` → 独立学习目录 `/teach`
```

---

## 三、27 个正式技能源码级调用关系图谱

理解这套体系最重要的一条架构不变量（来自上游 `.agents/invocation.md`）：**上层 16 个 User-invoked 编排者单向调用底层 11 个 Model-invoked 原语/纪律；任何技能都绝不可调用 User-invoked 技能**（全库唯一的 `Model → Model` 显式调用边是 `tdd → codebase-design`）。

<VpImage
  src="/diagrams/02-skills-invocation-matrix.png"
  alt="27 个正式版技能源码级调用依赖图谱（v1.3.2）"
  caption="27 技能源码级 Skill tool 调用依赖矩阵：8 个显式调用原语的编排者 + 8 个被显式调用的原语/纪律 + 8 个无下级调用的用户技能 + 3 个按语境自主激活的模型技能（8+8+8+3 = 27）。"
/>

### 27 技能分阶段直达索引

| 教程阶段 | 覆盖正式技能（合计 27 个） | 阶段入口 |
| :--- | :--- | :--- |
| **00 · 开箱上手与全局心智**（2） | [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills)、[`/ask-matt`](/00-quickstart/ask-matt) | [本阶段导览](/00-quickstart/) |
| **01 · 需求对齐与领域建模**（8） | [`/grill-me`](/01-align-and-model/grill-me)、[`grilling`](/01-align-and-model/grilling)、[`/grill-with-docs`](/01-align-and-model/grill-with-docs)、[`domain-modeling`](/01-align-and-model/domain-modeling)、[`/wait-what`](/01-align-and-model/wait-what)、[`/to-questionnaire`](/01-align-and-model/to-questionnaire)、[`research`](/01-align-and-model/research)、[`prototype`](/01-align-and-model/prototype) | [01 阶段导览](/01-align-and-model/) |
| **02 · 规格拆解与任务规划**（4） | [`/to-spec`](/02-plan-and-slice/to-spec)、[`/to-tickets`](/02-plan-and-slice/to-tickets)、[`/wayfinder`](/02-plan-and-slice/wayfinder)、[`/triage`](/02-plan-and-slice/triage) | [02 阶段导览](/02-plan-and-slice/) |
| **03 · 编码实现与闭环排障**（4） | [`/implement`](/03-build-and-debug/implement)、[`/implement-spec`](/03-build-and-debug/implement-spec)、[`tdd`](/03-build-and-debug/tdd)、[`diagnosing-bugs`](/03-build-and-debug/diagnosing-bugs) | [03 阶段导览](/03-build-and-debug/) |
| **04 · 评审重构与架构演进**（5） | [`code-review`](/04-review-and-evolve/code-review)、[`codebase-design`](/04-review-and-evolve/codebase-design)、[`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture)、[`pr`](/04-review-and-evolve/pr)、[`/retro`](/04-review-and-evolve/retro) | [04 阶段导览](/04-review-and-evolve/) |
| **05 · 跨会话协作与元技能**（4） | [`/handoff`](/05-collab-and-meta/handoff)、[`/teach`](/05-collab-and-meta/teach)、[`writing-for-agents`](/05-collab-and-meta/writing-for-agents)、[`wizard`](/05-collab-and-meta/wizard) | [05 阶段导览](/05-collab-and-meta/) |
| **06 · 真实项目多技能实战剧本** | [剧本 1 直通](/06-capstone-lab/playbook-01-single-session-main-flow) · [剧本 2 跨窗/并发](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 3 排障](/06-capstone-lab/playbook-03-hard-bug-closed-loop) · [剧本 4 重构](/06-capstone-lab/playbook-04-legacy-architecture-evolution) · [剧本 5 探路](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) · [剧本 6 分流与锦囊](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) | [06 组合剧本](/06-capstone-lab/) |

---

## 四、非正式目录边界速查表（`in-progress` / `misc` / `deprecated`）

上游 `mattpocock/skills` `v1.3.2` 仓库中还包含未进入正式托管插件的实验与备用目录。**本手册刻意不为这些未定型技能撰写独立长篇页**，仅在此保留一张精简边界表，便于你辨识与按需尝鲜：

| 上游目录 | 技能名称（`v1.3.2`） | 定位简述 | 边界与安装说明 |
| :--- | :--- | :--- | :--- |
| `in-progress/`（7） | `chief-of-staff` | 单会话长周期目标总协调器（子代理 + Wiki 记忆） | Beta 实验品，**不在托管插件中**；随时可能改名或移除 |
| `in-progress/` | `claude-handoff` | 面向 `claude --bg` 后台代理的即时交接 | 同上 |
| `in-progress/` | `loop-me` | 多会话有状态拷打生成可执行工作流规格 | 同上 |
| `in-progress/` | `setup-ts-deep-modules` | 为 TypeScript 仓库配置 `dependency-cruiser` 深模块边界 | 同上 |
| `in-progress/` | `writing-beats` | 按叙事节拍逐段推进文章写作 | 同上 |
| `in-progress/` | `writing-fragments` | 拷打挖掘碎片素材写入文章原石文档 | 同上 |
| `in-progress/` | `writing-shape` | 将碎片素材逐段塑形为完整文章 | 同上 |
| `misc/`（4） | `git-guardrails-claude-code` | 配置 Claude Code Hooks 拦截高危 Git 命令 | 作者个人备用小工具，**不随插件默认安装** |
| `misc/` | `migrate-to-shoehorn` | 将测试中的 `as` 类型断言迁移至 `@total-typescript/shoehorn` | 同上 |
| `misc/` | `scaffold-exercises` | 生成教学练习目录结构与题解脚手架 | 同上 |
| `misc/` | `setup-pre-commit` | 配置 Husky + lint-staged + Prettier 预提交钩子 | 同上 |
| `deprecated/`（0） | *（当前为空）* | 退役技能直接删除并在 changeset 记录替代项 | 无需安装 |

> 若确需单独试用上述某一项，请执行单技能按需安装命令，避免污染全量正式技能环境：
> ```bash
> npx skills@latest add mattpocock/skills --skill=<name>
> ```

---

## 五、全站统一中英术语对照卡

本手册与 `sandbox/` 靶场严格遵守仓库根 `GLOSSARY.md` 与嵌套靶场 `sandbox/GLOSSARY.md` 定义的统一领域语言（Ubiquitous Language）。阅读后续章节或向 AI 提问时，请优先使用下表规范译名：

### 5.1 工程工作流与协作术语

| 规范中文（英文原文） | 精确定义 | 严禁混用 / 避免说法 |
| :--- | :--- | :--- |
| **高压追问 / 需求拷打（Grilling）** | 编码前由 Agent 沿设计树前沿逐轮追问模糊点与边界条件，直到全部分支收敛 | 随便聊聊、闲聊澄清 |
| **曳光弹工单（Tracer-bullet Ticket）** | 端到端贯通全层的最小垂直可验收交付切片，独立可测且声明原生阻塞边 | 水平分层任务、碎片子任务 |
| **统一领域语言（Ubiquitous Language）** | 人机共用的项目词汇表（落盘于 `GLOSSARY.md`），统一代码命名与对话术语 | 自造黑话、旧称 `CONTEXT.md` |
| **聪明区（Smart Zone）** | 约 **~150k tokens** 内的模型高效推理区间，决定任务走单会话还是跨会话拆票 | 上下文极限、硬撑单窗口 |
| **阶段边界（Phase Boundary）** | 两个阶段交接时的上下文去留决策点，严格按 `Continue → /clear → /handoff → Subagent → /compact` 择优 | 随便开新对话、逢步必 compact |
| **主干流与汇入匝道（Main Flow & On-ramps）** | 1 条主干交付流 + 3 条起点匝道（`/wayfinder`、`/triage`、`diagnosing-bugs`） | 大一统线性瀑布 |
| **决策票（Decision Ticket）** | `/wayfinder` 产出的探索性子工单，只产出决策，严禁打 `ready-for-agent` 或写业务代码 | 实施工单、开发子任务 |
| **单向门 vs 双向门（One-way / Two-way Door）** | `pr` 合并风险可逆性分级：高回滚成本不可逆变更为单向门，可快速回滚为双向门 | 笼统写“高风险/低风险” |
| **用户显式触发 vs 模型自动调用** | User-invoked（16 个，编排控制流）vs Model-invoked（11 个，复用纪律与词表） | 混为一谈 |

### 5.2 代码设计与测试架构术语（对齐 `codebase-design`）

| 规范中文（英文原文） | 精确定义 | 严禁混用 / 避免说法 |
| :--- | :--- | :--- |
| **深模块（Deep Module）** | 极小、稳定的公共接口背后封装大量复杂实现与不变量（深度 = 调用杠杆，而非代码行数比） | 肥大接口、浅模块、透传胶水层 |
| **接缝（Seam）** | **模块对外接口所落位的观察与可替换位置**，测试与解耦的公共表面（如 `OrderStore`、`CouponPricingSeam`） | **边界 / boundary**（严禁与 DDD 限界上下文重载！） |
| **适配器（Adapter）** | 落位在某个接缝处、满足该接口契约的具体实现（如 `InMemoryOrderStore` 与 `JpaOrderStore`） | 随便称作工具类或服务层 |
| **调用杠杆（Leverage）** | 深模块带给调用方与测试方的收益：学极小接口换取大量可靠能力 | 抽象层级高 |
| **维护局部性（Locality）** | 深模块带给维护者的收益：变更、缺陷定位与验证集中在单模块内，一处修复全局生效 | 容易维护、代码更整洁 |

### 5.3 `sandbox/` 电商实战靶场领域术语

| 规范中文（英文原文） | 精确定义 | 避免说法 |
| :--- | :--- | :--- |
| **履约订单（FulfillmentOrder）** | 正向状态严格按 `CREATED → PAID → ALLOCATED → SHIPPED → COMPLETED` 流转的交易聚合 | 普通单据、购物车 |
| **支付前撤单（Cancel Before Payment）** | 订单在 `CREATED` 态终止进入 `CANCELLED`，同步释放已锁定的用户券实例 | 笼统称“取消订单”、退款 |
| **支付后全额退款（Full Refund）** | `PAID` / `ALLOCATED` / `SHIPPED` 态触发的逆向全额退回，进入 `REFUNDED` 终态 | 撤单、部分退货 |
| **优惠券模板（CouponTemplate）** | 运营定义的优惠规则资产（平台满减券或店铺直减券、门槛、面额、有效时间窗） | 泛称“优惠券” |
| **用户券实例（UserCoupon）** | 发放到特定买家账户下的单张归属凭证（`AVAILABLE → LOCKED → REDEEMED / EXPIRED`） | 与模板混淆、折扣码 |
| **核销记录（Redemption）** | 用户券实例被订单成功核销的不可变审计凭证，一张用户券实例至多产生 1 条 | 核销日志、扣减标记 |
| **优惠叠加规则（Stacking Rule）** | 单笔订单最多叠加 1 张平台满减券 + 1 张店铺直减券，同类型严禁叠加 | 任意叠加 |
| **零元兜底（Zero-Floor Protection）** | 优惠总额超过订单原价时实付固定归零（`0.00`），总优惠截顶不超过原价 | 负金额截断 |

---

恭喜！你已经完整建立了 `mattpocock/skills` `v1.3.2` 的安装基线、初始化机制、全局路由拓扑与统一术语词表。下一步可直接进入 [01 · 需求对齐与领域建模](/01-align-and-model/) 或先浏览 [06 · 真实项目多技能实战剧本](/06-capstone-lab/) 选定你想跟练的真实场景。
