---
title: codebase-design · 深模块与接缝底层词表
order: 3
description: 掌握 mattpocock/skills 底层双词汇层之代码架构篇：8 大精确词表（深度即杠杆、接缝、双适配器原则）、删除测试、4 类依赖深化与 Design It Twice 并发设计；重点警示无流程护栏严禁单独作为驱动器乱跑。
---

# `codebase-design` · 深模块与接缝底层词表

与管业务语言的 [`domain-modeling`](/01-align-and-model/domain-modeling) 遥相呼应，**`codebase-design`** 是整套 `v1.3.2` 体系里管代码结构的第二块**底层词汇层（Vocabulary Underneath）**。它把 John Ousterhout 的深模块思想与 Michael Feathers 的接缝（Seam）理论浓缩成一套精准、无歧义、人机共用的工程词汇与深化准则。

> **头号使用警告（来自官方文档与源码定位）**：`codebase-design` 是**纯参考词表，没有任何流程护栏（No workflow guardrails）**！**严禁直接把它当独立任务驱动器**（例如直接敲“跑 `codebase-design` 重构我的项目”）——模型没有范围控制与停手检查点，会失控把仓库改得面目全非并烧光 Token。要扫描并推进重构，请永远通过上层编排器 [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture) 来驱动它！

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 底层词汇纪律层 · 纯参考词表（Vocabulary Underneath）· **Model-invoked**（无前导 `/`；**绝不单独作为驱动器乱跑**） |
| **源码调用关系** | **显式调用谁**：无（附属 `DESIGN-IT-TWICE.md` 可并行派生 **3+ 全新窗口 Subagent** 探索激进差异接口方案）<br>**被谁显式调用**：[`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture) 与 [`tdd`](/03-build-and-debug/tdd)（接口/接缝存疑时查阅词表） |
| **阶段边界守则** | 随上层架构巡检、设计讨论或 TDD 进程内嵌消费，不单独触发切窗；执行 `Design It Twice` 探索多种接口时通过 **`Subagent`** 并发隔离各备选设计，再在主窗对比决策 |
| **触发指令** | 通常由 `/improve-codebase-architecture` 或 `tdd` 自动拉入；当你想针对某个具体接口问“这里的接缝该放哪儿 / 用 Design It Twice 给我出 3 套接口对比”时按需引用 |
| **核心产物** | 全项目统一的 8 词架构语言、依赖深化分类方案，或 `Design It Twice` 的 3–4 套激进差异接口深度对比与强观点推荐 |
| **上游 `v1.3.2` 源码** | [`SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/codebase-design/SKILL.md) · [`DEEPENING.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/codebase-design/DEEPENING.md) · [`DESIGN-IT-TWICE.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/codebase-design/DESIGN-IT-TWICE.md) |
| **所属组合剧本** | [剧本 4 · 存量架构养护与宽重构（`sandbox/legacy` + `Design It Twice`）](/06-capstone-lab/playbook-04-legacy-architecture-evolution) |

---

## 2. 一图看懂核心词表、4 条铁律与 `Design It Twice`

### 2.1 必须严格对齐的 8 大精确词汇（严禁混用黑名单）

