---
title: research · 后台一手信源调研子代理
order: 8
description: 派发全新上下文窗口的后台子代理核验官方文档、协议规格与一手源码，杜绝二手博客幻觉且零污染主会话，直接落盘带引用 Markdown 调研报告。
---

# `research` · 后台一手信源调研子代理

做架构设计或排障时，最忌讳在当前主窗口里一连搜十几篇博客、把几万 tokens 的网页噪声全倒进聪明区——更糟的是，二手技术博客里往往充斥着过时版本号与以讹传讹的写法。`research` 的解法极为干脆：**派发一个全新窗口的后台子代理，只溯源一手权威文档与源码，把带逐条引用的 Markdown 调研笔记安静写进仓库，而你的主会话丝毫不受污染。**

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 委托调研器（Delegated Researcher）· **Model-invoked**（无前导 `/`；需要查阅官方 API、框架行为、协议规格或阅读大段资料时由模型自动激活，或由人类显式委托） |
| **源码调用关系** | **显式调用谁**：无（强制派生**后台独立新窗口 Subagent**，严禁 Fork 父上下文）<br>**被谁显式调用**：[02 阶段 `/wayfinder`](/02-plan-and-slice/)（在建图收尾时立即并发派发全部 `wayfinder:research` 决策票并写入 `research/<name>` 分支） |
| **阶段边界守则** | 天生命中 5 选 1 决策树的第 4 项——**`Subagent`**（完全 AFK、边界收窄的读研工作隔离在子代理窗口内完成）；主窗口直接 **`Continue`** 干别的活，等子代理落盘 Markdown 后按路径引用消费 |
| **触发指令** | 自然语言触发（如“后台调研一下 H2 内存数据库配合 Spring Data JPA 悲观锁的真实行为，落盘到 `docs/research/`”）或由 `/wayfinder` 自动触发 |
| **核心产物** | 单份带逐条一手信源引用的 Markdown 调研文件（自动匹配仓库既有路径约定，例如本仓库统一落位 `docs/research/*.md`） |
| **上游 `v1.3.2` 源码** | [`skills/engineering/research/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/research/SKILL.md) |
| **所属组合剧本** | [剧本 5 · 迷雾大项目探路匝道（并发烧完调研票）](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) |

---

## 2. 一图看懂流程：主窗不阻塞 + 一手信源溯源闭环

```mermaid
flowchart LR
    Main["主会话（保持干净聪明区）<br/>遇到技术事实盲区：API / 锁语义 / 版本差异"] --> Spawn["派发后台 Subagent<br/>（全新上下文窗口，不 Fork 父会话）"]
    Main --> KeepWork["主会话继续推进其他讨论<br/>不被调研噪声打断"]
    Spawn --> Primary["溯源一手信源（Primary Sources）：<br/>• 官方文档与 RFC/规范<br/>• 上游仓库源码与 CHANGELOG<br/>• 实际依赖库字节码/Javadoc<br/>（拒绝未核实的二手博客转述）"]
    Primary --> Verify["每条核心结论回溯到权威所有者<br/>附带精确文件路径或官方 URL 引用"]
    Verify --> Write["写入单份 Markdown 调研笔记<br/>（匹配仓库既有目录，如 docs/research/）"]
    Write --> Feed["主会话通过路径（Context Pointer）按需读取结论"]
    KeepWork --> Feed
```

---

## 3. 沙盒实战剧本：调研 H2 + Spring Data JPA 悲观锁语义（外加本仓库真实标本）

假设我们在设计 `sandbox/buggy` 并发核销修复方案时，不确定嵌入式 H2 数据库对 Spring Data JPA `@Lock(LockModeType.PESSIMISTIC_WRITE)` 到底生成什么 SQL、在多事务竞争时是否真能锁住单行防止超核销。下面演示 `research` 如何在后台独立完成一手核验并落盘。

<AgentReplay
  title="后台派发 research 子代理核验 H2 悲观写锁真实语义"
  skill="research"
  badge="sandbox/buggy & H2 / Spring Data JPA"
  caption="核心看点：子代理全程只核验 H2 官方语法文档与 Spring Data JPA / Hibernate 方言源码，绝不采信“某博客说 H2 不支持行锁”的道听途说。"
>

<ReplayTurn role="user" meta="Round 1 · 委托后台调研">

请激活 `research` 在后台核验一下：在 Java 21 + Spring Boot 3 + H2（MVStore 默认模式）下，使用 Spring Data JPA `@Lock(LockModeType.PESSIMISTIC_WRITE)` 实际下发的 SQL 是什么，能否保证 16 线程并发核销同一张 `UserCoupon` 时不发生双核销？结果写入 `docs/research/h2-pessimistic-write-lock.md`，我这边先继续审其他测试。

</ReplayTurn>

<ReplayTurn role="tool" summary="启动后台独立窗口 Subagent（research），核验 H2 文档与 Hibernate H2Dialect 源码" meta="AFK Subagent · 零污染主窗">

```text
[Background Research Subagent 已完成]
1. 核验信源（Primary Sources）：
   - H2 Database 官方语法参考（Commands: SELECT ... FOR UPDATE）
   - Hibernate ORM 6.x `org.hibernate.dialect.H2Dialect` 的 `getForUpdateString()` 实现
   - Spring Data JPA Reference Documentation（Locking: @Lock(LockModeType.PESSIMISTIC_WRITE)）
   - 本地 `sandbox/pom.xml` 确认实际解析的 Spring Boot 3.x / H2 版本
2. 产物已落盘：docs/research/h2-pessimistic-write-lock.md
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 主窗极简汇报（仅返回结论与指针）">

后台调研已完成并写入 `docs/research/h2-pessimistic-write-lock.md`（每条结论均附一手源码/文档引用）。3 条核心结论速览：

1. **真实下发 SQL**：Spring Data JPA 的 `@Lock(LockModeType.PESSIMISTIC_WRITE)` 经 Hibernate `H2Dialect` 翻译为 `SELECT ... FROM ... WHERE ... FOR UPDATE`；
2. **H2 默认 MVStore 行为**：H2 2.x 默认采用 MVStore 引擎，`SELECT ... FOR UPDATE` 会获取行级排他锁并在事务提交/回滚时释放，并发线程等待期间受 `LOCK_TIMEOUT`（默认 2000ms）约束；
3. **靶场实操提示**：该机制必须配合显式 `@Transactional` 事务边界生效；若无事务上下文则立即释放锁。在纯内存 `sandbox/buggy` 示例里，单 JVM 同步控制可用 `ConcurrentHashMap.compute` 或按券 ID 细粒度锁，落地 JPA/H2 持久化层时则以 `FOR UPDATE` 行锁 + 数据库唯一约束兜底。

你可以继续当前工作，需要完整对照表和引用链接时再打开该调研文件即可。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

本仓库里就已经存放着一份用 `research` 技能产出的**真实一级标本**——[`docs/research/mattpocock-skills-workflows.md`](https://github.com/atengk/mattpocock-learning/blob/main/docs/research/mattpocock-skills-workflows.md)（本实战手册的全部 6 套组合剧本、10 点避坑纠偏与 27 技能源码调用矩阵，全都是靠这份一手源码调研奠基的！）。

### 动手对照真实标本

```bash
# 查看本仓库由 research 产出的真实一手调研文件结构与引用密度
head -n 30 docs/research/mattpocock-skills-workflows.md
tail -n 25 docs/research/mattpocock-skills-workflows.md
```

### 自己发起一次后台一手调研

在你的 AI 编程工具中试跑一条面向 `sandbox/` 的轻量一手调研：

```text
请用 research 技能在后台调研 JUnit 5 `@Tag` 表达式与 Maven Surefire Plugin `<excludedGroups>` / `<groups>` 在 Maven Profile 激活时的优先级规则（请以 JUnit 5 与 Apache Maven Surefire 官方文档为一手信源），把带引用的精简结论告诉我。
```

**验收标准**：
- Agent 确实派发了独立子代理执行调研，没有把大段搜索原始 HTML 倾倒在主窗口；
- 输出的每条结论都附有可核实的一手来源（官方文档、源码仓库路径或协议规范），而非模糊的“一般认为/网上普遍说”；
- 落盘路径尊重仓库既有约定（例如 `docs/research/`）。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **拿二手博客当权威结论写进调研报告**
   - 症状：调研文档里引用的全是 3 年前的个人博客，导致引入已废弃的 Spring Boot 2 配置项或过时插件参数。
   - 正解：坚持 `research/SKILL.md` 第 10 行铁律——遇到二手文章提到的说法，必须继续顺藤摸瓜追回官方源码、Changelog 或规范文档本身核验。
2. **让 `research` 在当前主窗口同步猛搜 20 次网页**
   - 后果：还没开始写代码，主窗口聪明区已经被网页抓取结果灌掉了 80k tokens。
   - 正解：强制使用独立新窗口的后台子代理；同时注意不要在子代理内部再嵌套递归调用 `research`（官方已公开该嵌套摩擦点）。
3. **把本该靠人类做决定的问题交给 `research`**
   - 边界区分：**客观技术事实**（API 参数、版本行为、源码机制）走 `research`；**业务规则拍板**（找外部人）走 [`/to-questionnaire`](/01-align-and-model/to-questionnaire)；**交互/状态机好不好用**走 [`prototype`](/01-align-and-model/prototype)。

### 上下游联动

- **高频上游调用者**：[02 阶段 `/wayfinder`](/02-plan-and-slice/)（建图后自动并行烧完所有 `wayfinder:research` 决策票）
- **调研结论常喂给**：[/grill-with-docs · 仓库内需求拷打](/01-align-and-model/grill-with-docs) 与 [02 阶段 `/to-spec`](/02-plan-and-slice/)
- **同属阶段边界 5 选 1 的 Subagent 伙伴**：[04 阶段 `code-review`（双轴并行评审子代理）](/04-review-and-evolve/)
