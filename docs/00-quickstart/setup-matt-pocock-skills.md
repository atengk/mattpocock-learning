---
title: /setup-matt-pocock-skills · 仓库初始化
order: 3
description: 每个代码仓库运行一次的初始化编排技能：只读探测项目现状，按需配置任务追踪器（GitHub/GitLab/本地 Markdown/其他）、分流标签词表与领域文档布局指针。
---

# `/setup-matt-pocock-skills` · 仓库一次初始化

在任何新项目或存量项目首次启用工程技能前，先运行一次 `/setup-matt-pocock-skills`。它不是盲目套模板的脚手架脚本，而是一个“**先只读探测现状 → 逐节由人拍板 → 先出草稿审阅 → 再原位落盘**”的提示词驱动向导。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 前置初始化编排者（Precondition）· **User-invoked**（`disable-model-invocation: true`，模型永不私自运行） |
| **源码调用关系** | **显式调用谁**：无<br>**被谁引用**：6 个硬依赖追踪器的工程技能（`/to-spec`、`/to-tickets`、`/triage`、`/wayfinder`、`/implement-spec`、`code-review`）在读不到配置时，会暂停并指引人类手动运行本技能 |
| **阶段边界守则** | 属于独立的一次性配置阶段；确认落盘完成后**直接 `/clear`** 开新窗口进入首个需求开发，避免初始化探测噪音污染后续业务会话 |
| **触发指令** | `/setup-matt-pocock-skills`（无需强制参数；可按需补充仓库背景、目标追踪器或输出语言约定） |
| **核心持久产物** | `docs/agents/issue-tracker.md`、`docs/agents/domain.md`、可选 `docs/agents/triage-labels.md`（仅安装 `triage` 时生成），以及唯一根指引文件（`CLAUDE.md` 或 `AGENTS.md`）中的 `## Agent skills` 导航指针块 |
| **上游 `v1.3.2` 源码** | [`skills/engineering/setup-matt-pocock-skills/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/setup-matt-pocock-skills/SKILL.md) |
| **所属组合剧本** | [06 · 真实项目多技能实战剧本（所有工程剧本前置步骤）](/06-capstone-lab/) |

---

## 2. 一图看懂流程与核心选型要点

```mermaid
flowchart TB
    Start["人类输入 /setup-matt-pocock-skills"] --> Explore["1. 只读探测仓库现状<br/>git remote / AGENTS.md vs CLAUDE.md<br/>GLOSSARY 或旧 CONTEXT.md / docs/adr / .scratch / triage / Monorepo 信号"]
    Explore --> Legacy{"发现旧版<br/>CONTEXT.md?"}
    Legacy -- "是" --> Migrate["提议 git mv 迁移至 GLOSSARY.md<br/>并同步重写 domain.md 指针"]
    Legacy -- "否" --> SecA
    Migrate --> SecA["2A. 选定 Issue Tracker<br/>GitHub (gh) / GitLab (glab) / Local (.scratch) / Other"]
    SecA --> HasTriage{"本地已安装<br/>triage 技能?"}
    HasTriage -- "是" --> SecB["2B. 确认 5 个分流标签词表<br/>默认一词接受；远端模式由 gh/glab 补建缺失项"]
    HasTriage -- "否" --> SecC
    SecB --> SecC["2C. 确定领域文档布局<br/>默认 single-context；仅 Monorepo 询问 multi-context"]
    SecC --> Draft["3. 展示完整草稿供人工审阅修改"]
    Draft --> Write["4. 落盘 docs/agents/*.md + 就地更新唯一根指引文件<br/>（已有 CLAUDE.md 或 AGENTS.md 绝不另起炉灶）"]
    Write --> Clear["5. 完成后 /clear，满血进入 /grill-with-docs"]
```

### 面向项目落地的三大配置要点

#### 要点 1：四种 Issue Tracker 模式如何选（A 节）

| 追踪器模式 | 适用场景 | 底层工具 / 落盘位置 | 连通与前置要点 |
| :--- | :--- | :--- | :--- |
| **GitHub Issues（默认推荐）** | 托管在 GitHub 的团队协作仓 | `gh` CLI | 需在目录内跑通 `gh repo view`；缺远端时向导会先引导 `git remote add` |
| **GitLab Issues** | `gitlab.com` 或自建 GitLab 团队仓 | `glab` CLI | 需在目录内跑通 `glab repo view`；标签同步走 `glab label create` |
| **Local Markdown（离线）** | 个人单机项目、无远端或教学演练靶场（如 `sandbox/`） | `.scratch/<feature>/` | 规格为 `spec.md`，实施工单强制一票一文件 `issues/NN-<slug>.md`，探路地图为 `map.md` |
| **Other（自定义）** | Jira、Linear、飞书项目等其他追踪系统 | 自由段落约定 | 用一段话描述提单、查票与更新流程，向导直接写入 `docs/agents/issue-tracker.md` |

#### 要点 2：条件跳过与最小追问原则（B 节 / C 节）

- **B 节（Triage 标签）按需触发**：探测阶段若未发现 `triage` 技能，向导直接跳过整节，不生成 `docs/agents/triage-labels.md`；已安装时仅问 1 题确认是否保留默认 5 角色（`needs-triage`、`needs-info`、`ready-for-agent`、`ready-for-human`、`wontfix`），仅在团队已有既有标签前缀（如 `bug:triage`）时才收集映射覆盖。
- **C 节（领域文档布局）默认单上下文**：绝大多数单工程仓库（包括 Java Spring Boot 单体服务与本项目的 `commerce-sandbox`）直接落盘 `single-context`（根目录 `GLOSSARY.md` + `docs/adr/`），免去冗余确认；**只有探测到明显 Monorepo 信号**（`pnpm-workspace.yaml`、`package.json` `workspaces` 或多独立 `packages/*/src/`）时，才询问是否启用 `multi-context`（根目录 `GLOSSARY-MAP.md` 指向各上下文独立 `GLOSSARY.md`）。

#### 要点 3：唯一根指引文件与渐进式指针设计

- **严守单根原则**：根目录已有 `CLAUDE.md` 就更新 `CLAUDE.md`，已有 `AGENTS.md` 就更新 `AGENTS.md`，两者均无时才由人拍板新建哪一份；若已有 `## Agent skills` 块则**原地更新**，绝不追加重复段落或覆写周围团队规范。
- **薄指针、厚明细**：根指引文件只放 3 段一句式摘要与文件路径指针，具体 CLI 命令、`.scratch/` 命名约定与领域消费规则统一下沉到 `docs/agents/*.md`，防止每次开新会话都把长篇操作手册塞爆 System Prompt。

---

## 3. 沙盒实战剧本：为 `commerce-sandbox` 电商靶场配置工程技能

以下以本项目自带的 **`sandbox/`（`commerce-sandbox`：Java 21 + Spring Boot 3 + H2 电商订单履约与优惠券靶场）** 为演练对象，演示如何基于“零外部账号、开箱离线可练”的项目目标，用 `/setup-matt-pocock-skills` 配通本地 Markdown 追踪器、5 大分流状态与单上下文领域指针。

<AgentReplay
  title="在 commerce-sandbox 靶场完成离线追踪器与领域指针初始化"
  skill="/setup-matt-pocock-skills"
  badge="sandbox/ · Local Markdown 模式"
  caption="实录要点：Agent 先完整只读探测 Maven 结构与既有文档，按项目定位推荐并确认配置，最终输出草稿与精确 Diff 供人工拍板后再落盘。"
>

<ReplayTurn role="user" meta="Round 1">

/setup-matt-pocock-skills 为当前 `sandbox/`（`commerce-sandbox`）完成工程技能初始化。这是一个面向零外部账号、开箱离线演练的单模块 Java 21 + Spring Boot 3 靶场；请先只读探测仓库现状，再按顺序和我确认任务追踪器、分流标签与领域文档布局，并先展示草稿供我审阅后再落盘。配置文档与说明请使用中文，技术标识与标签名保留英文。

</ReplayTurn>

<ReplayTurn role="tool" summary="只读探测 commerce-sandbox 项目现状（构建结构 / 根指引 / 领域文档 / .scratch / triage）" meta="Step 1 · Explore">

```text
扫描目录：sandbox/
- 构建文件：pom.xml（单模块 Java 21 + Spring Boot 3 Maven 项目，无 Monorepo 信号）
- 根指引文件：已存在 AGENTS.md（含四包自治与 Maven 命令，尚未包含 ## Agent skills 块），无 CLAUDE.md
- 领域文档：已存在 GLOSSARY.md（订单履约与优惠券词表）与 docs/adr/0001-order-fulfillment-deep-module-and-dual-adapter.md
- 追踪信号：已存在 .scratch/ 目录（适配离线规格、单文件工单与探路地图）
- 技能环境：本地已安装 triage 技能，未发现 docs/agents/ 历史输出
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · A 节追踪器确认">

已完成 `commerce-sandbox` 现状探测：根目录已有 `AGENTS.md`、`GLOSSARY.md`、`docs/adr/` 与 `.scratch/`，且为单模块 Java 项目（将默认采用 `single-context` 布局，无需多上下文映射）。

下面按顺序先确认 **A 节 · 任务追踪器（Issue Tracker）**：

- 检测到当前目录面向本地离线演练并已有 `.scratch/` 约定；如果这是一个需要多人协作的远端代码仓，也可改为 GitHub Issues（`gh`）或 GitLab Issues（`glab`）。
- **推荐方案**：选用 **Local Markdown（`.scratch/<feature-slug>/`）**，让 `/to-spec`、`/to-tickets` 与 `/wayfinder` 直接读写本地 Markdown 文件，零账号依赖。是否采用？

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

采用 Local Markdown，规格、切片工单和探路地图都放在 .scratch/ 下。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · B 节分流标签确认">

已记录 **Local Markdown（`.scratch/<feature-slug>/`）** 追踪模式。

接下来确认 **B 节 · 分流标签词表（Triage Labels）**：检测到本机已安装 `triage` 技能，是否保留上游默认的 5 个标准分流角色字符串（`needs-triage`、`needs-info`、`ready-for-agent`、`ready-for-human`、`wontfix`），写入本地工单顶部的 `Status:` 字段？**推荐：保留默认 5 角色**。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 3">

保留默认 5 个标准分流角色。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 3 · 审阅落盘草稿">

以下为待写入的配置清单与 Diff，请审阅确认（确认前不会改动任何文件）：

1. 新建 `docs/agents/issue-tracker.md`：约定 `.scratch/<feature-slug>/spec.md`、一票一文件 `issues/<NN>-<slug>.md` 及 `/wayfinder` 探路地图 `map.md` 与 `Blocked by:` / `Status:` 读写规则；
2. 新建 `docs/agents/triage-labels.md`：落盘 5 个标准分流角色与含义对照表；
3. 新建 `docs/agents/domain.md`：规定探索代码前必读 `GLOSSARY.md` 与 `docs/adr/`，严格区分 `CouponTemplate` / `UserCoupon` / `Redemption` 及支付前撤单与支付后全额退款，遇 ADR 冲突显式标出；
4. 在既有 `AGENTS.md` 末尾原位追加 `## Agent skills` 指针块（不新建 `CLAUDE.md`）：

```diff
+ ## Agent skills
+
+ ### Issue tracker
+
+ 本靶场采用本地 Markdown 离线追踪模式，规格、单文件工单与 `/wayfinder` 探路地图存放于 `.scratch/<feature-slug>/`。详见 `docs/agents/issue-tracker.md`。
+
+ ### Triage labels
+
+ 采用 5 个默认标准分流标签：`needs-triage`、`needs-info`、`ready-for-agent`、`ready-for-human`、`wontfix`。详见 `docs/agents/triage-labels.md`。
+
+ ### Domain docs
+
+ 单上下文布局（`single-context`）：靶场根目录 `GLOSSARY.md` 搭配 `docs/adr/`。详见 `docs/agents/domain.md`。
```

确认无误后我将执行落盘。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 4">

无误，写入吧。

</ReplayTurn>

<ReplayTurn role="system" label="阶段边界动作：/clear" meta="Step 5 · 初始化完成">

`docs/agents/{issue-tracker,triage-labels,domain}.md` 与 `AGENTS.md` 导航块已落盘。此后 `/to-spec`、`/to-tickets`、`/triage`、`/wayfinder`、`/implement-spec` 与 `code-review` 将自动读取这些指针。现在执行 `/clear` 清空初始化探测上下文，干净进入首个需求会话。

</ReplayTurn>

</AgentReplay>

> [!TIP]
> **存量老仓库升级提示**：如果你在早年安装过旧版技能，仓库根目录留有 `CONTEXT.md` 或 `CONTEXT-MAP.md`，探测步骤会自动识别它们并提议执行 `git mv CONTEXT.md GLOSSARY.md`（同步改写 `docs/agents/domain.md` 中的文件名引用），无需手工批量替换。

---

## 4. 动手任务与验收

### 任务 A：对照观摩 `sandbox/` 嵌套示范现场的完整产物

克隆本仓库后，直接检查 `sandbox/` 中已经按上述要点配好的离线追踪器与样板工单，亲眼确认每个文件的职责分工：

```bash
# 1. 查看靶场根指引中的薄指针块（## Agent skills）
cat sandbox/AGENTS.md

# 2. 逐份查看下沉到 docs/agents/ 的三份规则明细
cat sandbox/docs/agents/issue-tracker.md
cat sandbox/docs/agents/triage-labels.md
cat sandbox/docs/agents/domain.md

# 3. 观摩本地 Markdown 追踪器下的两类真实产物：切片工单 & 探路地图
ls sandbox/.scratch/coupon-stacking/issues/
ls sandbox/.scratch/cross-border-fulfillment/
```

**对照验收点**：
- `sandbox/AGENTS.md` 仅保留 3 段一句式摘要指针，未把完整追踪器规则塞进根指引；
- `sandbox/docs/agents/issue-tracker.md` 同时覆盖了普通特性工单（`.scratch/coupon-stacking/spec.md` + `issues/01~04`）与 `/wayfinder` 探路地图（`.scratch/cross-border-fulfillment/map.md` + `issues/01~02`）的完整读写约定；
- `sandbox/docs/agents/domain.md` 明确列出探索代码前必读 `GLOSSARY.md` 与 `docs/adr/`，并要求遇 ADR 冲突显式标出。

### 任务 B：在你自己的业务仓库中实跑一次初始化

切换到你日常维护的一个代码仓库（或新建一个临时 Git 仓库），打开 AI Agent 直接运行：

```text
/setup-matt-pocock-skills
```

如果仓库已有明确约束（例如无远端、使用 Jira / 飞书项目等自定义追踪器，或希望配置说明统一为中文），也可以在命令后用自然语言一并说明：

```text
/setup-matt-pocock-skills 请先只读探测当前仓库现状，再按顺序与我确认任务追踪器、分流标签与领域文档布局；生成的配置文档使用中文，标准标签与命令保留英文。
```

**自检验收清单**：
1. 根目录下**仅存在一份**包含 `## Agent skills` 的根指引文件（原为 `CLAUDE.md` 则仍在 `CLAUDE.md`，原为 `AGENTS.md` 则仍在 `AGENTS.md`）；
2. `docs/agents/issue-tracker.md` 与 `docs/agents/domain.md` 已落盘且描述与你团队真实工作流一致；
3. 若选用 GitHub / GitLab 模式，在终端执行 `gh label list`（或 `glab label list`）能看到 5 个标准分流标签已就绪；若选用 Local Markdown 模式，已明确 `.scratch/` 是否纳入 `.gitignore`；
4. 初始化完成后立刻执行了一次 `/clear`，再开启首个功能需求会话。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **硬依赖 vs 软依赖分清边界（上游 `ADR-0001`）**
   - 仅 6 个操作追踪器或强依赖规范的技能（`/to-spec`、`/to-tickets`、`/triage`、`/wayfinder`、`/implement-spec`、`code-review`）硬依赖本技能；
   - `tdd`、`diagnosing-bugs`、`pr`、`/grill-with-docs` 等对 `GLOSSARY.md` / `docs/adr/` 属于**软依赖**——即便还没跑初始化，它们也会静默工作不会中断报错。
2. **严禁同时维护 `CLAUDE.md` 与 `AGENTS.md` 两份根指引**
   - 上游源码硬性规定：已有 `CLAUDE.md` 就改 `CLAUDE.md`，已有 `AGENTS.md` 就改 `AGENTS.md`，绝不在已有其一时另建另一份，避免两份指令逐渐漂移冲突。
3. **外部 PR 分流（PRs as a request surface）默认保持关闭**
   - GitHub / GitLab 模板中的该开关默认关闭且向导不会主动追问；只有需要用 `/triage` 批量分流社区外部 PR 的开源维护者，才手动去 `docs/agents/issue-tracker.md` 中开启。
4. **单仓不要过度设计 `multi-context`**
   - 即使单体内有多个业务包（例如 `sandbox/` 的 `order/`、`coupon/`、`buggy/`、`legacy/`），只要共用同一套领域词汇与 ADR 体系，就应坚持 `single-context`；只有多团队、多独立子包且术语含义互相冲突的大型 Monorepo 才启用 `GLOSSARY-MAP.md`。
5. **局部微调不必重跑整个向导**
   - 后续想改某个标签名或补充团队 ADR 规范，直接编辑 `docs/agents/*.md` 即可；只有切换追踪器（例如从本地 `.scratch/` 迁移到 GitHub Issues）或推倒重配时，才需要再次执行 `/setup-matt-pocock-skills`。

### 上下游联动

- **上游前置**：[多 AI 工具安装与冲突避坑](/00-quickstart/install-and-conflicts)
- **下一步必读**：[/ask-matt · 全局路由与阶段边界心智](/00-quickstart/ask-matt)
- **后续流向**：初始化完成并 `/clear` 后，日常新需求直接进入 [01 · 需求对齐与领域建模](/01-align-and-model/)（`/grill-with-docs`）