| 规范术语 | 精确定义（上游 `SKILL.md`） | 明确抛弃的误导说法（Rejected / Avoid） | `sandbox/` 靶场对应标本 |
| :--- | :--- | :--- | :--- |
| **模块（Module）** | 拥有 1 个接口与 1 份实现的任意尺度封装（函数/类/包/跨层切片） | `unit`、`component`、`service` | `FulfillmentOrderModule`（深）vs `legacy` 5 层（浅） |
| **接口（Interface）** | 调用方正确使用该模块须知的**全部事实**：类型签名 + 不变量 + 调用顺序 + 错误模式 + 性能特征 | 仅把 `interface` 关键字或 `API` 签名当成接口 | `FulfillmentOrderModule` 公共方法 + 7 状态跃迁约束 + 不可变 `OrderSnapshot` |
| **实现（Implementation）** | 模块内部隐藏的代码主体 | 与“适配器”混为一谈（谈接缝槽位才说适配器） | `FulfillmentOrder` 聚合根状态机、事务与校验细节 |
| **深度（Depth）** | **接口处的调用杠杆**：调用方/测试方每学 1 单位接口所能换取的行为能力 | **拒绝“实现行数 / 接口行数比”**（会变相奖励注水堆代码！） | `LegacyCheckoutFacade` 13 参数宽面（浅）→ `CheckoutCommand` 窄面（深） |
| **接缝（Seam）** | 模块接口所落位的**可替换观察位置**——不改调用方即可替换行为或接入测试 | **严禁译作“边界 / boundary”**（与 DDD 限界上下文重载！） | `OrderStore`、`CouponPricingSeam` |
| **适配器（Adapter）** | 落位在某个接缝上满足接口契约的具体实现（按“填补的角色”而非内部体量定义） | 泛称工具类或服务层 | `InMemoryOrderStore` 与 `JpaOrderStore`（H2） |
| **调用杠杆（Leverage）** | 深度带给调用方与测试方的收益：学极小接口，一份实现回馈 N 个调用点与 M 个测试 | 泛称“抽象层级高” | `FulfillmentOrderModuleContractTest` 一套契约通测内存与 H2 |
| **维护局部性（Locality）** | 深度带给维护者的收益：变更、排障、知识与验证收敛在单处，修一处即全局生效 | 空泛说“容易维护/整洁” | `LegacyCheckoutFacade` 深化后，零元兜底公式只在 1 处私有方法维护 |

### 2.2 四条设计铁律 + 4 类依赖深化 + `Design It Twice` 流程

```mermaid
flowchart TB
    Start["评估代码模块或设计新接口"] --> FourLaws["4 条核心判断铁律：<br/>1. 深度是接口属性（模块内部允许私有内部接缝）<br/>2. 删除测试（Deletion Test）：删掉它复杂性是消失还是扩散到 N 处?<br/>3. 接口即测试表面（深化后删旧浅单测，Replace don't layer）<br/>4. 单适配器 = 假想接缝；双适配器 = 真实接缝"]

    FourLaws --> Dep{"DEEPENING.md · 依赖属于哪类?"}
    Dep -- "1. In-process<br/>纯内存/无 I/O" --> D1["直接合并为深模块，经公共接口直测，无需适配器"]
    Dep -- "2. Local-substitutable<br/>有本地替身(如 H2/PGLite)" --> D2["用本地替身测试；接缝放模块内部，外部不暴露端口"]
    Dep -- "3. Remote but owned<br/>跨网自有服务" --> D3["Ports & Adapters：定义接缝端口，生产 HTTP/gRPC + 测试内存双适配器"]
    Dep -- "4. True external<br/>第三方不可控服务" --> D4["注入外部端口，测试期提供 Mock 适配器"]

    D1 --> DIT{"需要探索多种接口形态?<br/>（DESIGN-IT-TWICE.md）"}
    D2 --> DIT
    D3 --> DIT
    D4 --> DIT

    DIT -- "是" --> Frame["Step 1：向人类先呈现问题空间、约束与粗糙草图"]
    Frame --> Spawn["Step 2：并发派发 3–4 个独立新窗口子代理，施加激进差异约束：<br/>• Agent 1：极简 1–3 入口最大杠杆<br/>• Agent 2：最大灵活扩展性<br/>• Agent 3：最常见调用方零心智<br/>• Agent 4（按需）：围绕 Ports & Adapters"]
    Spawn --> Compare["Step 3：按深度、局部性与接缝位置逐一对比，给出强观点推荐（非菜单）"]
```

---

## 3. 沙盒实战剧本：删除测试审计 `legacy/` + `Design It Twice` 三路接口对比

下面以 `sandbox/legacy/LegacyCheckoutFacade.java` 暴露的 **13 参数宽签名**与 4 个中间层（`LegacyCheckoutManager` / `LegacyDiscountHelper` / `LegacyOrderValidator` / `LegacyCheckoutRepository`）为例，演示如何用 `codebase-design` 词表完成删除测试与 `Design It Twice` 并发方案选型。

