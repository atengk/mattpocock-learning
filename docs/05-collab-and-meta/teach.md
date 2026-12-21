---
title: /teach · 多会话有状态学习空间
order: 3
description: 面向深度掌握新技能的多会话有状态学习编排器：严守独立学习仓库隔离、以存储强度（提取/间隔/穿插）对抗虚假流畅感，并掌握在工程拷打遇盲区时经 /handoff 跳出补课的官方联动。
---

# `/teach` · 多会话有状态学习空间

随便问 AI 一个概念，它能瞬间吐出 2000 字通俗科普，你读完频频点头——结果三天后写代码依然一头雾水。认知心理学把这种错觉叫做**虚假流畅感（Fluency Strength）**。`/teach` 的设计目标截然相反：把你当前目录变成一座**跨多会话持续演进的有状态个人学习空间**，围绕真实学习动机（`MISSION.md`）与一手资料（`RESOURCES.md`），用极短、精美、带即时反馈的交互课打造经得起时间考验的**存储强度（Storage Strength）**。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 独立多会话学习编排器（Standalone Stateful Learning）· **User-invoked**（`disable-model-invocation: true`） |
| **源码调用关系** | **显式调用谁**：无（内部直接链接 3 份核心格式规范：`MISSION-FORMAT.md`、`RESOURCES-FORMAT.md`、`LEARNING-RECORD-FORMAT.md`；同目录另备 `GLOSSARY-FORMAT.md`，上游 `v1.3.2` 未在主文件直链，需要学习词表时主动点名即可建立）<br>**被谁调用**：无（由人类在**独立学习目录**手动触发） |
| **阶段边界守则** | **必须独占独立学习目录/仓库（严禁混入业务项目代码仓！）**；每一节单课结束后即可 **`/clear`**，下次新会话再进 `/teach` 时 Agent 会自动读 `MISSION.md` 与 `learning-records/` 精准续上最近发展区（ZPD）。<br>**与工程主干流的唯一官方联动**：在工程拷打中途撞上底层知识盲区时，**别打断原工程会话**，用 [`/handoff`](/05-collab-and-meta/handoff) 跳到独立学习目录跑 `/teach` 补课，掌握后再回到原线程继续 |
| **触发指令** | 在专属学习目录输入：`/teach <你想系统学习的主题或目标>`（后续新会话直接输入 `/teach` 即可自动续学下一节） |
| **核心产物** | 7 类有状态学习空间文件：`MISSION.md`、`RESOURCES.md`、`./lessons/0001-*.html`、`./reference/*.html`、`./learning-records/0001-*.md`、`./assets/*`、`NOTES.md` |
| **上游 `v1.3.2` 源码** | [`skills/productivity/teach/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/productivity/teach/SKILL.md) |
| **所属组合剧本** | [剧本 6 · 独立工具锦囊（`/handoff` + `/teach` 跨仓补课）](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) |

---

## 2. 一图看懂流程：知识/技能/智慧三元模型与 7 产物持续进化

```mermaid
flowchart TB
    Start["在独立学习目录输入 /teach {主题}<br/>（严禁在业务代码库根目录运行！）"] --> CheckM{"MISSION.md 与<br/>RESOURCES.md 已就绪?"}
    CheckM -- "否（首次冷启动）" --> Setup["1. 先追问真实学习动机 → 写 MISSION.md<br/>2. 搜索高可信一手资料 → 写 RESOURCES.md<br/>（绝不盲信模型自身参数记忆）"]
    CheckM -- "是（续学新会话）" --> ZPD
    Setup --> ZPD["3. 读取 learning-records/*.md 测算最近发展区（ZPD）<br/>选定“刚好跳一跳够得着”的单一微目标"]

    ZPD --> Assets["4. 先读 ./assets/* 复用既有组件<br/>（共享 CSS / 测验小部件 / 模拟器，绝不重复内联复制）"]
    Assets --> Lesson["5. 生成极短精美单节交互课 ./lessons/{NNNN}-{name}.html<br/>• 知识段：低认知阻力 + 一手引用链接（难度是敌人）<br/>• 技能段：提取/间隔/穿插交互反馈环（难度是工具）<br/>• 测验防剧透：选项字数尽量等长、打乱正确项位置<br/>• 同步沉淀速查卡 ./reference/*.html 与词表"]

    Lesson --> Open["6. 自动打开 HTML 课程由人类实操 + 随时追问 Agent 老师"]
    Open --> Record["7. 写下 ./learning-records/{NNNN}-{name}.md（学习版 ADR）<br/>记录非显而易见洞见与偏好 NOTES.md → 可安全 /clear 待下次续学"]
    Open -.->|"涉及真实世界判断与经验（Wisdom）"| Comm["引导接入高口碑同行社区/实践圈验证"]
```

### 两大反直觉教育原则（源码 `Philosophy` 精华）

1. **知识获取 vs 技能习得，对“难度”的态度截然相反**：
   - **学知识（Knowledge）**：难度是敌人——工作记忆极小，必须用清晰排版（Tufte 风格）、一手引用与简洁类比让你一眼看懂；
   - **练技能（Skills）**：**必要难度（Desirable Difficulty）是工具**——刻意设计**提取练习（不看笔记回忆）**、**间隔复习（Spacing）**与**穿插练习（Interleaving，仅限技能）**，把短暂流畅感锻造成长期**存储强度（Storage Strength）**！
2. **复用组件库（`./assets/*`）让个人课程越学越统一**：
   - 任何两节课都会用到的样式表、测验小部件、状态模拟器都抽进 `./assets/` 共享链接，第一套组件就是共享 CSS，保证学到第 15 节时整座学习仓库像一本统一装帧的私人教材，而不是 15 个画风迥异的一次性网页。

---

## 3. 沙盒实战剧本：工程排障遇并发盲区 → `/handoff` 切去独立学习仓补课

假设研发在排查 `sandbox/buggy` 并发核销或评估 H2 事务隔离时，发现自己对 Java `ConcurrentHashMap.compute` 桶级锁与 CAS 无锁更新的底层语义一知半解。按照官方联动方式，他**不把教程塞进 `mattpocock-learning` 业务仓**，而是用 `/handoff` 切到独立学习目录 `~/learning-java-concurrency/` 运行 `/teach`。

<AgentReplay
  title="跨仓补课联动：在独立学习目录运行 /teach 建立有状态学习空间实录"
  skill="/teach"
  badge="独立目录 ~/learning-java-concurrency/"
  caption="核心看点：/teach 绝不一口气讲完一整本《Java 并发编程实战》，而是先锚定你的真实工程动机、查一手 Javadoc 规范，再生成一节 5 分钟可动手验证的小课并沉淀学习记录。"
>

<ReplayTurn role="user" meta="独立学习目录 Session 1 · 带入工程交接背景">

/teach 我刚从 `sandbox/buggy` 并发排障现场通过 `/handoff` 跳出来补课。我经常分不清 `ConcurrentHashMap` 里 `get+put`、`putIfAbsent` 和 `compute` 到底哪个原子、哪个会丢更新，想系统补牢 Java 内存模型与并发容器原子操作，学完回去修并发 Bug。

</ReplayTurn>

<ReplayTurn role="agent" meta="Session 1 · 先锚定 MISSION.md 与一手 RESOURCES.md">

太清晰的学习动机了！为了保证你学完立刻能反哺排障现场（而非听完就忘），我先为你初始化这座独立学习空间的 3 块底座：

1. **写入 `MISSION.md`**：锚定核心目标——“彻底掌握 JVM 并发原子性边界，能在真实 Spring Boot 服务中一眼识破 Check-Then-Act 竞态并选出正确无全局粗锁原语”；
2. **核验一手信源写入 `RESOURCES.md`**：收录 OpenJDK 21 `ConcurrentHashMap` Javadoc 规范（重点 `compute` 原子重映射与禁止递归修改同表约束）与 JLS Chapter 17（Threads and Locks），绝不依赖二手碎片博客；
3. **沉淀共享组件 `./assets/course.css` + `./assets/quiz.js`**，以及首份压缩速查卡 `./reference/chm-atomic-ops.html`。

现在为你生成第 1 节 5 分钟交互微课 **`./lessons/0001-check-then-act-vs-compute.html`**（紧扣你当前的最近发展区，只攻克“为什么 `ConcurrentHashMap` 自身线程安全却依然会超核销”这 1 个靶点）。

</ReplayTurn>

<ReplayTurn role="tool" summary="生成共享样式组件、第 1 节单文件交互课（含等长防剧透 3 题提取测验）与首条学习记录" meta="独立学习空间落盘">

```text
~/learning-java-concurrency/
├── MISSION.md
├── RESOURCES.md
├── NOTES.md
├── assets/
│   ├── course.css                                  # 共享 Tufte 风格排版样式
│   └── quiz.js                                     # 可复用即时反馈测验组件
├── reference/
│   └── chm-atomic-ops.html                         # 速查表：get/put vs putIfAbsent vs compute
├── lessons/
│   └── 0001-check-then-act-vs-compute.html         # 第 1 课：复合操作竞态 + 3 道等长选项提取测验
└── learning-records/
    └── 0001-compound-action-atomicity-gap.md       # 记录已攻克盲点，供下个会话测算 ZPD
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Session 1 收尾 · 开放互动追问并衔接回工程线">

第 1 课已在浏览器打开！这节课设计了 3 道**等长选项、随机位置**的即时反馈提取测验（强制回忆而非被动阅读），并附上了 OpenJDK 21 `ConcurrentHashMap.compute` 一手文档直链。

做完这 5 分钟小测后，随时可以把卡壳的题抛给我追问；当你彻底打通后，可以直接回到原来的业务工程窗口继续推进 [`diagnosing-bugs`](/03-build-and-debug/diagnosing-bugs)——过两天想深挖 `LockSupport` 或 H2 MVStore 行锁时，再回到这个目录直接敲 `/teach` 即可基于 `learning-records/` 无缝续学第 2 课。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

亲手建一个完全脱离项目代码的独立目录体验一次 `/teach`（千万不要在业务代码库内执行）：

```bash
# 1. 创建独立的个人学习工作区（位于项目代码库之外）
mkdir -p ~/learning-demo && cd ~/learning-demo

# 2. 启动你的 AI 编程工具并运行：
# /teach 我想从零建立对 Git Worktree 底层对象引用与并发开发安全边界的直觉，目标是在使用 /implement-spec 时能自己排查 Worktree 冲突
```

**验收标准**：
- 目录内生成了规范的 `MISSION.md`、`RESOURCES.md`（含 Git 官方文档一手链接而非凭空口述）、`./assets/` 共享组件、`./lessons/0001-*.html`、`./reference/*.html` 与 `./learning-records/0001-*.md`；
- 打开 `0001-*.html` 检查：篇幅精短（5 分钟内可完成）、排版清爽、测验题选项长度均衡无剧透痕迹，且文末提醒你可以向 Agent 老师继续追问；
- **执行 `/clear` 开启第 2 个新会话**，只输入 `/teach` 不重复背景，验证 Agent 是否自动读 `MISSION.md` 与 `learning-records/` 接续推出第 2 课。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **直接在业务代码仓库里顺手敲 `/teach`**
   - 后果：工作区瞬间冒出 `MISSION.md`、`lessons/`、`learning-records/`、`assets/` 一大堆学习文件，既污染 Git 状态又混淆业务 Agent 的导航视野。
   - 正解：永远给每个学习主题建一个独立学习目录或独立个人笔记仓库。
2. **一上来让 `/teach` “帮我一口气生成 20 节完整课程”**
   - 后果：完全违背最近发展区（ZPD）和渐进反馈机制——第 1 节你还没反馈哪块难、哪块简单，后面 19 节全是脱离实际水平的废稿。
   - 正解：严格一节一学一复盘，让每次 `learning-records/` 实时驱动下一节的精准难度。
3. **只看课不动手做提取测验，陷入“看懂了 = 会了”的流畅感陷阱**
   - 正解：认真完成每节单课里的回忆小测与实操任务，并在隔天再次回顾 `./reference/*.html` 速查卡巩固存储强度。

### 上下游联动

- **与工程主干流的唯一官方桥梁**：[`/handoff · 跨界便携交接文档`](/05-collab-and-meta/handoff)（拷打或排障遇到知识盲区时跳出补课，学完再回主线）
- **区分即时重述 vs 系统补课**：只是 AI 刚才说话太绕听不懂 → 当场用 [`/wait-what`](/01-align-and-model/wait-what)；发现是自己底层知识缺口 → 跨目录用 `/teach`
- **查找纯工程客观文档事实**：不需要练手记忆，只想要一份带引用的技术调研报告 → 用 [`research`](/01-align-and-model/research)
