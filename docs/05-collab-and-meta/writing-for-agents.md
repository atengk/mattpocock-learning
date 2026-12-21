---
title: writing-for-agents · Agent 文档减脂与技能机制
order: 4
description: 深度拆解编写 AGENTS.md、CLAUDE.md 与自定义技能的 6 大核心杠杆：上下文指针、双预算权衡、信息层级渐进披露、完成判据防抢跑、引导词效应与去 No-op 剪枝，附本仓库真实正反对比减脂实录。
---

# `writing-for-agents` · Agent 文档减脂与技能机制

给人类写教程追求娓娓道来、铺陈背景；给 AI Agent 写 `AGENTS.md`、参考规范或自定义 `SKILL.md` 则是完全不同的工程学科——**每多写一行常驻上下文，都在每一轮对话里永久征税、并稀释模型对关键指令的注意力**。`writing-for-agents` 正是 Matt Pocock 将整套 27 技能锤炼出来的“元写作法则”。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 元参考规范（Meta Reference）· **Model-invoked**（无前导 `/`；创建或编辑技能、修改 `AGENTS.md` / `CLAUDE.md` 时由模型自动激活） |
| **源码调用关系** | **显式调用谁**：无（当编写/修改的对象是 Skill 时，强制联动阅读同目录附属文档 `SKILL-MECHANICS.md`）<br>**被谁显式调用**：[`/retro`](/04-review-and-evolve/retro)（Step 1 必先加载本技能，再产出环境与文档升级提案） |
| **阶段边界守则** | 随 `/retro`、技能编写或 `AGENTS.md` 瘦身会话内嵌参照；不单独触发切窗 |
| **触发指令** | 无需刻意记命令，直接说“帮我按 `writing-for-agents` 审计并瘦身这份 `AGENTS.md`”或“帮我写一个新的自定义技能” |
| **核心产物** | 高信噪比、可预测触发的 `AGENTS.md` / `CLAUDE.md`、披露式参考文档或自定义 `SKILL.md` |
| **上游 `v1.3.2` 源码** | [`SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/productivity/writing-for-agents/SKILL.md) · [`SKILL-MECHANICS.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/productivity/writing-for-agents/SKILL-MECHANICS.md) |
| **所属组合剧本** | [剧本 2 · 跨会话主干复盘](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 3 · 并发排障防线沉淀](/06-capstone-lab/playbook-03-hard-bug-closed-loop) |

---

## 2. 一图看懂 6 大杠杆与 `SKILL-MECHANICS` 双预算权衡

```mermaid
flowchart TB
    Doc["编写任何给 Agent 消费的文档：<br/>AGENTS.md / CLAUDE.md / 参考文档 / SKILL.md"] --> Hierarchy["1. 信息层级与渐进披露（Information Hierarchy）<br/>• 阶梯 1：文件内步骤（主干动作按序执行）<br/>• 阶梯 2：文件内参考（平级按需速查，遵循同位聚类 Co-location）<br/>• 阶梯 3：外部披露参考（经 Context Pointer 按分支按需加载，防 Sprawl 蔓延）"]

    Hierarchy --> Pointers["2. 上下文指针（Context Pointers）写作三铁律<br/>• 引导词前置（Front-load the leading word）<br/>• 一个分支仅留一个触发器（折叠同义词）<br/>• 删掉正文已表达的身份废话"]

    Pointers --> Criteria["3. 步骤完成判据（防过早完结 Premature completion）<br/>• 清晰度 Clarity（能明确判别做完与未做完）+ 彻底度 Demand（倒逼深度核验）<br/>• 仍抢跑时须跨真实上下文边界（/handoff 或 Subagent）拆步隐藏后续步骤"]

    Criteria --> Leading["4. 引导词效应（Leading words）与避坑否定句<br/>• 复用预训练强概念词（如 tight / red / tracer bullets），一词顶一句<br/>• 警惕“别想大象”效应：写正向目标，少堆否定禁令"]

    Leading --> Prune["5. 剪枝防淤积（Pruning vs Sediment）<br/>• 单一事实源（禁重复）· 把环境本身当事实源（禁抄 package.json 成易过期缓存）<br/>• 逐句猎杀 No-ops（模型默认已会做的整句删除，而非修词）"]

    Prune --> IsSkill{"这份文档是自定义 Skill?<br/>（SKILL-MECHANICS.md）"}
    IsSkill -- "仅人类手动跑（零常驻成本）" --> UserInv["User-invoked：设 disable-model-invocation: true<br/>description 写面向人类的单行简介<br/>※ 若用户技能太多记不住 → 建路由器技能（如 /ask-matt）"]
    IsSkill -- "需模型自主触发或供他技能调用" --> ModelInv["Model-invoked：省略禁用标志<br/>description 即顶级上下文指针，精炼携带全部触发分支"]
```

