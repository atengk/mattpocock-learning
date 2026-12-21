---
title: 02 · 规格拆解与任务规划
order: 1
description: 覆盖 /to-spec、/to-tickets、/wayfinder、/triage 四个 User-invoked 规划与分流技能，讲透聪明区同窗规划纪律、单会话直通分岔以及两条独立汇入匝道的真实边界。
---

# 02 · 规格拆解与任务规划

当你把需求拷打清楚后，最危险的念头有两种：一是把动辄跨越三五个窗口的大工程硬塞进同一个会话里死磕到底，二是不管改动大小都死板地把规格、探路、分流、拆票全走一遍。本章 4 个技能专门解决**跨会话工程的规格收敛、垂直切片与多入口汇流**。

> **先立三条铁律（彻底破除线性瀑布误区）**：
> 1. **规划三步同窗不断窗**：在 **~150k tokens 聪明区（Smart Zone）**内，[`/grill-with-docs`](/01-align-and-model/grill-with-docs) → [`/to-spec`](/02-plan-and-slice/to-spec) → [`/to-tickets`](/02-plan-and-slice/to-tickets) 必须保持在**同一个未打断上下文窗口**中一气呵成；直到切片工单落盘后，才执行 `/clear` 进入逐票实现。
> 2. **单会话小活果断跳过本章主干**：如果实现本身能在当前同一个聪明区窗口里干净写完，直接从 `/grill-with-docs` 同窗 `Continue` 进 [03 阶段 `/implement`](/03-build-and-debug/)，**不要强行多写一份 Spec 和工单**。
> 3. **`/wayfinder` 与 `/triage` 是按情境切入的汇入匝道（On-ramps），绝非主干必经步骤**：前者专治“连规划本身一个会话都聊不完”的迷雾大项目，后者仅面向**别人提交进来的原始 Issue 与外部 PR**。

<VpImage
  src="/images/stage-02-plan-slice.jpg"
  alt="02 规格拆解与任务规划阶段概念头图：将复杂规划拆解为可验证垂直切片与清晰依赖图"
  caption="把跨会话大需求收敛为前置测试接缝的规格，再切成带原生阻塞边的曳光弹垂直切片；迷雾过重走探路匝道，外来工单走分流匝道。"
/>

## 一眼分清：主干规划 vs 两条汇入匝道

> **命名图例**：带 `/` 表示 **User-invoked**（仅由人手动输入斜杠命令触发）；不带 `/` 表示 **Model-invoked**（AI 可自动加载或被编排技能调用）。

本章全部 4 个技能均属于 **User-invoked**（`disable-model-invocation: true`，零常驻上下文成本，仅由人类显式触发）且全部**硬依赖 [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills)** 提供的追踪器配置（其中 `/wayfinder` 无配置时自动降级到本地 `.scratch/`）：

| 技能 | 官方拓扑角色 | 什么时候进入 | 结束后汇往哪里 |
| :--- | :--- | :--- | :--- |
| [`/to-spec`](/02-plan-and-slice/to-spec) | **主干流 · 多会话规格综合** | 同窗拷打完成（或 `/wayfinder` 地图清空），且编码将跨越多个会话 | **不 `/clear`**，同窗 `Continue` 进 [`/to-tickets`](/02-plan-and-slice/to-tickets) |
| [`/to-tickets`](/02-plan-and-slice/to-tickets) | **主干流 · 曳光弹垂直切片** | Spec 或当前对话方案已定，需要拆成端到端可测工单与阻塞图 | 到达阶段边界 → **`/clear`** → [03 阶段 `/implement` 或 `/implement-spec`](/03-build-and-debug/)（**严禁拿去跑 `/triage`**） |
| [`/wayfinder`](/02-plan-and-slice/wayfinder) | **汇入匝道 1 · 迷雾大项目探路** | 目标模糊且探索工作量远超单个 150k 会话容量 | 逐票消雾清空地图后，**必须汇入 [`/to-spec`](/02-plan-and-slice/to-spec) 坍缩规格** |
| [`/triage`](/02-plan-and-slice/triage) | **汇入匝道 2 · 外来工单/PR 分流** | 团队成员、用户或社区贡献者提进来的原始 Issue / 外部 PR | 打上 `ready-for-agent` + Agent Brief 后，在干净窗口交接 [03 阶段 `/implement`](/03-build-and-debug/) |

---

## 本章 4 篇单技能实战指南

<VpCardGrid cols="2">
  <VpCard
    title="1. /to-spec · 同窗综合规格与前置接缝"
    desc="绝不重复追问：无损综合同窗一手决策或 /wayfinder 地图，先与人类拍板最少最高层测试接缝（Seam），再落盘标准化规格。"
    icon="i-lucide-file-check-2"
    badge="User-invoked · 主干规划"
    badge-type="tip"
    link="/02-plan-and-slice/to-spec"
  />

  <VpCard
    title="2. /to-tickets · 曳光弹垂直切片与阻塞图"
    desc="按垂直切片拆解端到端可验收工单并经 Quiz 把关；正面讲透宽重构的 Expand–Contract 例外、本地 .scratch 单文件与 GitHub 原生阻塞边。"
    icon="i-lucide-list-tree"
    badge="User-invoked · 主干切片"
    badge-type="tip"
    link="/02-plan-and-slice/to-tickets"
  />

  <VpCard
    title="3. /wayfinder · 迷雾大项目决策探路"
    desc="Chart 建图 + 决策票与实施票硬隔离（严禁打 ready-for-agent）+ research 子代理并发烧票例外 + Fog of War 逐步毕业机制。"
    icon="i-lucide-compass"
    badge="User-invoked · 汇入匝道 1"
    badge-type="purple"
    link="/02-plan-and-slice/wayfinder"
  />

  <VpCard
    title="4. /triage · 外来工单与外部 PR 分流"
    desc="仅面向他人提报：代码库与 .out-of-scope 双查重、先复现再细化、持久化 Agent Brief（禁文件路径行号）与严禁重跑自建票红线。"
    icon="i-lucide-inbox"
    badge="User-invoked · 汇入匝道 2"
    badge-type="info"
    link="/02-plan-and-slice/triage"
  />
</VpCardGrid>

---

## 本章配套真实样板（离线 & GitHub 双追踪器就绪）

本仓库同时内置了两套真实可观摩的规划产物，学习本章 4 篇实战页时可随时在终端对照查看：

- **本地 Markdown 离线样板（`sandbox/.scratch/`）**：
  - 主干规格与 4 切片工单：`sandbox/.scratch/coupon-stacking/spec.md` 与 `issues/01-*.md` ~ `04-*.md`（对应 [`/to-spec`](/02-plan-and-slice/to-spec) 与 [`/to-tickets`](/02-plan-and-slice/to-tickets)）
  - 迷雾探路地图与决策票：`sandbox/.scratch/cross-border-fulfillment/map.md` 与 `issues/01-*.md` ~ `02-*.md`（对应 [`/wayfinder`](/02-plan-and-slice/wayfinder)）
- **GitHub Issues 真实生产配置（主仓库根目录）**：
  - `docs/agents/issue-tracker.md`（原生子工单、原生阻塞边、外部 PR 分流开关与探路查询命令）
  - `docs/agents/triage-labels.md`（5 大标准分流标签映射，对应 [`/triage`](/02-plan-and-slice/triage)）
- **多技能贯通实战**：想看本章技能如何串入完整研发闭环，可随时直达 [06 · 真实项目多技能实战剧本](/06-capstone-lab/)（剧本 2、剧本 4、剧本 5 与剧本 6）。
