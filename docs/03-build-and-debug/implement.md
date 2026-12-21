---
title: /implement · 单票受控实现
order: 2
description: 人类掌舵的单票串行实现编排器：支持单会话小需求 Continue 直通与跨会话逐票 /clear 执行，内驱 tdd 与 code-review，严守只提交不自动关票与禁止同目录并发防坑纪律。
---

# `/implement` · 单票受控实现

当你希望**亲自掌控每一张工单的落地节奏**——逐票看 Diff、逐票跑测试、随时叫停微调，或者处理风险较高的核心模块时，`/implement` 就是主干流最稳健的默认交付执行器。它的源码简洁有力，只抓四件事：**读票报题 → 预约定接缝跑 `tdd` → 勤跑类型检查与单测 → 调 `code-review` 并提交到当前分支**。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 主干流串行执行器（Main Flow Executor）· **User-invoked**（`disable-model-invocation: true`） |
| **源码调用关系** | **显式调用谁**：[`tdd`](/03-build-and-debug/tdd)（在预约定接缝上编码）+ [04 阶段 `code-review`](/04-review-and-evolve/)（双轴并行审查）；读取指定工单时软依赖追踪器配置<br>**被谁调用**：无（仅由人类显式触发） |
| **阶段边界守则** | **两条入口，截然不同的切窗动作**：<br>① **单会话小需求直通**：在 [`/grill-with-docs`](/01-align-and-model/grill-with-docs) 结束后**不清空窗口（`Continue`）**，显式输入 `/implement 按刚才对话达成的方案实施`（跳过 Spec 与 Tickets）；<br>② **跨会话多工单推进**：[`/to-tickets`](/02-plan-and-slice/to-tickets) 落盘后**必须 `/clear`**，每张票独占一个全新满血窗口执行 `/implement #<ticket>`；人工验收关票后再 **`/clear`** 推进下一张 |
| **触发指令** | `/implement #<ticket>` · `/implement sandbox/.scratch/coupon-stacking/issues/01-single-threshold-coupon.md` · `/implement 按刚才对话达成的方案实施` |
| **核心产物** | 当前 Git 分支上的干净提交（**绝不自动关闭远程/本地工单，也不私自勾选验收框**，交由人类审阅收尾以推进 Frontier） |
| **上游 `v1.3.2` 源码** | [`skills/engineering/implement/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/implement/SKILL.md) |
| **所属组合剧本** | [剧本 1 · 主干直通](/06-capstone-lab/playbook-01-single-session-main-flow) · [剧本 2 · 逐票受控](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 4 · 架构重构](/06-capstone-lab/playbook-04-legacy-architecture-evolution) · [剧本 5 · 迷雾清图汇入主干](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) · [剧本 6 · 外来分流落地](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) |

---

## 2. 一图看懂流程：单会话直通 vs 逐票清窗，以及两条防坑红线

```mermaid
flowchart TB
    InA["入口 A · 单会话小需求<br/>（同窗 /grill-with-docs 刚收敛且未超聪明区）"] --> StartA["同窗 Continue：/implement 按刚才共识实施"]
    InB["入口 B · 跨会话切片 / 外来分流票<br/>（已带 ready-for-agent 的独立工单）"] --> Clear1["先 /clear 开全新满血窗口"]
    Clear1 --> StartB["输入 /implement #{ticket}（单目录严禁并发跑两张票！）"]

    StartA --> Run
    StartB --> Fetch["1. 从追踪器读取工单全文<br/>开工前先向人类声明工单标题（有歧义则暂停追问）"]
    Fetch --> Run["2. 显式调用 Skill tool: tdd<br/>在预约定公共接缝（Seam）上红→绿垂直切片实现"]
    Run --> Check["3. 高频跑类型检查与单文件测试<br/>收尾跑完整测试套件确认零回归"]
    Check --> Commit["4. 提交至当前分支（先有提交锚点再审，防漏审未提交改动）<br/>※ 绝不自动关票或擅自勾选验收框"]
    Commit --> Review["5. 以开工前基线提交为固定点调用 code-review（双轴并行审查）"]
    Review -- "有阻断发现：修复并补交" --> Check
    Review -- "双轴通过" --> Human["6. 人类审阅 Diff → 手动验收并关闭工单解锁下一波 Frontier"]
    Human --> Next{"还有下一张工单?"}
    Next -- "是" --> Clear1
    Next -- "否" --> End["如需 PR 自动激活 pr；遇波折则清窗前同窗跑 /retro"]
```

---

## 3. 沙盒实战剧本：全新窗口逐票实现 `coupon` 切片 01

下面还原在完成 [`/to-tickets`](/02-plan-and-slice/to-tickets) 并执行 **`/clear`** 之后，如何在干净窗口用 `/implement` 落地第一张前沿切片 `sandbox/.scratch/coupon-stacking/issues/01-single-threshold-coupon.md`——留意 Agent 开工先报题、调用 `tdd` 跑单测再跑全套基线、最后只提交而不私自修改工单状态。

<AgentReplay
  title="/clear 新窗执行 /implement：消费 coupon 切片 01 并受控提交实录"
  skill="/implement"
  badge="sandbox/coupon · 切片 01"
  caption="核心看点：/implement 永远只管当前这一张切片，保持高频单测反馈与全量回归兜底，并把关票与推进下一票的控制权完整留给人类。"
>

<ReplayTurn role="user" meta="全新 /clear 窗口 · Round 1">

/implement sandbox/.scratch/coupon-stacking/issues/01-single-threshold-coupon.md

</ReplayTurn>

<ReplayTurn role="tool" summary="读取本地工单 01-single-threshold-coupon.md 与关联规格 spec.md" meta="读取追踪器并核对前置依赖">

```text
- 工单标题：01: 单张满减券门槛校验与基础计价
- Blocked by：None（位于 Frontier，可立即开工）
- 关联规格：sandbox/.scratch/coupon-stacking/spec.md（唯一预约定公共接缝：CouponPricingSeam）
- 现有测试：CouponPricingSeamTest#slice01ShouldApplySingleCouponWhenThresholdMetAndRejectBelowThreshold
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 声明标题并启动 tdd 循环">

已拉取目标工单：**`01: 单张满减券门槛校验与基础计价`**（无未完成前置阻塞项）。

我将立即调用 `tdd` 技能，严格在已约定的单一公共接缝 **`CouponPricingSeam`** 上落地切片 01：先执行单测确认红灯，再编写满足“无券透出 / 达门槛扣减 / 未达门槛抛出 `THRESHOLD_NOT_MET`”的最小实现，不抢跑切片 02–04 的逻辑。

</ReplayTurn>

<ReplayTurn role="tool" summary="单测先红后绿 → 跑通全量默认基线测试 → 提交并触发双轴 code-review" meta="tdd + 验证 + code-review">

```bash
# 1. 红灯确认（仅跑当前切片单测，秒级反馈）
cd sandbox
mvn test -Plab-tdd -Dtest=CouponPricingSeamTest#slice01ShouldApplySingleCouponWhenThresholdMetAndRejectBelowThreshold
# [ERROR] UnsupportedOperationException: TDD 练手骨架尚未实现...

# 2. 在 DefaultCouponPricingSeam.price 中写入切片 01 最小实现后复跑单测 -> 绿灯！
mvn test -Plab-tdd -Dtest=CouponPricingSeamTest#slice01ShouldApplySingleCouponWhenThresholdMetAndRejectBelowThreshold
# Tests run: 1, Failures: 0, Errors: 0 — BUILD SUCCESS

# 3. 跑默认完整基线套件确认未伤及其他自治包（order / legacy / shared）
mvn test
# Tests run: 26, Failures: 0, Errors: 0 — BUILD SUCCESS

# 4. 提交至当前分支后，相对上一提交点执行 code-review（Standards + Spec 双轴零阻断项）
git commit -m "feat(coupon): 实现单张满减券门槛校验与基础计价切片 01"
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 交付提交并交由人类验收关票">

工单 **`01: 单张满减券门槛校验与基础计价`** 已完成并提交到当前分支：

- **验证结果**：切片 01 单测转绿，默认 `mvn test`（26/26）保持全绿；双轴 `code-review` 核对 `ADR-0002` 与 `CouponPricingSeam` 契约无违规。
- **后续操作交由你决定**：按 `/implement` 纪律我**未自动修改工单状态或勾选验收框**。请审阅本次提交 Diff，确认无误后将切片 01 标记为已完成（解锁 `02`），然后执行 **`/clear`** 开启新窗口继续 `/implement` 切片 `02`。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

亲手体验 `/implement` 要求的“**单测试方法高频快跑 + 末尾全量测试回归**”双节奏命令（无需改动代码，直接先观察精准单测过滤与全量基线）：

```bash
cd sandbox

# 1. 仅运行切片 01 单个测试方法（体验秒级高频反馈，预期精准变红）
mvn test -Plab-tdd -Dtest=CouponPricingSeamTest#slice01ShouldApplySingleCouponWhenThresholdMetAndRejectBelowThreshold

# 2. 运行默认完整基线套件（验证 26/26 全绿）
mvn test
```

如果你想完整动手跑通一次 `/implement` 闭环，可以在本地切一个临时演练分支（`git checkout -b practice/coupon-slice-01`），执行 `/clear` 后输入：

```text
/implement sandbox/.scratch/coupon-stacking/issues/01-single-threshold-coupon.md
```

**验收标准**：
- Agent 动手前主动读取工单并清晰报出标题 `01: 单张满减券门槛校验与基础计价`；
- Agent 显式遵循 `tdd` 纪律仅实现切片 01（没有自作主张把 02–04 一起全写完）；
- Agent 提交代码后**没有私自关闭工单**，且审阅完成后你可以用 `git checkout main` 干净切回主分支。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **在同一个本地工作区里同时开 2 个终端并发跑 `/implement`**
   - 真实社区惨案：两个会话共享同一份 `.git/index` 与 `HEAD`，极易发生 `git commit --amend` 覆盖别票提交、`git stash` 串台、甚至把另一张票写到一半的半成品混进当前 Commit。
   - 正解：单个工作目录严格串行一票一清窗；想同时并发推多张互不阻塞的工单，请改用具备多 Worktree 物理隔离的 [`/implement-spec`](/03-build-and-debug/implement-spec)。
2. **在提交之前就跑 `code-review`，结果审查器报告“Diff 为空”或漏审未提交代码（官方公开摩擦点）**
   - 原因：`code-review` 源码只审 `git diff <fixed-point>...HEAD`（已提交历史），**不看未提交的工作区改动**。
   - 正解：先将改动提交到当前分支，再以开工前的 Commit SHA 为固定点跑 `code-review`；若评审出问题，修完补充提交即可。
3. **单会话直通时只敲了 `/implement` 三个字，忘了点明“按刚才共识实施”**
   - 症状：模型看到 `implement/SKILL.md` 第一行写着 spec/tickets，于是放着眼前聊好的方案不看，开始满仓库乱翻工单文件。
   - 正解：同窗直通时补上半句说明：`/implement 按刚才对话达成的方案实施`。
4. **期待 `/implement` 自动帮你关 GitHub Issue 并自动接着写下一张票**
   - 正解：不自动关票是刻意设计的人类验收闸门；若想让总控自动调度整张任务图并在结尾批量收尾，请使用 [`/implement-spec`](/03-build-and-debug/implement-spec)。

### 上下游联动

- **上游两条入口**：[`/grill-with-docs`](/01-align-and-model/grill-with-docs)（单会话直通）或 [`/to-tickets`](/02-plan-and-slice/to-tickets) / [`/triage`](/02-plan-and-slice/triage)（跨会话清窗接棒）
- **内部显式驱动的双纪律**：[`tdd · 公共接缝红绿垂直切片`](/03-build-and-debug/tdd) + [04 阶段 `code-review`](/04-review-and-evolve/)
- **整图并发升级版**：[`/implement-spec · 任务图并发 Worktree 编排`](/03-build-and-debug/implement-spec)
- **交付收尾**：[04 阶段 `pr` 与 `/retro`](/04-review-and-evolve/)
