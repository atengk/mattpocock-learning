---
title: 剧本 2 · 主干跨会话串行 vs 并发流（coupon）
order: 3
description: 基于 sandbox/coupon 完整演练跨会话主干研发：规划三步同窗不断窗（穿插 /handoff + prototype 逻辑原型与 /to-questionnaire 问卷）→ /clear → 对比逐票 /implement 与 /implement-spec 并发 Worktree → pr → /retro。
---

# 剧本 2 · 主干跨会话串行 vs 并发流（`sandbox/coupon`）

> **一句话心智**：当一个完整特性跨越多个上下文窗口时，“**规划期死守同窗不断窗，实施期果断 `/clear` 按图推进**”是决定成败的分水岭；遇到聊不清的状态机绕道 `prototype`，遇到外部业务口径卡壳发 `/to-questionnaire`，绝不在主窗口里硬猜瞎磨。

## 1. 剧本任务书与阶段边界全景

| 维度 | 说明 |
| :--- | :--- |
| **靶场锚点** | `sandbox/coupon/`（`CouponPricingSeam` + `CouponPricingSeamTest` 4 切片）+ `sandbox/.scratch/coupon-stacking/`（`spec.md` + `issues/01~04`）+ 零 CDN 逻辑原型 `/demos/order-coupon-prototype.html` |
| **实战目标** | 端到端交付优惠券叠加计价 4 个垂直切片（单券门槛 → 归属状态有效期 → 1 平台 + 1 店铺叠加 → 零元兜底），并在实施阶段对比人控串行与总控并发两种调度模式 |
| **核心技能组合** | **规划同窗**：[`/grill-with-docs`](/01-align-and-model/grill-with-docs)（插曲：[`/handoff`](/05-collab-and-meta/handoff) + [`prototype`](/01-align-and-model/prototype)、[`/to-questionnaire`](/01-align-and-model/to-questionnaire)）→ [`/to-spec`](/02-plan-and-slice/to-spec) → [`/to-tickets`](/02-plan-and-slice/to-tickets)<br>**实施清窗**：逐票 `/clear` + [`/implement`](/03-build-and-debug/implement) **对比** [`/implement-spec`](/03-build-and-debug/implement-spec)（内驱 [`tdd`](/03-build-and-debug/tdd) + [`code-review`](/04-review-and-evolve/code-review)）→ [`pr`](/04-review-and-evolve/pr) → 清窗前 [`/retro`](/04-review-and-evolve/retro)（调 [`writing-for-agents`](/05-collab-and-meta/writing-for-agents)） |

```mermaid
flowchart TB
    subgraph PlanWindow["规划期：同一未打断窗口（Smart Zone ~150k 内，绝不中途 /clear！）"]
        G["1. /grill-with-docs<br/>对齐规则并 Inline 写 sandbox/GLOSSARY.md"]
        G -.->|"状态机边界发虚（Ungrillable）"| DetourP["/handoff → 独立目录 prototype (LOGIC.md)<br/>验完归档 prototype/{name} 分支并带回结论"]
        DetourP -.-> G
        G -.->|"结算分摊口径卡在运营/财务脑中"| DetourQ["同窗 /to-questionnaire<br/>生成异步发现问卷回收答案"]
        DetourQ -.-> G
        G -->|"Continue（不 /clear）"| Spec["2. /to-spec<br/>无追问综合 + 前置钉死唯一接缝 CouponPricingSeam"]
        Spec -->|"Continue（不 /clear）"| Tickets["3. /to-tickets<br/>Quiz 审阅 → 4 份 .scratch 单文件垂直切片 + 阻塞边"]
    end

    Tickets --> Clear["★ 关键阶段边界：立即 /clear 丢弃规划讨论！"]

    Clear --> Fork{"实施调度二选一<br/>（严禁拿自建票去跑 /triage！）"}
    Fork -- "模式 A：人类掌舵（串行稳健）" --> Serial["每张票开全新 /clear 窗口跑 /implement：<br/>01 → 验收 → /clear → 02 → ... → 04<br/>（仅提交不自动关票，严禁同目录双开）"]
    Fork -- "模式 B：总控编排（并发推图）" --> Parallel["全新 /clear 总控窗口跑 /implement-spec：<br/>仓外探索指针 → 唯一集成支 → 多 Worktree 并发 tdd<br/>→ Merger 串行快进 → 收口单次 code-review"]

    Serial --> Ship["收尾交付：pr（视觉摘要 + Two-way Door）→ 清窗前同窗 /retro"]
    Parallel --> Ship
```