### 一表对照：6 大典型臃肿坏写法 vs `writing-for-agents` 减脂手术

| 常见臃肿坏写法 | 命中什么反模式 | `writing-for-agents` 减脂手术 |
| :--- | :--- | :--- |
| 在 `AGENTS.md` 把 `package.json` 的 15 条脚本和目录树全抄一遍 | **环境缓存（Cache）**（易过期 + 浪费常驻 Context Load） | 删掉！留给 Agent 需要时 `cat package.json` 查单一事实源；只记录配置里**没写出来的暗坑与约定** |
| 写“请务必仔细、认真、全面地检查每一处代码，不要粗心遗漏” | **No-op 废话**（模型默认行为，多写毫无差异） | **整句直接删除**；需要更强彻底度时改用可核验的 Demand 判据或更强引导词（如 *relentless*） |
| 写“不要写长注释、不要用模糊变量名、不要跳步” | **否定句“大象效应”（Negation）**（把被禁行为拖进注意力焦点） | 改写正向目标：“核心接口用一行中文说明业务意图；先跑出必红命令再读源码” |
| 把 200 行部署规范直接内联在根 `AGENTS.md` | **蔓延（Sprawl）**（每轮非部署任务都白交上下文税） | **渐进披露**：拆出 `docs/deploy.md`，根文件只留 1 行按分支触发的 Context Pointer |
| 用“快速、稳定、低开销的复现闭环”在 4 处反复解释 | **缺失引导词（Leading word）** | 提炼为一个强先验词：**紧（tight）** + **必红（red）**，一词锚定一整片行为 |
| 把只有人类手动跑的发布脚本做成 Model-invoked 技能 | **错花常驻 Context Load** | 加上 `disable-model-invocation: true` 改为 User-invoked，把常驻成本降至 0 |

---

## 3. 沙盒实战剧本：以本仓库 `AGENTS.md` 与 `sandbox/AGENTS.md` 做真实减脂对比

