---
title: /to-spec · 同窗综合规格与前置接缝
order: 2
description: 在不打断规划窗口的前提下无追问综合全部决策，前置钉死最少、最高层级的测试接缝（Seam），并支持从 /wayfinder 地图坍缩生成跨会话规格。
---

# `/to-spec` · 同窗综合规格与前置接缝

当需求已经通过 [`/grill-with-docs`](/01-align-and-model/grill-with-docs) 聊透（或经 [`/wayfinder`](/02-plan-and-slice/wayfinder) 清空决策地图），且接下来的编码将**跨越多个上下文窗口**时，就需要 `/to-spec` 将对话中活生生的一手决策无损凝固为持久化规格——同时干成一件决定后续 TDD 与 Code Review 质量的关键大事：**在动手写任何工单或代码前，先向人类拍板最少、最高层级的测试接缝（Seam）**。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 主干流多会话规格综合器（Main Flow Synthesizer）· **User-invoked**（`disable-model-invocation: true`） |
| **源码调用关系** | **显式调用谁**：无（**硬依赖** [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills) 生成的 `docs/agents/issue-tracker.md` 与 `triage-labels.md`；被动消费 `GLOSSARY.md` 与 `docs/adr/`）<br>**被谁调用**：无（仅由人类在主干规划流或 `/wayfinder` 清图后显式触发） |
| **阶段边界守则** | **严禁在 `/grill-with-docs` 与 `/to-spec` 之间 `/clear`！**<br>① 与上游：保持同窗 **`Continue`** 无损吸收一手决策；<br>② 与下游：落盘规格后**依然不要 `/clear`**，立刻同窗 **`Continue`** 运行 [`/to-tickets`](/02-plan-and-slice/to-tickets)（避免巨型 Spec 从远程追踪器回读时被截断）；若此时逼近 ~150k 聪明区，才在边界定向 `/compact` |
| **触发指令** | 同窗直接输入 `/to-spec`；从探路地图坍缩时输入 `/to-spec #<map-id>`（或本地地图路径） |
| **核心产物** | 写入配置追踪器的 7 段标准化 Spec（GitHub Issue 或 `.scratch/{feature-slug}/spec.md`），自动打上 `ready-for-agent` 标签 |
| **上游 `v1.3.2` 源码** | [`skills/engineering/to-spec/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/to-spec/SKILL.md) |
| **所属组合剧本** | [剧本 2 · 跨会话主干流](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 4 · 架构重构流](/06-capstone-lab/playbook-04-legacy-architecture-evolution) · [剧本 5 · 探路清图汇入](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) |

---

## 2. 一图看懂流程：无追问综合 + 前置确认测试接缝

`/to-spec` 源码只有 3 步，却立下了 4 条极其刚性的工程护栏：

1. **绝不重走追问（Do NOT interview the user）**：规划问题早在拷打阶段就敲定了，本技能只做无损综合；
2. **先核验接缝再写文档（Seam-first checkpoint）**：优先复用现有接缝、取最高层公开入口、数量越少越好（**理想数量为 1 个**），且在发布前必须停下来让你确认接缝方案；
3. **拒绝易过期的代码路径与片段**：`Implementation Decisions` 严禁堆砌具体文件路径和代码片段——**唯一例外**是 [`prototype`](/01-align-and-model/prototype) 产出的精简状态机/类型定义（可破例内联并注明来自原型）；
4. **两条合法输入车道**：要么吃同窗 `/grill-with-docs` 的一手对话，要么吃 [`/wayfinder`](/02-plan-and-slice/wayfinder) 清空后的决策地图坍缩。

```mermaid
flowchart TB
    In1["入口 A：同窗 /grill-with-docs 达成共识<br/>（保持 Continue 绝不 /clear）"] --> Run["人类输入 /to-spec（或 /to-spec #{map}）"]
    In2["入口 B：/wayfinder 地图清空全部决策票<br/>（坍缩各关闭决策票与原型指针）"] --> Run
    Run --> CheckTracker{"已配置 issue-tracker<br/>与 triage-labels?"}
    CheckTracker -- "否" --> AskSetup["暂停并提示先运行<br/>/setup-matt-pocock-skills"]
    CheckTracker -- "是" --> Explore["1. 核对代码库现状 + 遵循 GLOSSARY.md 与 ADR<br/>（绝不再次拷打业务问题）"]
    Explore --> Seam["2. 勾画测试接缝（Test Seams）：<br/>• 优先复用既有接缝，取最高层公共入口<br/>• 越少越好（理想数量 = 1）<br/>• 暂停请人类确认接缝是否符合预期"]
    Seam --> Publish["3. 按 7 段模板发布至追踪器并标 ready-for-agent：<br/>Problem / Solution / User Stories / Implementation Decisions<br/>Testing Decisions / Out of Scope / Further Notes"]
    Publish --> Next["同窗 Continue（不 /clear）→ 直接执行 /to-tickets"]
```

---

## 3. 沙盒实战剧本：为 `sandbox/coupon` 前置钉死唯一接缝 `CouponPricingSeam`

下面还原在 `sandbox/` 本地 Markdown 追踪器模式下，刚在同窗口用 `/grill-with-docs` 敲定“优惠券叠加计价与零元兜底”全部规则后，直接同窗运行 `/to-spec` 生成真实样板 `sandbox/.scratch/coupon-stacking/spec.md` 的完整过程。

<AgentReplay
  title="同窗无追问综合 + 确认唯一公共测试接缝 CouponPricingSeam 实录"
  skill="/to-spec"
  badge="sandbox/.scratch/coupon-stacking/spec.md"
  caption="核心看点：Agent 没有回头重复问任何业务细节，只精准停在“测试接缝确认”这一道关口，把后续 TDD 与 Code Review 的测试表面提前锁死。"
>

<ReplayTurn role="user" meta="Round 1 · 紧接 /grill-with-docs 同窗 Continue">

/to-spec 优惠券叠加计价与零元兜底保护

</ReplayTurn>

<ReplayTurn role="tool" summary="读取 sandbox/docs/agents/issue-tracker.md、sandbox/GLOSSARY.md 与 sandbox/coupon/ 现状" meta="只读核验">

```text
- 追踪器模式：本地 Markdown（.scratch/{feature-slug}/spec.md）
- 规范术语：优惠券模板（CouponTemplate）、用户券实例（UserCoupon）、优惠叠加规则（Stacking Rule）、零元兜底（Zero-Floor Protection）
- 架构约束（ADR-0002）：coupon 包与 order / buggy / legacy 严格自治，仅共享不可变 Money 值对象
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 唯一检查点：确认测试接缝（Seam）">

我已综合刚才对话中的全部规则，无需再追问业务细节。在正式写出规格前，请你确认**测试接缝方案**：

- **拟定唯一公共测试接缝（数量 = 1）**：`CouponPricingSeam`（位于 `coupon` 自治包顶层公共入口），接收买家标识、订单原价、待选 `UserCoupon` 列表与注入的评估时刻，返回包含原价、总优惠与零元兜底实付金额的不可变结果；
- **为什么只定这 1 个接缝**：门槛校验、归属与有效期拦截、1 平台 + 1 店铺叠加规则与零元兜底全部收敛在该单一高层接缝后，后续 4 个垂直切片 TDD 测试只需针对这一个公共接口做黑盒行为断言，无需为内部私有校验器拆分琐碎接缝，也完全符合 `ADR-0002` 四包自治约束。

请问这个单接缝方案是否符合预期？确认后我将直接把完整规格发布至 `sandbox/.scratch/coupon-stacking/spec.md`。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

确认，就用唯一公共接缝 CouponPricingSeam。

</ReplayTurn>

<ReplayTurn role="tool" summary="写入 7 段标准化规格至 sandbox/.scratch/coupon-stacking/spec.md（省略易过期文件路径与代码片段）" meta="发布至追踪器">

```markdown
# [Spec] 优惠券叠加计价与零元兜底保护

**Status:** ready-for-agent

## Problem Statement
买家在结算履约订单时，希望按明确规则使用已领取的平台满减券与店铺直减券；若未在单一公共接缝内收口叠加校验与零元兜底逻辑，极易出现过期券被误核销、同类型优惠券违规叠加或最终实付金额跌破零元的资损缺陷。

## Solution
在 `coupon` 自治实验包中建立单一深模块公共计价接缝 `CouponPricingSeam`...

## User Stories
1. 作为买家，我希望订单原价达到单张满减券门槛时正确扣减面额...
2. 作为平台风控，我希望过期、已锁定/已核销或不属于当前买家的用户券实例在计价入口被立即拦截...
3. 作为买家，我希望一笔订单最多同时叠加 1 张平台满减券与 1 张店铺直减券...
4. 作为财务与结算系统，我希望当优惠券面额总和超过订单原价时实付金额固定归零（`0.00`）绝不为负...

## Implementation Decisions
- 严格区分 `CouponTemplate` 规则与 `UserCoupon` 状态归属，所有金额统一使用精确值对象 `Money`...
- 单一公共接缝 `CouponPricingSeam` 返回不可变计价结果（不写具体文件路径或易过期代码片段）...

## Testing Decisions
- **唯一公共测试接缝**：仅通过 `CouponPricingSeam` 公共方法断言外部行为...
- **垂直切片节奏**：按 4 个独立工单逐片以红→绿循环实现，通过 `@Tag("lab-tdd")` 隔离。

## Out of Scope
- 本规格不涵盖优惠券领取发放流程与高并发核销锁竞争（归属 `buggy` 自治包）。
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · 交付规格并提醒同窗衔接">

规格已落盘至 `sandbox/.scratch/coupon-stacking/spec.md` 并标记 `ready-for-agent`。

> **下一步阶段边界动作**：此刻**不要执行 `/clear`**，请直接在当前窗口输入 `/to-tickets`，趁着全部原始推演与完整规格还在聪明区内一气呵成拆出 4 张垂直切片工单。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

本仓库同时提供**本地 `.scratch` 规格**与**真实 GitHub 父 Spec Issue** 两份一模一样按 `/to-spec` 规范产出的活标本，直接用命令对照查验：

```bash
# 1. 观摩本地 Markdown 追踪器产出的完整规格样板
cat sandbox/.scratch/coupon-stacking/spec.md

# 2. 观摩本仓库真实的 GitHub 父 Spec Issue #1（体验远程追踪器下的 Spec 形态）
gh issue view 1 --repo atengk/mattpocock-learning
```

**自检验收要点**：
- 对照两份 Spec，核实是否完整包含 `Problem Statement`、`Solution`、`User Stories`、`Implementation Decisions`、`Testing Decisions`、`Out of Scope` 核心结构；
- 检查 `Testing Decisions` 是否清晰指明了极少数高层公共测试接缝（如 `sandbox` 的单一 `CouponPricingSeam`，以及主仓库的 3 个顶层验收接缝），且没有把具体行号和内部私有方法塞进 `Implementation Decisions`；
- 在你自己的仓库练习一次：先跑短轮 `/grill-with-docs`，达成共识后**不清空窗口**直接跑 `/to-spec`，确认 Agent 是否先问接缝再落盘。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **单会话能写完的小改动也硬套 `/to-spec`**
   - 后果：Spec 的唯一存在意义是“当前上下文窗口即将关闭，需要把决策留给后续清窗后的会话”。单会话小活强写 Spec 只会白白引入一次二手摘要失真。
   - 正解：预估单会话能写完直接同窗 `Continue` 进 [03 阶段 `/implement`](/03-build-and-debug/)。
2. **忽视 `ready-for-agent` 标签在自动化队列中的误触发风险（官方公开摩擦点）**
   - 症状：`/to-spec` 默认给父 Spec Issue 打 `ready-for-agent`；如果你仓库挂了无人值守 AFK 机器人自动领走带该标签的工单，机器人可能把还没拆票的整份巨型 Spec 抢去硬写！
   - 正解：紧接着同窗跑 `/to-tickets` 拆出子工单；若仓库接入了自动领票轮询，可等拆票后再在父 Spec 上移除 `ready-for-agent` 或在 `docs/agents/issue-tracker.md` 注明父 Spec 仅供拆票。
3. **在 `Implementation Decisions` 里粘贴大段文件路径与旧代码**
   - 后果：几张票过后文件一旦重命名或重构，Spec 里的路径立刻过时误导后续 Agent。
   - 正解：只写模块职责、接口契约与业务不变量；唯独经 [`prototype`](/01-align-and-model/prototype) 实测验证过的核心状态机/类型片段才允许破例精简内联。
4. **在 `/to-spec` 落盘后马上 `/clear`，再到新窗口跑 `/to-tickets`**
   - 后果：新窗口从 GitHub 回读巨型 Spec 时容易遭遇 CLI 输出截断，且丢失了刚刚聊过的“为什么这么设计”的一手上下文。
   - 正解：必须同窗连跑 `/to-spec → /to-tickets`，全部工单发布完毕再 `/clear`！

### 上下游联动

- **上游两条入口**：[/grill-with-docs · 仓库内需求拷打](/01-align-and-model/grill-with-docs)（主干同窗）或 [/wayfinder · 迷雾大项目决策探路](/02-plan-and-slice/wayfinder)（清图坍缩）
- **紧邻同窗下游**：[/to-tickets · 曳光弹垂直切片与阻塞图](/02-plan-and-slice/to-tickets)
- **前置接缝的下游消费者**：[03 阶段 `tdd`](/03-build-and-debug/) 与 [04 阶段 `code-review`（Spec 轴）](/04-review-and-evolve/)
