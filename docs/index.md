---
layout: home
title: 首页
titleTemplate: Matt Pocock Skills 实战手册

hero:
  name: "Matt Pocock Skills"
  text: "真实工程 AI 编程实战手册"
  tagline: "锚定 mattpocock/skills v1.3.2 · 27 个正式技能全覆盖 · 1 主干 + 3 匝道双轴心智 · 配套零依赖 Java 21 + Spring Boot 3 靶场"
  image:
    src: /logo.svg
    alt: Matt Pocock Skills 实战手册
  actions:
    - theme: brand
      text: 5 分钟开箱与全局心智 →
      link: /00-quickstart/
    - theme: alt
      text: 27 技能全景导图
      link: /00-quickstart/skills-map-and-glossary
    - theme: alt
      text: 组合剧本与靶场演练
      link: /06-capstone-lab/

features:
  - icon: 🧭
    title: 打破“线性大瀑布”错觉
    details: 忠实还原上游 v1.3.2 官方拓扑：1 条主干流 + 3 条汇入匝道 + 1 周期架构养护 + 底层双词表，配合 150k 聪明区与 5 选 1 阶段边界守则。
  - icon: 🗺️
    title: 双轴导航：单技能速查 × 真实剧本
    details: 1 技能 1 页覆盖全部 27 个正式版技能（Engineering 20 + Productivity 7），并与 6 套真实项目多技能组合剧本双向直达。
  - icon: ☕
    title: Java 21 + Spring Boot 3 自治靶场
    details: 零外部中间件（纯 H2 + JUnit 5），内置 order 深模块、coupon TDD 4 切片、buggy 16 线程并发排障与 legacy 五层浅模块重构靶子。
  - icon: 📐
    title: 四层可视化与零 CDN 离线演示
    details: 融合统一风格 AI 概念插图、可编辑单源 Draw.io 工程图、原生 Markmap 导图、真实终端红绿截图与断网可点的交互 HTML 产物。
---

<div class="vp-doc" style="max-width: 1152px; margin: 16px auto 0; padding: 0 24px 48px;">

## 一眼看清这本手册：不是“从头跑到尾”的流水线

<VpImage
  src="/images/hero-cover.jpg"
  alt="Matt Pocock Skills 主干高速公路与三条汇入匝道概念主视觉"
  caption="核心工程心智：1 条主干流（Idea → Ship）+ 3 条按情境切入的汇入匝道（迷雾探路 / 外来工单 / 疑难排障），所有技能像积木一样按需组合。"
/>

## 四大 AI 编程翻车痛点 vs 精准技能解药

`mattpocock/skills` 不是为了堆砌流程仪式感，而是为了精准堵住 AI 编码高频踩坑的四个失效模式：

<VpCardGrid cols="2">
  <VpCard
    title="痛点 1：需求模糊直接开写，术语全靠猜"
    desc="同一业务概念在代码里冒出 3 个别名，写到一半才推翻底层设计。"
    icon="i-lucide-message-square-warning"
    badge="对症解药"
    badge-type="tip"
    link="/01-align-and-model/"
  >
    先用 <code>/grill-with-docs</code> 沿设计树前沿逐轮拷打，联手 <code>domain-modeling</code> 实时沉淀 <code>GLOSSARY.md</code> 与三门禁 ADR；超单会话迷雾走 <code>/wayfinder</code>。
  </VpCard>

  <VpCard
    title="痛点 2：单窗口塞爆上下文，越写越糊涂"
    desc="超过 ~150k tokens 聪明区后遗忘早期约定，水平拆任务半途无法验收。"
    icon="i-lucide-layers"
    badge="聪明区与切片"
    badge-type="info"
    link="/00-quickstart/ask-matt"
  >
    单会话小活直接 <code>Continue</code> 到 <code>/implement</code>；跨会话需求同窗产出 <code>/to-spec</code> + <code>/to-tickets</code> 曳光弹垂直切片，实施期逐票 <code>/clear</code> 或 <code>/implement-spec</code> 多 Worktree 并发。
  </VpCard>

  <VpCard
    title="痛点 3：浅模块层层透传，测试一改就红"
    desc="生成五层空壳包装类，单测疯狂 Mock 内部实现或复算被测公式。"
    icon="i-lucide-box"
    badge="深模块与接缝"
    badge-type="purple"
    link="/04-review-and-evolve/"
  >
    在 <code>/to-spec</code> 前置钉死公共接缝（Seam），用 <code>tdd</code> 写黑盒垂直切片；定期跑 <code>/improve-codebase-architecture</code> 与双轴 <code>code-review</code> 保持高杠杆与维护局部性。
  </VpCard>

  <VpCard
    title="痛点 4：修 Bug 靠拍脑袋，同类坑周周踩"
    desc="还没复现就乱改代码，踩完坑又把所有教训堆进 AGENTS.md 撑爆上下文。"
    icon="i-lucide-bug"
    badge="门禁排障与复盘"
    badge-type="warning"
    link="/03-build-and-debug/"
  >
    用 <code>diagnosing-bugs</code> 强制先造秒级必红闭环再读代码；修完清窗前同窗跑 <code>/retro</code>，把机械规则下沉到 Linter/CI、把判断规范移入评审标准、反向瘦身 <code>AGENTS.md</code>。
  </VpCard>
