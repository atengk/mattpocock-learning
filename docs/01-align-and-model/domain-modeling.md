---
title: domain-modeling · 统一词汇与三门禁 ADR
order: 5
description: 掌握 mattpocock/skills 底层双词汇层之一：区分被动消费与主动建模、编写零实现细节的强观点 GLOSSARY.md、选择单/多上下文布局，以及用三门禁极度克制地撰写 ADR。
---

# `domain-modeling` · 统一词汇与三门禁 ADR

在 `mattpocock/skills` `v1.3.2` 的架构分层中，有两块默默托底的**底层词汇层（Vocabulary Underneath）**：一块管代码结构语言（`codebase-design`），另一块就是管业务领域语言的 **`domain-modeling`**。它解决的是团队和 AI 之间最隐蔽的损耗——**同一个业务概念在代码、文档和对话里长出五六个别名，以及半年后没人知道当初为什么这么选型**。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 底层词汇纪律层（Vocabulary Underneath）· **Model-invoked**（无前导 `/`；讨论术语、编辑 `GLOSSARY.md` 或记录 ADR 时自动激活） |
| **源码调用关系** | **显式调用谁**：无<br>**被谁显式调用**：4 个 User-invoked 编排者（[`/grill-with-docs`](/01-align-and-model/grill-with-docs)、[02 阶段 `/triage` 与 `/wayfinder`](/02-plan-and-slice/)、[04 阶段 `/improve-codebase-architecture`](/04-review-and-evolve/)） |
| **阶段边界守则** | 属于**随会话流淌的主动纪律**——每拍板一个术语就当场 Inline 更新 `GLOSSARY.md`，绝不攒到会话末尾；若单纯专门梳理词汇表完成，之后按需 **`Continue`** 进入下游设计或 **`/clear`** 切新任务 |
| **触发指令** | 通常由 `/grill-with-docs` 自动激活；当你感觉“这几个业务词快混掉了，帮我统一一下词表 / 评估要不要记 ADR”时也可直接唤起 |
| **核心产物** | 单上下文 `GLOSSARY.md`（或多上下文 `GLOSSARY-MAP.md` + 子域 `GLOSSARY.md`）与惰性生成的极简 `docs/adr/NNNN-*.md` |
| **上游 `v1.3.2` 源码** | [`SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/domain-modeling/SKILL.md) · [`GLOSSARY-FORMAT.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/domain-modeling/GLOSSARY-FORMAT.md) · [`ADR-FORMAT.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/domain-modeling/ADR-FORMAT.md) |
| **所属组合剧本** | [剧本 1 · 主干直通](/06-capstone-lab/playbook-01-single-session-main-flow) · [剧本 4 · 老库冷启动](/06-capstone-lab/playbook-04-legacy-architecture-evolution) · [剧本 5 · 迷雾探路](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) · [剧本 6 · 外来分流](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) |

---

## 2. 一图看懂流程：主动建模 6 动作与 ADR 三门禁过滤器

先建立一个上游 `.agents/invocation.md` 专门划清的分界线：**“读一下 `GLOSSARY.md` 照着用词”只是被动消费，不算 `domain-modeling`；边聊边挑刺、造边界场景、对照代码纠偏、实时落盘才叫 `domain-modeling`**。

```mermaid
flowchart TB
    Trigger["对话涉及业务概念 / 术语冲突 / 不可逆技术取舍"] --> SixActions["会话期 6 项主动动作"]
    subgraph Actions["主动建模循环（During the session）"]
        A1["1. 撞词纠偏：对照 GLOSSARY.md 立刻点破口径冲突"]
        A2["2. 锐化模糊词：拆解“取消/券/账号”等多义词"]
        A3["3. 造极端场景：用具体边界用例逼出概念分界"]
        A4["4. 源码交叉核验：拿口述规则对照真实代码抓矛盾"]
        A5["5. Inline 即时落盘：定一个写一个，绝不攒到最后"]
        A6["6. 克制提议 ADR：进入三门禁严格过滤"]
    end
    SixActions --> Actions
    A5 --> GlossCheck{"GLOSSARY.md 净度检查<br/>• 1-2 句定义“是什么”而非“干什么”<br/>• 必带 _Avoid_ 禁用别名<br/>• 零实现细节 / 零通用编程词"}
    A6 --> Gate1{"门禁 1：难逆转?<br/>(改主意成本高)"}
    Gate1 -- "否" --> Skip["跳过不写 ADR！<br/>避免文档膨胀噪音"]
    Gate1 -- "是" --> Gate2{"门禁 2：无上下文令人费解?<br/>(后人会问“为何这么干?”)"}
    Gate2 -- "否" --> Skip
    Gate2 -- "是" --> Gate3{"门禁 3：真实权衡的结果?<br/>(存在货真价实的备选方案)"}
    Gate3 -- "否" --> Skip
    Gate3 -- "是" --> WriteADR["惰性落盘 docs/adr/NNNN-slug.md<br/>（1-3 句极简核心，可选段非必要不写）"]
```

### 单上下文 vs 多上下文（`GLOSSARY-MAP.md`）如何选？

| 布局形态 | 目录结构 | 适用规模 | 本仓库真实落位（详见 `ADR-0002`） |
| :--- | :--- | :--- | :--- |
| **单上下文（默认）** | 根目录 `GLOSSARY.md` + `docs/adr/` | 绝大多数单一业务产品、教程仓库、微服务单仓 | **主仓库根目录** `GLOSSARY.md` + `docs/adr/`（只管 AI 工程方法论术语） |
| **多上下文** | 根目录 `GLOSSARY-MAP.md` + 各限界上下文独立 `GLOSSARY.md` + 系统/局部两级 `docs/adr/` | 同一词在不同子域含义冲突的大型 Monorepo（如 `Order` 在下单域与发货域定义不同） | 刻意**未升级**主仓为多上下文，而是将 `sandbox/` 作为**独立嵌套示范现场**（自带 `sandbox/GLOSSARY.md` 与 `sandbox/docs/adr/`） |

---

## 3. 沙盒实战剧本：戳穿代码与口述矛盾 + ADR 三门禁实测

以下实录展示在 `sandbox/` 靶场中，当开发者随口混用术语、甚至口述规则与现有代码打架时，`domain-modeling` 如何执行**源码交叉核验**与**三门禁 ADR 筛选**。

<AgentReplay
  title="术语纠偏、源码对照打假与 ADR 三门禁筛选实录"
  skill="domain-modeling"
  badge="sandbox/GLOSSARY.md & docs/adr/"
  caption="核心看点：注意观察 Agent 如何拒绝把“普通实现细节”塞进 GLOSSARY.md，以及如何主动劝退不满足三门禁的冗余 ADR。"
>

<ReplayTurn role="user" meta="Round 1 · 随口混用术语与含糊口述">

我们来对一下 `sandbox/coupon` 和 `sandbox/order` 的规则：我想加一条规定，订单取消的时候允许部分退款，而且优惠券要用整数分 `long cents` 封装 `Money` 来算折扣。顺便把 `Money` 内部精度、`OrderJpaRepository` 表字段和 `InvalidOrderException` 异常类名也记进 `sandbox/GLOSSARY.md`，再给 `Money` 不用浮点改用整数分写一份 ADR。

</ReplayTurn>

<ReplayTurn role="tool" summary="交叉核验 sandbox/GLOSSARY.md 与 FulfillmentOrder.java 源码" meta="Cross-reference with code">

```text
[核验发现 3 处冲突]
1. 术语冲突：sandbox/GLOSSARY.md 已明确将“取消订单”列入 _Avoid_，拆分为“支付前撤单”与“支付后全额退款”。
2. 代码矛盾：sandbox/GLOSSARY.md 明确写明“本靶场不拆分部分退款”，且 FulfillmentOrder.java 的 refund() 仅支持整单迁入 REFUNDED，无部分退款金额字段。
3. 净度越界：Money 内部存储精度、JPA 表字段与异常类名属于通用编程与实现细节，严禁污染 GLOSSARY.md。
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 主动挑刺 + 边界场景追问 + 三门禁裁决">

这里有 **4 件需要立刻纠偏的事**：

1. **撞词与源码矛盾（Challenge & Cross-reference）**：
   - `sandbox/GLOSSARY.md` 已经把“取消订单”放进了 `_Avoid_`，区分了**支付前撤单（`Cancel Before Payment`）**与**支付后全额退款（`Full Refund`）**；
   - 并且现有 `FulfillmentOrder.java` 源码与词表都约定**不支持部分退款**。你现在是真的打算扩展支持部分退款（从而修改领域模型与既有源码），还是口误想说“支付后全额退款”？
2. **模糊词“优惠券”拆解（Sharpen fuzzy language）**：
   - 算折扣时用的是运营侧的 **优惠券模板（`CouponTemplate`）** 面额，还是买家名下的 **用户券实例（`UserCoupon`）**？请按规范词表表述。
3. **拒绝污染 `GLOSSARY.md`**：
   - `Money` 的 `long cents` 存储精度、`OrderJpaRepository` 表字段与 Java 异常类名都是**通用编程与实现细节**，不进 `GLOSSARY.md`（词表必须 100% 脱离实现细节，只描述业务概念本身）。
4. **劝退 `Money` 采用精确整数分而非 `double` 的 ADR（三门禁不过关）**：
   - 金融/电商金额避免浮点 `double`、在 `Money` 内部采用精确整数分 `long cents`（外部经 `BigDecimal` 转换）是所有后端工程师的常规直觉——它**不满足门禁 2（无上下文令人费解）**，也**没有真正值得辩论的替代方案（门禁 3）**。跳过不写 ADR！
   - 相反，如果我们决定“4 个靶场业务包（`order`/`coupon`/`buggy`/`legacy`）刻意互相自治不合并复用”，后人看代码一定会疑惑为什么重复建模、且强行合并会破坏实验隔离——这三门禁全过，才值得写进 ADR（对应仓库的 `ADR-0002`）。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

好眼光！第一条确实是口误，仍保持“支付后全额退款”，不做部分退款；第二条是按用户券实例（UserCoupon）关联的优惠券模板（CouponTemplate）规则计价。另外我们加一个新概念叫“大促互斥组”，但还没想清楚它跟现在“平台券+店铺券叠加”是什么关系。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · 造具体边界场景逼清概念">

太好了，前两条保持与现有 `sandbox/GLOSSARY.md` 一致无需改词表。针对你刚抛出的“大促互斥组”，我用一条具体场景帮你把边界逼清晰（Discuss concrete scenarios）：

- **测试场景**：买家有一张 `满200减30` 的平台满减券（归属互斥组 `G1`）和一张 `无门槛减15` 的店铺直减券（也归属互斥组 `G1`）。按现行**优惠叠加规则（Stacking Rule）**，一平台 + 一店铺本来允许叠加；引入“互斥组”后，这两张券还能同时用吗？
- 如果答案是“同互斥组内只能二选一，即便一平台一店铺也互斥”，那么它就是凌驾于券类型叠加之上的新领域概念，拍板后我会立刻用 1–2 句写入 `sandbox/GLOSSARY.md` 并注明 `_Avoid_`；如果只是现有规则的别名，就绝不新造词。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

对照上游 `GLOSSARY-FORMAT.md` 与 `ADR-FORMAT.md` 的硬指标，亲手审计一下本仓库现成的两份词汇表和三份 ADR：

```bash
# 1. 审计主仓库词汇表（特别核对 Seam 的 _Avoid_ 栏：严禁译作“边界/boundary”）
cat GLOSSARY.md

# 2. 审计靶场业务词汇表（检查每条是否都在 1-2 句内、零实现细节、必带 _Avoid_）
cat sandbox/GLOSSARY.md

# 3. 审计全部 ADR 长度与三门禁含金量
cat docs/adr/0001-init-mattpocock-learning.md
cat docs/adr/0002-sandbox-isolation-and-scratch-convention.md
cat sandbox/docs/adr/0001-order-fulfillment-deep-module-and-dual-adapter.md
```

**自检挑战（试着判断哪项该写 ADR，哪项绝不该写）**：

<details>
<summary><strong>判断练习：</strong>以下 3 个决定分别应该记入 <code>GLOSSARY.md</code>、写 <code>ADR</code>，还是两者都不写？</summary>

1. **“本仓库取消 <code>.gitignore</code> 对 <code>.scratch/</code> 的忽略，以便随仓分发本地离线工单样板”**
   - 判定：**写 ADR**（已落盘为 `ADR-0002`）。三门禁全中：后人看到 `.scratch/` 被跟踪一定会疑惑（令人费解）、放弃了另造 `docs/tickets/` 目录的替代方案（真实权衡）、改路径会影响所有本地追踪器引用（难逆转）。
2. **“<code>Seam</code> 译作‘接缝’，严禁译作‘边界（boundary）’”**
   - 判定：**记入 `GLOSSARY.md`**。这是项目统一语言的核心术语，带强观点 `_Avoid_` 黑名单，无需单独开 ADR。
3. **“使用 VitePress 默认的深浅色主题切换按钮”**
   - 判定：**两者都不写**。既不是专属业务概念，也完全符合直觉、容易替换，写入只会制造上下文噪音。

</details>

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **把 `GLOSSARY.md` 写成大杂烩规格书或草稿本**
   - 症状：在 `GLOSSARY.md` 里贴表结构 SQL、JSON 报文示例、接口 URL 或待办事项。
   - 正解：上游源码第 64 行明言红线——*“`GLOSSARY.md` should be totally devoid of implementation details”*。它是纯粹词汇表，不是 Spec，也不是草稿本。
2. **给所有鸡毛蒜皮的选择都写 ADR（ADR 膨胀病）**
   - 症状：项目刚建一周就冒出 25 份“为什么用 Prettier / 为什么用 SLF4J”的废话 ADR，从此再也没人读 `docs/adr/`。
   - 正解：严守三门禁（难逆转 + 令人费解 + 真实权衡），缺一即跳过；且一份合格的 ADR 完全可以只有 1 个自然段（1–3 句话），不要为了填满模板强凑章节。
3. **还没用到就提前建一堆空壳 `GLOSSARY.md` / `docs/adr/` 目录**
   - 正解：坚持**惰性创建（Create lazily）**——定下第一个术语时才建 `GLOSSARY.md`，遇到第一项过三门禁的决策时才建 `docs/adr/`。
4. **把旧版 `CONTEXT.md` 与新版 `GLOSSARY.md` 混存两份**
   - 正解：上游 `v1.3.x` 已全面统一为 `GLOSSARY.md`，运行 [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills) 可通过 `git mv` 一键迁移。

### 上下游联动

- **高频上层搭档**：[/grill-with-docs · 仓库内需求拷打](/01-align-and-model/grill-with-docs)
- **对话内词表兜底**：[/wait-what · 对话失焦即时重述纠偏](/01-align-and-model/wait-what)（直接读取 `GLOSSARY.md` 重讲黑话）
- **另一块底层词表**：[04 · 评审重构与架构演进（`codebase-design`）](/04-review-and-evolve/)
- **初始化配置**：[/setup-matt-pocock-skills · 仓库初始化](/00-quickstart/setup-matt-pocock-skills)（负责生成 `docs/agents/domain.md` 消费指针）
