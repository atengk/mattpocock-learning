---
title: 多 AI 工具安装与冲突避坑
order: 2
description: 严格对齐上游 mattpocock/skills v1.3.2 的主流 Agent/CLI 安装命令，以及全局插件、项目级散装技能共存冲突与 .scratch/.gitignore 协作避坑指南。
---

# 多 AI 工具安装与冲突避坑

安装 `mattpocock/skills`（`v1.3.2`，共 27 个正式版技能）只需要 30 秒，但**最常踩的坑不是“装不上”，而是“装了两份互相覆盖”或“把未定型的实验目录一起拉进了上下文”**。

> [!IMPORTANT]
> **安装唯一铁律（Pick One Per Agent）**
> 托管插件（Plugin）是自动订阅的只读套件；`skills.sh` 会把可编辑的 `SKILL.md` 文件直接拷进你的目录，需要手动更新。**同一款 AI 工具只能二选一**，同时安装会导致每个斜杠技能在列表里出现两遍且版本漂移。

---

## 一、主流 AI 工具官方安装命令（`v1.3.2`）

严格遵循上游 `.agents/install-block.md` 权威渠道：**优先使用支持自动更新的托管插件，仅对暂无托管市场的工具降级为手动拷贝安装**。

::: code-group

```bash [Claude Code（推荐 · 自动更新）]
claude plugin install mattpocock-skills@claude-plugins-official
# 从官方插件市场安装，后续随版本发布自动更新
```

```bash [Codex（自动更新）]
codex plugin marketplace add mattpocock/skills
codex plugin add mattpocock-skills@mattpocock
# 每次启动 Codex 时自动检查并更新插件版本
```

```bash [GitHub Copilot CLI / VS Code]
# 1. CLI 通过 marketplace 安装（勿用已弃用的直连仓库安装）
copilot plugin marketplace add mattpocock/skills
copilot plugin install mattpocock-skills@mattpocock

# 2. 在 ~/.copilot/settings.json 开启一次自动更新：
# {
#   "extraKnownMarketplaces": {
#     "mattpocock": { "source": { "source": "github", "repo": "mattpocock/skills" }, "autoUpdate": true }
#   }
# }
# VS Code 用户直接运行命令面板：Chat: Install Plugin From Source
# 输入 https://github.com/mattpocock/skills（每日自动更新）
```

```bash [Gemini CLI（手动更新）]
# Gemini CLI 不解析 .claude-plugin 清单，需按两个正式桶分别安装，精确拿到 27 个正式技能
gemini skills install https://github.com/mattpocock/skills.git --path skills/engineering
gemini skills install https://github.com/mattpocock/skills.git --path skills/productivity

# 更新时重新执行以上两条命令即可
```

```bash [Antigravity / Cursor / Windsurf / 其他 Agent（skills.sh）]
# 通过 -a 预选目标工具（cursor, opencode, devin, windsurf, amp, pi；省略 -a 交互选择）
npx skills@latest add mattpocock/skills -a cursor

# Antigravity 用户也可直接通过内置 Plugins Manager 挂载本插件，或用 skills.sh 导入到全局/项目技能目录
# 交互勾选技能时，务必包含 setup-matt-pocock-skills！

# 仅安装单个技能（按需尝鲜）
npx skills@latest add mattpocock/skills --skill=grill-with-docs

# 手动更新已安装技能（注意：上游新增技能需重新执行 add）
npx skills@latest update
```

:::

### 各工具更新机制对照

| AI 工具 / Harness | 推荐渠道 | 自动更新 | 备注 |
| :--- | :--- | :---: | :--- |
| **Claude Code** | `@claude-plugins-official` | 默认自动 | 最省心，随上游 `plugin.json` 版本号自动同步 |
| **Codex** | `@mattpocock` marketplace | 启动自动 | User-invoked 技能经 `agents/openai.yaml` 禁用隐式调用 |
| **GitHub Copilot** | `@mattpocock` / VS Code 源码插件 | 配置后自动 / 每日 | 切勿使用已弃用的 `copilot plugin install mattpocock/skills` |
| **Gemini CLI** | `gemini skills install --path` | 手动重跑 | 必须分别指定 `skills/engineering` 与 `skills/productivity` |
| **其他 Agent / 可编辑定制** | `npx skills@latest add` | 手动 `update` + `add` | 比部分工具自带的整仓安装器更安全，不会误拉 `in-progress/` 与 `misc/` |

---

## 二、全局插件 vs 项目级散装技能：四大冲突避坑

当你在多个项目间切换、或者团队想把某几个定制版 `SKILL.md` 提交进仓库时，极易踩到以下 4 个隐藏坑：

### 1. 摸清加载优先级与同名静默覆盖

大多数主流 Agent 的技能发现均遵循**“越靠近当前仓库，优先级越高”**原则：

```text
第 1 优先级：工作区项目级定制（.agents/skills/<name>/ 散装技能、.agents/plugins/<dir>/ 项目级插件、.claude/skills/<name>/）
    ↓（同名技能优先命中项目级并静默覆盖下层）
第 2 优先级：工作区显式声明配置（项目内 skills.json / plugins.json）
    ↓
第 3 优先级：用户全局发现目录（~/.gemini/config/skills/、~/.claude/skills/ 全局散装技能，以及 ~/.gemini/config/plugins/<dir>/ 全局托管插件）
    ↓
第 4 优先级：宿主内置技能与全局显式 JSON 配置
```

