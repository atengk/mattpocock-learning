---
title: /handoff · 跨界便携交接文档
order: 2
description: 精准还原 /handoff 在阶段边界 5 选 1 决策树中的真实落位：仅限 4 类极窄跨界迁移场景（换 Harness、换目录、转同事、中途分叉），落盘 OS 临时目录、零复制指针引用与 Suggested skills。
---

# `/handoff` · 跨界便携交接文档

早期社区曾把 `/handoff` 过度神化为“比 `/compact` 更好用的万能换窗神器”。但在上游 `v1.3.2` [`PHASE-BOUNDARIES.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/ask-matt/PHASE-BOUNDARIES.md) 与官方指南里，Matt Pocock 专门替它“祛魅”：**`/handoff` 买的是跨界便携性（Portability），不是更高的压缩质量——在同工具、同目录的常规开发里，你几乎根本不需要它。**

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 阶段边界跨界迁移工具（Standalone Phase-Boundary Tool）· **User-invoked**（`disable-model-invocation: true`） |
| **源码调用关系** | **显式调用谁**：无（但在交接稿内强制撰写 **`Suggested skills`** 一节，点名下任新会话 Agent 应通过 Skill tool 加载哪些技能）<br>**被谁调用**：无（仅由人类在命中 4 类跨界情境时手动输入触发） |
| **阶段边界守则** | 位列 5 选 1 决策树第 3 顺位（`Continue → /clear → /handoff → Subagent → /compact`）：<br>• **先排除 `Continue`**（同窗且仍在 ~150k 聪明区，唯一零失真一手源）；<br>• **再排除 `/clear`**（决策已归档至 Spec/Tickets，直接清空最廉价）；<br>• **仅当命中以下 4 类跨界迁移之一才用 `/handoff`**：① 换 Harness；② 换目录/仓库（典型：去独立目录跑 `prototype` 或 `/teach`）；③ 发给同事接力；④ 阶段中途分叉一个支线任务不打断主线 |
| **触发指令** | `/handoff` 或定向说明下一会话目标：`/handoff 去独立目录用 prototype 验证订单撤单释券状态机` |
| **核心产物** | 写入操作系统临时目录（`$TMPDIR` / `/tmp` / Windows `%TEMP%`）的便携 Markdown 交接文件（**绝不写入当前代码工作区**） |
| **上游 `v1.3.2` 源码** | [`skills/productivity/handoff/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/productivity/handoff/SKILL.md) · [`ask-matt/PHASE-BOUNDARIES.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/ask-matt/PHASE-BOUNDARIES.md) |
| **所属组合剧本** | [剧本 2 · 跨会话流（绕道 `prototype`）](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 6 · 跨仓 `/teach` 与立项交接](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) |

---

## 2. 一图看懂流程：先过 5 选 1 闸门，再守 4 条写入铁律

```mermaid
flowchart TB
    Boundary["到达阶段边界（心想“好，这块搞定了”）"] --> Q1{"1. 同窗 Continue 行吗?<br/>（需一手推演 + 聪明区 ~150k 有余量）"}
    Q1 -- "是（首选！）" --> Cont["直接 Continue：零失真一手源"]
    Q1 -- "否" --> Q2{"2. 决策已归档，当前上下文无关?"}
    Q2 -- "是（次选！）" --> Clear["直接 /clear：最廉价满血归零"]
    Q2 -- "否" --> Q3{"3. 是否命中 4 类跨界迁移之一?<br/>① 换 Harness（如 Claude ↔ Codex）<br/>② 换目录/仓库（如 prototype / /teach）<br/>③ 转交人类同事  ④ 中途分叉支线"}

    Q3 -- "否（同工具同目录仍强相关）" --> SubOrComp["先判 4. 能否 AFK 拆 Subagent；<br/>再兜底 5. 定向 /compact"]
    Q3 -- "是（精准命中！）" --> Run["输入 /handoff {下一会话焦点}"]

    Run --> Rules["按源码 4 条铁律落盘交接稿：<br/>1. 存 OS 临时目录（$TMPDIR / %TEMP%），绝不污染工作区<br/>2. 必含 Suggested skills 节，点名下任 Agent 需调的技能<br/>3. 零复制已有产物：Spec/ADR/Issue/Commit 一律只写路径或 URL 指针<br/>4. 全程敏感信息脱敏（API Key / 密码 / 个人隐私）"]
```

---

## 3. 沙盒实战剧本：拷打中途跨目录绕道 `prototype` 的标准往返交接

下面还原在主仓库跑 [`/grill-with-docs`](/01-align-and-model/grill-with-docs) 讨论 `sandbox/order` 与 `sandbox/coupon` 联动规则时，突然撞上“聊不清的撤单释券 + 零元兜底组合边界（Ungrillable）”——由于决定去仓库外独立目录跑 [`prototype`](/01-align-and-model/prototype) 避免污染主仓，精准命中第 2 类跨界场景（**换目录**），用 `/handoff` 生成便携交接稿。

<AgentReplay
  title="精准命中换目录跨界：/handoff 绕道独立目录跑 prototype 实录"
  skill="/handoff"
  badge="跨目录迁移 · OS 临时目录"
  caption="核心看点：交接稿绝不把 GLOSSARY.md 和 ADR 正文粘贴一遍，而是全部用权威路径/URL 指针引用，并精准写明下任 Agent 该加载的 Suggested skills。"
>

<ReplayTurn role="user" meta="主仓 /grill-with-docs 会话中途 · 发现聊不清状态机">

/handoff 下一个会话我会切换到仓库外的临时目录做逻辑原型，专门验证履约订单 7 状态机叠加平台券/店铺券后的支付前撤单释券与零元兜底边界，验完再把结论带回当前主线。

</ReplayTurn>

<ReplayTurn role="tool" summary="写出交接稿至系统临时目录（不触碰项目工作区），仅以路径与 URL 引用既有词汇表与 ADR" meta="OS Temp Directory · Zero Duplication">

````markdown
# 交接稿：验证履约订单 7 状态机与优惠券叠加逻辑边界

- **下一会话目标**：在独立临时目录构建单文件离线 HTML 逻辑原型，亲手验证状态跃迁与叠券边界是否符合业务直觉，验证后将结论与 `prototype/<name>` 分支指针带回原 `/grill-with-docs` 线程。
- **权威引用指针（不复制正文）**：
  - 靶场业务词汇表：`sandbox/GLOSSARY.md`（履约订单 7 态、支付前撤单、支付后全额退款、用户券实例、优惠叠加规则、零元兜底）
  - 既有架构约束：`sandbox/docs/adr/0001-order-fulfillment-deep-module-and-dual-adapter.md`、`docs/adr/0002-sandbox-isolation-and-scratch-convention.md`
  - 现有订单状态源码基线：`sandbox/src/main/java/io/github/atengk/mattpocock/sandbox/order/OrderStatus.java`
- **当前已敲定共识（尚未落盘）**：
  1. 正向状态流：`CREATED → PAID → ALLOCATED → SHIPPED → COMPLETED`，禁止越级跳步；
  2. 仅 `CREATED` 态允许支付前撤单（`CANCELLED`）并自动释放 `LOCKED` 券回 `AVAILABLE`；已支付态只能走全额退款（`REFUNDED`）。
- **待原型重点证伪的 4 个场景**：
  1. 正常 1 平台券 + 1 店铺券叠加完整履约；
  2. 支付前撤单释券 vs 支付后误点撤单拦截；
  3. 叠第 2 张同类型券 / 使用他人券 / 未支付发货的越级拦截；
  4. 小额订单（¥25.00）用大面额券（¥50.00）触发零元兜底（总优惠截顶 ¥25.00、实付 ¥0.00）。
- **脱敏检查**：无凭据、无个人隐私。

## Suggested skills

下一会话启动后，请立即通过 Skill tool 加载：
1. **`prototype`**（严格走 `LOGIC.md` 逻辑分支：零框架单文件 HTML + 零 DOM 耦合纯状态机模块 + 4 组 Tab 引导场景 + 自由操作区）。
2. 验证收口带回主仓时，由人类执行 `/handoff` 将验证结论与归档分支指针传回主线窗口。
````

</ReplayTurn>

<ReplayTurn role="agent" meta="交付系统临时目录路径">

交接稿已写入系统临时目录（例如 `$TMPDIR/handoff-order-coupon-prototype.md` 或 Windows `%TEMP%\handoff-order-coupon-prototype.md`），**当前项目工作区零新增文件**。

你现在可以在独立目录开启新会话，直接让新 Agent 读取该临时文件路径即可无缝接力；本主线窗口保持不动，等你验证带回结论后继续推进。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

做一道 30 秒的肌肉记忆快检，彻底分清什么时候该按 `/handoff`，什么时候绝不该按：

<details>
<summary><strong>4 场景快速判断：</strong>下面 4 个开发瞬间，哪<strong>两</strong>个真正该用 <code>/handoff</code>，另外两个该用什么？</summary>

1. **在当前仓库刚用 <code>/grill-with-docs</code> 聊完规格、窗口才用 40k tokens，准备接着跑 <code>/to-spec</code>**
   - 动作：**直接 `Continue`**（绝不用 `/handoff`，更不能 `/clear`）。
2. **用 <code>/to-tickets</code> 拆完 4 张切片工单落盘，准备开始写切片 01**
   - 动作：**直接 `/clear`**（工单已落盘，规划对话已无关，零成本满血开新窗，绝不用 `/handoff`）。
3. **在 Claude Code 里拷打到一半配额用尽，想切去 Codex 继续同一项重构分析**
   - 动作：**精准命中 `/handoff`**（场景 ①：换 Harness 跨工具迁移）。
4. **在工程窗口设计并发锁时发现自己根本不懂 H2 行锁底层，打算切去个人独立学习仓 <code>~/learning-h2/</code> 补课**
   - 动作：**精准命中 `/handoff`**（场景 ②：换目录切去 [`/teach`](/05-collab-and-meta/teach) 补课）。

</details>

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **把 `/handoff` 当成“每做完一步就自动跑一次的流程胶水”**
   - 后果：把原本零失真的一手源平白降格成二手摘要，还白白制造一堆零散临时文件。
   - 正解：先对照 [`/ask-matt`](/00-quickstart/ask-matt) 的 5 选 1 决策树——能 `Continue` 就 `Continue`，该 `/clear` 就 `/clear`，真的跨界才用 `/handoff`。
2. **把交接稿直接存进项目仓库根目录甚至不小心 `git add` 进主分支**
   - 正解：源码硬规定写入操作系统临时目录（`$TMPDIR` / `%TEMP%`），让代码仓库始终保持干净。
3. **在交接稿里把整份 500 行的 Spec、ADR 或 `git diff` 全文粘贴一遍**
   - 后果：交接稿瞬间膨胀且与仓库真实产物脱节。
   - 正解：坚持**指针优于拷贝**——凡是已经落在文件、Issue 或 Commit 里的内容，只写路径、编号或 URL，正文本身只浓缩尚未落盘的活决策与下步焦点。
4. **交接稿里漏写 `Suggested skills` 或忘了把本地测试 Token 脱敏**
   - 正解：务必检查交接稿末尾有 `Suggested skills`（省去下任 Agent 摸索）且所有 API Key / 密码 / 个人隐私均已脱敏。

### 上下游联动

- **决定是否需要 `/handoff` 的上游总裁判**：[`/ask-matt · 全局路由与阶段边界心智`](/00-quickstart/ask-matt)
- **两大经典换目录跨界搭档**：[`prototype · 抛弃式逻辑与 UI 原型验证`](/01-align-and-model/prototype) 与 [`/teach · 多会话有状态学习空间`](/05-collab-and-meta/teach)
- **无仓库构思带入代码仓桥梁**：[`/grill-me`](/01-align-and-model/grill-me) → `/handoff` → [`/grill-with-docs`](/01-align-and-model/grill-with-docs)
