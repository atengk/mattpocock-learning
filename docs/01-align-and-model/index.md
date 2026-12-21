---
title: 01 · 需求对齐与领域建模
order: 1
description: 覆盖 grill-me、grilling、grill-with-docs、domain-modeling、wait-what、to-questionnaire、research、prototype 共 8 个正式技能，解决 AI 编程“还没对齐就开始盲写”的头号痛点。
---

# 01 · 需求对齐与领域建模

解决 AI 编程头号翻车点——**还没对齐边界与术语，就放任 Agent 直接开写代码**。

> **先打破一个误区**：本章收录的 **8 个技能并不是必须按顺序从头跑到尾的 8 道工序**。在 `mattpocock/skills` `v1.3.2` 官方拓扑中，它们分别隶属于**主干流起点**、**底层词汇层**与**按需触发的独立情境工具**——日常仓库研发 80% 的场景只需从 `/grill-with-docs` 一个入口切入，其余技能只在特定卡点按需介入。

<VpImage
  src="/images/stage-01-align-model.jpg"
  alt="01 需求对齐与领域建模阶段概念头图：在编码前厘清设计树前沿与统一领域语言"
  caption="在动手写第一行代码前，先用高压追问清空设计树前沿，把业务概念沉淀为统一领域语言，遇聊不清的状态机则用抛弃式原型证伪。"
/>

## 一眼分清：8 个技能在官方拓扑中的真实定位

> **命名图例**：带 `/`（如 `/grill-with-docs`）表示 **User-invoked**（仅由人手动输入斜杠命令触发）；不带 `/`（如 `grilling`）表示 **Model-invoked**（AI 可按上下文自动加载或被上层技能显式调用）。

| 官方定位层级 | 包含技能（共 8 个） | 触发轴 | 什么时候用它（何时不该用） |
| :--- | :--- | :---: | :--- |
| **主干流起点（Main Flow）** | [`/grill-with-docs`](/01-align-and-model/grill-with-docs) | User-invoked | **有代码仓库时的默认唯一拷打入口**：同时拉起 `grilling` + `domain-modeling`，边聊边更新 `GLOSSARY.md` 与极少量 ADR |
| **底层词汇层（Vocabulary Underneath）** | [`domain-modeling`](/01-align-and-model/domain-modeling) | Model-invoked | 主动维护统一领域语言与三门禁 ADR；通常由 `/grill-with-docs` 等编排者调用，也可在发现“术语用歪了”时单独唤起 |
| **可复用核心原语（Core Primitive）** | [`grilling`](/01-align-and-model/grilling) | Model-invoked | 整套体系所有高压追问流程的唯一事实源（设计树前沿 + 后台查事实）；被 5 个编排技能显式调用 |
| **独立情境工具 · 无仓库构思** | [`/grill-me`](/01-align-and-model/grill-me) | User-invoked | **无代码仓库**时的商业决策、文章大纲、立项构思拷打；只要在仓库里，请改用 `/grill-with-docs` |
| **独立情境工具 · 对话急救** | [`/wait-what`](/01-align-and-model/wait-what) | User-invoked | 任何会话中途 AI 飙黑话、越讲越绕时当场打断，强制用简明短句 + `GLOSSARY.md` 重述 |
| **独立情境工具 · 问外部人** | [`/to-questionnaire`](/01-align-and-model/to-questionnaire) | User-invoked | 拷打到一半发现**答案卡在 PM / 运营 / 客户脑子里**时，同窗生成异步发现问卷 |
| **独立情境工具 · 后台调研** | [`research`](/01-align-and-model/research) | Model-invoked | 需要核验官方文档、协议规格或一手源码时，派发后台独立子代理查证并落盘 Markdown |
| **独立验证插曲 · 抛弃式原型** | [`prototype`](/01-align-and-model/prototype) | Model-invoked | 状态机或界面布局**靠聊天拍不了板**（Ungrillable）时，经 `/handoff` 绕道做出单文件逻辑原型或多变体 UI 原型 |

---

## 本章 8 篇单技能实战指南

