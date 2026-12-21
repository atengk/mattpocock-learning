---
title: 06 · 真实项目多技能实战剧本
order: 1
description: 彻底打破“27 技能大一统直线瀑布”错觉：基于 sandbox/ 四大自治实验包与离线样板，提供 6 套忠于 mattpocock/skills v1.3.2 官方拓扑的真实项目多技能组合剧本。
---

# 06 · 真实项目多技能实战剧本

读完 27 篇单技能手册后，真正决定工程效率的不再是“背出所有斜杠命令”，而是**面对眼前这个具体需求、故障或存量包袱，一眼知道该组合哪几个技能、在哪个阶段边界该 `Continue`、何时必须 `/clear` 或 `/handoff`**。

> **告别旧版“单线大瀑布”错觉**：官方 `v1.3.2` [`/ask-matt`](/00-quickstart/ask-matt) 明确指出，真实研发从来不是把 `/wayfinder → /to-spec → /to-tickets → /implement → diagnosing-bugs → /improve-codebase-architecture → code-review → pr → /retro` 硬缝成一条直线，而是围绕 **「1 条主干流（按 ~150k 聪明区分岔）+ 3 条汇入匝道 + 1 条周期架构养护 + 底层双词表与独立工具」** 灵活拼装。

<VpImage
  src="/images/stage-06-playbooks.jpg"
  alt="06 真实项目多技能实战剧本阶段概念头图：6 套按情境分流的工程组合剧本协同运转"
  caption="先判情境再挑剧本：单会话小活走主干直通，跨会话大活拆切片并发，线上缺陷走排障匝道，存量代码走架构养护，迷雾大活走探路匝道，外来工单走分流匝道。"
/>

## 5 秒按工程情境选对组合剧本

| 实战剧本 | 你此刻面临的真实情境 | 核心技能组合链 | 关键阶段边界动作 | 配套靶场锚点 |
| :--- | :--- | :--- | :--- | :--- |
| [**剧本 1 · 主干单会话直通流**](/06-capstone-lab/playbook-01-single-session-main-flow) | 需求清晰、单次 ~150k 聪明区能写完的小/中改动 | `/grill-with-docs`（中途 `/wait-what`）→ `/implement`（`tdd` + `code-review`）→ `pr` | **同窗 `Continue`**，果断跳过 `/to-spec` 与 `/to-tickets` | `sandbox/order/` |
| [**剧本 2 · 主干跨会话串行 vs 并发流**](/06-capstone-lab/playbook-02-multi-session-and-concurrency) | 需跨多个窗口交付的完整特性（含状态机验证与业务问卷插曲） | `/grill-with-docs`（`/handoff` + `prototype`、`/to-questionnaire`）→ `/to-spec` → `/to-tickets` → 逐票 `/implement` **或** `/implement-spec` → `pr` → `/retro` | 规划三步**同窗不断窗** → 拆完票**立刻 `/clear`** → 实施期每票清窗或并发 Worktree | `sandbox/coupon/` + `.scratch/coupon-stacking/` + 离线逻辑原型 |
| [**剧本 3 · 疑难 Bug 闭环排障匝道**](/06-capstone-lab/playbook-03-hard-bug-closed-loop) | 偶发并发缺陷、难复现故障或接口性能退化 | `diagnosing-bugs`（6 阶段门禁）→ `/retro`（调 `writing-for-agents`）；缺接缝时另起 `/improve-codebase-architecture` | 全 6 阶段同窗闭环 → **清窗前同窗 `Continue` 跑 `/retro`** | `sandbox/buggy/`（`-Plab-bug`） |
| [**剧本 4 · 存量架构养护与宽重构**](/06-capstone-lab/playbook-04-legacy-architecture-evolution) | 存量老代码浅模块透传臃肿、准备大需求前预重构 | `/grill-with-docs`（冷启动词表）→ `/improve-codebase-architecture`（`codebase-design` + `Design It Twice`）→ `/to-spec` → `/to-tickets`（`Expand–Contract`）→ `/implement` → `pr` | 巡检全程不改代码、每次仅选 1 项收敛 → 汇入主干流 | `sandbox/legacy/` + 离线 HTML 诊断报告 |
| [**剧本 5 · 迷雾大项目探路匝道**](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) | 未知迷雾过重，连规划对齐本身一个会话都聊不完 | `/wayfinder`（`grilling` + `domain-modeling` + 并发 `research` + `prototype`）→ 清图后 `/to-spec #<map>` → `/to-tickets` → 实施 | 建图独占 1 窗 → 每会话 `/clear` **严格只解 1 张决策票** → 清图后必须坍缩进 `/to-spec` | `sandbox/.scratch/cross-border-fulfillment/` |
| [**剧本 6 · 外来工单分流与独立工具锦囊**](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) | 别人提报的原始 Issue/外部 PR、撞密钥墙、跨仓补课与无仓立项 | `/triage` → `/implement` → `pr`；独立微剧本：`wizard`、`/handoff` + `/teach`、`/grill-me` | 分流落 `Agent Brief` 后 **`/clear`** 交接 `/implement`；密钥全程本地盲输 | `docs/agents/issue-tracker.md` + `triage-labels.md` |