---

## 2. 两大关键插曲与并发调度可视化锚点

### 2.1 插曲验证：零 CDN 状态机逻辑原型（`/handoff` → `prototype`）

在规划期如果对“叠加两张券后支付前撤单”和“小额订单用大券触发零元兜底”心存疑虑，立刻用 `/handoff` 绕道独立目录造出纯逻辑模块解耦的离线 HTML 原型，点完确认后再把结论带回 `/to-spec`：

<VpLinkCard
  title="立即体验本剧本逻辑原型：履约订单与优惠券叠加状态机（零 CDN）"
  desc="对应 prototype LOGIC.md 绕道验证产出 · 4 组引导场景 + 自由操作区 + 零元兜底实测"
  href="/demos/order-coupon-prototype.html"
  icon="i-lucide-flask-conical"
  badge="离线可点 · 新窗打开"
/>

### 2.2 实施调度对照：`/implement` 逐票 vs `/implement-spec` 任务图并发 Worktree

当任务图存在多条无文件冲突的并行支路（例如本仓库基建后 `#3` Java 靶场 ∥ `#4` 视觉资产，或业务中互不依赖的多张子工单），`/implement-spec` 通过多 Git Worktree 物理隔离实现真正并发落地：

<VpImage
  src="/diagrams/06-implement-spec-dag-worktrees.png"
  alt="/implement-spec 多 Worktree 并发调度与唯一集成支架构图"
  caption="对比分水岭：/implement 由人逐票 /clear 把关，适合核心串行链（如 coupon 01→02→03→04 循序练手）；/implement-spec 由总控按 Frontier 并发推图并单次评审集成支。"
/>

---

## 3. 串联核心回合实录（规划同窗 → 清窗实施 → 同窗复盘）

<AgentReplay
  title="sandbox/coupon 跨会话主干全流程：从规划不断窗到清窗红绿落地与复盘"
  skill="/grill-with-docs → /to-spec → /to-tickets → /implement"
  badge="sandbox/coupon · 完整跨窗闭环"
  caption="核心看点：严守规划期不断窗、实施期按票清窗、复盘期清窗前同窗这三条上下文卫生纪律。"
>

<ReplayTurn role="user" meta="规划窗口（不断窗）· Round 1">

我们在同一窗口已用 `/grill-with-docs` 对齐完优惠叠加规则，也通过 `/handoff` 绕道 `prototype` 验通了零元兜底、用 `/to-questionnaire` 向运营确认了支付后全额退款口径。现在继续同窗执行 `/to-spec`，再同窗 `/to-tickets`。

</ReplayTurn>

<ReplayTurn role="tool" summary="同窗连续执行 /to-spec（前置确认唯一接缝 CouponPricingSeam）→ /to-tickets（Quiz 批准后落盘 4 份独立切片）" meta="One Unbroken Planning Window">

```text
1. /to-spec 输出：sandbox/.scratch/coupon-stacking/spec.md（唯一测试接缝：CouponPricingSeam.price）
2. /to-tickets 经 Quiz 批准落盘（一票一文件，严禁合并单列表）：
   - sandbox/.scratch/coupon-stacking/issues/01-single-threshold-coupon.md  (Blocked by: None)
   - sandbox/.scratch/coupon-stacking/issues/02-coupon-ownership-and-expiry.md (Blocked by: 01)
   - sandbox/.scratch/coupon-stacking/issues/03-platform-and-store-stacking.md (Blocked by: 02)
   - sandbox/.scratch/coupon-stacking/issues/04-zero-floor-protection.md       (Blocked by: 03)
```

</ReplayTurn>

<ReplayTurn role="system" label="阶段边界动作：立即 /clear" meta="规划完成 → 满血实施">

全部规格与带阻塞边的切片工单已落盘。现在执行 `/clear` 彻底丢弃规划往返噪音。

</ReplayTurn>

<ReplayTurn role="user" meta="实施期 · 模式 A（逐票清窗）或模式 B（并发总控）">

