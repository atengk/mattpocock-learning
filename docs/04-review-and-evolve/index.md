---
title: 04 · 评审重构与架构演进
order: 1
description: 覆盖 code-review、codebase-design、/improve-codebase-architecture、pr、/retro 五个正式技能，对抗 AI 加速放大下的浅模块熵增，以双轴评审、深模块词表与会话复盘守住工程质量底线。
---

# 04 · 评审重构与架构演进

AI 让代码生成速度提升了十倍，但也让**浅模块堆叠、无意义透传与规则漂移**以十倍速度腐蚀代码库。本章 5 个技能构成了 `mattpocock/skills` `v1.3.2` 的质量防线与架构复利系统。

> **先认清 5 个技能的真实拓扑位置（并非串行 5 步）**：
> - **交付收口质量阀**：[`code-review`](/04-review-and-evolve/code-review)（双轴并行子代理评审，承接 `tdd` 刻意移交的重构职责）+ [`pr`](/04-review-and-evolve/pr)（零废话视觉摘要 + 单/双向门合并风险定级）+ [`/retro`](/04-review-and-evolve/retro)（清窗前复盘并升级环境，反向瘦身 `AGENTS.md`）。
> - **周期性代码库健康养护**：[`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture) 每隔几天或大需求动手前运行一次，**全程不改一行代码**，用可视化 HTML 报告筛出最值得深化的浅模块并收敛为单项重构想法，重新汇入主干流。
> - **底层架构设计词表**：[`codebase-design`](/04-review-and-evolve/codebase-design) 与 [`domain-modeling`](/01-align-and-model/domain-modeling) 并列为全库**底层双词汇层**；它没有流程护栏，**严禁直接拿来当独立重构指令乱跑**。

<VpImage
  src="/images/stage-04-review-evolve.jpg"
  alt="04 评审重构与架构演进阶段概念头图：以双轴审查、深模块收敛与会话复盘对抗架构熵增"
  caption="把机械规范下沉到 Linter/CI，把判断规范交由轻装上阵的双轴评审，把浅模块周期性收敛为高杠杆深模块。"
/>

## 一眼分清：5 个技能的官方定位与调用关系

> **命名图例**：带 `/`（如 `/improve-codebase-architecture`、`/retro`）表示 **User-invoked**（仅由人手动输入斜杠命令触发）；不带 `/`（如 `code-review`、`pr`）表示 **Model-invoked**（AI 可按上下文自动加载或被上层技能显式调用）。

| 技能 | 触发轴 | 官方拓扑角色 | 显式调用 / 被谁调用 | 一句话精准用法 |
| :--- | :---: | :--- | :--- | :--- |
| [`code-review`](/04-review-and-evolve/code-review) | Model-invoked | **双轴并行评审器** | 派生双独立子代理；被 `/implement`、`/implement-spec` 调用 | 相对固定提交点并行核查 **Standards（含 Fowler 12 坏味道）** 与 **Spec**，独立报告不合并重排 |
| [`codebase-design`](/04-review-and-evolve/codebase-design) | Model-invoked | **底层词汇层（纯参考）** | 被 `/improve-codebase-architecture`、`tdd` 调用 | 定义模块、接口、深度（杠杆）、接缝（Seam）、适配器与局部性词表，附 `Design It Twice` 并发探索 |
| [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture) | User-invoked | **周期性架构养护** | 调 `codebase-design`、`grilling`、`domain-modeling` | YAGNI 热点扫描 + 离线可视化 HTML 报告 + 选 1 项拷打收敛（不改源码），再汇入主干流 |
| [`pr`](/04-review-and-evolve/pr) | Model-invoked | **PR 正文格式规范** | 无（写 PR 正文时由模型自主激活） | 输出最小视觉 Summary、Before/After 硬证据与**单/双向门 + 爆炸半径**风险评估（不替你 push/开 PR） |
| [`/retro`](/04-review-and-evolve/retro) | User-invoked | **会话复盘与环境进化** | 显式调用 `writing-for-agents` | 趁清窗前复盘踩坑摩擦，按严重度提出环境升级建议：机械进 CI、判断进评审规范、`AGENTS.md` 瘦身 |

---

## 本章 5 篇单技能实战指南

<VpCardGrid cols="2">
  <VpCard
    title="1. code-review · 双轴并行代码评审"
    desc="钉死固定提交点，并行派发 Standards（含 Fowler 12 坏味道）与 Spec 双独立子代理，消除同窗确认偏见。"
    icon="i-lucide-git-pull-request-draft"
    badge="Model-invoked · 双轴并行"
    badge-type="purple"
    link="/04-review-and-evolve/code-review"
  />

  <VpCard
    title="2. codebase-design · 深模块与接缝底层词表"
    desc="深度即调用杠杆、删除测试、双适配器证接缝与 Design It Twice 并发探索；正面警示无流程护栏严禁单独乱跑。"
    icon="i-lucide-boxes"
    badge="Model-invoked · 底层词表"
    badge-type="purple"
    link="/04-review-and-evolve/codebase-design"
  />

  <VpCard
    title="3. /improve-codebase-architecture · 周期性架构养护"
    desc="不改一行源码的 YAGNI 热点巡检与单项拷打：内置 sandbox/legacy 零 CDN 离线诊断报告直链、实景截图与浅→深对比图。"
    icon="i-lucide-sparkles"
    badge="User-invoked · 离线报告"
    badge-type="tip"
    link="/04-review-and-evolve/improve-codebase-architecture"
  />

  <VpCard
    title="4. pr · 视觉摘要与单/双向门风险评估"
    desc="跳过客套废话：7 种最小视觉载体选型、S/A 级 Before/After 证据与单向门/双向门可逆性风险定级实战。"
    icon="i-lucide-git-pull-request"
    badge="Model-invoked · 合并评估"
    badge-type="info"
    link="/04-review-and-evolve/pr"
  />

  <VpCard
    title="5. /retro · 会话复盘与环境复利进化"
    desc="拆解“实现窗口最挤、评审窗口最轻”的分流哲学，用 7 类环境诊断清单打造越用越聪明的工程底座。"
    icon="i-lucide-refresh-cw"
    badge="User-invoked · 环境复利"
    badge-type="warning"
    link="/04-review-and-evolve/retro"
  />
</VpCardGrid>

---

## 本章专属靶场：`sandbox/legacy` 五层浅模块与零 CDN 诊断报告

本仓库在 `sandbox/src/main/java/.../legacy/` 中预置了一组五层透传、暴露 13 参数宽接口的浅模块反面案例，以及 5 项默认全绿的黑盒行为锁定测试（`LegacyCheckoutFacadeTest`）：

<VpLinkCard
  title="立即打开：commerce-sandbox 架构深化诊断报告（sandbox/legacy/ 离线演示）"
  desc="100% 零外部 CDN 纯单文件 HTML · 查看 3 张诊断候选卡片、五层横截面与删除测试复现命令"
  href="/demos/legacy-architecture-report.html"
  icon="i-lucide-file-bar-chart-2"
  badge="离线可点 · 新窗打开"
/>

- **对应技能精讲**：结合 [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture) 阅读报告背后的 YAGNI 扫描与单项拷打闭环；
- **多技能完整贯通**：配合 [06 · 真实项目多技能实战剧本（剧本 4 存量架构养护流）](/06-capstone-lab/) 体验老库冷启动 → 报告选型 → `Design It Twice` → 宽重构落地的全流程。