> [!WARNING]
> **经典踩坑现象**：你明明更新了全局托管插件到 `v1.3.2`，为什么 `tdd` 里依然让你跑老掉牙的 Refactor 阶段、或者 `diagnosing-bugs` 修完后还在自动调用架构巡检？
> **排查首步**：检查当前仓库 `.agents/skills/`、`.agents/plugins/`、`.claude/skills/` 与用户全局散装目录里，是否残留了早年用 `skills.sh` 拷出来的同名旧文件夹——它正在**静默覆盖**你的最新版插件！

### 2. 切勿混装“托管插件 + 同名 `skills.sh` 全量拷贝”

- 如果你只是日常使用官方最新版：只保留**全局托管插件**，彻底删除之前散装拷贝的同名目录。
- 如果你想魔改某个技能（例如给 `code-review` 注入团队专属安全清单）：只用 `npx skills@latest add mattpocock/skills --skill=code-review` 单独拷出这 1 个技能并放进项目级目录，其余 26 个继续吃托管插件的自动更新。

### 3. 目录名开关联动与“防拉入非正式桶”

#### (1) 插件目录名开关联动陷阱

宿主（例如 Antigravity 的 `config.json`）在记录插件启用/禁用状态时，**以插件所在的目录名（`<plugin_dir>`）作为主键，而不是 `plugin.json` 里的显示字段 `name`**：

```json
{
  "plugins": {
    "mattpocock-skills": { "enabled": false }
  }
}
```

这意味着：如果你在用户全局装了 `~/.gemini/config/plugins/mattpocock-skills/`，同时又在某个项目仓库下建了同名目录 `.agents/plugins/mattpocock-skills/`，在 UI 或 CLI 里执行 `plugin disable` / `plugin enable` 时，**全局与项目级两个插件会按同一个目录名键联动启停**！

- **避坑法**：项目级自建或魔改插件务必使用独立目录名（例如 `.agents/plugins/team-mattpocock-overrides/`），彻底隔离启停开关与全局官方插件。

#### (2) 防误拉上游非正式子目录桶

上游仓库 `skills/` 目录下实际包含 5 个子桶，但**只有 2 个正式发布桶**计入 27 个官方正式技能：

| 上游目录 | 是否纳入托管插件 | 风险提示 |
| :--- | :---: | :--- |
| `skills/engineering/`（20 个） | ✅ 纳入 | 正式稳定工程技能 |
| `skills/productivity/`（7 个） | ✅ 纳入 | 正式稳定生产力技能 |
| `skills/in-progress/`（7 个） | ❌ 排除 | Beta 实验品，无稳定承诺，随时可能改名或删除 |
| `skills/misc/`（4 个） | ❌ 排除 | 作者个人小工具（如特定 TS 库迁移、Hooks 脚本） |
| `skills/deprecated/`（当前为空） | ❌ 排除 | 已退役归档占位目录 |

某些第三方 CLI 的“整仓安装”命令（如直接 `git clone` 整个 `skills/` 根目录）会把 `in-progress/` 与 `misc/` 一并激活，既浪费 System Prompt 上下文预算，又会引发非预期模型触发。务必按上方官方命令**只装两个正式桶**，或在需要某个 Beta 技能时单独 `--skill=<name>` 安装。

### 4. 本地 `.scratch/` 与 `.gitignore` 的协作边界

当你选择**本地 Markdown 追踪器**（不依赖 GitHub/GitLab Issues）时，`/to-spec`、`/to-tickets` 与 `/wayfinder` 会把规格、单文件工单和探路地图写入仓库下的 `.scratch/<feature-slug>/` 目录：

- **个人单机开发（默认场景）**：把 `.scratch/` 留在 `.gitignore` 中，避免个人草稿工单污染团队 Git 提交历史。
- **教学样板或团队共享离线工单（如本仓库 `ADR-0002`）**：必须从 `.gitignore` 移除对 `.scratch/` 的忽略（或仅放行 `sandbox/.scratch/`），否则样板文件无法随仓分发；但同时要严格约束**Agent 自身的一次性排查临时脚本仍写到系统临时目录或会话隔离区**，不得散落于仓库根目录 `.scratch/`。

---

## 三、安装后 2 分钟开箱验证清单

完成安装后，打开你的 AI Agent（确保工作目录在项目根目录），按顺序完成以下 3 项检查：

1. **检查斜杠命令补全**：在对话框输入 `/ask-matt` 与 `/setup-matt-pocock-skills`，确认两者均只出现 **1 次**（若出现 2 次立即清理重复安装）。
2. **检查非正式技能未误装**：确认 `/loop-me`、`/writing-beats` 等 `in-progress` 技能**未**出现在默认列表（除非你主动单独安装）。
3. **验证本地 Java 靶场基线**：在终端运行以下命令确认零依赖靶场 26/26 绿灯：

```bash
cd sandbox
mvn test
```

```text
[INFO] Running io.github.atengk.mattpocock.sandbox.legacy.LegacyCheckoutFacadeTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running io.github.atengk.mattpocock.sandbox.order.InMemoryFulfillmentOrderModuleTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running io.github.atengk.mattpocock.sandbox.order.JpaFulfillmentOrderModuleTest
[INFO] Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running io.github.atengk.mattpocock.sandbox.shared.MoneyTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

环境就绪！下一步立即进入 [仓库初始化实战：`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills)。
