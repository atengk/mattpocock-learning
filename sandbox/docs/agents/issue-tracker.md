# 任务追踪器：本地 Markdown (Issue Tracker: Local Markdown)

本靶场的离线规格（Specs）、工单（Issues）与探路地图均以 Markdown 文件形式存放在 `.scratch/` 目录中，便于读者克隆仓库后零账号离线演练。

## 操作约定 (Conventions)

- 每个特性独占一个目录：`.scratch/<feature-slug>/`
- 规格文件路径：`.scratch/<feature-slug>/spec.md`
- 实施工单严格采用一票一文件：`.scratch/<feature-slug>/issues/<NN>-<slug>.md`，从 `01` 开始顺序编号，严禁合并为单个列表文件
- 分流状态记录在文件顶部 `Status:` 行（状态词表见 `triage-labels.md`）
- 评论与讨论记录追加在文件末尾 `## Comments` 标题下

## 当技能要求“发布至任务追踪器”时 (publish to the issue tracker)

在 `.scratch/<feature-slug>/` 下创建新文件（目录不存在时自动创建）。

## 当技能要求“获取相关工单”时 (fetch the relevant ticket)

直接读取对应路径下的 Markdown 文件。

## 探路与向导操作 (Wayfinding operations)

供 `/wayfinder` 使用。**地图（Map）** 为单个主文件，各**决策票（Child ticket）** 为独立子文件：

- **地图（Map）**：`.scratch/<effort>/map.md`（维护 Destination / Notes / Decisions so far / Not yet specified / Out of scope）。
- **子决策票（Child ticket）**：`.scratch/<effort>/issues/NN-<slug>.md`，从 `01` 编号；通过 `Type:` 标注类型（`research` / `prototype` / `grilling` / `task`），通过 `Status:` 标注状态（`open` / `claimed` / `resolved`），严禁标记为 `ready-for-agent`。
- **阻塞依赖（Blocking）**：顶部写明 `Blocked by: NN, NN`。仅当所有前置文件状态均为 `resolved` 时解除阻塞。
- **前沿查询（Frontier）**：扫描 `.scratch/<effort>/issues/` 中状态为 `open` 且无未解决阻塞项的文件，按编号最前者优先。
- **认领（Claim）**：将 `Status:` 更新为 `claimed` 并保存作为首次写操作。
- **闭环（Resolve）**：在末尾追加 `## Answer` 结论、将 `Status:` 改为 `resolved`，并在 `map.md` 的 Decisions so far 中追加一行上下文指针。
