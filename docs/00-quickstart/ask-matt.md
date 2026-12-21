---
title: /ask-matt · 全局路由与阶段边界心智
order: 4
description: 掌握 mattpocock/skills v1.3.2 最核心的工程拓扑（1 主干 + 3 匝道 + 1 周期养护 + 底层双词表）、~150k 聪明区标尺与阶段边界 5 选 1 决策树。
---

# `/ask-matt` · 全局路由与阶段边界心智

面对 27 个正式技能，**你根本不需要死记硬背每个斜杠命令**。`/ask-matt` 既是你在真实项目中随时发问的“总路由器”，也浓缩了 Matt Pocock 整套 `v1.3.2` 工程方法论最核心的两个心智：**非线性的多入口拓扑**，以及**阶段边界的上下文卫生纪律**。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 顶层总路由器（Meta Router）· **User-invoked**（`disable-model-invocation: true`，**只指路与裁决切窗策略，永不替你直接执行业务流程**） |
| **源码调用关系** | **显式调用谁**：无（遵守架构铁律：任何技能不得调用 User-invoked 技能；但在给出建议前会先读取目标技能的 `SKILL.md` 核验细节）<br>**被谁调用**：无，仅由人类按需主动呼叫 |
| **阶段边界守则** | 路由咨询本身极轻；拿到推荐路径后，若当前窗口已有大量无关探讨，先 `/clear` 再启动它推荐的技能；若本窗刚完成前期讨论且仍在聪明区内，则按其判断 `Continue` |
| **触发指令** | `/ask-matt <描述你当前手头的问题、代码库状态与目标>` |
| **核心产物** | 精准的技能组合路径 + 阶段边界操作建议（`Continue` / `/clear` / `/handoff` / `Subagent` / `/compact`） |
| **上游 `v1.3.2` 源码** | [`ask-matt/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/ask-matt/SKILL.md) · [`ask-matt/PHASE-BOUNDARIES.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/ask-matt/PHASE-BOUNDARIES.md) |
| **所属组合剧本** | [06 · 真实项目多技能实战剧本（6 套剧本的入口分流器）](/06-capstone-lab/) |

---

## 2. 一图看懂全局拓扑与阶段边界

### 2.1 官方拓扑：1 主干 + 3 匝道 + 1 周期养护 + 底层双词表

官方在 `docs/engineering/ask-matt.md` 里直言为什么拒绝给出一张“从 1 到 27 的静态线性顺序表”——因为真正决定路径的是**三个架构分支**：

1. **有没有代码仓库？**（无仓库纯构思用 `/grill-me`，在仓库内一律用 `/grill-with-docs`）
2. **靠聊天能不能拍板？**（聊不清交互或状态机时，用 `/handoff` 绕道 `prototype` 再带回结论）
3. **编码是否跨越多个上下文窗口（超出 ~150k Smart Zone）？**（单会话能做完就跳过 Spec 和 Tickets，直接同窗 `Continue` 进 `/implement`；跨会话才同窗走 `/to-spec → /to-tickets`，然后 `/clear` 逐票或并发执行）

<VpImage
  src="/diagrams/01-official-workflow-topology.png"
  alt="mattpocock/skills v1.3.2 官方全景拓扑：1 主干 + 3 匝道 + 1 周期养护 + 底层双词表"
  caption="图 1：官方全景拓扑。左侧主干流按聪明区分岔；中层 3 条汇入匝道与 1 条周期养护各自在精确节点汇入主干；底层双词汇层与独立工具按需托底。"
/>

### 2.2 聪明区（~150k tokens）与阶段边界 5 选 1 决策树

前沿大模型在 **约 150k tokens 以内（Smart Zone，聪明区）** 推理最敏锐；一旦塞爆进入退化区，就会遗忘早期约定、编造“自信的错误”。

但比“上下文别太满”更重要的是**什么时候做切窗决策**与**按什么顺序选**：

- **只在阶段边界做决策**（当你心想“好，这块搞定了”的那一刻）；**阶段中途绝不 `/compact`**，中途只做两件事——继续推进，或把独立子任务拆给 Subagent。
- **到达边界时，严格从 1 到 5 依次发问，第一个“是”胜出**：

<VpImage
  src="/diagrams/03-phase-boundaries-smart-zone.png"
  alt="阶段边界 5 选 1 决策树与聪明区标尺"
  caption="图 2：聪明区标尺与阶段边界 5 选 1 决策树。规划三步（grill-with-docs → to-spec → to-tickets）同窗不断窗，实施期逐票 /clear，/compact 是最后兜底项。"
/>

#### 一手源 vs 二手源的经济学（为什么必须先排除 `Continue`）

除 **Continue** 之外，其余压缩或交接手段本质上都会把**一手源（Primary Source，完整推演过程）**降格为**有损二手源（Secondary Source，提炼摘要）**：

