---
title: /grill-with-docs · 仓库内需求拷打
order: 4
description: 主干流最核心的日常起点：双调 grilling 与 domain-modeling，在代码仓库内边拷打需求边界边实时落盘 GLOSSARY.md 与三门禁 ADR，并掌握规划三步不断窗铁律。
---

# `/grill-with-docs` · 仓库内需求拷打

只要你身处一个真实代码仓库里，准备开发新需求、梳理存量老项目或拆解复杂改动，`/grill-with-docs` 就是主干流（Idea → Ship）**最高频的第一入口**。它的源码只有一行极具工程含金量的指令：`Call the Skill tool twice, for "grilling" and "domain-modeling"`。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 主干流起点编排者（Main Flow Entry）· **User-invoked**（`disable-model-invocation: true`） |
| **源码调用关系** | **显式调用谁**：`grilling` + `domain-modeling`（`v1.3.0` PR #878 强制要求工具级调用两次，根治历史版本偶发漏加载 `domain-modeling` 的问题）<br>**被谁调用**：无（仅由人类在主干流起点触发；也可在 `/improve-codebase-architecture` 选中候选项后由人类承接触发） |
| **阶段边界守则** | **严禁在拷打结束后顺手 `/clear`！**<br>① 单会话能做完的小活：同窗 **`Continue`** 直接进 `/implement`（跳过 Spec 与 Tickets）；<br>② 跨多会话大活：同窗 **`Continue`** 连跑 `/to-spec` → `/to-tickets`（直到拆完票才 `/clear`）；若规划中途逼近 ~150k 聪明区，才在阶段边界定向 `/compact`；<br>③ 遇到聊不清的状态机/UI：用 **`/handoff`** 绕道独立目录跑 [`prototype`](/01-align-and-model/prototype) |
| **触发指令** | `/grill-with-docs <需求描述或改造目标>`（存量老库冷启动可用：`/grill-with-docs 帮我为现有代码库梳理初版 GLOSSARY.md`） |
| **核心产物** | 即时更新的 `GLOSSARY.md` + 仅满足三门禁时才写入的少量 `docs/adr/NNNN-*.md` + **留存在当前会话的一手详细共识** |
| **上游 `v1.3.2` 源码** | [`skills/engineering/grill-with-docs/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/grill-with-docs/SKILL.md) |
| **所属组合剧本** | [剧本 1 · 主干直通](/06-capstone-lab/playbook-01-single-session-main-flow) · [剧本 2 · 跨会话主干流](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 4 · 老库冷启动](/06-capstone-lab/playbook-04-legacy-architecture-evolution) |

---

## 2. 一图看懂流程：双原语协同与拷打后的 4 条去向

为什么官方反复强调“`/grill-with-docs` → `/to-spec` → `/to-tickets` 必须保持在同一未打断窗口”？看懂下面这张流转图就彻底明白：**`GLOSSARY.md` 只存术语，ADR 只存极少数难逆转权衡，90% 的具体业务边界决定都以一手源（Primary Source）活在当前对话窗口里**。

```mermaid
flowchart TB
    Start["仓库内输入 /grill-with-docs"] --> DoubleCall["工具级双调 Skill tool：<br/>1. grilling（前沿追问 + 后台查代码）<br/>2. domain-modeling（术语纠偏 + Inline 落盘）"]
    DoubleCall --> Session["多轮高压拷打<br/>随聊随写 GLOSSARY.md · 严苛三门禁评估 ADR"]
    Session --> CanTalk{"聊天能否拍板?"}
    CanTalk -- "否（交互/状态机发虚）" --> Proto["/handoff 绕道独立目录 prototype<br/>验证完带回结论继续本线程"]
    Proto --> Session
    CanTalk -- "迷雾超大、单会话聊不完" --> Wayfinder["及时止损，改走 02 阶段 /wayfinder 匝道"]
    CanTalk -- "是，前沿清空且达成共识" --> Size{"编码是否超过单个聪明区<br/>（~150k tokens / 多会话）?"}
    Size -- "否（单会话小/中需求）" --> DirectImpl["同窗 Continue → /implement<br/>（明示按刚才方案实施，跳过 Spec/Tickets）"]
    Size -- "是（跨会话需求）" --> SpecChain["同窗 Continue（绝不 /clear）<br/>→ /to-spec → /to-tickets → 再 /clear 逐票实施"]
```

---

## 3. 沙盒实战剧本：电商订单与优惠券建模实录（含即时 Diff）

下面还原在 `sandbox/` 嵌套示范现场中，用 `/grill-with-docs` 对齐“履约订单状态机 + 优惠券叠加计价”核心规则的真实对话：观察 Agent 如何一边按 `grilling` 追问边界，一边按 `domain-modeling` 指出“取消订单/优惠券”用词含糊、即时落盘 `sandbox/GLOSSARY.md`，并对双适配器接缝发起 ADR 三门禁判断。

<AgentReplay
  title="sandbox/ 需求拷打 + 即时更新 GLOSSARY.md 与 ADR 实录"
  skill="/grill-with-docs"
  badge="sandbox/ 嵌套示范现场"
  caption="核心看点：术语一经拍板立刻 Inline 写入 sandbox/GLOSSARY.md，绝不攒到最后；ADR 严格经过三门禁考核才落盘。"
>

<ReplayTurn role="user" meta="Round 1">

/grill-with-docs 我要在 `sandbox/` 搭建一套电商订单与优惠券核销模型。买家下单后可以叠加使用优惠券，订单支持取消和退款，持久化需要用 H2 数据库。请先拷打清楚领域边界和设计。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 激活 grilling + domain-modeling">

我已通过 Skill tool 同时加载 `grilling` 与 `domain-modeling`。你的描述里有两处容易在代码和测试用例里引发语义撕裂的模糊术语，先对齐前置设计树前沿：

❓ **Q1** - **拆分“取消订单”的支付分界**：你同时提到了“取消”和“退款”。在电商领域，未支付前终止订单需要释放已锁定的券，而支付后终止订单涉及资金退回。是否明确拆分为两个规范术语：**支付前撤单（Cancel Before Payment，`CREATED → CANCELLED`）** 与 **支付后全额退款（Full Refund，`PAID / ALLOCATED / SHIPPED → REFUNDED`）**，并且本靶场不做部分退款？

➡️ 推荐显式拆成 `Cancel Before Payment` 与 `Full Refund`，在 `sandbox/GLOSSARY.md` 中将笼统的“取消订单”列入 `_Avoid_`。

---

❓ **Q2** - **拆分“优惠券”的模板与实例**：你说的“优惠券”同时指代运营配置的规则（满 200 减 30）和发到买家账户下的那张券。是否拆分为 **优惠券模板（CouponTemplate）**、**用户券实例（UserCoupon，`AVAILABLE → LOCKED → REDEEMED / EXPIRED`）** 与 **核销记录（Redemption）**？

➡️ 推荐拆分三层概念，且限定单张 `UserCoupon` 至多产生 1 条不可变 `Redemption` 审计凭证。

---

❓ **Q3** - **优惠叠加与超额保护**：买家一笔订单最多能叠几张券？如果优惠面额大于订单原价，是报错还是实付归零？

➡️ 推荐采用 **优惠叠加规则（Stacking Rule）**：最多 1 张平台满减券 + 1 张店铺直减券（同类型严禁叠加）；并开启 **零元兜底（Zero-Floor Protection）**：优惠总额截顶不超过原价，最终实付固定为 `0.00` 绝不为负。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

Q1 yes，Q2 yes，Q3 yes。

</ReplayTurn>

<ReplayTurn role="tool" summary="随定随写：即时将已确认术语更新至 sandbox/GLOSSARY.md" meta="domain-modeling inline update">

```diff
--- a/sandbox/GLOSSARY.md
+++ b/sandbox/GLOSSARY.md
@@ -5,6 +5,18 @@
+**支付前撤单 (Cancel Before Payment)**:
+订单在尚未支付（`CREATED`）时主动终止履约进入 `CANCELLED` 状态，并同步释放已锁定的用户券实例。
+_Avoid_: 取消订单（未区分支付前后）, 退款
+
+**支付后全额退款 (Full Refund)**:
+订单在已支付、已占库或已发货（`PAID` / `ALLOCATED` / `SHIPPED`）阶段触发的逆向全额退回，进入 `REFUNDED` 终态；本靶场不拆分部分退款。
+_Avoid_: 撤单, 部分退货
+
+**优惠叠加规则 (Stacking Rule)**:
+单笔订单计价时的用券组合约束：最多同时使用 1 张平台满减券与 1 张店铺直减券，严禁同类型多张叠加。
+_Avoid_: 任意叠加, 组合折扣
+
+**零元兜底 (Zero-Floor Protection)**:
+当订单可用优惠总额超过订单原始金额时，最终实付金额固定归零（`0.00`），严禁产生负实付金额或倒贴余额。
+_Avoid_: 负金额截断, 价格修正
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · 前沿推至持久化接缝与 ADR 三门禁考核">

已将上述术语同步写入 `sandbox/GLOSSARY.md`（纯领域语言，未掺杂任何实现细节）。现在推进最后一轮前沿问题：

❓ **Q4** - **订单模块持久化接缝策略**：你提到使用 H2 数据库。为了让 `order` 模块的业务测试既能毫秒级运行又能证明接缝真实成立，我们是直接让测试强耦合 Spring Data JPA Repository，还是在深模块 `FulfillmentOrderModule` 背后定义一个极小持久化端口 `OrderStore`，同时实现 `InMemoryOrderStore` 与 `JpaOrderStore` 双适配器跑同一套契约测试？

➡️ 推荐定义 `OrderStore` 接缝并落地内存 + H2 双适配器，且外部调用方与测试仅交互不可变 `OrderSnapshot`，严禁泄露持久化实体 `OrderEntity`。

---

❓ **Q5** - **ADR 三门禁判定**：针对 Q4 的“深模块 + 双适配器 + 禁止暴露实体”，它同时满足**难逆转**（后续所有测试与调用方都将锁定在 `OrderSnapshot` 契约上）、**无上下文易费解**（读者可能会疑惑为什么用 H2 还要多写一份内存实现）和**真实权衡**（放弃了直接暴露 JPA 实体的省事写法）。是否记录为 `sandbox/docs/adr/0001-order-fulfillment-deep-module-and-dual-adapter.md`？

➡️ 推荐记录该 ADR（至于 `Money` 内部以整数分 `long cents` 存储、对外按 `BigDecimal` 精确转换以规避浮点误差，属于常规显而易见做法，不满足“无上下文令人费解”，按三门禁原则跳过不写 ADR）。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 3">

Q4 yes，Q5 yes。而且整个实现会跨多会话，下一步我准备写规格和拆票。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 3 · 落盘 ADR 并给出阶段边界指令">

已写入 `sandbox/docs/adr/0001-order-fulfillment-deep-module-and-dual-adapter.md`，全部设计树前沿已清空。

> **阶段边界守则提醒**：由于你下一步要进入多会话规格化与拆票，**现在千万不要执行 `/clear`**——请保持当前窗口（**Continue**），直接输入 `/to-spec` 让它无损吸收本窗口全部一手决策，紧接着同窗执行 `/to-tickets`，拆完票后再 `/clear`。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

### 动手对照本仓库嵌套示范产物

运行以下命令检视 `/grill-with-docs` 在 `sandbox/` 中沉淀下来的真实文档结构（零代码耦合、极简克制）：

```bash
# 1. 查看 sandbox/ 统一领域词汇表（验证无实现细节、每项带 _Avoid_）
cat sandbox/GLOSSARY.md

# 2. 查看仅 10 行的克制型 ADR（验证无样板废话）
cat sandbox/docs/adr/0001-order-fulfillment-deep-module-and-dual-adapter.md

# 3. 查看 sandbox/ 的领域消费配置指针
cat sandbox/docs/agents/domain.md
```

### 动手演练（推荐在自己现有存量项目里试一次）

如果你手头有一个缺乏统一词汇的老仓库，打开它并运行官方最推崇的冷启动指令：

```text
/grill-with-docs 帮我扫描现有代码库的核心业务概念，通过逐轮追问与我一起沉淀初版 GLOSSARY.md
```

**验收标准**：
- Agent 确实同时触发了 `grilling`（`❓ Q1` + `➡️` 推荐答案）与 `domain-modeling`（挑战模糊词、对照现有源码、随聊随写 `GLOSSARY.md`）；
- `GLOSSARY.md` 中只包含项目专属业务概念，没有混入 DTO、Repository、Timeout 等通用编程词汇；
- 拷打结束后如果你接着做小改动，知道同窗 `Continue` → `/implement`；若要做跨会话大改动，知道同窗 `Continue` → `/to-spec`。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **老版本习惯：拷打完就手快按 `/clear` 再去跑 `/to-spec`**
   - 后果：`GLOSSARY.md` 里没有写需求范围、验收边界和各种小决定，清窗后 `/to-spec` 瞬间失忆，只能对着空洞词汇表瞎编规格。
   - 正解：规划三步（`/grill-with-docs → /to-spec → /to-tickets`）必须在**同一个未打断窗口**内完成；只有窗口真的逼近 ~150k 聪明区时，才在阶段边界定向 `/compact`。
2. **在同窗接 `/implement` 时忘了说明来源**
   - 症状：单会话小需求拷打完直接敲 `/implement`，模型可能因为 `implement/SKILL.md` 第一行提到 spec/tickets 而开始满仓库找工单文件。
   - 正解：直接敲 `/implement 按刚才对话达成的方案实施`。
3. **偶发漏加载 `domain-modeling` 时的自检办法**
   - 虽然 `v1.3.0` 已升级为显式双调 Skill tool，但如果发现 Agent 聊了两轮却完全没有更新 `GLOSSARY.md` 或挑战模糊术语，直接提醒一句：“请确认已调用 `domain-modeling` 并即时更新 `GLOSSARY.md`”。
4. **把跨多天的超大规模迷雾项目硬塞进一次 `/grill-with-docs`**
   - 正解：一旦发现光对齐范围就需要好几个会话且充满外部未知（Fog of War），立刻停手转入 [02 阶段 `/wayfinder`](/02-plan-and-slice/)。

### 上下游联动

- **核心底层双依赖**：[grilling · 设计树前沿追问原语](/01-align-and-model/grilling) + [domain-modeling · 统一词汇与三门禁 ADR](/01-align-and-model/domain-modeling)
- **聊不清时的绕道验证**：[prototype · 抛弃式逻辑与 UI 原型验证](/01-align-and-model/prototype)
- **主干流下游（跨会话）**：[02 · 规格拆解与任务规划（`/to-spec` → `/to-tickets`）](/02-plan-and-slice/)
- **主干流下游（单会话直通）**：[03 · 编码实现与闭环排障（`/implement`）](/03-build-and-debug/)