```bash
# 模式 A（串行学习/高人控）：每票新开 /clear 窗口依次执行
/implement sandbox/.scratch/coupon-stacking/issues/01-single-threshold-coupon.md
# ... 人工验收关票 -> /clear -> 依次推进 02、03、04

# 模式 B（多支路大图谱自动推图）：单新窗口交由总控编排
/implement-spec sandbox/.scratch/coupon-stacking/spec.md
```

</ReplayTurn>

<ReplayTurn role="tool" summary="4 个垂直切片逐片红→绿实现，mvn clean test -Plab-tdd 由红转 4/4 全绿，默认基线 26/26 全绿" meta="tdd + code-review + pr">

```bash
cd sandbox
mvn test -Plab-tdd        # 初始 RED：Tests run: 4, Failures: 1, Errors: 3
# 逐片落地 01 -> 02 -> 03 -> 04 最小实现并完成双轴 code-review
mvn clean test -Plab-tdd  # 终态 GREEN：Tests run: 4, Failures: 0, Errors: 0 — BUILD SUCCESS
mvn test                  # 默认基线：Tests run: 26, Failures: 0, Errors: 0 — BUILD SUCCESS
```

</ReplayTurn>

<ReplayTurn role="user" meta="交付收尾 · 清窗前同窗 /retro">

按 `pr` 规范写好 PR 描述提交审核后，趁着刚才写切片 03 踩过一次时间戳缓存坑的上下文还在窗口里，直接跑一次 `/retro`！

</ReplayTurn>

<ReplayTurn role="agent" meta="清窗前同窗复盘：加载 writing-for-agents 输出环境升级提案">

已先调用 `writing-for-agents` 并按严重度输出 2 条轻量提案：① 在 `sandbox/solutions/README.md` 提醒使用 `mvn clean test` 规避增量编译时间戳跳过；② 机械检查全部留在 Maven Surefire Profile，不向 `sandbox/AGENTS.md` 追加多余唠叨。确认采纳后即可 `/clear` 开启下一个独立需求。

</ReplayTurn>

</AgentReplay>

---

## 4. 靶场红绿终端实景与动手命令

<VpImage
  src="/screenshots/sandbox-tdd-red.png"
  alt="sandbox/coupon 初始 TDD 4 切片精准变红 2x 截图"
  caption="切片开工前：mvn test -Plab-tdd 精准报红（Tests run: 4, Failures: 1, Errors: 3）。"
/>

<VpImage
  src="/screenshots/sandbox-tdd-green.png"
  alt="sandbox/coupon 完成 4 切片全部转绿 2x 截图"
  caption="全部 4 个垂直切片落地后：mvn clean test -Plab-tdd 4/4 全绿。"
/>

```bash
# 1. 检视规划期产出的真实本地规格与 4 份独立工单
cat sandbox/.scratch/coupon-stacking/spec.md
ls -1 sandbox/.scratch/coupon-stacking/issues/

# 2. 亲手体验 4 切片从红到绿（并还原骨架）
cd sandbox
mvn test -Plab-tdd
cp solutions/coupon/DefaultCouponPricingSeam.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/coupon/DefaultCouponPricingSeam.java
mvn clean test -Plab-tdd
git checkout -- src/main/java/io/github/atengk/mattpocock/sandbox/coupon/DefaultCouponPricingSeam.java
```

### 关联单技能精读与下一剧本

- **本剧本涉及单技能**：[`/grill-with-docs`](/01-align-and-model/grill-with-docs) · [`/handoff`](/05-collab-and-meta/handoff) · [`prototype`](/01-align-and-model/prototype) · [`/to-questionnaire`](/01-align-and-model/to-questionnaire) · [`/to-spec`](/02-plan-and-slice/to-spec) · [`/to-tickets`](/02-plan-and-slice/to-tickets) · [`/implement`](/03-build-and-debug/implement) · [`/implement-spec`](/03-build-and-debug/implement-spec) · [`tdd`](/03-build-and-debug/tdd) · [`code-review`](/04-review-and-evolve/code-review) · [`pr`](/04-review-and-evolve/pr) · [`/retro`](/04-review-and-evolve/retro) · [`writing-for-agents`](/05-collab-and-meta/writing-for-agents)
- **下一剧本**：如果起点不是新需求而是棘手的线上高并发 Bug？进入 [剧本 3 · 疑难 Bug 闭环排障匝道（`buggy`）](/06-capstone-lab/playbook-03-hard-bug-closed-loop)