<VpCardGrid cols="2">
  <VpCard
    title="1. /grill-me · 无仓库深度拷打"
    desc="无代码目录时的纯构思、立项与架构取舍高压追问，厘清与 /grill-with-docs 的适用边界。"
    icon="i-lucide-flame"
    badge="User-invoked · 独立工具"
    badge-type="info"
    link="/01-align-and-model/grill-me"
  />

  <VpCard
    title="2. grilling · 设计树前沿追问原语"
    desc="剖析设计树（Design Tree）前沿推演、单轮推荐答案格式与“事实归后台子代理、决策归人类”铁律。"
    icon="i-lucide-git-fork"
    badge="Model-invoked · 核心原语"
    badge-type="purple"
    link="/01-align-and-model/grilling"
  />

  <VpCard
    title="3. /grill-with-docs · 仓库内需求拷打"
    desc="主干流高频第一站：双调 grilling + domain-modeling，在 sandbox/ 靶场演示同窗拷打并即时落盘词表与 ADR。"
    icon="i-lucide-file-text"
    badge="User-invoked · 主干起点"
    badge-type="tip"
    link="/01-align-and-model/grill-with-docs"
  />

  <VpCard
    title="4. domain-modeling · 统一词汇与三门禁 ADR"
    desc="区分被动读词表与主动建模，拆解 GLOSSARY.md 强观点格式、单/多上下文布局与 ADR 三门禁过滤标准。"
    icon="i-lucide-book-marked"
    badge="Model-invoked · 底层词表"
    badge-type="purple"
    link="/01-align-and-model/domain-modeling"
  />

  <VpCard
    title="5. /wait-what · 对话失焦即时重述纠偏"
    desc="仅 3 行源码的对话急救器：AI 一旦堆砌黑话立刻打断，强制回扣简化技术表达与 GLOSSARY.md 术语重讲。"
    icon="i-lucide-hand"
    badge="User-invoked · 对话急救"
    badge-type="warning"
    link="/01-align-and-model/wait-what"
  />

  <VpCard
    title="6. /to-questionnaire · 面向他人的发现问卷"
    desc="拷打“发给谁 + 要回什么”而非拷打问题本身，一键产出结构化异步问卷文件 to-questionnaire-<slug>.md。"
    icon="i-lucide-clipboard-list"
    badge="User-invoked · 镜像反转"
    badge-type="info"
    link="/01-align-and-model/to-questionnaire"
  />

  <VpCard
    title="7. research · 后台一手信源调研子代理"
    desc="不污染主窗口的后台只读调研：直溯官方源码与规格文档，对照本仓库真实调研成品落盘带引用笔记。"
    icon="i-lucide-search-check"
    badge="Model-invoked · 后台子代理"
    badge-type="purple"
    link="/01-align-and-model/research"
  />

  <VpCard
    title="8. prototype · 抛弃式逻辑与 UI 原型验证"
    desc="完整拆解 LOGIC.md 单文件 HTML 状态机与 UI.md 多变体切换双分支，直链可交互的零 CDN 订单优惠券原型。"
    icon="i-lucide-flask-conical"
    badge="Model-invoked · 离线交互"
    badge-type="tip"
    link="/01-align-and-model/prototype"
  />
</VpCardGrid>

---

## 快速决策：需求对齐卡住时该喊谁？

- **刚有一个仓库内新需求，单会话能聊完** → 直接跑 [`/grill-with-docs`](/01-align-and-model/grill-with-docs)；聊完如果编码也能在同窗口搞定，直接 `Continue` 进 [03 阶段 `/implement`](/03-build-and-debug/)，如果编码要跨多会话，同窗 `Continue` 进 [02 阶段 `/to-spec` → `/to-tickets`](/02-plan-and-slice/)。
- **迷雾太大，连规划本身一个窗口都聊不完** → 别硬撑 `/grill-with-docs`，改走 [02 阶段 `/wayfinder`](/02-plan-and-slice/) 迷雾探路匝道。
- **聊到一半发现某个状态机怎么说都发虚** → 经 [05 阶段 `/handoff`](/05-collab-and-meta/) 切去独立目录跑 [`prototype`](/01-align-and-model/prototype)，验证后再把结论带回主线。
- **想直接看这些技能在真实项目中怎么串联** → 跳转 [06 · 真实项目多技能实战剧本](/06-capstone-lab/)（剧本 1、剧本 2 与剧本 5）。
