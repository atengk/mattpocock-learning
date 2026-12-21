---
title: /to-tickets · 曳光弹垂直切片与阻塞图
order: 3
description: 将规格或当前对话拆解为端到端可验证的曳光弹垂直切片工单与原生阻塞图，掌握 Quiz 审阅把关、宽重构的 Expand–Contract 例外与 .scratch / GitHub 双落盘形态。
---

# `/to-tickets` · 曳光弹垂直切片与阻塞图

写完规格不代表可以直接丢给 Agent 闷头写 2000 行代码。`/to-tickets` 的核心工作是把一份多会话需求切成一组**单窗口可独立吃下、端到端可跑通验证、带有清晰阻塞依赖边（Blocking Edges）的曳光弹工单（Tracer-bullet Tickets）**——并让你通过交互式 Quiz 亲自把关粒度后才真正发布。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 主干流垂直切片与任务图生成器（Main Flow Slicer）· **User-invoked**（`disable-model-invocation: true`） |
| **源码调用关系** | **显式调用谁**：无（**硬依赖** [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills) 生成的 `docs/agents/issue-tracker.md` 与 `triage-labels.md`；被动消费 `GLOSSARY.md` 与 `docs/adr/`）<br>**被谁调用**：无（仅由人类在主干规划末尾显式触发） |
| **阶段边界守则** | **两头截然相反**：<br>① 与上游 `/to-spec`（或直接从 `/grill-with-docs`）：保持同窗 **`Continue`**；<br>② 与下游实施：所有工单落盘发布完毕后，**立即执行 `/clear`**——规划讨论全数归档，后续每张票在全新干净窗口跑 [03 阶段 `/implement`](/03-build-and-debug/)（或单新窗口跑 `/implement-spec` 并发推图） |
| **触发指令** | 同窗直接输入 `/to-tickets`，或传规格引用：`/to-tickets #<spec-id>` / `/to-tickets sandbox/.scratch/coupon-stacking/spec.md` |
| **核心产物** | **本地模式**：`.scratch/<feature-slug>/issues/<NN>-<slug>.md`（严格一票一文件）；<br>**GitHub 模式**：按依赖顺序创建的子 Issue（Sub-issues）+ 原生阻塞边（`--blocked-by`）+ `ready-for-agent` 标签；**绝不修改或关闭父 Spec** |
| **上游 `v1.3.2` 源码** | [`skills/engineering/to-tickets/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/to-tickets/SKILL.md) |
| **所属组合剧本** | [剧本 2 · 跨会话主干流](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 4 · 宽重构 Expand–Contract](/06-capstone-lab/playbook-04-legacy-architecture-evolution) · [剧本 5 · 探路汇入主干](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) |

---

## 2. 一图看懂流程：曳光弹垂直切片 vs 宽重构 Expand–Contract 例外

传统瀑布式拆任务喜欢按技术层横切（1 号票建表、2 号票写 Service、3 号票写接口、4 号票补测试）——结果前 3 张票一张都跑不起来，风险全拖到最后一刻爆炸。`/to-tickets` 强制执行**曳光弹垂直切片**，同时在 `Draft vertical slices` 节正面给出了**唯一合法的例外：宽重构（Wide Refactor）**。

```mermaid
flowchart TB
    Input["输入：同窗 /to-spec 产物、现有 Spec Issue 或已对齐对话"] --> Type{"本次改动属于哪种形态?"}

    Type -- "常规功能 / 局部重构<br/>（90% 场景）" --> Vertical["曳光弹垂直切片（Tracer Bullets）：<br/>• 每片贯穿全层（模型→逻辑→持久化→测试）<br/>• 每片完成后都可独立运行/演示/验绿<br/>• 预重构（Prefactoring）排在最前<br/>• 体积适配单次全新窗口"]

    Type -- "全库机械宽重构（Wide Refactor）<br/>（改公共列名/符号，爆炸半径波及千处）" --> EC["唯一例外：Expand–Contract 三段切片<br/>1. Expand：新旧形态并存（零破坏）<br/>2. Migrate：按包/目录爆炸半径分批迁移（批批绿；<br/>   无法单批绿时共享集成支阻塞最终验收票）<br/>3. Contract：无旧调用方后删除旧形态"]

    Vertical --> Quiz["Step 4 · Quiz 人类把关：<br/>列出 Title / Blocked by / What it delivers<br/>确认粒度、合并/再拆与依赖边"]
    EC --> Quiz

    Quiz -- "调整切片" --> Quiz
    Quiz -- "人类批准" --> Pub{"配置的追踪器类型?"}
    Pub -- "本地 Markdown" --> Local["按依赖顺序写出 .scratch/{feature}/issues/{NN}-{slug}.md<br/>（严格一票一文件，绝不合并单列表）"]
    Pub -- "GitHub / Linear" --> Remote["先建阻塞者再建被阻塞者：<br/>挂原生 Sub-issue + 原生 Blocked-by + ready-for-agent<br/>（严禁修改或关闭父 Spec）"]

    Local --> Clear["到达规划→实施边界：立即 /clear！<br/>后续走 /implement 或 /implement-spec（严禁跑 /triage）"]
    Remote --> Clear
```

---

## 3. 沙盒实战剧本：拆解 `sandbox/coupon` 4 张垂直切片 + Quiz 审阅

下面还原在同窗完成 `sandbox/.scratch/coupon-stacking/spec.md` 后，继续运行 `/to-tickets` 拆出 4 个垂直切片工单的真实交互——留意 Agent 如何先通过 **Quiz 审阅**确认依赖边与粒度，再严格按“一票一文件”落盘到 `sandbox/.scratch/coupon-stacking/issues/`。

<AgentReplay
  title="coupon 叠加计价 4 切片 Quiz 审阅与一票一文件落盘实录"
  skill="/to-tickets"
  badge="sandbox/.scratch/coupon-stacking/issues/"
  caption="核心看点：每张票都是经由 CouponPricingSeam 端到端可跑绿的垂直切片，不是“先建 5 个实体类再写业务逻辑”的水平切层。"
>

<ReplayTurn role="user" meta="Round 1 · 紧接 /to-spec 同窗 Continue">

/to-tickets

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · Step 4 Quiz 审阅（落盘前先请人类把关）">

基于刚才的规格与唯一测试接缝 `CouponPricingSeam`，我草拟了 **4 张曳光弹垂直切片**（每片都可通过 `CouponPricingSeam` 独立变绿验收）：

1. **Title**：`01: 单张满减券门槛校验与基础计价`
   - **Blocked by**：无（可立即开工）
   - **What it delivers**：原价达到门槛扣减面额，低于门槛抛出明确业务拒绝异常。
2. **Title**：`02: 用户券实例归属、状态与有效期拦截`
   - **Blocked by**：`01`
   - **What it delivers**：拒绝非本人券、非 `AVAILABLE` 态券及依据注入评估时刻判定的过期券。
3. **Title**：`03: 平台满减券与店铺直减券叠加规则`
   - **Blocked by**：`02`
   - **What it delivers**：允许 1 张平台满减券 + 1 张店铺直减券合法叠加，显式拒绝同类型多券或重复传同一券 ID。
4. **Title**：`04: 超额优惠时的零元兜底保护`
   - **Blocked by**：`03`
   - **What it delivers**：优惠总面额超过订单原价时实付锁定 `0.00` 且有效优惠截顶不超过原价。

**请把关 3 个问题（Quiz）**：
- 这 4 张切片的粒度是否合适（太粗还是太细）？
- `01 → 02 → 03 → 04` 这条阻塞边链路是否准确，有没有可以并行解除的边？
- 是否需要合并或再拆任何一张票？

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

粒度正好对应 4 组独立 TDD 测试，保持 `01 → 02 → 03 → 04` 串行递进更适合读者循序跟练，批准发布到本地 `.scratch`！

</ReplayTurn>

<ReplayTurn role="tool" summary="按依赖顺序写出 4 份独立切片文件（严禁合并到单文件）" meta="sandbox/.scratch/coupon-stacking/issues/">

```text
已创建 4 份单文件工单（均标记 Status: ready-for-agent，未改动父 spec.md）：
- sandbox/.scratch/coupon-stacking/issues/01-single-threshold-coupon.md  (Blocked by: None)
- sandbox/.scratch/coupon-stacking/issues/02-coupon-ownership-and-expiry.md (Blocked by: 01)
- sandbox/.scratch/coupon-stacking/issues/03-platform-and-store-stacking.md (Blocked by: 02)
- sandbox/.scratch/coupon-stacking/issues/04-zero-floor-protection.md       (Blocked by: 03)
```

```markdown
# 03: 平台满减券与店铺直减券叠加规则

**What to build:** 实现单笔订单最多同时叠加 1 张平台满减类型与 1 张店铺直减类型用户券实例的叠加规则，并在买家传入两张同类型用户券实例或重复传入同一张用户券实例时显式拒绝。

**Blocked by:** 02

**Status:** ready-for-agent

- [ ] 1 张平台满减用户券实例 + 1 张店铺直减用户券实例均满足模板门槛时，总优惠为两张模板面额之和
- [ ] 同时传入 2 张同类型用户券实例（2 张平台满减或 2 张店铺直减）时被拒绝
- [ ] 传入重复的同一张 `UserCoupon` 标识时被拒绝
```

</ReplayTurn>

<ReplayTurn role="system" label="阶段边界动作：立即 /clear" meta="规划完成 → 进入实施期">

4 张垂直切片工单已全部发布且天生处于 `ready-for-agent` 状态。现在请执行 **`/clear`** 清空整个规划窗口——后续每次开一个全新满血窗口运行 `/implement`，按前沿顺序逐片实现（绝不要再把它们拿去跑 `/triage`）。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

### 任务 A：对照 `sandbox/.scratch` 本地单文件切片样板

```bash
# 查看 4 份独立工单文件与依赖边结构
ls -1 sandbox/.scratch/coupon-stacking/issues/
cat sandbox/.scratch/coupon-stacking/issues/01-single-threshold-coupon.md
cat sandbox/.scratch/coupon-stacking/issues/04-zero-floor-protection.md
```

### 任务 B：对照主仓库 GitHub Issues 原生子工单与阻塞边命令

本仓库父 Spec `#1` 下的 12 张实施工单（`#2`–`#13`）正是按 `/to-tickets` 在 GitHub 原生追踪器落盘的真实案例。你可以在终端用 `gh` CLI 检视原生依赖边查询命令：

```bash
# 1. 查看本仓库开放的前沿工单列表（带 ready-for-agent 标签）
gh issue list --repo atengk/mattpocock-learning --state open --label ready-for-agent

# 2. 查询某张工单当前未关闭的原生阻塞项计数（返回 0 表示处于可立即开工的 Frontier）
gh api repos/atengk/mattpocock-learning/issues/9 --jq .issue_dependencies_summary.blocked_by

# 3. 备忘：创建带原生父子与阻塞关系的 GitHub 工单（gh 2.94+ 语法；旧版改用数据库数值 ID 调 REST API）
# gh issue create --parent 1 --blocked-by 8 --label ready-for-agent --title "..." --body "..."
```

**验收标准**：
- 本地 `.scratch` 模式下，每张切片独占一个 `NN-<slug>.md` 文件，包含 `What to build`、`Blocked by`、`Status: ready-for-agent` 与独立可验证的验收清单；
- GitHub 模式下，能够通过原生阻塞计数精准识别当前可开工的前沿工单（`blocked_by == 0`），且父 Spec `#1` 未被误修改或关闭。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **拿 `/to-tickets` 刚拆完的工单再去跑一遍 `/triage`**
   - 正解：绝对禁止！`/to-tickets` 拆出的工单已经过拷打、接缝确认和 Quiz 审阅，天生自带 `ready-for-agent`；[`/triage`](/02-plan-and-slice/triage) 只服务于外部提报进来的原始 Issue/PR，两条通道是在 `ready-for-agent` 汇合而非串联。
2. **把宽重构强行硬塞成“垂直切片”或一票改完 800 个文件**
   - 症状：改一个核心领域类的构造签名，试图一票全改完导致上下文爆表、合并冲突地狱。
   - 正解：识别到机械宽重构时，直接要求 `/to-tickets` 走 **Expand → 分批 Migrate → Contract** 三段切片（[剧本 4 · 存量架构养护与宽重构](/06-capstone-lab/playbook-04-legacy-architecture-evolution) 提供完整演练）。
3. **本地模式下偷懒把 6 张工单全写进一个 `tickets.md`**
   - 后果：后续逐票 `/implement` 或并发 `/implement-spec` 难以独立认领与跟踪每张票状态。
   - 正解：`Publish the tickets` 节硬性规定——必须一票一文件（`.scratch/<feature-slug>/issues/<NN>-<slug>.md`）。
4. **误信刚关票瞬间的 GitHub 阻塞计数延迟（官方公开摩擦点）**
   - 提醒：GitHub 原生 `issue_dependencies_summary.blocked_by` 在上游工单刚刚关闭后的几秒内偶发缓存延迟；若明知前置票刚关却显示非 0，等几秒重查或直接用 `gh issue view` 核对前置票 `state == "CLOSED"`。

### 上下游联动

- **上游来源**：[/to-spec · 同窗综合规格与前置接缝](/02-plan-and-slice/to-spec)（也可直接消费 [/grill-with-docs](/01-align-and-model/grill-with-docs) 的当前对话）
- **清窗后两条下游执行车道**：[03 · 编码实现与闭环排障（`/implement` 逐票清窗 vs `/implement-spec` 任务图并发）](/03-build-and-debug/)
- **平行的外来汇入车道**：[/triage · 外来工单与外部 PR 分流](/02-plan-and-slice/triage)（同在 `ready-for-agent` 汇入执行期）
