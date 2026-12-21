---
title: grilling · 设计树前沿追问原语
order: 3
description: 深入拆解 mattpocock/skills 全库高压追问的唯一事实源：设计树（Design Tree）前沿推演算法、推荐答案交互协议与“事实归后台子代理、决策归人类”铁律。
---

# `grilling` · 设计树前沿追问原语

在整个 `mattpocock/skills` `v1.3.2` 体系中，无论你在跑 `/grill-me`、`/grill-with-docs`、`/triage`、`/wayfinder` 还是 `/improve-codebase-architecture`，只要进入“边问边收口”的高压追问环节，背后运行的全部是同一份核心原语——`grilling`。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 可复用核心原语（Core Primitive）· **Model-invoked**（无前导 `/`；模型在侦测到用户想拷打想法或被上层编排技能调用时激活） |
| **源码调用关系** | **显式调用谁**：无（查证环境事实时派发**全新上下文窗口的 Subagent**，绝不向用户问自己能查到的事实）<br>**被谁显式调用**：5 个 User-invoked 编排者（[`/grill-me`](/01-align-and-model/grill-me)、[`/grill-with-docs`](/01-align-and-model/grill-with-docs)、[02 阶段 `/triage` 与 `/wayfinder`](/02-plan-and-slice/)、[04 阶段 `/improve-codebase-architecture`](/04-review-and-evolve/)） |
| **阶段边界守则** | `grilling` 追问中途严禁 `/compact` 或 `/clear`；全部设计树前沿收敛后，单会话小活直接 **`Continue`** 实施，跨会话大活同窗 **`Continue`** 进 `/to-spec` → `/to-tickets`；遇聊不清的逻辑或界面才用 **`/handoff`** 绕道 [`prototype`](/01-align-and-model/prototype) |
| **触发指令** | 通常由上层编排者自动加载；也可在对话中直接表达“拷打一下我这个想法 / grill me on ...”由模型自动激活 |
| **核心产物** | 零隐性假设（nothing left silently assumed）的完整决策树共识；**在人类确认前绝不擅自行动** |
| **上游 `v1.3.2` 源码** | [`skills/productivity/grilling/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/productivity/grilling/SKILL.md) |
| **所属组合剧本** | [剧本 1 · 主干直通](/06-capstone-lab/playbook-01-single-session-main-flow) · [剧本 5 · 迷雾探路](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) · [剧本 6 · 外来分流](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) |

---

## 2. 一图看懂流程：设计树前沿（Frontier）与双轨机制

`grilling` 之所以比“让 AI 随便提几个问题”高效十倍，全靠源码里严格定义的**四条机制**：

1. **设计树（Design Tree）**：每个决策都会分叉出依赖它的下级决策；
2. **前沿（Frontier）**：只把**前置条件已经确定**的问题放进当前轮次一次性抛出，**依赖未决答案的下游问题绝不提前瞎猜**；
3. **单轮“Yes 即采纳”协议**：每题按 `❓ Qn - 标题` + `➡️ 推荐答案` 呈现，措辞保证人类只需回复 `yes` 即可确认推荐；
4. **事实 vs 决策分离铁律**：查代码、读配置、看现有枚举是 Agent 的活（派发新窗口子代理异步查证，**不阻塞本轮其余前沿问题**）；只有取舍权衡才交给人类拍板。

```mermaid
flowchart TB
    Start["接收待拷打议题"] --> Map["构建当前设计树<br/>识别前置已就绪的 Frontier 前沿问题"]
    Map --> Split{"当前前沿问题属于哪类?"}
    Split -- "环境事实<br/>(现有代码/接口/配置)" --> Sub["派发全新窗口 Subagent 后台查证<br/>（仅阻塞依赖该事实的下游分支，不卡主轮）"]
    Split -- "人类决策<br/>(业务取舍/边界定义)" --> Ask["整组前沿打包抛出：<br/>❓ Q1/Q2 + ➡️ 推荐答案<br/>（措辞支持回复 yes 采纳）"]
    Sub --> Wait["合并子代理带回的事实 + 人类本轮决策"]
    Ask --> Wait
    Wait --> Push["前沿向外推进，解锁新一轮下游问题"]
    Push --> Empty{"设计树前沿已清空?"}
    Empty -- "否" --> Split
    Empty -- "是" --> Confirm["汇总全部决策，暂停等待人类显式确认<br/>（确认前严禁动手写代码）"]
```

---

## 3. 沙盒实战剧本：后台查事实不问人 + 前沿逐轮展开

假设我们要在 `sandbox/order/` 现有订单模块上明确“支付前撤单释放用户券实例”的细节。观察 `grilling` 如何自动派发只读子代理核验 `OrderStatus.java` 与 `OrderSnapshot.java`（不拿本可自查的事实烦人类），同时在前台一轮精准抛出决策前沿。

<AgentReplay
  title="事实自查 + 设计树前沿分轮推进实录"
  skill="grilling"
  badge="sandbox/order"
  caption="核心看点：Agent 绝不问“你们现在订单有哪几个状态”，而是后台自查源码，只把真正的业务取舍摆到人类面前。"
>

<ReplayTurn role="user" meta="Round 1">

帮我拷打一下 `sandbox/order` 里的撤单与优惠券释放逻辑，看看有没有遗漏的边界情况。

</ReplayTurn>

<ReplayTurn role="tool" summary="后台派发全新上下文 Subagent 查证 sandbox/order 现有状态枚举与快照字段" meta="事实自查 · 不问人类">

```text
[Subagent 只读核验结果]
- OrderStatus.java 已定义 7 个状态：CREATED / PAID / ALLOCATED / SHIPPED / COMPLETED / CANCELLED / REFUNDED
- FulfillmentOrderModule.cancelBeforePayment(String orderId) 仅允许 CREATED → CANCELLED
- OrderSnapshot 已包含 lockedCouponId: String（无券时为 null）与 couponReleased: boolean 字段
- 现状缺口：调用方重复触发 cancelBeforePayment 时的幂等/异常行为、以及支付后误调撤单时的错误提示口径尚未统一文档化
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 仅抛出前置已就绪的决策前沿">

我已后台核对 `sandbox/order/` 源码：目前已有 7 状态枚举（正向 5 态 + `CANCELLED` / `REFUNDED`）以及 `OrderSnapshot.couponReleased` 标志。现在先拍板两个相互独立的前沿决策：

❓ **Q1** - **已支付订单调用 `cancelBeforePayment` 的语义**：当订单已处于 `PAID` / `ALLOCATED` / `SHIPPED` 时，如果上游误调 `cancelBeforePayment`，是直接抛出 `InvalidOrderTransitionException` 强制调用方改走 `refund`，还是静默自动转调全额退款？

➡️ 推荐直接抛出 `InvalidOrderTransitionException` 拒绝，绝不静默转调退款——因为“支付前撤单”与“支付后全额退款”涉及资金原路退回和不同的审计含义，混用会掩盖上游 Bug。

---

❓ **Q2** - **无锁定券的订单执行支付前撤单**：如果一笔 `CREATED` 订单下单时没有挂载任何 `UserCoupon`（`lockedCouponId` 为 `null`），执行撤单后 `OrderSnapshot.couponReleased` 是保持 `false` 还是标记为 `true`？

➡️ 推荐保持 `false`（仅当确实存在锁定券被释放时才置 `true`），让观测字段精确反映“是否实际发生释券动作”。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

Q1 yes，Q2 yes。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · 前沿外推解锁下级边界">

收到，Q1 与 Q2 已锁定。由此解锁最后 1 个下游边界问题：

❓ **Q3** - **已经 `CANCELLED` 的订单再次调用 `cancelBeforePayment`**：面对重复撤单请求，你是希望直接抛出 `InvalidOrderTransitionException`（严格状态机模式，与非法跃迁保持一致），还是返回已取消的 `OrderSnapshot` 做静默幂等？

➡️ 推荐抛出 `InvalidOrderTransitionException`（严格状态机模式），与 `COMPLETED` / `REFUNDED` 等所有终态保持完全一致的“终态禁止任何跃迁”不变量，幂等去重交由更外层请求幂等键处理。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 3">

yes，同意严格状态机不变量。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 3 · 前沿清空">

全部设计树分支均已收敛，未留下任何隐性假设：

- `PAID` / `ALLOCATED` / `SHIPPED` 调用 `cancelBeforePayment` → 抛 `InvalidOrderTransitionException`，明示需走 `refund`；
- 无锁券订单撤单 → `couponReleased = false`；
- 终态（含 `CANCELLED`）重复调用撤单 → 统一抛 `InvalidOrderTransitionException`。

请确认是否按此结论继续下一步；在你点头之前我不会改动任何代码文件。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

你可以直接在 `sandbox/` 目录下测试 `grilling` 的“后台自查事实”纪律——故意不告诉 Agent 现有 `sandbox/coupon/` 里有哪些类，看看它会不会懒惰地反问你：

```bash
# 先确认 sandbox/coupon 源码现状，便于对照 Agent 的自查准确度
ls sandbox/src/main/java/io/github/atengk/mattpocock/sandbox/coupon/
```

然后在你的 AI 编程工具里发送：

```text
请先激活 grilling 拷打我：我想给 sandbox/coupon 新增一张“运费抵扣券”类型，不确定对现有叠加规则和零元兜底有什么影响。
```

**验收标准**：
- Agent 主动读取 `CouponType.java`、`CouponPricingSeam.java` 与 `sandbox/GLOSSARY.md` 获取现状事实，**绝不问你“你们现在支持哪几种券类型”**；
- 每一轮提问都严格采用 `❓ Qn - 标题` + `➡️ 推荐答案` 格式；
- 若出现依赖关系（例如“是否参与零元兜底”取决于“运费是否计入订单原价”），Agent 会把下级问题留到下一轮而不是在第一轮里假设答案。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **人类在答复时漏答某一题，或者用模糊词“看情况”敷衍**
   - 症状：前沿停滞，模型被迫反复追问或被迫自作主张。
   - 正解：直接按题号简洁答复（例如 `Q1 yes, Q2 选方案 B，理由是……`）；如果真答不上来，看是谁知道答案——外部人知道就用 [`/to-questionnaire`](/01-align-and-model/to-questionnaire)，需要跑起来点一点才能判断就用 [`prototype`](/01-align-and-model/prototype)。
2. **让 `grilling` 在没有同步记录术语的仓库需求里单跑**
   - 症状：谈得很透彻，但没有调用 `domain-modeling` 更新 `GLOSSARY.md`。
   - 正解：仓库内需求请优先调用上层编排技能 [`/grill-with-docs`](/01-align-and-model/grill-with-docs)，它会用 `Call the Skill tool twice` 同时绑定 `grilling` 与 `domain-modeling`。
3. **看到 Agent 追问到第 3 轮觉得麻烦，催它“先写代码边写边看”**
   - 正解：一轮 30 秒的追问省掉的是后面 30 分钟的返工；只有当问题本身属于“聊不清（Ungrillable）”的交互或状态机时，才应停止拷打转向 [`prototype`](/01-align-and-model/prototype)。

### 上下游联动

- **单调用封装（无仓库）**：[/grill-me · 无仓库深度拷打](/01-align-and-model/grill-me)
- **双调用封装（有仓库）**：[/grill-with-docs · 仓库内需求拷打](/01-align-and-model/grill-with-docs)
- **搭档底层纪律**：[domain-modeling · 统一词汇与三门禁 ADR](/01-align-and-model/domain-modeling)
- **其他上层调用者**：[02 阶段 `/wayfinder` 与 `/triage`](/02-plan-and-slice/)、[04 阶段 `/improve-codebase-architecture`](/04-review-and-evolve/)
