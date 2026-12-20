# 任务追踪器：GitHub (Issue Tracker: GitHub)

本仓库的工单（Issues）与规格（Specs）均托管在 GitHub Issues 中，所有操作统一使用 `gh` CLI。

## 操作约定 (Conventions)

- **创建工单**：`gh issue create --title "..." --body "..."`。多行正文使用 heredoc 或 `--body-file`。
- **读取工单**：`gh issue view <number> --json number,title,body,labels,comments`。
- **列出工单**：`gh issue list --state open --json number,title,body,labels,comments --jq '[.[] | {number, title, body, labels: [.labels[].name], comments: [.comments[].body]}]'`，按需附加 `--label` 与 `--state` 过滤。
- **建立父子工单关系（Sub-issue）**：创建时使用 `gh issue create --parent <parent> ...`，或事后执行 `gh issue edit <parent> --add-sub-issue <child>`（需 `gh` 2.94+）。旧版 `gh` 使用：`gh api --method POST repos/<owner>/<repo>/issues/<parent>/sub_issues -F sub_issue_id=<child-db-id>`（使用数据库 ID，见下方 **阻塞依赖**）。若仓库未启用 sub-issues，则在子工单正文顶部写明 `Part of #<parent>`。
- **阻塞依赖（Blocking）**：使用 GitHub **原生 Issue 依赖关系**作为规范的 UI 可视表示。添加阻塞边使用 `gh issue create --blocked-by <n>,<n> ...` 或 `gh issue edit <child> --add-blocked-by <blocker>`（需 `gh` 2.94+）。旧版 `gh` 使用：`gh api --method POST repos/<owner>/<repo>/issues/<child>/dependencies/blocked_by -F issue_id=<blocker-db-id>`，其中 `<blocker-db-id>` 为阻塞工单的数值型 **数据库 ID**（通过 `gh api repos/<owner>/<repo>/issues/<n> --jq .id` 获取，*不是* `#number` 或 `node_id`）。若原生依赖不可用，回退为在子工单正文顶部注明 `Blocked by: #<n>, #<n>`。当全部阻塞工单关闭时，当前工单即解除阻塞。
- **统计未关闭阻塞项（Count open blockers）**：`gh api repos/<owner>/<repo>/issues/<n> --jq .issue_dependencies_summary.blocked_by`（仅统计 open 状态的阻塞项；返回 `0` 表示可立即开工）。`gh issue view <n> --json blockedBy` 会同时列出已关闭的阻塞项，因此需过滤：`--jq '[.blockedBy.nodes[] | select(.state == "OPEN")] | length'`。
- **发表评论**：`gh issue comment <number> --body "..."`。
- **增删标签**：`gh issue edit <number> --add-label "..."` / `--remove-label "..."`。
- **关闭工单**：先通过 `gh issue comment <number> --body "..."` 发表结项说明，再执行 `gh issue close <number>`。（注意：对已关闭的工单直接执行 `gh issue close --comment` 会静默丢弃评论且仍返回退出码 0。）

目标仓库由当前目录的 `git remote -v` 自动推导（`gh` 在仓库内执行时自动识别）。

仅向用户自己的仓库提交工单，**严禁**向 `mattpocock/skills`（技能来源仓库）创建工单（除非用户本人是其所有者）。在 Fork 仓库中 `gh` 可能默认指向上游父仓库，因此每个会话首次执行 `gh issue create` 前，应先运行 `gh repo view --json nameWithOwner` 校验目标仓库，若非用户本人仓库须先确认。

## 将 PR 纳入分流入口 (Pull requests as a triage surface)

**PRs as a request surface: no.** *（若本仓库需要将外部 PR 作为需求提案纳入 `/triage` 队列，将此标志改为 `yes`。）*

当设为 `yes` 时，PR 沿用与 Issue 相同的标签和状态流转，使用对应 `gh pr` 命令：

- **读取 PR**：先执行 `gh pr view <number>`，再执行 `gh pr view <number> --comments`（非 TTY 环境下 `--comments` 仅打印评论而不含正文），并配合 `gh pr diff <number>` 查看变更。
- **列出待分流外部 PR**：`gh api --paginate 'repos/{owner}/{repo}/pulls?state=open' --jq '.[] | select(.author_association | IN("OWNER","MEMBER","COLLABORATOR") | not) | {number, title, author: .user.login, author_association, labels: [.labels[].name]}'`。
- **评论 / 标签 / 关闭**：`gh pr comment`、`gh pr edit --add-label`/`--remove-label`、`gh pr close`。

GitHub 的 Issue 与 PR 共用同一套编号空间，单独的 `#42` 可能是其中之一：优先尝试 `gh pr view 42`，失败再回退 `gh issue view 42`。

## 当技能要求“发布至任务追踪器”时 (publish to the issue tracker)

创建一条 GitHub Issue。

## 当技能要求“获取相关工单”时 (fetch the relevant ticket)

按上方 **读取工单** 约定读取。

## 探路与向导操作 (Wayfinding operations)

供 `/wayfinder` 使用。**地图（Map）** 是单个主 Issue，各个任务工单作为其**子 Issue**。

- **地图（Map）**：带 `wayfinder:map` 标签的单个 Issue，正文维护 Notes / Decisions-so-far / Fog。创建命令：`gh issue create --label wayfinder:map`。
- **子工单（Child ticket）**：作为 GitHub 子工单关联到 Map（见上方 **建立父子工单关系**）。若未启用 sub-issues，将子工单加入 Map 正文任务清单，并在子工单顶部注明 `Part of #<map>`。标签格式为 `wayfinder:<type>`（`research` / `prototype` / `grilling` / `task`）。认领后指派给执行开发者。
- **阻塞依赖（Blocking）**：见上方 **阻塞依赖** 约定。
- **前沿工单查询（Frontier query）**：列出 Map 下所有 open 子工单（`gh issue list --state open`，限定在 Map 的 sub-issues / 任务清单范围内），剔除存在未关闭阻塞项（见 **统计未关闭阻塞项** 或检查 `Blocked by` 行）以及已有指派人的工单；按 Map 中顺序排在最前的即为下一个可执行项。
- **认领（Claim）**：`gh issue edit <n> --add-assignee @me`，作为会话的第一次写操作。
- **闭环（Resolve）**：先执行 `gh issue comment <n> --body "<answer>"`，再执行 `gh issue close <n>`，最后在 Map 的 Decisions-so-far 中追加一条上下文指针（摘要 + 链接）。
