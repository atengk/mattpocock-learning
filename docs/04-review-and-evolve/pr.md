---
title: pr · 视觉摘要与单/双向门风险评估
order: 5
description: Model-invoked PR 正文高信噪比格式规范：零客套最小视觉 Summary（7 种载体精准选型）、Before/After S/A 级实证与单向门/双向门可逆性风险评估。
---

# `pr` · 视觉摘要与单/双向门风险评估

写 Pull Request 最折磨审稿人的写法，莫过于一段 500 字的 AI 腔散文开场白加上一句毫无信息量的“风险低，本地已自测”。`pr` 技能（致谢 Dex Horthy / Humanlayer `show-me` 灵感）把 PR 正文彻底压缩成审稿人真正关心的三件事：**一眼看懂改了啥（Summary）**、**凭啥证明它能跑（Evidence）**、以及**合进去万一出事能不能退回来（Merge Danger）**。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 纯输出格式规范（PR Body Spec）· **Model-invoked**（无前导 `/`；撰写或润色 PR 描述时由模型自主激活，**绝不替你执行 `git push` 或 `gh pr create`**） |
| **源码调用关系** | **显式调用谁**：无（被动消费 `GLOSSARY.md` 统一领域术语）<br>**被谁调用**：无（模型在用户要求写 PR 正文时自动触发，也常在 `/implement` 或 `/implement-spec` 收尾提 PR 时自然衔接） |
| **阶段边界守则** | 紧接实现与双轴评审后的交付收尾动作，在当前窗口 **`Continue`** 生成正文即可；PR 提交完毕后，若本轮研发有踩坑摩擦，趁清窗前同窗运行 [`/retro`](/04-review-and-evolve/retro) |
| **触发指令** | 无需刻意记斜杠，直接说“帮我按 `pr` 规范生成这份分支的 PR 正文” |
| **核心产物** | 严格遵循 `## Summary` / `## Evidence` / `## Merge Danger` 三段结构的高信噪比 Markdown PR 正文 |
| **上游 `v1.3.2` 源码** | [`skills/engineering/pr/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/pr/SKILL.md) |
| **所属组合剧本** | [剧本 1 · 主干直通](/06-capstone-lab/playbook-01-single-session-main-flow) · [剧本 2 · 跨会话主干](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 4 · 架构重构](/06-capstone-lab/playbook-04-legacy-architecture-evolution) · [剧本 6 · 外来分流](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) |

---

## 2. 一图看懂结构：最小视觉选型 + 证据分级 + 单/双向门定级

```mermaid
flowchart TB
    Start["准备撰写 PR 正文<br/>※ 跳过所有开场客套，严格使用 GLOSSARY.md 领域语言"] --> S1["1. ## Summary · 面向评审者的最小视觉变更故事（绝不全堆砌）<br/>• 逻辑/算法 → 精简伪代码<br/>• 运行时控制流 → 调用树（Call Tree）<br/>• 前端结构 → 组件树（含状态与模块归属）<br/>• 宽重构/目录变动 → 浅文件树<br/>• 多方交互 → Mermaid 时序/流程图<br/>• 局部变动 → 匹配形状的 diff（组件/目录/调用/控制流）<br/>• 全新核心块 → 精简可复制目标代码"]

    S1 --> S2["2. ## Evidence · Before / After 硬实证<br/>• S 级（视觉改动）：改前 vs 改后实景截图<br/>• A 级（后端/逻辑）：红→绿测试输出、终端命令与精确用例伪代码"]

    S2 --> S3["3. ## Merge Danger · 可逆性门 + 爆炸半径<br/>• Door：双向门 Two-way（低成本随时回滚）vs 单向门 One-way（不可逆/高回滚成本）<br/>• Blast Radius：一词定性范围 + 列出潜在波及面（消费方/布局/兼容性）"]
```

### 为什么上游用“视觉变更故事 + 硬证据 + 门类定级”取代冗长复选框？

传统 PR 模板常贴满 10 条形式主义的 `[x] 我已自测 / [x] 我已检查日志`，审稿人根本不会信。上游 `pr/SKILL.md` 刻意把整篇 PR 压缩成**一条面向评审者的最小视觉变更故事（Summary）** + **可复现的 Before/After 硬实证（Evidence）** + **聚焦回滚成本的门类评估（Merge Danger）**，让评审者用最短时间完成高价值的人工把关。

### 一表速查：单向门（One-way Door）vs 双向门（Two-way Door）

| 门类 | 核心判据（源自 `GLOSSARY.md` 与 `pr/SKILL.md`） | 后端与全站真实示例 | 审稿人关注重点 |
| :--- | :--- | :--- | :--- |
| **双向门（Two-way Door）** | **回滚成本极低**：一个 `git revert` 或开关切换即可干净退回原状，无持久状态破坏 | 收敛 `sandbox/legacy/` 五层浅模块为深模块且保留旧 13 参薄桥；文档页更新；纯内存算法修复 | 测试安全网与行为等价性 |
| **单向门（One-way Door）** | **不可逆或高回滚成本**：一旦合入发布，退回会造成数据丢失、外部契约破坏或大面积迁移返工 | 删除线上数据库旧列；更改对外公开 REST/事件协议字段语义；不可逆存量数据清洗迁移 | 灰度方案、双写过渡（Expand–Contract）与回退预案 |

---

## 3. 沙盒实战剧本：为 `sandbox/legacy` 深模块重构产出高信噪比 PR 正文

下面演示完成 `sandbox/legacy` 候选 1 + 候选 2 深模块重构后，如何用 `pr` 技能跳过一切客套，产出让审稿人 30 秒即可放心拍板合并的 PR 正文（使用文件树 `diff` + 调用树 `diff` + Before/After 测试实证 + 双向门评估）。

<AgentReplay
  title="sandbox/legacy 深模块收敛 PR 正文生成实录"
  skill="pr"
  badge="sandbox/legacy · PR 正文规范"
  caption="核心看点：零开场白废话；仅挑最能说明结构坍缩的“文件树 diff + 调用链 diff”，Evidence 明确贴出删除 4 层浅类前后的实跑结果，Merge Danger 精准给到双向门定级。"
>

<ReplayTurn role="user" meta="Round 1">

我已经把 `sandbox/legacy` 五层浅模块收敛为单一深模块并删掉了 4 个中间包装类，帮我按 `pr` 规范写一段 PR 正文。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 直接输出符合 pr/SKILL.md 的三段式正文">

````markdown
## Summary

将 `sandbox/legacy/` 结账五层透传浅模块收敛至单一深模块 `LegacyCheckoutFacade`，删除 4 个零杠杆中间包装类，并新增强类型窄接口 `checkout(CheckoutCommand)`（保留原 13 参数 `checkoutOrder(...)` 作为薄委托桥以兼容既有调用方）。

```diff
 sandbox/src/main/java/io/github/atengk/mattpocock/sandbox/legacy/
 ├── LegacyCheckoutFacade.java        # 收口校验、计价、运费、零元兜底与原子状态跃迁
 ├── LegacyCheckoutReceipt.java       # 不可变结账回执快照（不变）
-├── LegacyCheckoutManager.java       # 删除：薄转发 + 拆解弱类型 Map
-├── LegacyDiscountHelper.java        # 删除：散落计价静态工具
-├── LegacyOrderValidator.java        # 删除：与外层重复的空值校验
-└── LegacyCheckoutRepository.java    # 删除：单实现伪接缝 + 泄露可变 Map
```

```diff
 checkoutOrder(13 params)
-  pack HashMap<String, Object>
-  LegacyCheckoutManager.executeCheckout
-    LegacyOrderValidator.validateCheckoutContext
-    LegacyDiscountHelper.resolvePlatformDiscount / resolveStoreDiscount / capDiscountAtOriginal / resolveShippingFee
-    LegacyCheckoutRepository.saveRaw
+  delegate -> checkout(CheckoutCommand)
+    validateOnce + calculateEffectiveDiscount + calculateShippingFee
+    receipts.put(checkoutId, immutableReceipt)
```

## Evidence

- **Before:** 5 个浅模块文件相互透传弱类型 `Map<String, Object>`；在 `sandbox/` 运行 `mvn clean test` 通过 26/26（含 `LegacyCheckoutFacadeTest` 5 项行为锁定测试）。
- **After:** 物理删除上述 4 个中间浅包装类并收口实现后，原 `LegacyCheckoutFacadeTest` **零修改**复跑 `mvn clean test`：
  - `LegacyCheckoutFacadeTest`：`Tests run: 5, Failures: 0, Errors: 0`（双券叠加、运费规则、零元兜底、门槛/归属拒绝、支付前撤单与支付态互斥全绿）
  - 靶场默认基线：`Tests run: 26, Failures: 0, Errors: 0 — BUILD SUCCESS`

## Merge Danger

**Door:** two-way

保留了原有 13 参数 `checkoutOrder(...)` 与全部公共查询/跃迁方法签名，且 `legacy` 包按 `ADR-0002` 与其他业务包完全隔离无持久库表变更；如出现任何回归，单次 `git revert` 即可零代价还原。

**Blast Radius:** isolated

仅局限于 `sandbox/legacy/` 自治实验包内部；外部调用方若曾直接引用被删除的 4 个内部辅助类会触发编译期显式报错（推荐统一经由 `LegacyCheckoutFacade` 公共接缝访问），不影响 `order/`、`coupon/`、`buggy/` 与文档站构建。
````

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

任选你仓库里最近一次已提交的改动（或直接拿本仓库最近一次提交 `git diff HEAD~1...HEAD`），在 AI 工具里测试触发 `pr` 规范：

```text
请按 pr 技能规范，基于 git diff HEAD~1...HEAD 为这次改动生成一份简洁的 PR 正文。
```

**面向评审者的 30 秒人工核查清单（审 PR 必查 4 问）**：
- **变更故事是否一目了然**：`## Summary` 第一行直入主题、无开场废话，用最精简的 1–2 种视觉载体讲清“为什么改、结构怎么变”；
- **实证是否货真价实**：`## Evidence` 给出真实 Before / After 截屏（S 级）或真实命令与红→绿测试计数（A 级），不是空口承诺；
- **门类定级与爆炸半径是否诚实**：`## Merge Danger` 同时明确写清 **`Door: one-way` 或 `two-way`** 与一词定性的 **`Blast Radius`**，单向门是否附带回退或 Expand–Contract 预案；
- **边界守卫**：Agent **没有**擅自替你执行 `git push` 或 `gh pr create`。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **只写“风险低 / 风险高”，不给出单向门 / 双向门可逆性判断**
   - 原因：审稿人真正需要知道的是“回滚有多贵”，而不是作者主观觉得“应该稳了”。
   - 正解：按 `GLOSSARY.md` 强制使用 `one-way` / `two-way` 显式定性回滚代价。
2. **在 `## Summary` 里把伪代码、文件树、调用树、Mermaid、完整代码 7 种载体全堆一遍**
   - 正解：`pr/SKILL.md` 明确提示“You may use one of these, you may use several, it is unlikely you will use all of them”——选**最小的视图**讲清重点，绝不淹没审稿人。
3. **在 `## Evidence` 里敷衍写“本地自测通过”或造假测试输出**
   - 正解：视觉改动贴前后截屏（S 级），后端改动贴真实跑过的红→绿命令与精确结果（A 级）。
4. **误以为调用 `pr` 技能会自动把分支推送到远端并打开 GitHub PR**
   - 正解：`pr` 只管产出高质量 PR 正文文案；Git 推送与创建 PR 仍严格遵循人类显式授权。

### 上下游联动

- **前置质量把关**：[`code-review · 双轴并行代码评审`](/04-review-and-evolve/code-review)
- **前置交付执行**：[`/implement`](/03-build-and-debug/implement) 与 [`/implement-spec`](/03-build-and-debug/implement-spec)
- **提完 PR 后的收尾复盘（清窗前同窗）**：[`/retro · 会话复盘与环境复利进化`](/04-review-and-evolve/retro)