<AgentReplay
  title="删除测试 + Design It Twice 并发设计 LegacyCheckoutFacade 新接口实录"
  skill="codebase-design"
  badge="sandbox/legacy & sandbox/order"
  caption="核心看点：重点看“一个适配器只是假想接缝”如何剥掉伪 Repository，以及 3 个并行子代理如何给出结构迥异的接口而非换个名字敷衍。"
>

<ReplayTurn role="user" meta="Round 1 · 在架构巡检选中候选后发起 Design It Twice">

我们已经选定深化 `sandbox/legacy` 的五层结账链路。请参考 `codebase-design` 与 `DESIGN-IT-TWICE.md`，先做删除测试与依赖分类，再帮我并发对比 3 套激进差异的深化接口方案。

</ReplayTurn>

<ReplayTurn role="agent" meta="Step 1 · 问题空间界定（同时后台派生 3 个独立子代理）">

先锁定问题空间与 `DEEPENING.md` 分类（以下发给你阅读的同时，我已在后台并发派发 3 个全新窗口子代理）：

- **依赖分类**：`sandbox/legacy/` 全部状态与计价逻辑均在进程内完成（无外部 I/O），属于 **`1. In-process`**；
- **删除测试判定**：
  - `LegacyCheckoutManager`、`LegacyDiscountHelper`、`LegacyOrderValidator` 删掉并内收后，强类型 ↔ `Map<String, Object>` 装箱拆箱与重复判空等复杂性直接**彻底消失**（不及格浅模块，立刻删）；
  - `LegacyCheckoutRepository` 仅存在 1 个内存实现却向外暴露可变 Map——命中“**单适配器只是假想接缝**”，当前应私有化为模块内部字段（对照正面教材：`sandbox/order/OrderStore` 同时具备 `InMemoryOrderStore` 与 `JpaOrderStore` 双适配器，才构成真实接缝）；
- **既有约束**：必须保障默认全绿的 5 项行为锁定测试 `LegacyCheckoutFacadeTest` 零改动通过（或通过 Expand–Contract 兼容旧 13 参数签名）。

</ReplayTurn>

<ReplayTurn role="tool" summary="Step 2：并发派发 3 个独立新窗口子代理，各自施加不同接口设计约束" meta="Design It Twice · 3 Parallel Subagents">

```text
- Agent 1（极简杠杆）：仅保留 1 个强类型命令入口 checkout(CheckoutCommand) + 试算/状态查询；旧 13 参签名退化为薄适配桥。
- Agent 2（最大扩展）：引入可插拔 PricingPolicy / ShippingPolicy / TransitionRule 策略接口链与构建器。
- Agent 3（零心智默认）：按业务场景拆分 3 个专用入口 checkoutPlain() / checkoutWithCoupons() / checkoutVipExpress()。
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Step 3 · 按深度、局部性与接缝位置逐一对比并给出强观点推荐">

3 份独立设计已收回，按 `codebase-design` 三维标尺对比如下：

1. **方案 A（Agent 1 · 强类型命令单入口 `checkout(CheckoutCommand)` + 不可变 `CouponOffer`）**
   - **深度（杠杆）最高**：调用方只需理解 1 个不可变命令记录即可覆盖普通、双券叠加、零元兜底与 VIP/加急全部组合，将原 13 个零散裸参数压缩为结构化对象并把平台/店铺券参数收拢进 `CouponOffer` 消除错位风险（后续若继续演进，还可把 `CheckoutCommand` 末尾的 `couponActive` / `vipMember` / `expressShipping` 标志进一步收敛为显式枚举）；
   - **局部性最高**：校验、计价、运费与单键原子跃迁全部收口单模块，`previewDiscount` 与正式结账共享同一私有计价核心；
   - **平滑兼容**：旧 13 参数 `checkoutOrder(...)` 仅留作薄委托桥，保障 `LegacyCheckoutFacadeTest` 零修改 5/5 全绿。
2. **方案 B（Agent 2 · 策略插件链）**：典型的**单适配器伪接缝 + 投机性通用**——目前只有一套计价和运费规则，拆出一堆策略接口只会把复杂度重新撒回 5 个文件，违反 YAGNI。
3. **方案 C（Agent 3 · 多场景重载入口）**：看似免传 `null`，但 VIP × 加急 × 平台券 × 店铺券组合一多就会触发方法爆炸，削弱接口杠杆。

**我的强观点推荐：直接采用方案 A（对应本仓库 `sandbox/solutions/legacy/LegacyCheckoutFacade.java` 成品）**——删除全部 4 个浅包装层，以 `CheckoutCommand` + `CouponOffer` 打造极窄高杠杆深模块，同时用旧签名薄桥无缝护航现有行为锁定测试。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

直接在 `sandbox/` 里同时对照“深模块正面标杆（`order/`）”与“浅模块反面案例（`legacy/`）”，切身感受**双适配器证接缝**与**删除测试**的差异：

```bash
# 1. 对照正面标杆：OrderStore 接缝只有 3 个方法，却驱动了内存与 H2 两个真实适配器跑同一套契约测试
cat sandbox/src/main/java/io/github/atengk/mattpocock/sandbox/order/OrderStore.java
ls sandbox/src/main/java/io/github/atengk/mattpocock/sandbox/order/adapter/

