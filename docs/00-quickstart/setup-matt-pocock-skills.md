---
title: /setup-matt-pocock-skills · 仓库初始化
order: 3
description: 每个代码仓库运行一次的初始化编排技能：探测现状、迁移旧版 CONTEXT.md 至 GLOSSARY.md、配置追踪器/分流标签/领域文档指针。
---

# `/setup-matt-pocock-skills` · 仓库一次初始化

在任何新仓库或存量仓库首次使用工程技能前，先运行一次 `/setup-matt-pocock-skills`。它不是盲目套模板的脚本，而是一个**“先探测现状 → 逐节请人拍板 → 再落盘指针”**的提示词驱动向导。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 前置初始化编排者（Precondition）· **User-invoked**（`disable-model-invocation: true`，模型永不私自运行） |
| **源码调用关系** | **显式调用谁**：无<br>**被谁引用**：6 个硬依赖追踪器的工程技能（`/to-spec`、`/to-tickets`、`/triage`、`/wayfinder`、`/implement-spec`、`code-review`）在读不到配置时，会暂停并指引人类手动运行本技能 |
| **阶段边界守则** | 属于独立的一次性配置阶段；确认落盘完成后**直接 `/clear`** 开新窗口进入首个需求开发，避免初始化探测噪音污染后续业务会话 |
| **触发指令** | `/setup-matt-pocock-skills`（可附加语言要求，如 `/setup-matt-pocock-skills 使用中文`） |
| **核心持久产物** | `docs/agents/issue-tracker.md`、`docs/agents/domain.md`、可选 `docs/agents/triage-labels.md`（仅安装 `triage` 时生成），以及 `CLAUDE.md` 或 `AGENTS.md` 中的 `## Agent skills` 导航块 |
| **上游 `v1.3.2` 源码** | [`skills/engineering/setup-matt-pocock-skills/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/setup-matt-pocock-skills/SKILL.md) |
| **所属组合剧本** | [06 · 真实项目多技能实战剧本（所有工程剧本前置步骤）](/06-capstone-lab/) |

---

## 2. 一图看懂流程

```mermaid
flowchart TB
    Start["人类输入 /setup-matt-pocock-skills"] --> Explore["1. 只读探测仓库现状<br/>git remote / AGENTS.md vs CLAUDE.md<br/>旧 CONTEXT.md / docs/adr / triage / Monorepo 信号"]
    Explore --> Legacy{"发现旧版<br/>CONTEXT.md?"}
    Legacy -- "是" --> Migrate["提议 git mv 迁移至 GLOSSARY.md<br/>并同步重写 domain.md 指针"]
    Legacy -- "否" --> SecA
    Migrate --> SecA["2A. 确认 Issue Tracker<br/>GitHub (gh) / GitLab (glab) / Local (.scratch) / Other"]
    SecA --> HasTriage{"本地已安装<br/>triage 技能?"}
    HasTriage -- "是" --> SecB["2B. 确认 5 个分流标签词表<br/>默认直接回车接受，缺失项由 gh/glab 补建"]
    HasTriage -- "否" --> SecC
    SecB --> SecC["2C. 确认领域文档布局<br/>默认 single-context（仅 Monorepo 询问 multi-context）"]
    SecC --> Draft["3. 展示完整草稿供审阅确认"]
    Draft --> Write["4. 落盘 docs/agents/*.md + 就地更新唯一根指引文件<br/>（已存在 CLAUDE.md 或 AGENTS.md 绝不另起炉灶）"]
    Write --> Clear["5. 完成后 /clear，干净进入 /grill-with-docs"]
```

---

## 3. 沙盒实战剧本：真实仓库初始化与旧版 `CONTEXT.md` 迁移

下面还原**本仓库（`mattpocock-learning`）初始化当天的真实多轮交互**——涵盖旧版 `CONTEXT.md` 迁移至 `GLOSSARY.md`、GitHub Issues 追踪器连通性检查、以及自动补齐 5 个标准分流标签。

<AgentReplay
  title="仓库首次初始化与旧版 CONTEXT.md 迁移实录"
  skill="/setup-matt-pocock-skills"
  badge="atengk/mattpocock-learning"
  caption="实录特点：Agent 先完整探测现状、默认给推荐答案让人类一词确认，且在写入前先出草稿，绝不静默覆盖已有文档。"
>

<ReplayTurn role="user" meta="Round 1">

/setup-matt-pocock-skills 使用中文

</ReplayTurn>

<ReplayTurn role="tool" summary="探测仓库现状（git remote / 根指引文件 / 旧 CONTEXT.md / triage / Monorepo）" meta="只读扫描">

```bash
git remote -v
# origin  https://github.com/atengk/mattpocock-learning.git (fetch/push)

gh repo view --json nameWithOwner,hasIssuesEnabled
# {"hasIssuesEnabled": true, "nameWithOwner": "atengk/mattpocock-learning"}
```

探测结论：

- 检测到 GitHub 远端 `atengk/mattpocock-learning`，Issues 已启用；
- 根目录已存在 `AGENTS.md`（无 `CLAUDE.md`），尚未包含 `## Agent skills` 块；
- 发现旧版词汇文件 `CONTEXT.md`（建议用 `git mv` 迁移为 `GLOSSARY.md`）；
- 已安装 `triage` 技能，仓库当前缺少 5 个标准分流标签；
- 未发现 Monorepo 信号，适用单上下文（`single-context`）布局。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 逐节确认">

我已完成仓库现状探测，按顺序向你确认以下三项（均给出推荐选项）：

1. **Issue Tracker（A 节）**：检测到 GitHub 远端 `atengk/mattpocock-learning`，推荐采用 **GitHub Issues**（通过 `gh` CLI 管理）。是否确认？
2. **旧版词汇表迁移**：根目录存在历史遗留的 `CONTEXT.md`，推荐执行 `git mv CONTEXT.md GLOSSARY.md` 对齐上游 `v1.3.2` 规范。是否迁移？
3. **领域文档布局（C 节）**：未检测到多包 Monorepo 信号，将默认写入 `single-context`（根目录 `GLOSSARY.md` + `docs/adr/`）。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

是使用 GitHub、CONTEXT.md 要迁移

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · B 节分流标签">

已记录 GitHub Issues 与 `CONTEXT.md` 迁移。

**B 节（Triage 分流标签）**：检测到已安装 `triage` 技能。是否保留默认的 5 个标准标签词表（`needs-triage`、`needs-info`、`ready-for-agent`、`ready-for-human`、`wontfix`）？**推荐：yes**

</ReplayTurn>

<ReplayTurn role="user" meta="Round 3">

yes

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 3 · 审阅落盘草稿">

即将执行以下改动，请确认：

- `git mv CONTEXT.md GLOSSARY.md`
- 通过 `gh label create` 补齐缺失的 5 个标准标签
- 新建 `docs/agents/issue-tracker.md`、`docs/agents/triage-labels.md`、`docs/agents/domain.md`
- 在现有 `AGENTS.md` 末尾原位写入 `## Agent skills` 导航指针块（不新建 `CLAUDE.md`）：

```diff
+ ## Agent skills
+
+ ### Issue tracker
+
+ 工单与规格通过本仓库的 GitHub Issues（`atengk/mattpocock-learning`）及 `gh` CLI 管理。详见 `docs/agents/issue-tracker.md`。
+
+ ### Triage labels
+
+ 采用 5 个默认标准分流标签：`needs-triage`、`needs-info`、`ready-for-agent`、`ready-for-human`、`wontfix`。详见 `docs/agents/triage-labels.md`。
+
+ ### Domain docs
+
+ 单上下文布局（`single-context`）：根目录 `GLOSSARY.md` 搭配 `docs/adr/`。详见 `docs/agents/domain.md`。
```

</ReplayTurn>

<ReplayTurn role="user" meta="Round 4">

确认

</ReplayTurn>

<ReplayTurn role="system" label="阶段边界动作：/clear" meta="初始化完成">

全部配置文件与 GitHub 分流标签已落盘。此刻执行 `/clear` 清空初始化探查记录，以满血聪明区进入首个 `/grill-with-docs` 会话。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

本仓库同时内置了**两种追踪器模式的真实范例**，非常适合对照观摩：

| 示范现场 | 追踪器模式 | 配置文件路径 |
| :--- | :--- | :--- |
| **主仓库根目录** | GitHub Issues（`gh` CLI） | `AGENTS.md` + `docs/agents/*.md` + `GLOSSARY.md` |
| **`sandbox/` 嵌套靶场** | 本地 Markdown（`.scratch/`） | `sandbox/AGENTS.md` + `sandbox/docs/agents/*.md` + `sandbox/GLOSSARY.md` |

### 动手对照命令

```bash
# 1. 查看主仓库的 GitHub 追踪器与领域消费规则
cat docs/agents/issue-tracker.md
cat docs/agents/domain.md

# 2. 对比查看 sandbox/ 嵌套示范现场的本地 Markdown 追踪器配置
cat sandbox/docs/agents/issue-tracker.md
ls sandbox/.scratch/coupon-stacking/issues/

# 3. 验证 GitHub 远端 5 个标准分流标签已就绪（需已登录 gh CLI）
gh label list --repo atengk/mattpocock-learning
```

**验收标准**：
- 确认 `docs/agents/` 下包含 `issue-tracker.md`、`triage-labels.md`、`domain.md` 三份清晰中文指针文件；
- 确认 `sandbox/docs/agents/issue-tracker.md` 指向 `.scratch/<feature-slug>/` 且 `sandbox/.scratch/coupon-stacking/` 内已存在可直接观摩的规格与 4 个切片工单；
- 你在自己的业务仓库运行 `/setup-matt-pocock-skills` 后，能在根指引文件中看到唯一的 `## Agent skills` 区块。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **硬依赖 vs 软依赖分清边界（上游 `ADR-0001`）**
   - 仅 6 个操作追踪器的技能（`to-spec`、`to-tickets`、`triage`、`wayfinder`、`implement-spec`、`code-review`）硬依赖本技能；
   - `tdd`、`diagnosing-bugs`、`pr`、`grill-with-docs` 等对 `GLOSSARY.md` / `docs/adr/` 属于**软依赖**——即便还没跑初始化，它们也会静默工作不会报错。
2. **严禁同时维护两份根指引文件**
   - 源码明确规定：已有 `CLAUDE.md` 就改 `CLAUDE.md`，已有 `AGENTS.md` 就改 `AGENTS.md`，绝不在已有其中一个时再新建另一个，避免两份指令漂移。
3. **外部 PR 分流默认关闭**
   - 生成的 `issue-tracker.md` 中“将外部 PR 纳入 `/triage` 队列（PRs as a request surface）”默认关闭；只有开源维护者需要分流社区 PR 时才手动打开。
4. **改配置不必重跑整个向导**
   - 后续要调整标签名或微调规则，直接手改 `docs/agents/*.md` 即可；只有切换追踪器（例如本地 Markdown 迁到 GitHub Issues）才需要重新执行 `/setup-matt-pocock-skills`。

### 上下游联动

- **上游前置**：[多 AI 工具安装与冲突避坑](/00-quickstart/install-and-conflicts)
- **下一步必读**：[/ask-matt · 全局路由与阶段边界心智](/00-quickstart/ask-matt)
- **后续流向**：初始化完成后，日常新需求直接进入 [01 · 需求对齐与领域建模](/01-align-and-model/)（`/grill-with-docs`）
