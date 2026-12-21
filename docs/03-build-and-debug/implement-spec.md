---
title: /implement-spec · 任务图并发 Worktree 编排
order: 3
description: 深度剖析 v1.3.0 正式毕业的整份规格并发编排器：基于任务图前沿（Frontier）派生多 Worktree 后台实现子代理、共享仓外探索指针、Merger 串行快进合入唯一集成支与收口单次双轴评审。
---

# `/implement-spec` · 任务图并发 Worktree 编排

当 [`/to-spec`](/02-plan-and-slice/to-spec) 与 [`/to-tickets`](/02-plan-and-slice/to-tickets) 已经产出一张包含多条可并行支路的任务依赖图（DAG），而你不想一张票一张票地手动 `/clear`、手动盯梢合并时，就可以把整张任务图交给 `v1.3.0` 正式毕业的总控编排器——**`/implement-spec`**。

它用**物理隔离的独立 Git Worktree** 彻底根治了同目录并发撞车问题，把整份规格的落地收口到**一条干净的集成支（Integration Branch）**，让你只在最后集中审阅整条集成支。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 主干流整份规格并发编排器（Task Graph Orchestrator）· **User-invoked**（`disable-model-invocation: true`） |
| **源码调用关系** | **显式调用谁**：<br>① 每个后台 Implementer 子代理独立调用 [`tdd`](/03-build-and-debug/tdd)；<br>② 全部工单合入集成支后，总控统一调用一次 [04 阶段 `code-review`](/04-review-and-evolve/)，并派单个修复子代理收尾。<br>（**硬依赖** [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills) 追踪器配置；全部子代理均以**全新上下文窗口**启动，严禁 Fork 父上下文）<br>**被谁调用**：无（仅由人类在干净窗口显式触发） |
| **阶段边界守则** | 在 [`/to-tickets`](/02-plan-and-slice/to-tickets) 拆完带原生阻塞边的任务图后，**立即 `/clear`**，在满血总控窗口执行 `/implement-spec #<spec>`；全部 9 步收口并清理 Worktree 后，如需发 PR 交由 `pr` 排版，编排若遇波折则在清窗前同窗跑 `/retro` |
| **触发指令** | `/implement-spec #<spec-id>`（或传入本地规格路径，如 `/implement-spec sandbox/.scratch/coupon-stacking/spec.md`） |
| **核心产物** | 单条完整落地的集成支（Integration Branch）+ 可选 Draft→Ready PR + 按追踪器约定逐票关闭的子工单 + 清理干净的本地 Worktree |
| **上游 `v1.3.2` 源码** | [`skills/engineering/implement-spec/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/implement-spec/SKILL.md) |
| **所属组合剧本** | [剧本 2 · 主干跨会话串行 vs 并发流](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 5 · 迷雾清图汇入主干](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) |

---

## 2. 一图看懂架构：任务图前沿、多 Worktree 隔离与 9 步编排闭环

<VpImage
  src="/diagrams/06-implement-spec-dag-worktrees.png"
  alt="/implement-spec 任务图前沿并发 Worktree 调度与集成支合入架构图"
  caption="核心架构全景：总控会话只做稀疏指针调度；多 Worktree Implementer 子代理物理隔离并发跑 TDD；单写者 Merger 子代理按完成顺序快进合入唯一集成支并动态解锁下一波前沿；结尾统一跑一次双轴 code-review。"
/>

### 源码 9 步背后的 5 个高含金量工程设计

1. **稀疏上下文指针通信（Sparse Context Pointers）**：总控和子代理之间绝不互相拷贝大段 Spec 或源码全文，而是只传递 Spec/Ticket/调研笔记/Commit SHA 的轻量指针，把每个子代理的 150k 聪明区留给真正的编码；
2. **可选仓外共享探索笔记（Step 2）**：如果多张工单都需要查同一批代码或外部文档，总控先派 1 个探索子代理把笔记写进**仓库外目录**，让所有后续 Implementer 子代理直接按指针复用，避免 5 个子代理把仓库重复翻 5 遍；
3. **Draft PR 的创建时机细节（Step 3）**：若仓库通过 PR 关票，**不能在刚切出空集成支时开 Draft PR**（零提交 ahead of `main` 的分支无法建 PR），而是在**第一张工单完成合入（Step 5）之后**立刻开 Draft PR 并关联关闭 Spec 与全部工单；
4. **双保险防陈旧分支（Step 4）**：每个 Implementer 子代理在独立 Worktree 里开工前，必须先核对/重置基线至集成支最新提交；完成 `tdd` 后向总控汇报之前，还要先将集成支最新 Tip 合入自己分支，极大降低 Merger 子代理的冲突概率；
5. **收口单次全量双轴评审 + 清理 Worktree（Steps 7–9）**：不在每张子票上碎跑评审，而是全票合入集成支后统一跑一次 `code-review`，派生单个修复子代理一口气修净全部意见，然后 Draft PR 转 Ready（或按追踪器规范关票）并把所有临时 Worktree 删干抹净。

### 分水岭对照：何时用 `/implement`，何时用 `/implement-spec`？

| 对比维度 | [`/implement`](/03-build-and-debug/implement) | `/implement-spec` |
| :--- | :--- | :--- |
| **谁是调度员** | **人类**（逐票 `/clear`、逐票审 Diff、手动关票） | **总控 Agent**（按 DAG 前沿自动派发并发子代理） |
| **并发安全机制** | 同目录必须严格串行（严禁双开） | **多 Git Worktree 物理隔离**，零 `amend`/`stash` 踩踏 |
| **评审与关票时机** | 每票提交后评审；**不自动关票** | 整条集成支收尾统一评审 1 次；**收尾转 Ready PR 或关票** |
| **前置门槛** | 任意 AI 编程工具均可直接跑 | 需 Harness 支持**后台并发子代理 + 独立 Worktree**，且 Spec 已钉死接缝 |
| **定位澄清** | 高风险核心模块、小图谱、强人控首选 | 人可随时旁观介入的会话内编排；**不替代完全 AFK 的 CI 级确定性循环（如 Sandcastle）** |

---

## 3. 沙盒实战剧本：本仓库双线并发波次（Java 靶场 `#3` ∥ 视觉资产 `#4`）推图实录

回顾本仓库父 Spec `#1` 的真实依赖图：基建票 `#2` 落地后，**`#3`（Java 靶场基座 `sandbox/`）与 `#4`（全站视觉资产 `docs/public/`）之间零文件重叠且 `blocked_by == 0`**，正是 `/implement-spec` 发挥多 Worktree 并发威力的黄金场景。

<AgentReplay
  title="/implement-spec 任务图前沿调度、多 Worktree 并发与集成支收口实录"
  skill="/implement-spec"
  badge="Spec #1 · Wave 2 并行前沿（#3 ∥ #4）"
  caption="核心看点：总控会话绝不亲自写业务代码，只维护 DAG 状态、派发稀疏指针给 Worktree 子代理、由 Merger 串行合入并在收尾统一跑一次 code-review。"
>

<ReplayTurn role="user" meta="全新 /clear 总控窗口 · Round 1">

/implement-spec #1

</ReplayTurn>

<ReplayTurn role="tool" summary="Step 1–3：读取 Spec #1 与全部子工单阻塞图，派生探索子代理落盘仓外笔记并创建集成支" meta="DAG 解析 + 唯一集成支">

```text
[Task Graph 解析完成]
- Wave 1（已完成）：#2 站点基建与门禁
- Wave 2（当前 Frontier，blocked_by = 0）：
  • #3 搭建 Java 21 靶场基座与 order 深模块双适配器（改动域：sandbox/）
  • #4 生产 7 张 AI 阶段插图与 6 张 Draw.io 工程图（改动域：docs/diagrams-src/, docs/public/）
- Wave 3（等待解锁）：#5（blocked by #3）、#6（blocked by #3）、#7（blocked by #2, #4）

[共享探索指针] 已写入仓外临时路径：<temp-dir>/spec-1-explore-notes.md
[唯一集成支] 已基于 main 切出 feat/spec-1-integration
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Step 4：并发派生 2 个独立 Worktree Implementer 子代理">

当前前沿包含 2 张无文件冲突的独立工单（`#3` 与 `#4`），已以**全新上下文窗口**在后台并发启动 2 个隔离 Worktree 子代理（仅通过轻量指针传递 Spec `#1`、各自工单号与共享探索笔记路径）：

- **Implementer A**（`worktree-ticket-3`，分支 `feat/ticket-3`）：核对基于 `feat/spec-1-integration` → 调用 `tdd` 落地 `sandbox/order/` 契约测试与双适配器；
- **Implementer B**（`worktree-ticket-4`，分支 `feat/ticket-4`）：核对基于 `feat/spec-1-integration` → 交付视觉资产并逐张导出自检。

等待最先完成的子代理回报后即刻触发 Merger 串行合入。

</ReplayTurn>

<ReplayTurn role="tool" summary="Step 5–6：Implementer A 先完成 → Merger 快进合入集成支 → 动态解锁 Wave 3（#5 / #6）" meta="Merger 串行合入 + 动态解锁前沿">

```text
1. [Implementer A 回报] #3 完成（已先合入集成支最新 Tip，mvn test 21/21 全绿，提交 SHA 7cf8379）
2. [Merger 子代理] 将 feat/ticket-3 快进合入 feat/spec-1-integration；总控收到首次合入完成后开启 Draft PR（标记 Closes #1, #3...）
3. [前沿动态刷新] #3 已合入，立即解锁 #5（coupon/buggy 实验区）并后台派发 Implementer C（worktree-ticket-5），同时 Implementer B 仍在隔离 Worktree 中不受打扰地推进 #4！
```

</ReplayTurn>

<ReplayTurn role="tool" summary="Step 7–9：全票合入集成支后统一跑一次 code-review + 单修复子代理收口 + 清理全部 Worktree" meta="集成支收口验收">

```text
- 全部分支均已由 Merger 串行合入 feat/spec-1-integration
- 在集成支执行单次双轴 code-review（Standards + Spec），发现 2 处小问题 -> 派单个修复子代理统一修复并重跑全量前后端测试全绿
- 将 Draft PR 标记为 Ready for review
- 执行 git worktree remove 清理全部临时子代理工作树，工作区干干净净
```

</ReplayTurn>

<ReplayTurn role="agent" meta="编排完成 · 向人类汇报唯一集成支与总结果">

Spec `#1` 对应任务图已全部落地至唯一集成支 `feat/spec-1-integration`：

- 所有前置与下游波次均已完成合并，集成支单次双轴 `code-review` 发现项已统一修净并通过全量回归；
- Draft PR 已转为 Ready for review，全部临时 Worktree 已清理完毕。你只需审阅这一条集成支 Diff 即可。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

在实际仓库运行 `/implement-spec` 之前，先用下面 3 条命令检查你的本机环境与目标任务图是否满足并发前提：

```bash
# 1. 验证 Git Worktree 能力正常且当前没有遗留的孤立工作树
git worktree list

# 2. 检查目标 Spec 下子工单的原生阻塞图（核实各同波次票无跨文件热点冲突）
gh issue list --repo atengk/mattpocock-learning --state open --json number,title,labels

# 3. 检查 sandbox/ 本地追踪器中 coupon-stacking 的串行依赖链（提示：01->02->03->04 纯串行链也受支持，会逐波推进）
git grep -n "Blocked by:" sandbox/.scratch/coupon-stacking/issues/
```

**自检验收清单（启动 `/implement-spec` 前的三道闸门）**：
- 我的 AI 编程工具支持后台并行子代理与独立 Git Worktree；
- Spec 与 Tickets 已经提前钉死公共接缝（Seam）与共享命名约定；
- 同波次可并行工单之间**不会同时重写同一个路由注册表、索引大文件或共享配置**（否则请拆出前置票或改走逐票 `/implement`）。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **规划期没钉死公共接口或放任两张同波次票狂改同一个总文件**
   - 后果：两个 Worktree 子代理同时往同一个 `routes.ts` / `pom.xml` / 共享状态文件里塞不兼容改动，Merger 子代理疲于解冲突甚至合坏构建。
   - 正解：在 [`/to-spec`](/02-plan-and-slice/to-spec) 钉死接缝，在 [`/to-tickets`](/02-plan-and-slice/to-tickets) 把共享底座拆成唯一前置阻塞票，让并行支路严格落在各自自治模块中（如本仓库的 `sandbox/` 四包自治架构）。
2. **把 `/implement-spec` 当成完全无人值守的 CI 后台循环**
   - 正解：官方文档明确澄清——`/implement-spec` 是**人可随时在终端旁观介入的会话内并发编排器**；如需 100% AFK 无人值守沙箱循环，应依赖外部确定性脚本或专门的沙箱编排器（如 Sandcastle）。
3. **还没第一次合并就尝试开 Draft PR 导致 `gh pr create` 报错**
   - 正解：严格遵守源码 Step 3——空集成支相对 `main` 零提交无法建 PR，必须等第一张工单通过 Merger 合入集成支后再开 Draft PR。
4. **编排中途忘记清理失败或已完成的临时 Worktree**
   - 提醒：若因中断提前退出了编排，记得手动运行 `git worktree list` 与 `git worktree prune` 清理残留工作树，防止分支被锁无法切换。

### 上下游联动

- **上游必备前置**：[`/to-spec`](/02-plan-and-slice/to-spec) + [`/to-tickets`](/02-plan-and-slice/to-tickets)（必须带清晰阻塞边）
- **人控串行替代方案**：[`/implement · 单票受控实现`](/03-build-and-debug/implement)
- **子代理与集成支内部调用的双纪律**：[`tdd · 公共接缝红绿垂直切片`](/03-build-and-debug/tdd) + [04 阶段 `code-review`](/04-review-and-evolve/)
- **收尾交付**：[04 阶段 `pr` 与 `/retro`](/04-review-and-evolve/)