---

## 全部 6 套真实项目组合剧本直达

<VpCardGrid cols="2">
  <VpCard
    title="剧本 1 · 主干单会话直通流（order）"
    desc="用 sandbox/order 演示清晰小需求如何同窗 Continue 跳过 Spec/Tickets，中途用 /wait-what 刹住黑话，一路直通 tdd、code-review 与 pr。"
    icon="i-lucide-zap"
    badge="主干直通 · 跳过拆票"
    badge-type="tip"
    link="/06-capstone-lab/playbook-01-single-session-main-flow"
  />

  <VpCard
    title="剧本 2 · 主干跨会话串行 vs 并发流（coupon）"
    desc="用 sandbox/coupon 4 切片与零 CDN 逻辑原型，完整对比逐票 /clear + /implement 与 /implement-spec 多 Worktree 并发，含问卷与复盘闭环。"
    icon="i-lucide-git-branch"
    badge="主干跨窗 · 串并对比"
    badge-type="purple"
    link="/06-capstone-lab/playbook-02-multi-session-and-concurrency"
  />

  <VpCard
    title="剧本 3 · 疑难 Bug 闭环排障匝道（buggy）"
    desc="在 sandbox/buggy 演练 16 线程并发超核销 6 阶段门禁排障、同窗 /retro 沉淀防线，以及缺接缝时如何转入架构巡检。"
    icon="i-lucide-bug-off"
    badge="匝道 3 · 排障闭环"
    badge-type="warning"
    link="/06-capstone-lab/playbook-03-hard-bug-closed-loop"
  />

  <VpCard
    title="剧本 4 · 存量架构养护与宽重构（legacy）"
    desc="老库冷启动词表 + /improve-codebase-architecture 离线诊断报告 + Design It Twice + 宽重构 Expand–Contract 删除测试实战。"
    icon="i-lucide-sparkles"
    badge="周期养护 · 宽重构"
    badge-type="tip"
    link="/06-capstone-lab/playbook-04-legacy-architecture-evolution"
  />

  <VpCard
    title="剧本 5 · 迷雾大项目探路匝道（/wayfinder）"
    desc="基于跨境履约 .scratch 地图演练 Chart 建图、research 并行烧票、Fog of War 逐步毕业、严守决策票边界与清图汇入 /to-spec。"
    icon="i-lucide-compass"
    badge="匝道 1 · 迷雾探路"
    badge-type="info"
    link="/06-capstone-lab/playbook-05-wayfinder-fog-exploration"
  />

  <VpCard
    title="剧本 6 · 外来工单分流与独立工具锦囊"
    desc="演练 /triage 处理外部 Issue/PR、.out-of-scope 沉淀与持久化 Agent Brief，并附 wizard 零泄露向导、/handoff + /teach 补课与 /grill-me。"
    icon="i-lucide-inbox"
    badge="匝道 2 + 独立微剧本"
    badge-type="info"
    link="/06-capstone-lab/playbook-06-triage-and-standalone-toolkit"
  />
</VpCardGrid>

---

## 全站 27 个正式技能 × 6 套组合剧本全覆盖校验矩阵

对照上游 `v1.3.2` 官方全景拓扑图（[`/ask-matt`](/00-quickstart/ask-matt) 与 [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills) 作为所有剧本的前置初始化与入口分流器，其余 25 个技能全部精准编入上述 6 套真实剧本，合计 **2 + 25 = 27 个正式技能零遗漏**）：

