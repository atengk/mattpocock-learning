---
title: "mattpocock/skills v1.3.2 多技能协同与真实项目工作流一手调研"
description: "基于 mattpocock/skills v1.3.2 全量 27 个正式技能源码、官方文档与发布记录，深度剖析官方阶段路由心智、源码级 Skill 调用拓扑、真实项目组合模式及对本教程站点架构的落地建议。"
---

# `mattpocock/skills`（`v1.3.2`）多技能协同与真实项目工作流一手调研

> **调研基准版本**：`mattpocock/skills` `v1.3.2`（27 个正式版 promoted 技能：`skills/engineering/` 20 个 + `skills/productivity/` 7 个；按调用轴分为 **User-invoked 16 个** + **Model-invoked 11 个**）。
>
> **一手信源范围**：
> - 上游仓库 `v1.3.2` 清单与规范：`.claude-plugin/plugin.json`、`README.md`、`CLAUDE.md`、`CHANGELOG.md`、`GLOSSARY.md`、`SCOPE.md`、`.agents/invocation.md`、`.agents/adr/0001-explicit-setup-pointer-only-for-hard-dependencies.md`
> - 全量 27 个正式技能源码及附属参考文档：`skills/engineering/*/SKILL.md`（含 `ask-matt/PHASE-BOUNDARIES.md`、`codebase-design/DEEPENING.md`、`codebase-design/DESIGN-IT-TWICE.md`、`triage/AGENT-BRIEF.md`、`setup-matt-pocock-skills/issue-tracker-*.md`、`setup-matt-pocock-skills/domain.md`）与 `skills/productivity/*/SKILL.md`（含 `writing-for-agents/SKILL-MECHANICS.md`）
> - 官方人类向指南（对应发布于 `https://aihero.dev/skills-<name>`）：`docs/engineering/*.md` 与 `docs/productivity/*.md`
> - 作者 Matt Pocock 在 [AI Hero (`aihero.dev`)](https://www.aihero.dev) 及 [GitHub Releases](https://github.com/mattpocock/skills/releases) 的一手阐述（Smart Zone、Phase Boundaries、v1.3.0–v1.3.2 演进）

---

## 一、官方阶段模型与路由心智（基于 `ask-matt` 与 `PHASE-BOUNDARIES.md`）

Matt Pocock 在仓库根目录 [`README.md`](https://github.com/mattpocock/skills/blob/v1.3.2/README.md) 开篇即明确反对把工程流程封装成僵化黑盒（原文点名 GSD、BMAD、Spec-Kit 试图“接管整个过程”反而剥夺工程师控制权），而是强调这套技能集是**“小巧、易改、可组合（small, easy to adapt, and composable）”**的积木。

最集中体现作者真实心智模型的，是总路由器 [`skills/engineering/ask-matt/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/ask-matt/SKILL.md) 及其配套文档 [`PHASE-BOUNDARIES.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/ask-matt/PHASE-BOUNDARIES.md) 与官方指南 [`docs/engineering/ask-matt.md`](https://github.com/mattpocock/skills/blob/v1.3.2/docs/engineering/ask-matt.md)。

### 1.1 不是线性瀑布，而是“1 主干 + 3 匝道 + 1 养护 + 1 底层双词表 + 独立工具”

官方在 `docs/engineering/ask-matt.md` 的 **Common questions** 中直言为什么不在 README 里写一张“从头到尾的静态技能顺序表”：

> “A static table would say `wayfinder → to-spec → to-tickets → implement → code-review → retro` and be wrong for most situations. The important parts are the **branches**: is there a codebase, does the build span sessions, can talking settle this question.”
> —— 引自 `docs/engineering/ask-matt.md`（“Isn't there just a list of the skills in the right order?”）

在 `ask-matt/SKILL.md` 中，作者把整个技能体系划分为 **6 个功能定位层级**（外加路由器 `ask-matt` 自身坐镇上方，永不作为某条链中的步骤）：

| 官方心智分层 | 核心定位 | 包含技能（`v1.3.2`） | 关键流转条件 |
| :--- | :--- | :--- | :--- |
| **前置初始化（Precondition）** | 每仓库运行一次，写下 `docs/agents/*` 指针与配置 | `/setup-matt-pocock-skills` | 硬依赖追踪器的技能运行前必须执行一次 |
| **主干流（The main flow: idea → ship）** | 你自己提出想法并交付的最常见路径 | `/grill-with-docs` →（可选 `/handoff` + `/prototype` 绕道）→（分岔：`/to-spec` → `/to-tickets` → `/implement` 或 `/implement-spec`；或直接 `/implement`）→ 内部驱 `tdd` + `code-review` →（如开 PR）`pr` → `/retro` | **是否需要 Spec+Tickets** 取决于构建是否跨多个会话；**是否绕道 Prototype** 取决于靠聊天能否拍板 |
| **三条汇入匝道（On-ramps）** | 处理不同起点的输入，产出中间产物后汇入主干流 | ① 外来工单/PR：`/triage`<br>② 疑难 Bug/性能退化：`diagnosing-bugs`<br>③ 超出单会话容量的迷雾大活：`/wayfinder` | `triage` 产出 `ready-for-agent` 后交给 `/implement`；`wayfinder` 清空地图后汇入 `/to-spec`；`diagnosing-bugs` 修完后接 `/retro`（缺接缝才另起架构巡检） |
| **代码库健康养护（Codebase health）** | 非功能开发的周期性结构巡检（每几天或大需求前） | `/improve-codebase-architecture` | **只出报告和决策，不改代码**；选中候选项后产出一个 idea，重新进入主干流（`/grill-with-docs` 或 `/to-spec`） |
| **底层词汇纪律层（Vocabulary underneath）** | 在其他技能下方运行的单一事实词表 | `domain-modeling`（业务领域词表与 ADR）<br>`codebase-design`（深模块与接缝词表） | 当“词不对”而非“流程不对”时直接调用，或由上层编排技能通过 Skill tool 拉入 |
| **独立与横切工具（Standalone）** | 脱离主干链条、随时按需切入的专用工具 | `/grill-me`、`grilling`、`prototype`、`research`、`/to-questionnaire`、`wizard`、`/wait-what`、`/teach`、`writing-for-agents`（以及边界工具 `/handoff`） | 各自解决单一明确情境，产物可按需反哺回主干流 |

```mermaid
flowchart TB
    Setup["前置初始化: /setup-matt-pocock-skills\n(写 docs/agents/* 与 AGENTS.md 导航块)"]
    Router["顶层路由器: /ask-matt\n(只给路径与边界建议，永不替你执行)"]

    subgraph OnRamps["三条汇入匝道 (On-ramps)"]
        Wayfinder["/wayfinder\n超出单会话的迷雾大项目\n(决策票地图，只定决策不写代码)"]
        Triage["/triage\n别人提的 Bug/需求/外部PR\n(状态机 + 复现 + Agent Brief)"]
        Bug["diagnosing-bugs\n疑难 Bug / 性能退化\n(6 阶段门禁: 先造红灯紧闭环)"]
    end

    subgraph Health["代码库周期养护 (Codebase health)"]
        Arch["/improve-codebase-architecture\nYAGNI 热点扫描 + HTML 报告\n(不改代码，产出深化候选项)"]
    end

    subgraph MainFlow["主干流 (The main flow: idea → ship)"]
        Grill["/grill-with-docs\n单会话深度拷打 + 同步落盘 GLOSSARY/ADR"]
        ProtoBranch{"聊天能拍板吗?"}
        ProtoDetour["/handoff 往返 + prototype\n(独立目录跑完留 prototype/ 分支一手源)"]
        MultiBranch{"构建跨多个会话吗?"}
        Spec["/to-spec\n无追问综合决策 + 前置定 Test Seams"]
        Tickets["/to-tickets\n曳光弹垂直切片 + 原生阻塞边 + Quiz"]
        ExecBranch{"人工逐票 vs 并发编排?"}
        ImplOne["/implement (逐票 /clear)\n单工单干净窗口执行"]
        ImplSpec["/implement-spec (单次编排)\n任务图 Frontier 并发 + Worktree + 集成支"]
        PR["pr (模型自动触发)\n最小视觉摘要 + Before/After + 单/双向门"]
        Retro["/retro\n复盘会话，升级环境而非改代码"]
    end

    subgraph Underneath["底层双词汇层 (Vocabulary underneath)"]
        DM["domain-modeling\n业务术语 GLOSSARY + 三门禁 ADR"]
        CD["codebase-design\n深模块 / Seam / Adapter / Leverage"]
    end

    Setup -.->|"配置硬依赖"| MainFlow
    Setup -.->|"配置硬依赖"| OnRamps
    Router -.->|"按情境指路"| MainFlow
    Router -.->|"按情境指路"| OnRamps
    Router -.->|"按情境指路"| Health

    Arch -->|"选中候选项形成想法"| Grill
    Arch -.->|"已拷打收敛直接出规格"| Spec
    Wayfinder -->|"清空地图后坍缩交接"| Spec
    Grill --> ProtoBranch
    ProtoBranch -->|"否 (Ungrillable)"| ProtoDetour
    ProtoDetour -->|"带回一手结论"| Grill
    ProtoBranch -->|"是"| MultiBranch
    MultiBranch -->|"否 (单会话能做完)"| ImplOne
    MultiBranch -->|"是 (跨会话)"| Spec
    Spec -->|"同窗口不清空"| Tickets
    Tickets --> ExecBranch
    ExecBranch -->|"人控节奏"| ImplOne
    ExecBranch -->|"并发全量"| ImplSpec
    Triage -->|"打上 ready-for-agent"| ImplOne
    ImplOne --> PR
    ImplSpec --> PR
    PR --> Retro
    Bug -->|"修完后同会话复盘防线"| Retro
    Bug -.->|"Phase 5 发现缺少正确 Seam"| Arch

    MainFlow -.->|"底层约束"| Underneath
    OnRamps -.->|"底层约束"| Underneath
    Health -.->|"底层约束"| Underneath
```

### 1.2 核心架构不变量：User-invoked（编排者）vs Model-invoked（可复用纪律）

根据 [`.agents/invocation.md`](https://github.com/mattpocock/skills/blob/v1.3.2/.agents/invocation.md)、[`skills/productivity/writing-for-agents/SKILL-MECHANICS.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/productivity/writing-for-agents/SKILL-MECHANICS.md) 及 `CHANGELOG.md`（`v1.3.0` PR #878 与 #880），整个技能集按**谁能调用它**切分为两层，对应两类预算权衡（**Context Load 上下文负荷** vs **Cognitive Load 人类认知负荷**）：

1. **User-invoked（16 个）**：在 Frontmatter 标记 `disable-model-invocation: true`（Codex 对应 `agents/openai.yaml` 中 `policy.allow_implicit_invocation: false`）。
   - **零常驻上下文成本**，描述被排除出模型可见技能列表；代价是人类必须记住它存在（这正是路由器 `/ask-matt` 存在的原因）。
   - **硬性不变量**：**任何其他技能（无论 User-invoked 还是 Model-invoked）都绝不能调用一个 User-invoked 技能**。如果某步前置依赖 User-invoked 技能（例如 `setup-matt-pocock-skills`），源码只能写“告诉用户去运行 `/setup-matt-pocock-skills`”，绝不能写 `Call the Skill tool`（PR #880 专门修复了历史上 6 处违反此不变量的 Bug，包括移除 `diagnosing-bugs` Phase 6 对 `improve-codebase-architecture` 的非法交接）。
   - 职责：**编排阶段与流程（orchestrate）**，控制人机检查点。
2. **Model-invoked（11 个）**：省略禁用标志，保留富含触发条件的 `description`（作为常驻 Context Pointer），**人类可手动输入，模型也可按情境自主激活，且其他技能可通过显式 `Call the Skill tool with "<name>"` 调用**。
   - 职责：**承载可复用的工程纪律、专家原语、共享词表或输出规范**（如 `grilling`、`domain-modeling`、`codebase-design`、`tdd`、`code-review`、`pr`、`writing-for-agents`、`diagnosing-bugs`、`prototype`、`research`、`wizard`）。

> **来自 `v1.3.0` PR #878 的关键演进**：以前在技能正文里写“run `/grilling`”这类自然语言斜杠提示，模型经常漏加载依赖技能（这是 `grill-with-docs` 被投诉最多的故障）；`v1.3.0` 起全部跨技能显式调用统一改为工具级指令 `Call the Skill tool with "<name>"`，且需要同时加载两个技能时必须显式要求调用两次（`Call the Skill tool twice, for "grilling" and "domain-modeling"`）。

### 1.3 阶段边界（Phase Boundaries）与上下文卫生（Context Hygiene）

这是 `v1.2.0`–`v1.3.2` 体系中最具工程含金量、却最容易在外部转述中被遗漏的机制（信源：`ask-matt/SKILL.md`、`ask-matt/PHASE-BOUNDARIES.md`、`docs/engineering/ask-matt.md`、`docs/productivity/handoff.md`、`aihero.dev/ai-coding-dictionary/smart-zone`）：

#### （1）Smart Zone（~150k tokens）与“何时不断窗、何时必须清窗”

- **规划三步不断窗**：`grill-with-docs` → `to-spec` → `to-tickets` 必须保持在**同一个未打断的上下文窗口（one unbroken context window）**里完成。原因有二：
  1. `grill-with-docs` 落盘的 `GLOSSARY.md` 只存术语、ADR 只存极少数不可逆权衡，**绝大多数具体业务/边界决策仅存在于当前对话窗口中**（`docs/engineering/grill-with-docs.md`），不断窗才能让 `to-spec` 作为**一手源（Primary Source）**无损综合；
  2. `to-spec` 与 `to-tickets` 同窗口执行，可避免巨型 Spec 从远程 Issue Tracker 拉取时被截断（`docs/engineering/to-spec.md` 与 `to-tickets.md` 均明确点出此坑）。
- **Smart Zone 逃生阀**：前沿模型在约 **150k tokens** 内推理最敏锐（Smart Zone，超过后进入注意力和指令遵循能力退化的 Dumb Zone）。如果在完成 `/to-tickets` 之前窗口已经逼近 150k，不要硬撑，在最近的**阶段边界**执行 `/compact` 后继续（注意：不是用 `/handoff`）。
- **实现阶段按票清窗**：一旦 `/to-tickets` 产出相互独立、带阻塞边的曳光弹工单，每个 `/implement` 都在 `/clear` 后的全新窗口中启动——前一张票的上下文已经是一次性可丢弃垃圾。
- **复盘阶段看齐会话**：`/retro` 最好在刚跑完且遇到波折的**同一会话、执行 `/clear` 之前**运行（此时挣扎过程仍作为一手源留在窗口中）；若已清空或超 Smart Zone，则新开会话并显式指向旧会话日志路径（`ask-matt/SKILL.md`、`docs/engineering/retro.md`）。

#### （2）阶段边界 5 选 1 有序决策树（`PHASE-BOUNDARIES.md`）

作者将**阶段（Phase）**刻意定义为体感边界：*当你心想“好，这块搞定了”的那个时刻*。**只能在阶段边界做上下文去留决策**；阶段中途绝不 `/compact`（只会做两件事：继续，或把剩余子任务拆给 Subagent）。

到达阶段边界时，必须**从上到下依次发问，第一个“是”胜出**：

| 判定顺位 | 决策问题 | 对应动作 | 背后的一手源/二手源经济学 |
| :---: | :--- | :--- | :--- |
| **1** | **能否在当前会话继续？**<br>（下一阶段需要本阶段的一手原始推演，且 Smart Zone ~150k 仍有余量，例如 `grilling → implement`） | **Continue** | **唯一保留一手源（Primary Source）的选项**，零成本、零失真；必须最先排除它，才考虑下面四种有损切换 |
| **2** | **当前上下文对下一步是否完全无关？**<br>（探索、死胡同、决策已归档完毕，例如做完一张 Ticket 准备做下一张） | **`/clear`** | 最廉价的切窗方式，立刻归还完整窗口（且旧会话仍可恢复）；但风险是**单向的**——清掉仍需保留的上下文会永久丢失“Why” |
| **3** | **工作是否必须“跨界迁移”？**<br>仅限 4 种窄场景：① 换 Harness（Claude → Codex）；② 换目录/仓库（典型是去独立目录跑 Prototype 或 Teach）；③ 发给人类同事；④ 阶段中途分叉一个支线任务不打断主线 | **`/handoff`** | 买的是**可移植性（Portability）**而非压缩率。文件写到系统临时目录（`$TMPDIR` / `%TEMP%`），通过路径/URL 引用 Spec/ADR/Issue 不复制正文。**官方明言：早期 `/handoff` 被过度神化，不跨界时根本不需要它** |
| **4** | **下一步能否完全 AFK（脱离人工干预）完成？**<br>（边界收窄、无需中途纠偏，例如自动代码评审、文档调研） | **Subagent** | 派发**全新上下文窗口**的子代理独立干活并带回报告，主会话完全不被污染（`v1.3.2` PR #1341 专门加固所有子代理技能禁止 Fork 父上下文） |
| **5** | **以上皆否？**<br>（上下文仍相关 + 同 Harness + 同目录 + 仍需人在环中） | **`/compact`** | **兜底默认项（Default），绝非首选（Not the first reach）**。附带定向指令（如 `/compact we're going to QA this area`）。把 `/compact` 当第一反应会导致新会话对被摘要压平的决策产生“自信的错误” |

### 1.4 仓库初始化的硬依赖 vs 软依赖分层

根据 [`.agents/adr/0001-explicit-setup-pointer-only-for-hard-dependencies.md`](https://github.com/mattpocock/skills/blob/v1.3.2/.agents/adr/0001-explicit-setup-pointer-only-for-hard-dependencies.md) 与 `skills/engineering/setup-matt-pocock-skills/SKILL.md`：

- **硬依赖 `setup-matt-pocock-skills`（6 个）**：`to-spec`、`to-tickets`、`triage`、`wayfinder`、`implement-spec`、`code-review`（其中 `code-review` 的 Spec 轴在通过 Commit 引用查 Issue 时依赖 tracker doc，手传路径可降级；`wayfinder` 未配置时降级到本地 Markdown）。这些技能在 `SKILL.md` 中显式写出缺失提示：*“If not, tell the user to run `/setup-matt-pocock-skills`”*。
- **软依赖 `GLOSSARY.md` / `docs/adr/`（被动消费）**：`diagnosing-bugs`、`tdd`、`improve-codebase-architecture`、`pr`、`wait-what`、`codebase-design`、`to-spec`、`to-tickets`、`triage` 等均会按 `docs/agents/domain.md` 被动读取词表与 ADR；文件不存在时静默继续，不报错也不强求提前建好。
- **区分被动消费 vs 主动建模**（`.agents/invocation.md`）：仅读取 `GLOSSARY.md` 来统一用词只需一行提示，不算调用 `domain-modeling`；只有边聊边质疑术语、设计边界场景、实时写入 `GLOSSARY.md` 与评估 ADR 三门禁，才是激活 `domain-modeling`。

---

## 二、27 个正式技能的真实源码依赖与触发拓扑

以下矩阵与拓扑图严格对照 `v1.3.2` `.claude-plugin/plugin.json` 及全部 27 个技能目录内所有 `.md` 源码核验生成。

### 2.1 显式 `Skill` Tool 调用拓扑图（忠实还原源码级调用边）

全量 27 个技能中，**实际包含显式 `Call the Skill tool` 指令的共有 9 个技能**（8 个 User-invoked 编排者 + 1 个 Model-invoked 技能 `tdd`），指向 **7 个 Model-invoked 原语/纪律技能**；**没有任何一条边指向 User-invoked 技能**（100% 遵守 `.agents/invocation.md` 架构不变量）。

```mermaid
flowchart LR
    subgraph UserOrchestrators["User-invoked 编排者 (显式调用 Skill tool)"]
        GM["/grill-me"]
        GWD["/grill-with-docs"]
        TRI["/triage"]
        WF["/wayfinder"]
        ICA["/improve-codebase-architecture"]
        IMP["/implement"]
        IMPS["/implement-spec"]
        RET["/retro"]
    end

    subgraph ModelPrimitives["Model-invoked 原语与参考纪律"]
        GR["grilling\n(设计树 Frontier 追问原语)"]
        DM["domain-modeling\n(主动词表 GLOSSARY + ADR)"]
        CD["codebase-design\n(深模块/Seam词表 + Design It Twice)"]
        RES["research\n(后台一手信源调研)"]
        PRO["prototype\n(单HTML逻辑 / 多变体UI)"]
        TDD["tdd\n(预约定 Seam 红绿垂直切片)"]
        CR["code-review\n(双轴并行: Standards + Spec)"]
        WFA["writing-for-agents\n(Agent文档写作与减脂法则)"]
    end

    GM -->|"Call Skill"| GR
    GWD -->|"Call Skill x2"| GR
    GWD -->|"Call Skill x2"| DM
    TRI -->|"需细化时 Call Skill x2"| GR
    TRI -->|"需细化时 Call Skill x2"| DM
    WF -->|"建图 & grilling票 Call Skill x2"| GR
    WF -->|"建图 & grilling票 Call Skill x2"| DM
    WF -->|"research票 并发子代理"| RES
    WF -->|"prototype票"| PRO
    ICA -->|"选定候选后追问"| GR
    ICA -->|"选定候选后更新词表/ADR"| DM
    ICA -->|"架构词表 & Design-It-Twice"| CD
    IMP -->|"按预约定 Seam 编码"| TDD
    IMP -->|"提交前审查"| CR
    IMPS -->|"各 Worktree 子代理"| TDD
    IMPS -->|"集成支合并后跑一次"| CR
    RET -->|"第1步加载写作指南"| WFA
    TDD -.->|"接口/Seam 存疑时(Model调Model)"| CD
```

> **源码核验补充说明**：
> - `wayfinder` 在执行某张决策票时，还会额外执行 `call the Skill tool for whichever skills the ## Notes block names`（动态加载地图 `## Notes` 中约定的项目级技能）。
> - `handoff` 本身在当前回合不调用任何 Skill tool，但要求在生成的交接文件中写入 **Suggested skills** 一节，点名**下一个新会话的 Agent** 应当调用哪些 Skill tool（`skills/productivity/handoff/SKILL.md` L10）。
> - `pr`、`wizard`、`diagnosing-bugs` 三个 Model-invoked 技能**未被任何其他技能硬编码调用**，而是通过其 `description` 中的触发分支由模型按需自主激活（或由人类手动输入斜杠命令触发）。

### 2.2 全量 27 个正式技能角色、依赖与状态全景矩阵

#### A. Engineering · User-invoked（11 个，编排与控制流）

| 技能名 | 官方定位 | 显式调用 Skill tool | 追踪器/配置硬依赖 | 独立上下文 Subagent | 核心输入 → 持久产物 |
| :--- | :--- | :--- | :---: | :---: | :--- |
| `ask-matt` | 顶层总路由器 | 无（仅建议人类输入命令） | 无（路由引用配置） | 无（建议中含 Subagent 选项） | 现状描述 → 推荐 Flow + 阶段边界策略 |
| `setup-matt-pocock-skills` | 每仓库一次性初始化 | 无 | 自身即配置生成器 | 无 | 仓库扫描 + 1–3 次确认 → `docs/agents/*.md` + `CLAUDE.md`/`AGENTS.md` 块 |
| `grill-with-docs` | 主干流起点（有仓库拷打） | `grilling`、`domain-modeling` | 软依赖（惰性建文件） | 经 `grilling` 派发查事实子代理 | 想法/仓库 → 实时更新 `GLOSSARY.md` + 少量 `docs/adr/` + 同窗共识 |
| `to-spec` | 多会话规格综合（无追问） | 无 | **硬依赖** | 无 | 当前对话或 `#<map>` → 先核验 Seams → 追踪器 Spec Issue（打 `ready-for-agent`） |
| `to-tickets` | 垂直切片拆票与阻塞图 | 无 | **硬依赖** | 无 | Spec/计划/当前对话 → Quiz 确认 → 独立单文件 `.scratch/.../issues/<NN>-*.md` 或原生阻塞子 Issue |
| `implement` | 单票/小需求串行实现 | `tdd`、`code-review` | 软依赖（读票需 tracker） | 经 `code-review` 派生双轴子代理 | 单张 Ticket / Spec / 同窗计划 → 当前分支 Commit（**不自动关票**） |
| `implement-spec` | 整份 Spec 任务图并发编排 | `tdd`（子代理）、`code-review`（集成支） | **硬依赖** | **核心机制**：探索/实现/合并多 Worktree 子代理 | Spec + 带阻塞边 Tickets → 单条集成支 + 解决工单（按需开 Draft→Ready PR） |
| `wayfinder` | 超单会话迷雾大项目探路 | `grilling`、`domain-modeling`、`research`、`prototype` + `Notes` 指定 | **硬依赖**（无配置降级本地） | 建图后并行派发 `research` 子代理 | 模糊大目标 → `wayfinder:map` 索引 + 4 类决策票（只定决策，不交付代码） |
| `triage` | 外来 Issue / 外部 PR 分流状态机 | `grilling`、`domain-modeling`（需细化时） | **硬依赖** | 经 `grilling` 派生 | 未标/待分流外源 Issue/PR → 唯一分类+状态标签 + 持久 Agent Brief / `.out-of-scope/` |
| `improve-codebase-architecture` | 周期性深模块巡检（不改代码） | `codebase-design`、`grilling`、`domain-modeling` | 软依赖（读 `GLOSSARY`/ADR） | 独立探索子代理 + `Design It Twice` 并行子代理 | 指定方向或近 20 条 Git 提交热点 → 临时目录可视化 HTML 报告 → 选 1 项拷打定决策 |
| `retro` | 会话复盘与 Agent 环境进化 | `writing-for-agents` | 无 | 无 | 当前会话或历史会话日志 → 按严重度排序的环境改进提案（不自动改动） |

#### B. Engineering · Model-invoked（9 个，可复用纪律与专家工具）

| 技能名 | 官方定位 | 显式调用 Skill tool | 被谁显式调用 | 独立上下文 Subagent | 本质属性（驱动器 vs 参考纪律） |
| :--- | :--- | :--- | :--- | :---: | :--- |
| `tdd` | 预约定 Seam 的红-绿循环纪律 | `codebase-design`（接口存疑时） | `implement`、`implement-spec` | 无 | **参考纪律**（需你或 `implement` 驱动；**已砍掉 Refactor 阶段**，转交 `code-review`） |
| `code-review` | 相对固定点的双轴并行评审 | 无 | `implement`、`implement-spec` | **强制**：Standards + Spec 前台并行双子代理 | **审查执行器**（仅审 `git diff <fixed-point>...HEAD`，不审未提交改动） |
| `domain-modeling` | 底层词汇层（业务语言与 ADR） | 无 | `grill-with-docs`、`triage`、`wayfinder`、`improve-codebase-architecture` | 无 | **主动参考纪律**（边聊边写 `GLOSSARY.md` + 严格三门禁 ADR） |
| `codebase-design` | 底层词汇层（深模块与接缝） | 无 | `improve-codebase-architecture`、`tdd` | `DESIGN-IT-TWICE.md` 派发 3+ 并行设计子代理 | **纯参考词表，无流程护栏**（**严禁直接作为独立任务驱动器**，见踩坑说明） |
| `diagnosing-bugs` | 疑难 Bug / 性能退化 6 阶段门禁 | 无 | 无（模型按“报错/卡慢/调试”自动触发） | 无 | **6 阶段强门禁排障器**（无红灯紧闭环严禁猜原因；修完后人工接 `/retro`） |
| `prototype` | 一次性可运行设计验证 | 无 | `wayfinder`（`prototype` 票） | 无 | **双分支验证器**（逻辑用单 HTML，UI 用单路由多变体；归档 `prototype/<name>` 分支作一手源） |
| `research` | 后台一手信源调研落盘 | 无 | `wayfinder`（`research` 票） | **强制**：后台独立窗口子代理 | **委托调研器**（只信官方源码/文档/规格，产带引用 Markdown） |
| `pr` | PR 正文视觉与风险规范 | 无 | 无（模型写 PR 时自动触发） | 无 | **纯输出格式规范**（不推分支不开 PR；Summary 最小视觉 + Evidence + 单/双向门） |
| `wizard` | 人机边界交互式 Bash 向导生成 | 无 | 无（模型撞上“必须人类点击/填密钥”墙时自动触发） | 无 | **向导生成器**（基于固定 `template.sh` 写 Stages；只生成静检，永不替人执行） |

#### C. Productivity · User-invoked（5 个）与 Model-invoked（2 个）

| 技能名 | 调用类型 | 官方定位 | 显式调用 Skill tool | 被谁显式调用 | 真实项目中的精确落位 |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `grill-me` | User-invoked | 无状态深度拷打 | `grilling` | 无 | **无工作目录时使用**（商业决策/写作/纯构思）；只要在仓库内，一律改用 `/grill-with-docs` |
| `handoff` | User-invoked | 跨界便携交接文档 | 无（在文档中建议下任 Agent 调用） | 无 | **窄触发**：换 Harness、换目录（如 Prototype / Teach）、转同事、阶段中途分叉支线 |
| `teach` | User-invoked | 多会话有状态学习空间 | 无 | 无 | 独立学习仓库（禁混入项目代码库）；拷打中途遇到知识盲区时用 `/handoff` 跳出补课 |
| `to-questionnaire` | User-invoked | 面向他人的发现问卷 | 无 | 无 | `grill-me` 的镜像反转：当答案卡在**别人脑子里**时，在同会话生成 `to-questionnaire-<slug>.md` |
| `wait-what` | User-invoked | 对话失焦即时重述纠偏 | 无 | 无 | 仅 3 行；任意技能中途听不懂 AI 黑话时当场插播，强制用简化技术英语 + `GLOSSARY.md` 重讲 |
| `grilling` | Model-invoked | 设计树 Frontier 追问原语 | 无 | `grill-me`、`grill-with-docs`、`triage`、`wayfinder`、`improve-codebase-architecture` | 所有追问流程的唯一事实源（轮次提问 + 后台查事实 + 等用户拍板决策） |
| `writing-for-agents` | Model-invoked | Agent 文档写作与减脂参考 | 无 | `retro` | 写/改技能、`AGENTS.md`/`CLAUDE.md` 或导航文档时自动激活（Context Pointers / Leading Words / 去 No-op） |

---

## 三、真实项目中的地道多技能工作流模式（含对常见误区与旧模板的逐项纠偏）

综合 `ask-matt/SKILL.md`、各技能 `docs/*/*.md` 中的 **Where it fits** 与 **Common questions** 以及作者一手资料，真实工程中根本不存在一条“放之四海皆准的大一统流水线”，而是存在 **6 类高内聚的组合工作流模式** + **若干随时可插入的横切急救/辅助动作**。

### 3.1 模式一：主干流 Idea → Ship 的三条分岔路径（日常 80% 研发场景）

进入主干流前，核心只问**两个架构级判断**：① 靠聊天能定吗？② 编码要跨多个会话（超过一个 Smart Zone）吗？

#### 路径 1A：单会话直通路径（清晰的小/中需求，跳过 Spec 与 Tickets）

```text
/grill-with-docs  ──(Continue，同窗口不断开)──▶  /implement [内部驱 tdd → code-review]  ──(如需 PR)──▶  pr  ──(有波折才跑)──▶  /retro
```

- **一手依据**：`ask-matt/SKILL.md` L24–L30、`docs/engineering/to-spec.md`（“Why not go straight from grilling to `/to-tickets` and skip the spec?”）、`docs/engineering/implement.md` L18–L23。
- **为什么跳过 `to-spec` 和 `to-tickets`**：官方明确指出，Spec 的唯一存在意义是“上下文窗口终将关闭，需要把决策留给后续清窗后的会话”。单会话能搞定的改动强加 `to-spec`，不仅毫无收益，反而多了一次模型综合漂移的风险。
- **实战细节**：在同窗口调用 `/implement` 时需显式声明“按刚才对话达成的方案实施”（因为 `implement/SKILL.md` 第一行写着 spec/tickets，不点明会诱发模型四处找文件）。

#### 路径 1B：多会话串行曳光弹路径（跨会话需求，人类逐票掌舵）

```text
[同一未打断窗口，Smart Zone 内]
/grill-with-docs ──▶ /to-spec (前置确认 Test Seams) ──▶ /to-tickets (垂直切片 + 阻塞边 + Quiz)
        │
        ▼ (到达阶段边界 → /clear)
[循环消费 Frontier：每张票一个全新窗口]
/clear ──▶ /implement #<ticket> [tdd → code-review → commit] ──▶ 人工核验收/关票推进 Frontier
        │
        ▼ (全票合入，可选全新窗口独立 /code-review 避确认偏见)
pr (自动排版 PR 正文) ──▶ /retro (清窗前复盘环境)
```

- **一手依据**：`ask-matt/SKILL.md` L24–L40、`docs/engineering/to-spec.md`、`docs/engineering/to-tickets.md`、`docs/engineering/implement.md`。
- **核心工程纪律**：
  1. **Seam 必须前移到 `to-spec`**：`to-spec` 先定最少、最高层级的测试接缝（理想情况为 1 个），`tdd` 才不会在实现时让你盲选接缝，`code-review` 的 Spec 轴也会核查是否遵守了约定接缝。
  2. **曳光弹垂直切片（Tracer Bullet）vs 宽重构例外（Expand–Contract）**：常规需求严禁按技术层横切（如“1 号票建表、2 号票写 API、3 号票写 UI”），每张票必须能端到端 Demo；唯独“全库改列名/改公共类型”这类**宽重构（Wide Refactor）**在 `to-tickets` 里走 **Expand → 分批 Migrate → Contract** 三步例外（`skills/engineering/to-tickets/SKILL.md` L40）。
  3. **串行安全边界**：绝不能在同一工作区并行开多个 `/implement` 会话（真实社区事故：`git commit --amend` 覆盖别票提交、`refs/stash` 串台）。且 `/implement` **不会自动关闭 Issue 或勾选验收框**，需由人类收尾以解锁下游 Frontier。

#### 路径 1C：多会话任务图并发编排路径（`/implement-spec`，`v1.3.0` 正式毕业）

```text
[规划同窗] /grill-with-docs ──▶ /to-spec ──▶ /to-tickets (含原生阻塞边)
        │
        ▼ (/clear，新窗口交由总控编排)
/implement-spec #<spec>
  ├─ (可选) 探索子代理：写共享探索笔记到仓库外路径（用 Context Pointer 传递）
  ├─ 创建唯一集成支 (Integration Branch)
  ├─ 按 Task Graph Frontier 并发派生多 Worktree Implementer 子代理（各自驱动 tdd + 合入集成支最新提交）
  ├─ Merger 子代理按完成顺序快进合入集成支，动态解锁新一轮 Frontier
  └─ 全部工单落地后：在集成支执行 1 次 code-review + 单修复子代理修完 → 关闭工单 / Draft PR 转 Ready
        │
        ▼
pr ──▶ /retro
```

- **一手依据**：`skills/engineering/implement-spec/SKILL.md`、`docs/engineering/implement-spec.md`、`CHANGELOG.md`（`v1.3.0` PR #1120）。
- **`implement` vs `implement-spec` 的分水岭**：
  - `implement`：**你是调度员**，逐票清窗、逐票看 Diff、随时叫停微调；适合小图谱或高风险核心代码。
  - `implement-spec`：**总控 Agent 是调度员**，利用后台子代理与 Git Worktree 按依赖图并发推进，你只在最后审整条集成支；**前提是 Harness 支持后台并发子代理与独立 Worktree**，且已在 Spec/Tickets 里钉死 Seam 和跨文件命名约定（避免并发改同一注册表/文案文件冲突）。
  - 同时官方澄清（`docs/engineering/implement-spec.md`）：`implement-spec` 是人可旁观介入的会话内编排，**并不替代完全 AFK 的确定性脚本/CI 循环（如 Sandcastle）**。

#### 主干流中的 5 个高频横向插曲（Detours & Inline Interjections）

真实项目从不一路顺风，主干流中途遇到以下 5 类阻塞时，对应 5 个精准插曲：

1. **聊不清的交互/状态机（Ungrillable）**：停止拷打，用 **`/handoff` → 新目录新会话 `/prototype` → `/handoff` 带回答案**（`ask-matt/SKILL.md` L20–L23）。原型不删，保留在 `prototype/<name>` 分支作为一手证据，且 `to-spec`/`to-tickets` 破例允许把原型产出的精简状态机/类型定义片段内联进规格。
2. **卡在别人脑子里的业务规则**：在**同一拷打会话**直接跑 **`/to-questionnaire`**，Agent 只拷打“发给谁 + 要回什么”，生成 `to-questionnaire-<slug>.md` 发给业务方/PM/客户，拿回答案后再喂回 `/grill-with-docs` 或 `/to-spec`（`docs/productivity/to-questionnaire.md`）。
3. **卡在外部一手资料（API/规范/版本细节）**：触发后台 **`/research`** 子代理，自己继续推进主线，等带引用 Markdown 落盘后再作为输入带进 `/grill-with-docs`（`docs/engineering/research.md`）。
4. **撞上只有人类能操作的外部配置/密钥墙**：编码或部署途中遇到第三方控制台点击、申请 Key、配 GitHub Secrets 或一次性切换，无需手动抄步骤——**`wizard`** 是 Model-invoked，模型可自动激活生成一次性/可复用的交互式 Bash 向导，让人类在本地盲输密钥写入 `.env` 与 `gh secret`（密钥永不进模型上下文，`docs/engineering/wizard.md`）。
5. **Agent 越说越玄乎/开始造黑话**：当场打断输入 **`/wait-what`**，强制用简化技术英语 + `GLOSSARY.md` 重述前文（`docs/productivity/wait-what.md`）。

---

### 3.2 模式二：迷雾大项目探路匝道（`/wayfinder` → 汇入 `/to-spec`）

```text
[Session 1: 建图 Chart]
/wayfinder <模糊大目标>
  ├─ 第1步: grilling + domain-modeling 钉死 Destination（决定边界）
  ├─ 第2步: 广度优先拷打（若无 Fog 直接停手，改回 /grill-with-docs）
  ├─ 第3步: 建 wayfinder:map 索引 Issue（含 Destination / Notes / Decisions so far / Not yet specified / Out of scope）
  ├─ 第4步: 两遍法建子决策票 + 挂原生阻塞边（不打 ready-for-agent！）
  └─ 第5步: 立刻并发派发 research 子代理把所有 wayfinder:research 票在 research/<name> 分支烧完（唯一并发例外）

[Session 2..N: 逐票消雾 Work through，严守每会话 1 票]
/wayfinder #<map>  (不指定票号，由 Agent 自动抓取 Frontier 首票并 Assign 认领)
  ├─ grilling 票  → grilling + domain-modeling (HITL)
  ├─ prototype 票 → prototype (HITL)
  ├─ task 票      → 仅做“解锁决策的前置动作”(如开账号/导样本数据，绝不写业务代码)
  └─ 解决后写 Resolution Comment → 关票 → Map 追加一行索引 → 毕业新清晰 Fog / 剔除超界 Out of scope

[地图清空后交接主干流]
/to-spec #<map> ──▶ /to-tickets ──▶ /implement 或 /implement-spec
```

- **一手依据**：`skills/engineering/wayfinder/SKILL.md`、`docs/engineering/wayfinder.md`、`ask-matt/SKILL.md` L52–L55。
- **核心设计哲学**：
  - **触发线是“会话数”而非“项目大小”**：单会话能聊完一律用 `/grill-with-docs`；超出单会话容量且路径被迷雾笼罩才用 `/wayfinder`。
  - **决策票（Decision Ticket）≠ 实施票**：`wayfinder` 只产出**决策**，不产出代码，且绝不给地图或决策票打 `ready-for-agent`（`v1.3.2` PR #1181 专门修复）。
  - **反瀑布护栏**：“`wayfinder` 是 **prototypemaxxing**，不是 planmaxxing”（`docs/engineering/wayfinder.md`）——地图要锚定单个有界 Epic 而非整个 V1 产品，并用 `prototype` 票高频证伪假设，防止第 13 张票推翻后面 14 张票。
  - **交接红线**：清空地图后**必须经过 `/to-spec #<map>` 坍缩**（除非探索完发现工作量极小），否则直接进 `/implement` 会丢失分散在各关闭决策票里的链接细节。

---

### 3.3 模式三：外来工单与外部 PR 分流匝道（`/triage` → `ready-for-agent` → `/implement`）

```text
外来原始 Issue / 外部 PR (他人提交)
  │
  ▼
/triage ("看看有哪些需要我处理" / "看 #42")
  ├─ 1. 读正文+评论+代码库冗余检查（按领域概念查是否已实现）+ 查 .out-of-scope/*.md（历史拒单概念查重）
  ├─ 2. 给出分类(bug/enhancement)与状态建议，暂停等维护者拍板
  ├─ 3. 先复现验证（Bug 复现 / PR 拉分支跑测试），再决定是否需要拷打
  ├─ 4. 信息不足则调用 grilling + domain-modeling 逐轮细化（同步更新 GLOSSARY/ADR）
  └─ 5. 落盘唯一状态标签（每条评论强制带 AI triage 声明）：
        ├─ ready-for-agent → 贴持久化 Agent Brief（只写类型/接口契约/验收标准，严禁写文件路径与行号）
        ├─ ready-for-human → 同 Brief + 注明为何不能委派 Agent
        ├─ needs-info      → 贴结构化 Triage Notes（已确认 vs 待报告人补充）
        └─ wontfix         → 关单（仅“被拒增强需求”写入 .out-of-scope/<concept>.md；已实现/被拒Bug不写）
  │
  ▼ (对 ready-for-agent 工单，在干净窗口交接)
/implement #<issue> ──▶ pr ──▶ /retro
```

- **一手依据**：`skills/engineering/triage/SKILL.md`、`triage/AGENT-BRIEF.md`、`docs/engineering/triage.md`。
- **绝对边界**：`/triage` **只处理别人提进来的原始工单/外部 PR**。你自己在主干流通过 `/to-tickets` 创建的工单天生已带 `ready-for-agent`，**严禁再跑 `/triage`**——两条车道是在 `ready-for-agent` 汇合，而不是串联。

---

### 3.4 模式四：疑难 Bug / 性能退化闭环匝道（`diagnosing-bugs` → `/retro` / 架构巡检）

```text
复杂缺陷 / 偶发 Flake / 性能退化（或来自 triage 浅验证后转入深查）
  │
  ▼
diagnosing-bugs (6 阶段强门禁，含敏感信息 <REDACTED> 脱敏红线)
  ├─ Phase 1: 构造 Tight + Red-Capable 反馈闭环（10 级手段：单测→curl→CLI→无头浏览器→trace重放→...→HITL脚本）
  │           ※ 硬门禁：未贴出已运行且能报红的命令前，严禁读代码猜根因！
  ├─ Phase 2: 稳定复现并最小化（删到每个剩余要素都是承重墙）
  ├─ Phase 3: 输出 3–5 个带可证伪预测的排序假设（唯一人工检查点，用户 AFK 不阻塞）
  ├─ Phase 4: 单变量插桩探测（每条调试日志强制带 [DEBUG-xxxx] 标签；性能退化走基准测量+二分）
  ├─ Phase 5: 在正确 Seam 先写回归测试（若强制变异造红必须 diff 验真）→ 施修 → 验绿 → 重跑原未最小化闭环
  └─ Phase 6: 清理全部 [DEBUG-xxxx] 与临时桩，Commit/PR 写明命中的真实假设
  │
  ├──▶ [必选推荐] 同会话未清窗前跑 /retro（把根因转化为永久环境防线：Linter/CI/规则）
  └──▶ [条件分支] 若 Phase 5 发现“缺少正确 Seam 无法锁回归测试” → 人类另起 /improve-codebase-architecture
```

- **一手依据**：`skills/engineering/diagnosing-bugs/SKILL.md`、`docs/engineering/diagnosing-bugs.md`、`CHANGELOG.md`（`v1.3.1` PR #1121、`v1.3.2` PR #1209）。
- **版本关键纠正（`v1.3.1`）**：早期版本曾在 Phase 6 写着“事后复盘交接 `improve-codebase-architecture`”，由于 `diagnosing-bugs` 常在无人值守场景运行且不得调用 User-invoked 技能，官方在 `v1.3.0`–`v1.3.1` **彻底删掉了该自动交接**，改为：修完后由人类在同会话跑 `/retro`；只有当根因指向“代码缺乏可测 Seam”时，才另起 `/improve-codebase-architecture`。

---

### 3.5 模式五：周期性代码库养护与大需求前瞻预重构（`improve-codebase-architecture`）

```text
触发时机：① 每隔几天例行养护 ② 大需求动手前拿 Spec 问“如何让这次改动变容易?” ③ 接手混乱存量库 ④ 缺失测试接缝
  │
  ▼
/improve-codebase-architecture (全程不改一行源码)
  ├─ 1. YAGNI 热点定向（按你给的方向，否则读最近 git log 找高频变动热点）+ 读 GLOSSARY/ADR
  ├─ 2. 独立探索子代理结合 codebase-design 词表 + 删除测试（Deletion Test）找浅模块摩擦点
  ├─ 3. 生成临时目录 HTML 可视化对比报告（含 Strong / Worth exploring / Speculative 徽章与 Top 推荐），暂停等你选 1 项
  └─ 4. 选中单项后进入拷打环：grilling + domain-modeling（同步补 GLOSSARY；拒绝项有长期理由则提议写 ADR 防复提）
        └─ (可选) 需要探索多种接口方案时：调用 codebase-design 的 Design It Twice（3+ 并行子代理出激进差异方案对比）
  │
  ▼ (产出的是“已收敛的重构决策”，每次会话只推进 1 个候选项)
汇入主干流：/to-spec (或先 /grill-with-docs) ──▶ /to-tickets (若是全库机械改动走 Expand–Contract) ──▶ /implement / /implement-spec
```

- **一手依据**：`skills/engineering/improve-codebase-architecture/SKILL.md`、`codebase-design/DESIGN-IT-TWICE.md`、`docs/engineering/improve-codebase-architecture.md`。
- **存量库冷启动组合**：如果面对一个完全没有文档和术语共识的老项目，官方文档明确建议先运行 `/grill-with-docs` 引导产出初版 `GLOSSARY.md`（`/grill-with-docs help me scaffold my existing repo with a GLOSSARY.md`），再跑 `/improve-codebase-architecture`，报告质量会跃升一个量级。

---

### 3.6 模式六：复盘进化闭环（`/retro` + `writing-for-agents`）与独立学习/通用场景

1. **会话复盘 → 环境复利闭环（`/retro`）**：
   - 任何波折过的研发或排障会话结束后（清窗前），执行 `/retro`。它先显式调用 `writing-for-agents` 加载精简写作准则，再回溯会话找 7 类摩擦（导航、自动化检查、编码标准、`AGENTS.md` 臃肿、工具经济性、No-op 废话、信息访问盲区）。
   - **核心架构洞见（`skills/engineering/retro/SKILL.md` L29–L44）**：**实现 Agent 上下文压力最大，评审 Agent（只看 Diff）上下文压力最小**。因此：
     - 机械违规 → 写进 Linter / Pre-commit / CI（确定性报错）；
     - 需要判断力的规范 → 写进 `CODING_STANDARDS.md`，交由 `code-review` 的 Standards 轴执行；
     - `AGENTS.md` / `CLAUDE.md` → **反向瘦身**，只保留导航指针，防止每次对话被废话塞满。
2. **多会话技能学习（`/teach`）**：
   - 不在工程构建链内，独占一个独立学习目录/仓库（严禁污染业务仓库），围绕 `MISSION.md`、`RESOURCES.md`、`lessons/*.html`、`reference/*.html`、`learning-records/*.md`、`assets/*` 持续积累**存储强度（Storage Strength）**而非短暂流畅感。
   - 与工程流的唯一官方联动：拷打或设计中途发现自己根本不懂某项底层技术时，**别中断原会话**，用 `/handoff` 切到独立学习目录用 `/teach` 补课后再回来继续（`docs/productivity/teach.md`）。

---

### 3.7 对旧版假设（“拍脑袋 5 套剧本”与常见误区）的 10 点精准纠偏

对照本仓库已有雏形（例如 `docs/06-capstone-lab/index.md` 当前描述把 9 个技能硬串为一条单线流程，以及社区常见的拍脑袋模板），基于 `v1.3.2` 源码梳理出 **10 处必须纠正的认知偏差**：

| # | 常见误区 / 拍脑袋剧本写法 | 官方 `v1.3.2` 源码真实机制 | 一手信源出处 |
| :---: | :--- | :--- | :--- |
| **1** | **一条全量大串联瀑布**：把 `grill-with-docs → to-spec → to-tickets → implement → diagnosing-bugs → improve-codebase-architecture → code-review → pr → retro` 硬缝成一条直线 | **1 主干 + 3 匝道 + 1 周期养护**。`diagnosing-bugs` 与 `improve-codebase-architecture` 都不是主干流的必经中段步骤；前者是故障匝道，后者是周期养护/预重构巡检 | `ask-matt/SKILL.md`、`docs/engineering/ask-matt.md` |
| **2** | **逢改动必写 `to-spec → to-tickets`**：把规格与拆票当成主干唯一入口 | **会话容量决定分岔**：单会话能搞定的需求从 `grill-with-docs` **直接 Continue 到 `/implement`**，跳过 `to-spec` 与 `to-tickets`；且 `to-tickets` 也可直接吃对话线程而不强制先写 Spec | `ask-matt/SKILL.md` L24–L28、`docs/engineering/to-spec.md`、`to-tickets.md` |
| **3** | **到处拿 `/handoff` 当跨步骤胶水，或每步随便 `/clear`/`/compact`** | `PHASE-BOUNDARIES.md` 规定了严格的 5 选 1 顺序（`Continue → /clear → /handoff → Subagent → /compact`）：规划三步必须**同窗口不断窗**；`/handoff` 仅限 4 种“跨界迁移”场景；`/compact` 是兜底默认项而非首选 | `ask-matt/PHASE-BOUNDARIES.md`、`docs/productivity/handoff.md` |
| **4** | **混淆 `/implement` 与 `/implement-spec`，或以为 `/implement` 能并行/会自动关票** | `/implement` 一次一票、手控 `/clear`、**只提交到当前分支绝不自动关票**、同目录并发会搞坏 Git；`/implement-spec` 才是基于任务图 Frontier + 多 Worktree 的整份 Spec 并发编排器（在集成支结尾跑一次 `code-review`） | `implement/SKILL.md`、`implement-spec/SKILL.md`、`docs/engineering/implement*.md` |
| **5** | **把 `/wayfinder` 当成“大号 `/to-tickets`”或让它顺手写业务代码** | `wayfinder` 产出的是**决策票（Decision Tickets）**而非代码交付切片；内置 `Fog of War` 逐步毕业机制与 `research` 票后台自动并行例外；清空地图后**必须经 `/to-spec #<map>` 坍缩**再进主干流 | `wayfinder/SKILL.md`、`docs/engineering/wayfinder.md`、`GLOSSARY.md` |
| **6** | **把 Model-invoked 原语/参考纪律当成平级流水线工序** | `grilling`、`domain-modeling`、`codebase-design`、`tdd`、`writing-for-agents`、`pr` 主要是被上层 User-invoked 技能调用或模型自动激活的**底层原语/纪律**；尤其 `codebase-design` 是纯词表无流程护栏，直接让 Agent 跑它极易失控烧 Token | `.agents/invocation.md`、`docs/engineering/codebase-design.md`、`domain-modeling.md` |
| **7** | **以为 `tdd` 仍包含 Red-Green-Refactor 三段式** | `v1.x` 的 `tdd` **已刻意删除 Refactor 阶段**（实测 Agent 几乎不执行，且重构更适合放在独立评审期），重构职责已明确移交 `code-review`（内置 Fowler 12 种代码坏味道基线） | `tdd/SKILL.md` L38、`docs/engineering/tdd.md`、`code-review/SKILL.md` |
| **8** | **把 `/to-tickets` 建的票再拿去跑 `/triage`** | `/triage` 仅面向**别人提的**原始 Issue / 外部 PR；`/to-tickets` 产出的票天生自带 `ready-for-agent`，两条车道在 `ready-for-agent` 汇合而非串联 | `ask-matt/SKILL.md` L48、`docs/engineering/triage.md` |
| **9** | **沿用旧版 `diagnosing-bugs` 自动移交 `improve-codebase-architecture`** | `v1.3.0`–`v1.3.1` 已正式移除此交接（违反“不可调 User-invoked”不变量）；现行闭环是修完后**同会话跑 `/retro`**，仅在 Phase 5 暴露缺少可测 Seam 时由人另起架构巡检 | `CHANGELOG.md`（PR #880 & #1121）、`diagnosing-bugs/SKILL.md` |
| **10** | **把 `teach` / `to-questionnaire` / `wait-what` / `wizard` / `grill-me` 硬塞进研发阶段，同时漏讲真实工程摩擦点** | 这 5 个技能都是 **Standalone 情境触发器**（跨仓库学习、问外部人、当下纠偏、撞人工操作墙自动触发、无仓库拷打）。同时真实项目必须正面教**官方已公开的工程摩擦**：如 `implement` 提交前跑 `code-review` 看不到未提交变更、`to-spec` 打 `ready-for-agent` 会误诱 AFK Agent 直接做整份 Spec、`grill-with-docs` 偶发漏加载 `domain-modeling`、`research`/`code-review` 子代理嵌套递归、GitHub 阻塞计数延迟等 | 各技能 `docs/*/*.md` 的 **Common questions** |

---

## 四、对本教程站点（`mattpocock-learning`）组织方式的落地建议

结合本仓库现状（已搭建 7 阶段统一侧边栏骨架 `docs/00-quickstart/` ~ `docs/06-capstone-lab/`，并经 [ADR-0002](../adr/0002-sandbox-isolation-and-scratch-convention.md) 确立了 `sandbox/` 四大自治实验包：`order/` 深模块主干、`coupon/` TDD 练手区、`buggy/` 排障区、`legacy/` 浅模块重构区，以及放行的 `.scratch/` 本地工单样板），核心矛盾非常清晰：

> **单技能页面解决的是“某个工具怎么用（字典/参考卡维度）”**，而**真实项目研发需要的是“面对具体情境如何组合多技能、在哪个边界清窗或保留上下文（工作流剧本维度）”**。两者是正交的，不能靠把 27 个技能排成一列数字来假装解决了组合问题。

以下提供 **3 套站点组织与编排改造方案**，供下一轮 `/grill-with-docs` 的 Q1 决策使用：

### 方案 A（推荐）：双轴导航——“单技能手册 + 前置/贯通的真实组合剧本线”

保持单技能逐页深讲的查表价值，但**打破单线瀑布错觉**，把官方真实工作流体系升格为一等公民：

1. **升级 `00-quickstart/` 为「开箱上手与全局心智」**：
   - 保留安装指南与 `/setup-matt-pocock-skills`；
   - 将 **`/ask-matt` 与阶段边界（`PHASE-BOUNDARIES` + Smart Zone）** 做成高权重核心篇，正面讲清“1 主干 + 3 匝道 + 1 养护 + 底层双词表 + User/Model 分层调用图谱”，让读者在读任何单技能前先建立正确心智地图。
2. **保留 `01`–`05` 的 27 技能按职能聚类页，但全面校正定位标签与归属**：
   - 在每篇单技能页的 **30 秒速查卡** 中强制增加 4 个忠于 `v1.3.2` 源码的字段：**官方角色**（编排器 / 汇入匝道 / 底层纪律 / 独立工具）、**源码级调用关系**（显式调用谁 / 被谁调用）、**阶段边界守则**（Continue / `/clear` / `/handoff` / Subagent / `/compact`）、**所属真实工作流剧本链接**；
   - 明确标注 `codebase-design`、`domain-modeling`、`tdd`、`pr`、`writing-for-agents` 的“横切参考纪律”属性，防止读者误当成线性阶段逐个硬跑；
   - 明确区分 `02` 中 `/wayfinder`（迷雾探路匝道）与 `/triage`（外来工单匝道）并非主干流必经步骤，只是规划/分流期按情境切入的入口。
3. **重塑 `06-capstone-lab/`（或扩名为「06 · 真实项目多技能实战剧本」）——彻底抛弃“9 技能大缝合直线”，改为基于 `sandbox/` 四大自治包的 6 套地道真实剧本**：
   - **剧本 1（主干直通流 · 小需求）**：在 `sandbox/order/` 用 `/grill-with-docs` → 同窗 Continue → `/implement`（内驱 `tdd` + `code-review`）→ `pr`，演示**何时果断跳过 `to-spec`/`to-tickets`** 及中途插播 `/wait-what`。
   - **剧本 2（主干多会话串行 vs 并发流 · 中大型需求）**：在 `sandbox/coupon/` 用 `/grill-with-docs` → `/to-spec`（前置定 Seam）→ `/to-tickets`（`.scratch/` 单文件切片 + 阻塞边）→ 对比演示 **`/implement` 逐票 `/clear`** 与 **`/implement-spec` 任务图并发 Worktree** → `pr` → `/retro`（含中途用 `/prototype` 单 HTML 验证优惠券叠加状态机 + `/to-questionnaire` 向虚拟业务方发问卷的真实插曲）。
   - **剧本 3（疑难 Bug 闭环流）**：在 `sandbox/buggy/`（高并发超核销埋雷区）用 `diagnosing-bugs`（6 阶段门禁：先造并发必红测试 → 最小化 → 假设 → `[DEBUG-xxxx]` 探针 → 回归测试与修复）→ 同会话 `/retro`（补进 `CODING_STANDARDS.md` 或 Check）→ 演示缺 Seam 时如何转入架构巡检。
   - **剧本 4（存量代码架构养护流）**：在 `sandbox/legacy/`（浅模块上帝类区）先用 `/grill-with-docs` 冷启动领域术语，再用 `/improve-codebase-architecture` 生成离线 HTML 报告 + 选定单项拷打 + `codebase-design` 的 `Design It Twice` 对比 → 汇入 `/to-spec` 与 `/to-tickets`（演示宽重构的 **Expand–Contract** 例外）。
   - **剧本 5（迷雾大项目探路流）**：基于真实大型功能扩展场景（如“多币种与跨境履约体系”），用 `.scratch/` 本地地图演练 `/wayfinder`（Chart 建图 + `research` 并行子代理烧票 + `Fog of War` 毕业 + 逐票消雾 → 清图后 `/to-spec #<map>` 汇入主干流）。
   - **剧本 6（外来工单与外部 PR 分流流 + 独立工具锦囊）**：基于本仓库或模拟 GitHub Issues/PR 演练 `/triage`（查重 + `.out-of-scope/` + 先复现后写 Agent Brief → `ready-for-agent` → `/implement`），并附独立场景微剧本（`wizard` 自动生成配置脚本、`/handoff` + `/teach` 跨目录补课）。

- **优点**：完全兼容既有 `00`–`06` 物理目录与 VitePress 侧边栏（零破坏性迁移），同时完美契合 `sandbox/` 四个自治包的设计（ADR-0002），读者既可“按技能速查”，也可“按真实项目场景抄剧本”。
- **权衡**：需要同步更新 `docs/01~05/index.md` 的阶段导语，破除“从 01 到 05 必须顺序全走一遍”的误解。

### 方案 B：按 `ask-matt` 官方拓扑彻底重划一级侧边栏

将 `docs/` 一级目录重构为完全映射 `ask-matt` 的 6 大块：
`00-setup-and-routing`（初始化、路由与阶段边界） / `01-main-flow`（主干流 Idea → Ship） / `02-on-ramps`（Wayfinder、Triage、Diagnosing Bugs） / `03-health-and-vocab`（架构养护与双底层词表） / `04-standalone-tools`（独立与跨会话工具） / `05-playbooks-lab`（多场景实战剧本）。

- **优点**：信息架构 100% 镜像上游 `ask-matt` 心智，彻底杜绝“把匝道和独立工具误解为瀑布步骤”。
- **缺点**：需修改 `docs/.vitepress/config.ts`、`AGENTS.md`、ADR-0001 及既有目录结构，且 `grill-me` 与 `grill-with-docs`、`grilling` 会被拆散在不同大目录中，查找相近技能略微跳跃。

### 方案 C：最小改动——维持现有一级结构，仅把 `06-capstone-lab` 拆为多套剧本

不调整 `00`–`05` 结构，仅把 `docs/06-capstone-lab/` 从“一条大串联”改为上述 6 套真实组合剧本，并在 `00-quickstart` 补一篇 `PHASE-BOUNDARIES` 与路由总图。

- **优点**：改动最小、落地最快。
- **缺点**：如果不在 `01`–`05` 单技能模板里统一加入“官方角色 + 源码调用关系 + 阶段边界守则 + 反向关联剧本”，读者在前 5 章仍然容易陷入孤立学单技能的割裂感。

---

## 五、关键一手信源索引

| 主题 | 上游 `v1.3.2` 仓库路径 / 官方链接 |
| :--- | :--- |
| 27 个正式技能权威清单 | `.claude-plugin/plugin.json` ([GitHub](https://github.com/mattpocock/skills/blob/v1.3.2/.claude-plugin/plugin.json)) |
| 官方工程理念与四大失败模式 | `README.md` ([GitHub](https://github.com/mattpocock/skills/blob/v1.3.2/README.md)) |
| User-invoked vs Model-invoked 与 Skill 调用不变量 | `.agents/invocation.md` ([GitHub](https://github.com/mattpocock/skills/blob/v1.3.2/.agents/invocation.md))、`skills/productivity/writing-for-agents/SKILL-MECHANICS.md` |
| Setup 硬依赖 vs 软依赖架构决策 | `.agents/adr/0001-explicit-setup-pointer-only-for-hard-dependencies.md` ([GitHub](https://github.com/mattpocock/skills/blob/v1.3.2/.agents/adr/0001-explicit-setup-pointer-only-for-hard-dependencies.md)) |
| 官方总路由、主干流与三条匝道 | `skills/engineering/ask-matt/SKILL.md` ([GitHub](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/ask-matt/SKILL.md))、`docs/engineering/ask-matt.md` ([aihero.dev](https://aihero.dev/skills-ask-matt)) |
| 阶段边界 5 选 1 决策树与一手/二手源理论 | `skills/engineering/ask-matt/PHASE-BOUNDARIES.md` ([GitHub](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/ask-matt/PHASE-BOUNDARIES.md)) |
| Smart Zone (~150k tokens) 概念定义 | AI Coding Dictionary ([aihero.dev/ai-coding-dictionary/smart-zone](https://www.aihero.dev/ai-coding-dictionary/smart-zone)) |
| v1.2.0–v1.3.2 关键演进（`implement-spec`/`pr`/`retro` 毕业、PR #878/#880/#1120/#1121/#1181/#1188/#1341） | `CHANGELOG.md` ([GitHub](https://github.com/mattpocock/skills/blob/v1.3.2/CHANGELOG.md)) |
| 迷雾大项目探路与 Decision Tickets | `skills/engineering/wayfinder/SKILL.md`、`docs/engineering/wayfinder.md` ([aihero.dev](https://aihero.dev/skills-wayfinder)) |
| 规格综合、垂直切片、串行与任务图并发实现 | `skills/engineering/to-spec/SKILL.md`、`to-tickets/SKILL.md`、`implement/SKILL.md`、`implement-spec/SKILL.md` 及对应 `docs/engineering/*.md` |
| 疑难 Bug 门禁、外来工单分流与周期架构养护 | `skills/engineering/diagnosing-bugs/SKILL.md`、`triage/SKILL.md`、`improve-codebase-architecture/SKILL.md` 及对应 `docs/engineering/*.md` |
| 底层双词汇层、双轴评审与会话复盘 | `skills/engineering/domain-modeling/SKILL.md`、`codebase-design/SKILL.md`、`tdd/SKILL.md`、`code-review/SKILL.md`、`pr/SKILL.md`、`retro/SKILL.md` 及对应 `docs/engineering/*.md` |
| 独立与生产力技能（交接/问卷/重述/教学/写作） | `skills/productivity/*/SKILL.md` 及对应 `docs/productivity/*.md` |
