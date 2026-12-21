---
title: code-review · 双轴并行代码评审
order: 2
description: 相对固定提交点并行派发 Standards（仓库标准 + Fowler 12 代码坏味道重构基线）与 Spec（规格与接缝对齐）双独立子代理，分轴报告互不掩盖并彻底避开确认偏见。
---

# `code-review` · 双轴并行代码评审

让刚写完代码的同一个窗口“自己检查一下有没有问题”，往往只会收获一句自恋的“看起来非常棒”——这就是上下文里的**确认偏见（Confirmation Bias）**。`code-review` 用两道架构约束彻底破除自夸：**只审相对固定提交点的干净 `git diff`**，并同时派生 **Standards** 与 **Spec** 两个**全新独立上下文子代理**并行交叉审计、分轴汇报。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 双轴并行审查执行器（Two-Axis Reviewer）· **Model-invoked**（无前导 `/`；要求评审分支、PR、相对某提交的改动时激活） |
| **源码调用关系** | **显式调用谁**：无（强制并行派发 2 个**全新上下文窗口 Subagent**，严禁 Fork 父上下文；Spec 轴通过 Commit 追溯远程 Issue 时**硬依赖** [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills) 追踪器配置，手传规格路径可降级）<br>**被谁显式调用**：[`/implement`](/03-build-and-debug/implement) 与 [`/implement-spec`](/03-build-and-debug/implement-spec)（集成支统一跑一次） |
| **阶段边界守则** | 自身通过 **`Subagent`** 隔离审查压力（不污染主窗）；同时强烈建议在核心需求合并前，额外 **`/clear`** 开一个全新干净窗口独立跑一次 `code-review`，彻底摆脱编码会话的思维惯性 |
| **触发指令** | `用 code-review 评审自 main 以来的改动` · `review since 6e91698`（必须能钉死一个已提交的固定点） |
| **核心产物** | 严格分列于 `## Standards` 与 `## Spec` 两个独立标题下的并行审查报告 + 每轴各 1 行的发现数与最严重项总结（**绝不跨轴合并重排**） |
| **上游 `v1.3.2` 源码** | [`skills/engineering/code-review/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/code-review/SKILL.md) |
| **所属组合剧本** | [剧本 1 · 主干直通](/06-capstone-lab/playbook-01-single-session-main-flow) · [剧本 2 · 跨会话主干](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 4 · 架构重构](/06-capstone-lab/playbook-04-legacy-architecture-evolution) |

---

## 2. 一图看懂流程：为什么必须分立双轴并行审查？

上游源码最后点透了核心哲学——**“合规”与“做对”完全正交**：
- 严格遵守每条编码规范却做歪了业务需求 → **Standards 通过，Spec 失败**；
- 精准满足了验收标准却塞进一堆浅层透传和坏味道 → **Spec 通过，Standards 失败**。

把两份报告死死分开、严禁合并重排，才能确保任何一轴的绿灯都不会掩盖另一轴的红灯；同时 Standards 轴内置的 **Fowler 12 种代码坏味道基线**，正是承接 [`tdd`](/03-build-and-debug/tdd) 刻意砍掉的 Refactor 职责的真正落点！

```mermaid
flowchart TB
    Start["触发 code-review（相对某固定提交点 fixed-point）"] --> Pin["Step 1 · 钉死固定点并核验非空：<br/>git rev-parse {fixed-point}<br/>git diff {fixed-point}...HEAD + git log<br/>※ 绝不审未提交工作区改动，空 Diff 当场拦截"]
    Pin --> Sources["Step 2–3 · 定位双轴输入源：<br/>• Spec 源：Commit 关联 Issue → 手传路径 → docs/specs/.scratch<br/>• Standards 源：CODING_STANDARDS / AGENTS.md + 必带 Fowler 12 坏味道基线"]
    Sources --> Split["Step 4 · 前台并行派发 2 个全新窗口 Subagent"]

    Split --> StdAgent["Standards 子代理（独立满血窗口）<br/>• 核查仓库文档规范硬违规（引用文件+条款）<br/>• 按 Fowler 12 坏味道标注 Judgement Call<br/>• 仓库明文规范优先覆盖基线；跳过 Linter 已查项"]
    Split --> SpecAgent["Spec 子代理（独立满血窗口）<br/>• 核查 Spec 遗漏或部分完成项（引原句）<br/>• 揪出未要求的 Scope Creep 越界改动<br/>• 揪出看似完成但行为/接缝有误的实现"]

    StdAgent --> Agg["Step 5 · 分轴原样汇总：<br/>## Standards 与 ## Spec 并排呈现<br/>（严禁跨轴合并或重排优先级）<br/>末尾各用 1 行汇总每轴问题数与最重项"]
    SpecAgent --> Agg
```

### Standards 轴必带重构基线：Fowler 12 种代码坏味道

即使一个新仓库还没有写 `CODING_STANDARDS.md`，Standards 子代理也会自动携带以下 12 条启发式清单审视 Diff（**永远标注为 Judgement Call，且仓库明文规则无条件覆盖基线**）：

| 坏味道分类 | 包含项（Fowler *Refactoring* Ch.3） | 典型修复方向 |
| :--- | :--- | :--- |
| **命名与重复** | Mysterious Name（费解命名）、Duplicated Code（重复逻辑）、Repeated Switches（重复分支分发） | 诚实重命名、提炼共享形态、改用多态或统一映射表 |
| **数据与耦合** | Feature Envy（依恋情结）、Data Clumps（数据泥团）、Primitive Obsession（基本类型偏执）、Message Chains（过长调用链） | 搬到数据所属模块、收拢为值对象（如 `Money`/`CheckoutCommand`）、隐藏链式调用 |
| **变更与冗余** | Shotgun Surgery（霰弹式修改）、Divergent Change（发散式变化）、Speculative Generality（投机性通用）、Middle Man（中间人透传）、Refused Bequest（被拒绝的遗赠） | 聚合共变模块、按单一变化原因拆分、删掉未用钩子与透传壳、组合替代继承 |

---

## 3. 沙盒实战剧本：双轴评审 `sandbox/coupon` 交付提交（并排抓出真问题）

假设我们在 `sandbox/coupon` 分支刚提交了一版 `DefaultCouponPricingSeam` 实现，准备合入前相对 `main` 发起 `code-review`。看双轴如何各自独立发力，互不干扰地揪出不同维度的问题。

<AgentReplay
  title="相对固定提交点执行 Standards + Spec 双轴并行评审实录"
  skill="code-review"
  badge="sandbox/coupon · git diff main...HEAD"
  caption="核心看点：两份报告并列独立呈现，Standards 揪出坏味道与规范违规，Spec 核对遗漏边界与 Scope Creep，绝不混为一谈。"
>

<ReplayTurn role="user" meta="全新 /clear 审查窗口 · Round 1">

请用 `code-review` 评审自 `main` 以来的改动，对照规格 `sandbox/.scratch/coupon-stacking/spec.md`。

</ReplayTurn>

<ReplayTurn role="tool" summary="Step 1–4：校验 git diff main...HEAD 非空 → 并发派发 Standards 与 Spec 两个全新窗口子代理" meta="Pinned Fixed Point + Parallel Subagents">

```bash
git rev-parse main
git log main..HEAD --oneline
# a91f3c2 feat(coupon): 实现优惠券叠加计价 4 个垂直切片

git diff main...HEAD --stat
# sandbox/src/main/java/.../coupon/DefaultCouponPricingSeam.java | 96 +++++++
# sandbox/src/main/java/.../shared/Money.java                    |  8 +
```

并行启动：
- `Standards Subagent`（输入：Diff + `AGENTS.md` + `sandbox/AGENTS.md` + `ADR-0002` + Fowler 12 坏味道基线）
- `Spec Subagent`（输入：Diff + `sandbox/.scratch/coupon-stacking/spec.md`）

</ReplayTurn>

<ReplayTurn role="agent" meta="Step 5 · 双轴分立汇总报告（不合并、不跨轴重排）">

**【Standards 审查轴】**

- **硬违规（规范出处：`AGENTS.md` + `ADR-0002`）**：`DefaultCouponPricingSeam.java` 中直接修改了 `sandbox/order` 包内的辅助常量引用，违背四包自治隔离红线（仅允许共享无状态 `shared.Money`）。
- **判断项（Fowler 基线 · Possible Primitive Obsession / Duplicated Code）**：`price()` 方法内对 `buyerId`、`userCouponId` 重复写了 3 段 `s == null || s.isBlank()` 判空；建议抽为私有 `requireNonBlank` 并在评审修补提交中收敛。
- **判断项（Fowler 基线 · Possible Speculative Generality）**：`DefaultCouponPricingSeam` 新增了未在任何地方调用的 `Currency` 枚举占位参数重载，建议直接删除。

**【Spec 审查轴】**

- **遗漏 / 实现偏差（引用 `spec.md` User Story 4 与切片 `04-zero-floor-protection.md`）**：规格要求“优惠券面额总和超过订单原价时实付金额固定归零（`0.00`）绝不为负”，切片 04 进一步要求“总优惠记录不超过订单原价”；当前实现将 `payableAmount` 归零了，但 `totalDiscount` 仍返回未截顶的 `rawDiscount`（`33.00` 而非截顶后的 `25.00`）。
- **Scope Creep（越界改动）**：在 `shared/Money.java` 中擅自新增了 `toFormattedRmb()` 方法，不在 `spec.md` 任何 User Story 或验收标准范围内，建议回退。
- **接缝核验通过**：测试仅经由 `CouponPricingSeam.price` 唯一公共接缝断言，符合 `Testing Decisions`。

---

**双轴摘要（对应最终报告 `## Standards` 与 `## Spec` 两节）**：Standards 发现 **3 项**（最重：跨包引用违反 `ADR-0002` 四包自治）；Spec 发现 **2 项**（最重：`totalDiscount` 超额未截顶偏离零元兜底规格）。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

直接用本仓库的真实提交历史，在终端或 AI 工具中实测一次 `code-review`（无需修改任何代码）：

```bash
# 1. 先挑一个真实的固定提交点（例如上一张工单交付前）确认三点 Diff 非空
git log -n 5 --oneline
git diff HEAD~1...HEAD --stat
```

然后在你的 AI 编程工具中开启一个**全新 `/clear` 窗口**发送：

```text
请使用 code-review 评审自 HEAD~1 以来的改动，对照本仓库 AGENTS.md、GLOSSARY.md 与最近一份工单规格，并行输出 Standards 与 Spec 双轴报告。
```

**验收标准**：
- Agent 先执行 `git rev-parse` 与三点 Diff 核验非空，而不是盲目派子代理；
- 确实并行派生了两个独立子代理，且最终报告严格分列在 `## Standards` 与 `## Spec` 下，没有混编成一张混合清单；
- Standards 报告区分了“违反仓库文档的硬伤”与“Fowler 12 坏味道的判断项”，并跳过已被 TypeScript / Maven 编译器自动检查的琐事。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **忘了先 `git commit` 就跑 `code-review`，结果审了个寂寞**
   - 原因：源码第 21 行写死 `git diff <fixed-point>...HEAD`，未提交的暂存区或工作区修改根本不在 `HEAD` 中。
   - 正解：先提交到当前分支再审；或者明确将工作区改动提交为 WIP Commit 后相对基线审查。
2. **把 Standards 里的 Fowler 坏味道当成不容辩驳的死命令盲目重构**
   - 正解：源码明确限定**仓库文档规范永远覆盖坏味道基线**，且每条坏味道都是 Judgement Call——例如 `sandbox/` 四个自治包为了实验隔离故意重复定义各自的券概念，如果基线提示 `Duplicated Code`，`ADR-0002` 明文规定直接压制该告警！
3. **总在刚写完代码的同一个超长窗口里顺手跑评审**
   - 后果：虽有子代理隔离，但主会话在汇总或修复时仍可能带着先前假设偏袒自己；核心特性合入前，花 5 秒 `/clear` 开干净窗口再审一次最保险。
4. **把本该在 `code-review` 里抓的判断型规范堆进 `AGENTS.md`**
   - 正解：参见 [`/retro`](/04-review-and-evolve/retro)——需要判断力的代码规范应该写入 `CODING_STANDARDS.md` 专供评审期读取，不要塞满实现期上下文。

### 上下游联动

- **上游调用者**：[`/implement`](/03-build-and-debug/implement) 与 [`/implement-spec`](/03-build-and-debug/implement-spec)（同时承接 [`tdd`](/03-build-and-debug/tdd) 移交的结构重构职责）
- **核心基准依赖**：[`/to-spec`](/02-plan-and-slice/to-spec)（Spec 轴的唯一事实源）
- **评审通过后的交付与复盘**：[`pr · 视觉摘要与单/双向门风险评估`](/04-review-and-evolve/pr) → [`/retro · 会话复盘与环境复利进化`](/04-review-and-evolve/retro)
