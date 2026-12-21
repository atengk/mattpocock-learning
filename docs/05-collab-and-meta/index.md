---
title: 05 · 跨会话协作与元技能
order: 1
description: 覆盖 /handoff、/teach、writing-for-agents、wizard 四个跨界协作与元能力技能，划清极窄适用边界，彻底纠正滥用交接与堆砌指引文件的常见误区。
---

# 05 · 跨会话协作与元技能

完成本章 4 篇实战页后，你就完整掌握了 `mattpocock/skills` `v1.3.2` 的**全部 27 个正式版技能**。

> **先划清定位边界（绝非研发流水线的最后 4 步）**：本章收录的 4 个技能属于**按特定情境横切触发的独立工具与元能力**——它们分别解决**跨界迁移**（`/handoff`）、**跨仓系统学习**（`/teach`）、**Agent 文档与技能减脂**（`writing-for-agents`）以及**跨越人机密钥操作墙**（`wizard`）四个高度专精的工程场景。切勿把它们当成每次发版必须走一遍的收尾流程。

<VpImage
  src="/images/stage-05-collab-meta.jpg"
  alt="05 跨会话协作与元技能阶段概念头图：跨会话便携交接、有状态学习、元文档减脂与安全人机向导"
  caption="只在真正跨界时用 /handoff，在独立仓库用 /teach 积累存储强度，用 writing-for-agents 保持文档精瘦，用 wizard 守住密钥不进上下文红线。"
/>

## 一眼分清：4 个技能的极窄触发条件与经典误区

> **命名图例**：带 `/`（如 `/handoff`、`/teach`）表示 **User-invoked**（仅由人手动输入斜杠命令触发）；不带 `/`（如 `writing-for-agents`、`wizard`）表示 **Model-invoked**（AI 可按上下文自动加载或被上层技能显式调用）。

| 技能 | 触发轴 | 官方定位 | 真正该用它的时刻 | 必须避开的经典误用 |
| :--- | :---: | :--- | :--- | :--- |
| [`/handoff`](/05-collab-and-meta/handoff) | User-invoked | **阶段边界跨界工具** | 仅限 4 类跨界：换 Harness、换目录（如 `prototype` / `/teach`）、转同事、中途分叉支线 | 同工具同目录拿它替代 `Continue`、`/clear` 或当成“高级 `/compact`” |
| [`/teach`](/05-collab-and-meta/teach) | User-invoked | **独立有状态学习空间** | 独立学习目录多会话深学新技能；或工程拷打遇盲区时经 `/handoff` 跳出补课 | 在业务代码库根目录直接运行，把课程 HTML 混进业务仓库 |
| [`writing-for-agents`](/05-collab-and-meta/writing-for-agents) | Model-invoked | **Agent 文档与技能元参考** | 创建/修改技能、精简 `AGENTS.md`/`CLAUDE.md`，或被 [`/retro`](/04-review-and-evolve/retro) 第 1 步拉入 | 往 `AGENTS.md` 不断堆砌否定句、环境缓存与 No-op 废话 |
| [`wizard`](/05-collab-and-meta/wizard) | Model-invoked | **人机边界向导生成器** | 撞上只有人类能干的第三方控制台点击、凭据申请、CI Secrets 或一次性切换 | 拿来包装 Agent 自己能执行的命令，或让 Agent 直接替你运行向导 |

---

## 本章 4 篇单技能实战指南

<VpCardGrid cols="2">
  <VpCard
    title="1. /handoff · 跨界便携交接文档"
    desc="锚定 5 选 1 阶段边界树第 3 顺位，讲透 4 类极窄跨界场景、OS 临时目录落盘、Suggested skills 与零复制指针纪律。"
    icon="i-lucide-arrow-right-left"
    badge="User-invoked · 仅限跨界"
    badge-type="info"
    link="/05-collab-and-meta/handoff"
  />

  <VpCard
    title="2. /teach · 多会话有状态学习空间"
    desc="拆解 7 类学习空间产物、流畅感 vs 存储强度（提取/间隔/穿插）、独立目录隔离红线与 /handoff 跳出补课联动。"
    icon="i-lucide-graduation-cap"
    badge="User-invoked · 独立仓库"
    badge-type="tip"
    link="/05-collab-and-meta/teach"
  />

  <VpCard
    title="3. writing-for-agents · Agent 文档减脂与技能机制"
    desc="深度剖析上下文指针、双预算权衡、渐进披露、引导词效应与去 No-op 剪枝，结合本仓库 AGENTS.md 正反对比减脂。"
    icon="i-lucide-feather"
    badge="Model-invoked · 元技能"
    badge-type="purple"
    link="/05-collab-and-meta/writing-for-agents"
  />

  <VpCard
    title="4. wizard · 人机密钥墙交互式 Bash 向导"
    desc="拆解固定 template.sh 助手库与 STAGES 编写规范，实现本地盲输密钥直落 .env 与 gh secret、密钥永不进模型上下文。"
    icon="i-lucide-key-round"
    badge="Model-invoked · 密钥隔离"
    badge-type="warning"
    link="/05-collab-and-meta/wizard"
  />
</VpCardGrid>

---

## 通关 27 技能之后：进入 6 套真实项目多技能剧本

当你读完本章全部 4 篇技能页，就已集齐上游 `v1.3.2` 的全部 27 块积木。下一步强烈推荐直接前往 [06 · 真实项目多技能实战剧本](/06-capstone-lab/)，看这些技能如何在真实后端研发、高并发排障、浅模块重构、迷雾探路与外来分流 6 大现场里严丝合缝地协同运转。