下面展示一份“新手常写的臃肿版靶场 `AGENTS.md`”如何被 `writing-for-agents` 逐句动手术，最终蜕变为本仓库真实落盘的精悍版本 [sandbox/AGENTS.md](https://github.com/atengk/mattpocock-learning/blob/main/sandbox/AGENTS.md)（全文仅 37 行，全是环境里查不到的硬约束与精准上下文指针）。

<AgentReplay
  title="对臃肿版 sandbox/AGENTS.md 实施 writing-for-agents 减脂手术实录"
  skill="writing-for-agents"
  badge="AGENTS.md & sandbox/AGENTS.md 正反对比"
  caption="核心看点：重点看它删掉了哪些“看似正确实则零增量”的废话（No-ops）与易过期环境缓存，又把哪些真正不可从源码猜出的架构红线保留并前置。"
>

<ReplayTurn role="user" meta="Round 1 · 请模型按 writing-for-agents 审计减脂">

帮我用 `writing-for-agents` 审一下我草拟的 `sandbox/AGENTS.md`，感觉太啰嗦，而且每次干活前都占很多上下文：

```markdown
# 靶场开发说明
请务必认真仔细编写高质量、整洁、易维护的 Java 代码，不要写出 Bug，不要粗心大意！
本项目使用 Java 21、Spring Boot 3.4.5、H2 数据库和 JUnit 5，pom.xml 在根目录，源码在 src/main/java/io/github/atengk/mattpocock/sandbox/ 下，包含 order、coupon、buggy、legacy、shared 五个包...（此处略去 40 行完整类清单拷贝）
开发时请不要把四个包合在一起，也不要把 solutions 放进 src 里，也不要在测试里直接查表。
所有工单都放在 .scratch 里，具体规则如下...（此处略去 60 行从 issue-tracker.md 原文复制过来的规则）
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 逐项诊断 4 类病灶并输出减脂 Diff">

这份草稿踩中了 `writing-for-agents` 最典型的 **4 类高税低效病灶**：

1. **No-op 废话**：“请务必认真仔细编写高质量、整洁、易维护的 Java 代码，不要写出 Bug”——模型默认就会这么做，零行为增量，**整句删除**；
2. **易过期环境缓存**：抄录 `Spring Boot 3.4.5` 版本号与 40 行完整类名清单——这些都在 `pom.xml` 和文件系统里，一条命令即得且永不漂移，**全部删除**；
3. **重复事实源 + 蔓延（Sprawl）**：把 60 行本地追踪器细则从 `docs/agents/issue-tracker.md` 粘贴进根文件——改为 **1 行上下文指针**（Context Pointer）渐进披露；
4. **否定句扎堆**：“不要合在一起、不要放进 src、不要查表”——改写为正向意图 + 硬边界（为什么刻意自治、测试应该打在公共接缝上）。

减脂重构 Diff（核心节选，完整 37 行成品见仓库 `sandbox/AGENTS.md`）：

```diff
- 请务必认真仔细编写高质量、整洁、易维护的 Java 代码，不要写出 Bug，不要粗心大意！
- 本项目使用 Spring Boot 3.4.5...（删去 40 行易过期目录类名缓存）
- 所有工单都放在 .scratch 里，具体规则如下...（删去 60 行重复追踪器正文）
+ ## 1. 架构与实验隔离红线
+ - **四包自治**：`order/`、`coupon/`、`buggy/`、`legacy/` 刻意相互自治解耦，仅共享 `shared.Money`；严禁以“消除重复”为由跨包共享可变状态或强行合并。
+ - **默认绿灯与 Profile 隔离**：默认 `mvn test` 保持 100% 绿灯；TDD 与排障变红练习通过 `@Tag("lab-tdd")` / `@Tag("lab-bug")` 隔离。
+ - **参考实现外置**：实验参考代码放在脱离 Maven 编译路径的 `solutions/` 目录。
+ - **领域与接口纪律**：先读 `GLOSSARY.md` 与 `docs/adr/`；测试仅打在公共接缝（Seam）；金额统一使用 `Money`。
+
+ ## Agent skills
+ ### Issue tracker
+ 本地 Markdown 离线追踪，规格/工单/探路地图存于 `.scratch/<feature-slug>/`。详见 `docs/agents/issue-tracker.md`。
```

**减脂战果**：常驻上下文行数下降 **70%+**，且保留的每一行都是 Agent 单靠看代码**绝对猜不出来的反直觉设计决策**（例如“刻意保留四包重复不合并”）。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

亲手对照本仓库的两份真实 `AGENTS.md` 与上游技能目录结构，验证上下文指针与双预算原则的实战落位：

```bash
# 1. 检视主仓库 AGENTS.md 第 1 节“必读上下文指针（按任务分支按需加载）”如何实践渐进披露
head -n 20 AGENTS.md

# 2. 检视仅 37 行的精悍嵌套示范现场规范 sandbox/AGENTS.md
cat sandbox/AGENTS.md
```

**动手剪枝自测**：打开你自己日常工作仓库的 `AGENTS.md` / `CLAUDE.md`，逐行问自己 3 个问题：
1. *删掉这一句，Agent 的真实行为会变差吗？* → 不会就是 **No-op**，整句删除；
2. *这一段信息是不是 `package.json` / `pom.xml` / 目录结构里已经自带的？* → 是就别做缓存；
3. *这一大段规则是不是只在特定任务（如发版、写 SQL 迁移）才用得上？* → 是就拆成独立文档，根文件只留 1 行**上下文指针**！

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **给一个原本只需要人类手动触发的技能忘记加 `disable-model-invocation: true`**
   - 后果：它的 `description` 每天都在每轮对话里白交常驻 Context Load 税，而且可能被模型误触发或被其他技能误调用。
   - 正解：按 `SKILL-MECHANICS.md`——**只有当模型必须自主触发、或需要被其他技能显式调用时才做 Model-invoked**，其余一律设为 User-invoked。
2. **试图在同一个文件里加一句“别急着看后面第 4 步”来防过早完结（Premature completion）**
   - 后果：后续步骤明明就在上下文窗口里，模型注意力照样会被拉走提前抢跑。
   - 正解：先通过更清晰、可核查的**完成判据**（Completion criterion）顶住抢跑；实在模糊才跨真正上下文边界（`/handoff` 或 `Subagent`）拆分隐藏后续步骤。
3. **把两个 User-invoked 技能共享的规范塞在其中一个技能的 `SKILL.md` 里**
   - 后果：两个 User-invoked 技能互相看不见、绝不能互相调用。
   - 正解：`SKILL-MECHANICS.md` 的 `Invocation` 节给出两条清晰出路——要么把共享参考提升为独立 Model-invoked 技能（如 `grilling`、`domain-modeling`），要么放进技能系统外的普通 Markdown 文件由双方按指针读取。
4. **为了“省字数”把关键指针写得含糊不清**
   - 提醒：渐进披露不是盲目砍字数；如果指针触发条件写得太弱导致 Agent 经常漏读必读文档，这属于**方差 Bug（Variance bug）**——先锐化指针引导词与触发分支，实在不行再考虑内联。

### 上下游联动

- **核心调用上游**：[`/retro · 会话复盘与环境复利进化`](/04-review-and-evolve/retro)（Step 1 强制先调用本技能）
- **双预算权衡与路由器实战样板**：[`/ask-matt · 全局路由与阶段边界心智`](/00-quickstart/ask-matt)（整套体系最经典的 Router Skill）
- **底层词表类 Model-invoked 样板**：[`domain-modeling`](/01-align-and-model/domain-modeling) 与 [`codebase-design`](/04-review-and-evolve/codebase-design)