| 决策顺位 | 动作 | 信源性质 | 适用黄金场景 | 误用风险 |
| :---: | :--- | :---: | :--- | :--- |
| **1** | **Continue** | 一手源（零失真） | `grill-with-docs → to-spec → to-tickets` 同窗规划；单会话小活直接 `→ /implement`；排障后同窗 `/retro` | 超过 ~150k 聪明区硬撑导致推理退化 |
| **2** | **`/clear`** | 全新满血窗口 | 规划落盘后开始每张 `/implement`；两张工单之间；独立 `code-review` 避确认偏见 | 清掉尚未落盘的“Why”决策（单向不可逆） |
| **3** | **`/handoff`** | 便携二手源 | **仅限 4 种跨界场景**：① 换 Harness（如 Claude → Codex）；② 换目录跑 `prototype` / `/teach`；③ 发给同事；④ 中途分叉支线 | 不跨界却滥用 `/handoff` 平白引入摘要损耗 |
| **4** | **Subagent** | 独立隔离窗口 | 完全 AFK 的窄任务：`research` 后台查资料、`code-review` 双轴评审、`/implement-spec` 并发 Worktree | 把需要人类高频拍板的需求拷打丢给后台子代理 |
| **5** | **`/compact`** | 有损二手源（兜底） | 前 4 项皆否（同工具、同目录、上下文仍强相关但已逼近聪明区上限）；务必附带定向指令 | 把 `/compact` 当逢步必按的第一反应，诱发自信的错误 |

---

## 3. 沙盒实战剧本：两条高频情境的精准路由

以下演示在 `sandbox/` 电商靶场开发中，遇到两种截然不同的工程起点时，`/ask-matt` 如何同时给出**路径建议**与**阶段边界指令**。

<AgentReplay
  title="情境 A（跨会话新需求）与情境 B（高并发故障）的精准路由实录"
  skill="/ask-matt"
  badge="sandbox/coupon & sandbox/buggy"
  caption="注意观察：/ask-matt 从不把所有需求都塞进同一条大流水线，而是按“会话容量”和“问题起点”精确分流。"
>

<ReplayTurn role="user" meta="情境 A · 新需求路由">

/ask-matt 我要在 sandbox/coupon 里补齐 4 条优惠券叠加计价规则（单券门槛、归属有效期、1 平台+1 店铺叠加、零元兜底），还要带 4 组独立 TDD 测试和参考答案。现在还没聊清楚异常码设计，而且感觉一个窗口写不完，该怎么走？

</ReplayTurn>

<ReplayTurn role="agent" meta="情境 A · 主干多会话路径">

这是一个**仓库内的多会话新需求**，且核心边界尚未对齐，走**主干流（跨会话分岔）**：

1. **当前窗口（保持不断窗，直到拆完票）**：
   - 先跑 `/grill-with-docs` 拷打异常分类、有效时间窗闭区间与叠加边界，同步把术语写入 `sandbox/GLOSSARY.md`；
   - 达成共识后**不清空窗口（Continue）**，直接跑 `/to-spec` 综合规格并前置钉死唯一测试接缝 `CouponPricingSeam`；
   - 继续**同窗 Continue** 跑 `/to-tickets` 拆出 4 个垂直切片单文件工单（写入 `sandbox/.scratch/coupon-stacking/issues/`）。
2. **到达规划 → 实施边界**：执行 **`/clear`**，丢弃规划讨论过程。
3. **实施期**：每张切片开一个干净窗口跑 `/implement`（或全部用 `/implement-spec` 多 Worktree 并发推图），内部自动驱动 `tdd` 与 `code-review`。
4. **收尾**：如需提 PR 自动触发 `pr`，遇到波折则在清窗前同窗跑 `/retro`。

> **避坑提醒**：你的切片工单由 `/to-tickets` 产出，天生已就绪，**千万不要拿去跑 `/triage`**。

</ReplayTurn>

<ReplayTurn role="system" label="切换情境：排查线上/压测缺陷" meta="On-ramp 匝道分流">

现在假设场景换成了 `sandbox/buggy` 里的 16 线程并发超核销故障。

</ReplayTurn>

<ReplayTurn role="user" meta="情境 B · 疑难故障路由">

/ask-matt 我们优惠券核销在高并发压测下偶发一张券被扣了多次，但我还没定位到根因，也不确定是不是锁粒度问题。应该先跑 /grill-with-docs 还是直接改代码？

</ReplayTurn>

<ReplayTurn role="agent" meta="情境 B · 故障匝道（On-ramp 3）">

都不要。这是一个**未定位根因的并发缺陷**，应直接切入**匝道 3：`diagnosing-bugs`**（Model-invoked，你直接描述现象或输入 `/diagnosing-bugs` 即可）：

