---
title: 00 · 开箱上手与全局心智
order: 1
description: 5 分钟装好 mattpocock/skills v1.3.2，完成仓库初始化，并在学单技能前先建立忠于官方的全局心智地图与阶段边界纪律。
---

# 00 · 开箱上手与全局心智

在动手逐个学习 27 个技能之前，本阶段只帮你完成三件最关键的“防走偏”动作：

1. **装对不装重**：按你常用的 AI 编程工具选对唯一安装通道，彻底避开“托管插件 + 散装技能文件”共存导致的同名覆盖与重复加载。
2. **一次配通仓库**：运行一次 `/setup-matt-pocock-skills`，为仓库写好追踪器、分流标签与领域文档布局指针（并在存在旧版 `CONTEXT.md` 时完成平滑迁移）。
3. **先建拓扑再背命令**：用 `/ask-matt`、聪明区（Smart Zone）与 5 选 1 阶段边界守则建立官方 `v1.3.2` 真实心智，打破“把 27 个技能从头跑到尾”的瀑布误区。

<VpImage
  src="/diagrams/01-official-workflow-topology.png"
  alt="mattpocock/skills v1.3.2 官方全景拓扑图：1 主干 + 3 匝道 + 1 周期养护 + 底层双词表"
  caption="学任何单技能前先记住这张地图：1 条主干流（按聪明区容量分岔）+ 3 条汇入匝道 + 1 条周期架构养护 + 底层双词表与独立工具。"
/>

## 本章 4 篇核心实战指南

<VpCardGrid cols="2">
  <VpCard
    title="1. 多 AI 工具安装与冲突避坑"
    desc="覆盖 Claude Code、Codex、GitHub Copilot、Gemini CLI 及 skills.sh 通用安装，拆解全局/项目级覆盖链与 .scratch/.gitignore 协同坑。"
    icon="i-lucide-download"
    badge="3 分钟搞定"
    badge-type="tip"
    link="/00-quickstart/install-and-conflicts"
  />

  <VpCard
    title="2. /setup-matt-pocock-skills · 仓库初始化"
    desc="本仓库真实初始化与旧版 CONTEXT.md → GLOSSARY.md 迁移对话实录，对比 GitHub 追踪器与 sandbox 本地 Markdown 追踪器。"
    icon="i-lucide-wrench"
    badge="User-invoked"
    badge-type="info"
    link="/00-quickstart/setup-matt-pocock-skills"
  />

  <VpCard
    title="3. /ask-matt · 全局路由与阶段边界心智"
    desc="讲透官方「1 主干 + 3 匝道 + 1 周期养护 + 底层双词表」、~150k 聪明区分水岭与 Continue → /clear → /handoff → Subagent → /compact 决策树。"
    icon="i-lucide-compass"
    badge="心智核心"
    badge-type="purple"
    link="/00-quickstart/ask-matt"
  />

  <VpCard
    title="4. 27 技能全景导图与统一术语速查"
    desc="双 Markmap 可缩放导图（27 技能总图 + 按痛点路由树）、源码级调用依赖图谱、in-progress/misc 目录边界表与统一中英词表。"
    icon="i-lucide-map"
    badge="高频查表"
    badge-type="warning"
    link="/00-quickstart/skills-map-and-glossary"
  />
</VpCardGrid>

## 上手前 30 秒检查本地靶场

本手册所有 `<AgentReplay>` 对话实录与动手验收均基于本仓库自带的 `sandbox/`（Java 21 + Spring Boot 3 + H2，零外部中间件）。建议先跑通默认绿灯基线：

```bash
java -version   # 需 JDK 21+
mvn -version    # 需 Maven 3.9+
cd sandbox && mvn test
```

看到 `Tests run: 26, Failures: 0, Errors: 0` 与 `BUILD SUCCESS` 即表示靶场底座就绪，可直接进入 [多 AI 工具安装与冲突避坑](/00-quickstart/install-and-conflicts)。
