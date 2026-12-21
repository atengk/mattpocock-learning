---
title: /grill-me · 无仓库深度拷打
order: 2
description: 面向无代码仓库场景的轻量深度拷打编排技能：调用 grilling 原语逐轮收敛商业决策、方案立项与非代码设计，严格区分于仓库内的 /grill-with-docs。
---

# `/grill-me` · 无仓库深度拷打

`/grill-me` 是整套技能里最轻巧的入口之一——源码正文只有一行：`Call the Skill tool with "grilling"`。它专门服务于**没有代码仓库、不需要维护 `GLOSSARY.md` 和 `docs/adr/` 的纯思考场景**，例如技术选型立项、产品定位、架构草图、文章大纲或商业决策。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 独立情境工具（Standalone）· **User-invoked**（`disable-model-invocation: true`，模型不会私自激活） |
| **源码调用关系** | **显式调用谁**：`grilling`（`Call the Skill tool with "grilling"`）<br>**被谁调用**：无（严禁被其他技能调用，仅由人类显式输入斜杠命令触发） |
| **阶段边界守则** | 纯构思达成共识后，若仍在同窗口继续整理输出（如写方案稿、提纲），选 **`Continue`**；若要把拍板的构思带进某个代码仓库启动研发，因涉及**切换工作目录**，使用 **`/handoff`** 生成交接稿迁入目标仓库 |
| **触发指令** | `/grill-me <你的想法、方案草案或待拍板决策>` |
| **核心产物** | 无强制落盘文档；产出的是当前会话内**全部分支已收敛的明确共识**（按需再整理成方案摘要或交接稿） |
| **上游 `v1.3.2` 源码** | [`skills/productivity/grill-me/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/productivity/grill-me/SKILL.md) |
| **所属组合剧本** | [剧本 6 · 无仓库前期构思微剧本](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) |

---

## 2. 一图看懂流程：`/grill-me` vs `/grill-with-docs` 如何秒选

很多初学者最容易混淆 `/grill-me` 和 `/grill-with-docs`。官方 `/ask-matt` 给出的分流条件极其干脆——**只看你此刻有没有身处一个代码仓库**：

```mermaid
flowchart TB
    Start["你有一个模糊的想法或待定方案"] --> HasRepo{"此刻是否在代码仓库内<br/>或要直接改写项目代码?"}
    HasRepo -- "否（纯构思 / 立项 / 写作 / 选型）" --> GM["输入 /grill-me"]
    HasRepo -- "是（新需求 / 重构 / 仓库设计）" --> GWD["改用 /grill-with-docs<br/>（同步沉淀 GLOSSARY.md 与 ADR）"]
    GM --> CallGrilling["隐式调用 Skill tool: grilling"]
    CallGrilling --> Loop["设计树前沿多轮追问<br/>❓ Q1/Q2 + ➡️ 推荐答案"]
    Loop --> Settled{"前沿清空且你确认共识?"}
    Settled -- "否（衍生出下游分支）" --> Loop
    Settled -- "是" --> Next{"下一步是否进入代码仓库?"}
    Next -- "否（继续产出文档/决定）" --> Cont["同窗 Continue 直接输出"]
    Next -- "是（跨目录切到目标仓库）" --> Handoff["执行 /handoff 生成交接稿<br/>切到仓库后进入主干流"]
```

---

## 3. 沙盒实战剧本：建仓前拍板 `sandbox/` 演练靶场设计

下面还原我们在尚未创建 `sandbox/` Java 工程之前，如何用 `/grill-me` 在空白构思阶段，用 2 轮精准追问就把“Java 实战靶场要长什么样、为什么拒绝外部中间件、如何防止实验间互相踩踏”全部敲定。

<AgentReplay
  title="建仓前纯构思：用 /grill-me 拍板 Java 演练靶场架构"
  skill="/grill-me"
  badge="立项前期 · 无代码目录"
  caption="注意看：/grill-me 本身不写 GLOSSARY.md 或 ADR，而是借助 grilling 的前沿追问格式，让人类用最少字数快速收敛关键决策。"
>

<ReplayTurn role="user" meta="Round 1">

/grill-me 我想给一份面向后端开发者的 AI 编码技能实战手册配一个 Java 实战靶场，让读者克隆后就能练 TDD、并发排障和浅模块重构。还没建仓库，帮我把方案拷打清楚。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 设计树第 1 层前沿">

我已加载 `grilling` 原语。先敲定决定整体形态的两个前置根决策（每题回复 `yes` 即可采纳推荐）：

❓ **Q1** - **运行期基础设施零依赖边界**：读者本地环境差异很大，靶场是要求读者先 `docker compose up` 启动 MySQL + Redis，还是采用纯 Java 21 + Spring Boot 3 + 嵌入式 H2，保证装好 JDK 与 Maven 就能一行 `mvn test` 跑通？

➡️ 推荐采用纯 Java 21 + Spring Boot 3 + H2（零外部中间件），彻底消除“环境配不通放弃实战”的阻力，同时足够演示内存与真实数据库双适配器。

---

❓ **Q2** - **多类实验的隔离方式**：我们要同时承载“正常深模块示范”、“故意留空的 TDD 练手题”、“必现超核销的并发 Bug 区”和“待重构的浅模块老代码”。是将这 4 块塞进同一套共享实体里复用代码，还是故意拆成 4 个互相自治的业务包，仅共享无状态 `Money` 值对象？

➡️ 推荐故意拆成 4 个自治业务包（`order` / `coupon` / `buggy` / `legacy`），避免读者改动排障区或重构老代码时连带把其他实验测红。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

Q1 yes；Q2 yes，而且我希望默认 mvn test 任何时候都是全绿的，不要克隆下来一跑就满屏红灯。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · 前沿外推至测试隔离与答案存放">

这两项拍板把前沿推到了测试隔离与参考答案组织，还剩最后 2 个未决分支：

❓ **Q3** - **变红练手题的触发开关**：既然默认 `mvn test` 必须 100% 绿灯，那 TDD 变红测试和并发 Bug 复现测试应该如何按需激活？建议用 JUnit 5 `@Tag("lab-tdd")` / `@Tag("lab-bug")` 搭配 Maven Profile（`-Plab-tdd`、`-Plab-bug`），默认构建自动排除实验标签。是否采纳？

➡️ 推荐采用 JUnit 5 `@Tag` + Maven Profile 隔离，既保留标准 Maven 体验，又能让读者一键体验“精准变红 → 修复变绿”。

---

❓ **Q4** - **实验参考答案的落位**：参考实现（修复后的并发核销代码、4 个 TDD 切片正解）是直接放在 `src/main/java` 里加 `Solution` 后缀，还是放到脱离 Maven 主编译路径的 `solutions/` 目录里？

➡️ 推荐独立放到 `sandbox/solutions/`（不纳入 Maven 默认编译路径），防止与练手骨架产生类名冲突或污染默认单测。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 3">

全部 yes，目标清晰了。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 3 · 前沿清空，确认共识">

设计树前沿已全部清空，最终立项共识汇总如下：

1. **技术底座**：Java 21 + Spring Boot 3 + H2 + JUnit 5，零外部中间件；
2. **四包自治**：`order`、`coupon`、`buggy`、`legacy` 仅共享不可变 `Money`，严禁跨包共享可变状态；
3. **测试隔离**：默认 `mvn test` 100% 绿灯；变红练手通过 `@Tag` + `-Plab-tdd` / `-Plab-bug` 激活；
4. **答案外置**：参考答案放入 `sandbox/solutions/`，脱离编译路径。

请确认以上共识无误。确认后因为下一步你要进入实际项目仓库落地，建议运行 `/handoff` 将这份立项结论迁移进仓库目录，再通过 `/grill-with-docs` 正式沉淀为 `GLOSSARY.md` 与 `ADR-0002`。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

打开一个**不含任何项目代码的空白目录**（或新建独立临时会话），复制下面任意一个与你当下最相关的立项场景测试 `/grill-me`：

```text
/grill-me 我打算用业余时间做一个团队内部的接口变更通知小工具，目前只想到要接入 Git Webhook 和飞书群通知，还没想清楚数据存储、去重策略和告警降噪，请逐轮拷打我的方案。
```

**验收标准**：
- Agent 没有直接替你写出一份长达 3 页的方案或代码，而是先抛出带 `❓ Q1` 与 `➡️` 推荐答案的前沿问题；
- 每个问题的措辞都支持你直接回复 `yes` 采纳推荐，而无需反复重写背景；
- Agent 没有在空白目录擅自创建 `GLOSSARY.md` 或 `docs/adr/`；
- 当全部分支收敛后，Agent 会等待你显式确认共识，而不是抢跑执行。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **在代码仓库里误用 `/grill-me` 代替 `/grill-with-docs`**
   - 症状：聊了半小时业务规则，代码术语已经定了一大堆，结果关闭窗口后 `GLOSSARY.md` 一字未增，下个会话 Agent 又开始乱起别名。
   - 正解：只要在代码仓库内工作，一律改用 [`/grill-with-docs`](/01-align-and-model/grill-with-docs)。
2. **把 `/grill-me` 当成“一次性甩 15 个问题的问卷表单”**
   - 症状：要求 Agent“一次性把所有问题全列出来给我填”。
   - 正解：这样会破坏设计树前沿（Frontier）机制——后面的很多问题其实依赖于前面问题的答案；让它一轮只问当前已解锁的前沿即可。
3. **在问题答案其实卡在别人脑子里时死磕 `/grill-me`**
   - 症状：Agent 连问 3 轮业务口径，你每轮都回“这个我得去问产品/财务”。
   - 正解：立刻在同一窗口改用 [`/to-questionnaire`](/01-align-and-model/to-questionnaire) 生成面向对方的发现问卷。

### 上下游联动

- **底层原语**：[grilling · 设计树前沿追问原语](/01-align-and-model/grilling)（`/grill-me` 源码直接委托的唯一技能）
- **仓库内对位升级版**：[/grill-with-docs · 仓库内需求拷打](/01-align-and-model/grill-with-docs)
- **镜像反转工具**：[/to-questionnaire · 面向他人的异步发现问卷](/01-align-and-model/to-questionnaire)
- **跨目录带入仓库**：[05 · 跨会话协作与元技能（`/handoff`）](/05-collab-and-meta/)