</VpCardGrid>

<VpImage
  src="/diagrams/04-four-failure-modes-vs-skills.png"
  alt="AI 编程四大高频翻车痛点与 mattpocock/skills v1.3.2 精准解药对照图"
  caption="四大工程失效模式 → 对应技能组合 → 可验证交付收益全景对照（点击可放大查看高清原图）。"
/>

## 双轴学习入口：按技能速查 × 按真实项目照做

无论你是想**当场查某个斜杠命令怎么用**，还是想**照着真实后端项目把多技能串起来跑一遍**，都可以从下面两条正交轴直接切入：

<VpCardGrid cols="2">
  <VpCard
    title="轴一 · 5 分钟开箱与全局心智（00 阶段）"
    desc="装好插件、避开全局/项目级技能冲突、运行一次 /setup-matt-pocock-skills，并用 /ask-matt 与 27 技能导图建立不走弯路的路由直觉。"
    icon="i-lucide-rocket"
    badge="新手必读"
    badge-type="tip"
    link="/00-quickstart/"
  />

  <VpCard
    title="轴二 · 6 套真实项目组合剧本（06 阶段）"
    desc="告别孤立学命令：覆盖主干直通流、多会话串行/并发流、并发排障流、浅模块重构流、迷雾探路流与外来工单分流。"
    icon="i-lucide-git-branch"
    badge="实战主线"
    badge-type="purple"
    link="/06-capstone-lab/"
  />
</VpCardGrid>

<VpCardGrid cols="3">
  <VpCard
    title="01 · 需求对齐与领域建模"
    desc="8 技能：grill-me / grilling / grill-with-docs / domain-modeling / wait-what / to-questionnaire / research / prototype"
    icon="i-lucide-compass"
    link="/01-align-and-model/"
  />
  <VpCard
    title="02 · 规格拆解与任务规划"
    desc="4 技能：wayfinder / to-spec / to-tickets / triage"
    icon="i-lucide-list-checks"
    link="/02-plan-and-slice/"
  />
  <VpCard
    title="03 · 编码实现与闭环排障"
    desc="4 技能：implement / implement-spec / tdd / diagnosing-bugs"
    icon="i-lucide-terminal"
    link="/03-build-and-debug/"
  />
  <VpCard
    title="04 · 评审重构与架构演进"
    desc="5 技能：code-review / codebase-design / improve-codebase-architecture / pr / retro"
    icon="i-lucide-shield-check"
    link="/04-review-and-evolve/"
  />
  <VpCard
    title="05 · 跨会话协作与元技能"
    desc="4 技能：handoff / teach / wizard / writing-for-agents"
    icon="i-lucide-repeat"
    link="/05-collab-and-meta/"
  />
  <VpCard
    title="27 技能交互导图与术语表"
    desc="Markmap 可缩放路由树、源码级调用矩阵、in-progress/misc 边界表与全站统一中英词表"
    icon="i-lucide-network"
    badge="高频速查"
    badge-type="info"
    link="/00-quickstart/skills-map-and-glossary"
  />
</VpCardGrid>

## 配套零依赖 Java 21 + Spring Boot 3 实战靶场

克隆本仓库后无需安装 MySQL、Redis 或 Docker，仅凭本机 JDK 21 + Maven 即可在 `sandbox/` 目录立刻跑红跑绿：

```bash
cd sandbox

# 1. 默认全绿基线（26/26：order 双适配器契约 16 + legacy 行为锁定 5 + Money 值对象 5）
mvn test

# 2. 开启 TDD 垂直切片练手区（coupon 4 个切片精准变红；参考答案位于 sandbox/solutions/coupon/）
mvn test -Plab-tdd

# 3. 开启高并发超核销排障练手区（16 线程屏障秒级稳定变红；参考修复位于 sandbox/solutions/buggy/）
mvn test -Plab-bug
```

<VpImage
  src="/screenshots/sandbox-default-green.png"
  alt="sandbox 默认 Maven 测试全绿运行截图"
  caption="默认基线自动排除 lab-tdd 与 lab-bug 变红实验标签，确保任何时候执行 mvn test 均保持 100% 绿灯。"
/>

### 零外部 CDN 离线交互演示（断网亦可直接点开体验）

<VpLinkCard
  title="legacy 浅模块架构深化诊断报告（/improve-codebase-architecture 离线演示）"
  desc="基于 sandbox/legacy/ 真实源码生成，内置五层横截面、内联 SVG 质量对比图与调用图坍缩对比"
  href="/demos/legacy-architecture-report.html"
  icon="i-lucide-file-bar-chart-2"
  badge="零 CDN · 新窗打开"
/>

<VpLinkCard
  title="电商履约订单与优惠券叠加状态机原型（prototype 逻辑演示）"
  desc="纯逻辑模块与页面解耦，支持自由点击、4 组引导式验证场景与零元兜底边界实测"
  href="/demos/order-coupon-prototype.html"
  icon="i-lucide-flask-conical"
  badge="零 CDN · 新窗打开"
/>

</div>