# 2. 对照反面案例：数一数 LegacyCheckoutFacade.checkoutOrder 的 13 个裸参数与 4 个透传类
ls sandbox/src/main/java/io/github/atengk/mattpocock/sandbox/legacy/

# 3. 审阅深模块参考实现（看 CheckoutCommand + CouponOffer 如何收口全部不变量）
head -n 75 sandbox/solutions/legacy/LegacyCheckoutFacade.java
```

**验收标准**：
- 能清晰说出为什么 `OrderStore` 是**真实接缝**（`InMemoryOrderStore` + `JpaOrderStore` 双适配器），而 `LegacyCheckoutRepository` 是**假想接缝**（单实现且泄露可变 Map）；
- 能清晰说出为什么 `Seam` 在全仓库必须译作**接缝**而非“边界”；
- 永远记得通过 [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture) 而不是直接裸跑 `codebase-design` 来发起代码库重构。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **直接把 `codebase-design` 当重构总控指令裸跑**
   - 后果：它没有 YAGNI 热点筛选、没有 HTML 报告审批、也没有“每次只聊 1 项”的护栏，直接让模型按 `codebase-design` 改代码极易触发无边界大拆大改。
   - 正解：架构巡检必须用 [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture)；`codebase-design` 仅作词表参考或被上层显式调用。
2. **深化成深模块后，舍不得删掉旧浅模块的碎单测（Layer 而不是 Replace）**
   - 症状：既留着新深模块接口测试，又留着一堆绑定旧辅助类的单测，导致每次微调内部私有逻辑都要修两套测试。
   - 正解：`DEEPENING.md` 明言 **Replace, don't layer**——一旦公共接缝上的行为测试就位，直接删掉浅模块旧碎单测！
3. **为了“看起来架构整洁”，给只有 1 个实现的类强行抽一个 `IXxxService` 接口**
   - 正解：谨记“**One adapter means a hypothetical seam. Two adapters means a real one.**”只有确实存在两个不同变体（通常是生产适配器 + 测试替身/内存适配器）时才引入接缝端口。
4. **把“深度”误解成“把所有代码全塞进一个 3000 行大文件里”**
   - 正解：深度是**接口属性**而非单文件行数；一个深模块内部完全可以干净拆分为多个私有辅助类与内部接缝，只要对外只暴露极窄、稳定的公共接口即可。

### 上下游联动

- **核心上层驱动编排器**：[`/improve-codebase-architecture · 周期性架构养护`](/04-review-and-evolve/improve-codebase-architecture)
- **编码期接口存疑的调用方**：[`tdd · 公共接缝红绿垂直切片`](/03-build-and-debug/tdd)
- **另一块底层词汇层（业务语言）**：[`domain-modeling · 统一词汇与三门禁 ADR`](/01-align-and-model/domain-modeling)