1. **Phase 1 硬门禁**：它会在你读业务代码猜原因之前，先强制构造一条秒级必红的并发复现命令（例如 `mvn test -Plab-bug` + `CyclicBarrier` 16 线程屏障）；
2. **Phase 2–5**：最小化复现 → 给出 3–5 个排序假设 → `[DEBUG-xxxx]` 单变量探针证伪 → 落锁修复与回归测试；
3. **Phase 6 之后（同窗不 `/clear`）**：趁着排查全过程仍在窗口里，立刻跑 **`/retro`**，把并发防线沉淀到规范或检查中；只有当 Phase 5 暴露出代码缺乏可测接缝时，才由你另起 `/improve-codebase-architecture`。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收：4 道路由与阶段边界肌肉记忆自测

别只看图——试着在心里先给下面 4 个真实瞬间做决定，再点开对照官方 `v1.3.2` 标准答案：

<details>
<summary><strong>自测题 1：</strong>你在当前窗口刚用 <code>/grill-with-docs</code> 敲定了一个 50 行代码的小改动，窗口只用了 35k tokens。下一步该怎么做？</summary>

- **标准答案**：**直接同窗 `Continue` 到 `/implement`**，并声明“按刚才达成的共识实施”，**跳过 `/to-spec` 和 `/to-tickets`**。
- **依据**：单会话聪明区（~150k）绰绰有余且下一阶段需要原始推演一手源，强写 Spec 反而增加二手摘要漂移成本。

</details>

<details>
<summary><strong>自测题 2：</strong>你在做需求拷打时，对订单 7 状态机 + 撤单释券的边界怎么聊都感觉纸上谈兵，想写个单 HTML 原型点一点。怎么切过去最干净？</summary>

- **标准答案**：用 **`/handoff`** 生成交接文件 → 到独立目录开新会话跑 **`prototype`** → 验证完再 `/handoff` 带回结论引用到原主线线程。
- **依据**：这命中了 `/handoff` 仅有的 4 种窄场景之一（**换目录/换工作区**）。

</details>

<details>
<summary><strong>自测题 3：</strong>一个绿地大项目需要跨 3 天探索 10 多个未知技术决策（远超单会话容量），应该用 <code>/to-tickets</code> 还是 <code>/wayfinder</code>？</summary>

- **标准答案**：先用 **`/wayfinder`** 建图并产出**决策票**（Decision Tickets）逐票消雾；清空地图后再执行 **`/to-spec #<map>`** 坍缩成规格并汇入主干流。
- **依据**：`/wayfinder` 产出的是“决策”而非代码切片，严禁打 `ready-for-agent` 或直接写业务代码。

</details>

<details>
<summary><strong>自测题 4：</strong>刚用 <code>/to-tickets</code> 在当前窗口拆完 6 张切片工单，窗口已用到 90k tokens，准备开始写第 1 张工单。选 <code>/compact</code> 还是 <code>/clear</code>？</summary>

- **标准答案**：**直接 `/clear`**，然后在新窗口里执行 `/implement #<ticket-1>`。
- **依据**：工单与前置 Seam 均已落盘在追踪器中，规划期的往返拉扯对编码第 1 张票已完全无关；`/clear` 零损耗归还完整 150k 聪明区，绝不要在这里惯性按 `/compact`。

</details>

---

## 5. 避坑清单与上下游联动

### 必须破除的 4 大高频误区

1. **误区：把 27 个技能当成从头跑到尾的单线大瀑布**
   - 正解：主干流之外，`/triage`、`diagnosing-bugs`、`/wayfinder` 是独立汇入匝道；`/improve-codebase-architecture` 是周期养护；`domain-modeling` 与 `codebase-design` 是底层双词表。
2. **误区：在 `/grill-with-docs` 结束后就顺手 `/clear` 再跑 `/to-spec`**
   - 正解：绝不可在规划三步中途清窗！`GLOSSARY.md` 只存术语，大量细节决策仍在当前对话中，必须同窗连跑 `grill-with-docs → to-spec → to-tickets`。
3. **误区：把 `/handoff` 当成“高级版 `/compact`”到处用**
   - 正解：同工具同目录根本不需要 `/handoff`；它买的是**跨界便携性**而非压缩质量。
4. **误区：修完 Bug 后等待 `diagnosing-bugs` 自动转入架构重构**
   - 正解：上游 `v1.3.1` 已正式移除该自动交接（因为 Model-invoked 技能严禁调用 User-invoked 技能）；现行标准动作是修完同窗跑 `/retro`。

### 上下游联动

- **上一篇**：[/setup-matt-pocock-skills · 仓库初始化](/00-quickstart/setup-matt-pocock-skills)
- **下一篇**：[27 技能全景导图与统一术语速查](/00-quickstart/skills-map-and-glossary)
- **进阶入口**：直接按你的任务场景进入 [06 · 真实项目多技能实战剧本](/06-capstone-lab/)