<VpImage
  src="/diagrams/01-official-workflow-topology.png"
  alt="mattpocock/skills v1.3.2 官方全景拓扑与 6 套组合剧本映射总图"
  caption="全站双轴闭环：每一条主干分岔、汇入匝道、养护环与独立插曲均可在上方 6 套剧本中找到端到端可运行的 Java 靶场演练。"
/>

| 官方分层（合计 27 个正式技能） | 覆盖技能清单（点击直达单技能实战页） | 对应组合剧本落位 |
| :--- | :--- | :--- |
| **前置初始化与总路由（2）** | [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills)、[`/ask-matt`](/00-quickstart/ask-matt) | 全部 6 套剧本的前置仓库初始化与入口分流器 |
| **主干流（7）** | [`/grill-with-docs`](/01-align-and-model/grill-with-docs)、[`/to-spec`](/02-plan-and-slice/to-spec)、[`/to-tickets`](/02-plan-and-slice/to-tickets)、[`/implement`](/03-build-and-debug/implement)、[`/implement-spec`](/03-build-and-debug/implement-spec)、[`pr`](/04-review-and-evolve/pr)、[`/retro`](/04-review-and-evolve/retro) | [剧本 1](/06-capstone-lab/playbook-01-single-session-main-flow)、[剧本 2](/06-capstone-lab/playbook-02-multi-session-and-concurrency)（及 [剧本 4](/06-capstone-lab/playbook-04-legacy-architecture-evolution) 汇入段） |
| **三条汇入匝道（3）** | [`/wayfinder`](/02-plan-and-slice/wayfinder)、[`/triage`](/02-plan-and-slice/triage)、[`diagnosing-bugs`](/03-build-and-debug/diagnosing-bugs) | [剧本 5](/06-capstone-lab/playbook-05-wayfinder-fog-exploration)、[剧本 6](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit)、[剧本 3](/06-capstone-lab/playbook-03-hard-bug-closed-loop) |
| **周期养护与质量纪律（3）** | [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture)、[`tdd`](/03-build-and-debug/tdd)、[`code-review`](/04-review-and-evolve/code-review) | [剧本 4](/06-capstone-lab/playbook-04-legacy-architecture-evolution)、[剧本 1](/06-capstone-lab/playbook-01-single-session-main-flow)、[剧本 2](/06-capstone-lab/playbook-02-multi-session-and-concurrency) |
| **底层双词汇层（2）** | [`domain-modeling`](/01-align-and-model/domain-modeling)、[`codebase-design`](/04-review-and-evolve/codebase-design) | 贯通全站（核心演练见 [剧本 1](/06-capstone-lab/playbook-01-single-session-main-flow)、[剧本 4](/06-capstone-lab/playbook-04-legacy-architecture-evolution)、[剧本 5](/06-capstone-lab/playbook-05-wayfinder-fog-exploration)） |
| **独立与情境工具（10）** | [`/grill-me`](/01-align-and-model/grill-me)、[`grilling`](/01-align-and-model/grilling)、[`/wait-what`](/01-align-and-model/wait-what)、[`/to-questionnaire`](/01-align-and-model/to-questionnaire)、[`research`](/01-align-and-model/research)、[`prototype`](/01-align-and-model/prototype)、[`/handoff`](/05-collab-and-meta/handoff)、[`/teach`](/05-collab-and-meta/teach)、[`wizard`](/05-collab-and-meta/wizard)、[`writing-for-agents`](/05-collab-and-meta/writing-for-agents) | 按需穿插于 [剧本 1](/06-capstone-lab/playbook-01-single-session-main-flow)（`grilling`、`/wait-what`）、[剧本 2](/06-capstone-lab/playbook-02-multi-session-and-concurrency)（`/handoff`+`prototype`、`/to-questionnaire`）、[剧本 3](/06-capstone-lab/playbook-03-hard-bug-closed-loop)（`writing-for-agents`）、[剧本 5](/06-capstone-lab/playbook-05-wayfinder-fog-exploration)（`grilling`、`research`+`prototype`）与 [剧本 6](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit)（`grilling`、`wizard`、`/handoff`+`/teach`、`/grill-me`） |
