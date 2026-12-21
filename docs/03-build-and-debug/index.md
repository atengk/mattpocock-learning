---
title: 03 · 编码实现与闭环排障
order: 1
description: 覆盖 /implement、/implement-spec、tdd、diagnosing-bugs 四个编码交付与闭环排障技能，区分主干执行器、内嵌测试纪律与故障汇入匝道，并配套 sandbox/coupon 与 sandbox/buggy 实跑练手。
---

# 03 · 编码实现与闭环排障

进入真正写代码与修缺陷的阶段，成败不再取决于“AI 写得有多快”，而取决于**反馈闭环有多紧、上下文有多干净、并发有没有物理隔离**。本章 4 个技能构成了 `mattpocock/skills` `v1.3.2` 最硬核的代码交付与排障引擎。

> **先分清三类完全不同的角色（绝非串联 4 步）**：
> 1. **主干交付执行器二选一（User-invoked）**：[`/implement`](/03-build-and-debug/implement) 由**你当调度员**，单会话直通或每票 `/clear` 逐票受控提交；[`/implement-spec`](/03-build-and-debug/implement-spec) 由**总控 Agent 当调度员**，按任务图前沿并发派生多 Worktree 子代理落地整份规格。
> 2. **内嵌测试纪律（Model-invoked）**：[`tdd`](/03-build-and-debug/tdd) 不是单独跑完就扔的阶段，而是被 `/implement` 与 `/implement-spec` 显式调用、贯穿每一片编码循环的**公共接缝红→绿纪律**（上游已刻意移除 Refactor 阶段，将重构移交评审期）。
> 3. **故障汇入匝道 3（Model-invoked）**：[`diagnosing-bugs`](/03-build-and-debug/diagnosing-bugs) 专门应对线上疑难 Bug、偶发 Flake 与性能退化——强门禁规定**未造出秒级必红反馈闭环前严禁读代码猜原因**，修完后同窗转入 `/retro` 沉淀防线。

<VpImage
  src="/images/stage-03-build-debug.jpg"
  alt="03 编码实现与闭环排障阶段概念头图：围绕紧反馈闭环、多 Worktree 并发与强门禁排障交付可靠代码"
  caption="在预约定的公共接缝上以垂直切片红→绿推进编码；遇疑难缺陷则死磕秒级必红反馈闭环，绝不靠拍脑袋改代码。"
/>

## 一眼选对：4 个技能的官方定位与选型分水岭

> **命名图例**：带 `/`（如 `/implement`）表示 **User-invoked**（仅由人手动输入斜杠命令触发）；不带 `/`（如 `tdd`、`diagnosing-bugs`）表示 **Model-invoked**（AI 可按上下文自动加载或被上层技能显式调用）。

| 技能 | 触发轴 | 官方角色 | 显式调用下级技能 | 适用场景与关键护栏 |
| :--- | :---: | :--- | :--- | :--- |
| [`/implement`](/03-build-and-debug/implement) | User-invoked | **主干流 · 单票受控执行器** | `tdd`、`code-review` | 小需求同窗直通，或跨会话逐票 `/clear` 执行；**仅提交当前分支不自动关票，严禁同目录并发** |
| [`/implement-spec`](/03-build-and-debug/implement-spec) | User-invoked | **主干流 · 任务图并发编排器** | `tdd`（子代理）、`code-review`（集成支） | 整份 Spec + 带原生阻塞边 Tickets 的多 Worktree 并发交付；适合已钉死接缝与热点的任务图 |
| [`tdd`](/03-build-and-debug/tdd) | Model-invoked | **可复用测试纪律** | `codebase-design`（接口存疑时） | 只在预约定公共接缝（Seam）上做垂直切片红→绿循环，严打实现耦合、套套逻辑与水平切片 |
| [`diagnosing-bugs`](/03-build-and-debug/diagnosing-bugs) | Model-invoked | **汇入匝道 3 · 6 阶段排障器** | 无（`v1.3.1` 移除自动转架构巡检） | 疑难缺陷 / 偶发并发 Bug / 性能退化；未拿到必红闭环绝不猜根因，修完后同窗跑 `/retro` |

---

## 本章 4 篇单技能实战指南

<VpCardGrid cols="2">
  <VpCard
    title="1. /implement · 单票受控实现"
    desc="覆盖单会话 Continue 直通与跨会话逐票 /clear 两种用法，讲清仅提交不自动关票、严禁同目录并发与评审固定点细节。"
    icon="i-lucide-play-circle"
    badge="User-invoked · 人工掌舵"
    badge-type="tip"
    link="/03-build-and-debug/implement"
  />

  <VpCard
    title="2. /implement-spec · 任务图并发 Worktree 编排"
    desc="嵌入并发调度架构工程图，完整拆解共享探索指针、唯一集成支、多 Worktree 并发实现、Merger 串行快进与收口单次评审。"
    icon="i-lucide-git-merge"
    badge="User-invoked · 并发编排"
    badge-type="info"
    link="/03-build-and-debug/implement-spec"
  />

  <VpCard
    title="3. tdd · 公共接缝红绿垂直切片"
    desc="结合 sandbox/coupon 4 个垂直切片与 2x 终端红绿截图，破除套套逻辑与水平切片反模式，讲透为何砍掉 Refactor 阶段。"
    icon="i-lucide-test-tube-2"
    badge="Model-invoked · 实跑红绿"
    badge-type="purple"
    link="/03-build-and-debug/tdd"
  />

  <VpCard
    title="4. diagnosing-bugs · 6 阶段强门禁排障匝道"
    desc="结合 sandbox/buggy 16 线程并发超核销复现与修复 2x 截图，完整演练先造必红闭环、最小化、排序假设与 [DEBUG-xxxx] 探针。"
    icon="i-lucide-bug-off"
    badge="Model-invoked · 汇入匝道 3"
    badge-type="warning"
    link="/03-build-and-debug/diagnosing-bugs"
  />
</VpCardGrid>

---

## 本章专属靶场双练手区（零中间件即刻跑红跑绿）

在阅读本章前，你可以先在 `sandbox/` 目录感受隔离 Profile 的威力——默认构建永远 100% 绿灯，按需开启实验标签精准变红：

```bash
cd sandbox

# 1. 默认基线（自动排除 lab-tdd 与 lab-bug，26/26 全绿）
mvn test

# 2. 激活 coupon 4 切片 TDD 练手区（对应 tdd.md；4/4 精准变红）
mvn test -Plab-tdd

# 3. 激活 buggy 16 线程并发超核销排障区（对应 diagnosing-bugs.md；秒级稳定变红）
mvn test -Plab-bug
```

所有实验参考实现均安全存放在脱离 Maven 主编译路径的 `sandbox/solutions/` 中，对照实操后再看 [06 · 真实项目多技能实战剧本](/06-capstone-lab/)（剧本 1、剧本 2、剧本 3）即可融会贯通。
