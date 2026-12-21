---
title: /wayfinder · 迷雾大项目决策探路
order: 4
description: 超出单会话容量的迷雾大项目专属汇入匝道：用共享决策地图与 4 类决策票逐票消雾，严守决策票绝不打 ready-for-agent、research 并发烧票例外与清图后汇入 /to-spec 铁律。
---

# `/wayfinder` · 迷雾大项目决策探路

如果一个新构想太大、未知太多，**连“对齐需求和敲定架构决策”本身都需要跨越好几天、好几个上下文窗口**，千万别硬撑着用 `/grill-with-docs` 在一个窗口里硬聊。此时应该切入官方第一条汇入匝道——**`/wayfinder`**。它的核心哲理只有三个字：**先探路（Plan, don't do）**——用一张低分辨率共享地图管理所有未知，逐票解决决策，直到通往终点的道路彻底清晰。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 汇入匝道 1 · 超单会话迷雾探路器（On-ramp 1）· **User-invoked**（`disable-model-invocation: true`） |
| **源码调用关系** | **显式调用谁**：<br>① 双调 [`grilling`](/01-align-and-model/grilling) + [`domain-modeling`](/01-align-and-model/domain-modeling)（建图与 `grilling` 票）；<br>② 并发派生新窗口子代理调用 [`research`](/01-align-and-model/research)（建图收尾烧完全部 `research` 票）；<br>③ [`prototype`](/01-align-and-model/prototype)（`prototype` 票）；<br>④ 动态加载地图 `## Notes` 中指定的项目技能。<br>（**硬依赖** [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills)，未配置时自动降级为本地 `.scratch/` 追踪器）<br>**被谁调用**：无（仅由人类在迷雾大项目入口触发） |
| **阶段边界守则** | **单会话严格只做一件事**：建图独占 1 个完整会话（不手解其他决策票，仅并发烧完 `research` 票）；此后每次跑 `/wayfinder #<map>` 独占 1 个全新 **`/clear`** 会话且**严守每会话最多解决 1 张决策票**（`research` 票作为唯一并发例外）；全部决策票清空后，**必须汇入 [`/to-spec`](/02-plan-and-slice/to-spec) 坍缩成规格**再进入主干流 |
| **触发指令** | **模式 1（建图）**：`/wayfinder <模糊大目标>`<br>**模式 2（消雾）**：`/wayfinder #<map>`（或本地 `map.md` 路径；子票号**可选**，省略时由 Agent 自动认领前沿首票） |
| **核心产物** | `wayfinder:map` 低分辨率索引 Issue（或 `.scratch/<effort>/map.md`）+ 4 类子决策票（`wayfinder:research` / `prototype` / `grilling` / `task`，**严禁打 `ready-for-agent`**）+ 调研分支 `research/<name>` |
| **上游 `v1.3.2` 源码** | [`skills/engineering/wayfinder/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/wayfinder/SKILL.md) |
| **所属组合剧本** | [剧本 5 · 迷雾大项目探路匝道（跨境履约全流程）](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) |

---

## 2. 一图看懂流程：建图（Chart）→ 逐票消雾 → 清图汇入 `/to-spec`

读懂 `/wayfinder` 必须牢记四条反直觉的源码纪律：

1. **触发线是“会话数”，不是“项目听起来大不大”**：建图第 2 步广度优先拷打若发现**没有迷雾（单会话能聊清）**，Agent 必须立刻停手、不建图，劝你改回 `/grill-with-docs`；
2. **决策票（Decision Ticket）≠ 实施票**：决策票解决的是“我们决定怎么做”，绝不交付业务代码，且**只带 `wayfinder:*` 标签，严禁打 `ready-for-agent`**（`v1.3.2` PR #1181 专门锁死此红线）；
3. **建图只用两遍法 + 唯一并发例外**：建子票必须先建全部 Issue 拿真实 ID，再第二遍写阻塞边和交叉引用（防止占位 `#<n>` 错链无关 Issue）；收尾立刻并行派生独立新窗口子代理把全部 `research` 票烧完并推到不合并的 `research/<name>` 分支；
4. **战争迷雾（Fog of War）vs 明确超界（Out of scope）**：在目的地范围内但还说不清的先放 `Not yet specified`，随前沿推进再毕业为新票；明确在目的地之外的直接关票移入 `Out of scope`（**绝不混进 `Decisions so far`**）。

```mermaid
flowchart TB
    Start["模糊大目标（远超单会话容量）"] --> Chart["Session 1 · 建图模式：/wayfinder {目标}"]
    Chart --> Dest["1. 双调 grilling + domain-modeling 钉死 Destination<br/>2. 广度优先扫描前沿（若无迷雾则停手改用 /grill-with-docs）"]
    Dest --> CreateMap["3. 创建 wayfinder:map 低分辨率索引<br/>4. 两遍法建子决策票 + 挂原生阻塞边（禁打 ready-for-agent）"]
    CreateMap --> FireResearch["5. 唯一并发例外：立刻并行派发 research 子代理<br/>烧完所有 research 票 → 推至 research/{name} 分支（不开 PR）<br/>6. 建图会话到此结束，不手解其他票"]

    FireResearch --> LoopStart["Session 2..N · 全新 /clear 会话：/wayfinder #{map}<br/>（每会话严格只解 1 张决策票）"]
    LoopStart --> Claim["读低分辨率 Map → 自动取前沿首票 → 第一动作 Claim 认领"]
    Claim --> Type{"读取 wayfinder:{type} 标签"}
    Type -- "grilling (HITL)" --> DoGrill["双调 grilling + domain-modeling<br/>人机共创拍板决策"]
    Type -- "prototype (HITL)" --> DoProto["调用 prototype 造抛弃式原型证伪<br/>（Prototypemaxxing！）"]
    Type -- "task (HITL/AFK)" --> DoTask["仅做解锁决策的前置动作<br/>（开测试账号/导样本，绝不写业务代码）"]
    Type -- "research (AFK)" --> DoRes["后台独立窗口子代理一手调研"]

    DoGrill --> Resolve["写 Resolution Comment → 关闭子票<br/>→ Map Decisions so far 追加一行上下文指针<br/>→ 毕业清晰 Fog / 剔除超界项进 Out of scope"]
    DoProto --> Resolve
    DoTask --> Resolve
    DoRes --> Resolve

    Resolve --> More{"前沿或迷雾区<br/>还有未决事项?"}
    More -- "是（开全新 /clear 窗口）" --> LoopStart
    More -- "否（地图清空，路径彻底明朗）" --> HandToSpec["必须汇入主干流：/to-spec #{map} 坍缩规格<br/>→ /to-tickets → /implement 或 /implement-spec"]
```

---

## 3. 沙盒实战剧本：跨境履约与多币种结算迷雾探路（锚定 `.scratch/` 真样板）

假设我们要在电商靶场远期扩展“跨境履约与多币种结算”——既牵扯 ISO 4217 非两位小数币种与舍入规范，又牵扯清关滞留期退款状态机，还存在“税费代扣还是到付”的战争迷雾。下面对照本仓库自带的真实样板 `sandbox/.scratch/cross-border-fulfillment/`，还原建图并发烧完调研票与逐票认领原型票的过程。

<AgentReplay
  title="跨境履约迷雾探路：Chart 建图 + research 并行烧票 + 认领 prototype 票实录"
  skill="/wayfinder"
  badge="sandbox/.scratch/cross-border-fulfillment/"
  caption="核心看点：注意地图只做低分辨率索引（按名称加链接，不刷裸编号墙），决策票严禁标 ready-for-agent，且每会话只解 1 票。"
>

<ReplayTurn role="user" meta="Session 1 · 建图模式">

/wayfinder 我们准备给电商履约靶场规划一套“跨境履约与多币种结算”扩展方案，涉及不同小数位币种、汇率舍入、清关滞留期退款和跨境税费，现在完全是一团迷雾，单会话肯定定不下来。

</ReplayTurn>

<ReplayTurn role="agent" meta="Session 1 · 钉死 Destination 并广度优先建图">

我已双调 `grilling` 与 `domain-modeling` 与你对齐了目的地（Destination），并完成广度优先前沿扫描——确认存在多个跨会话未知，适用 `/wayfinder`。

已按本地 Markdown 追踪器规则创建低分辨率地图 `sandbox/.scratch/cross-border-fulfillment/map.md`，并分两遍建立首批 2 张子决策票与阻塞边（**全部标记 `Type:` 而非 `ready-for-agent`**）：

1. **[跨境多币种最小单位与汇率舍入策略调研]**（`Type: research`，无阻塞）
2. **[清关状态机与滞留期间退款交互原型验证]**（`Type: prototype`，`Blocked by: 01`）
3. 放入 **Not yet specified（Fog of War）**：“跨境税费由平台代扣还是到付”，待清关原型收口后再决定是否毕业为独立决策票；
4. 明确划入 **Out of scope**：“本期不涉及真实第三方报关网关对接与外汇对冲清分”。

现在立刻执行建图收尾唯一并发动作：派发独立新窗口子代理调用 `research` 自动解决 **跨境多币种最小单位与汇率舍入策略调研**。

</ReplayTurn>

<ReplayTurn role="tool" summary="并行派发 research 后台子代理自动烧完 01 号决策票并回填 map.md 索引" meta="Chart 收尾 · 唯一并发例外">

```text
[Research Subagent 完成并闭环 01-currency-rounding-policy.md]
- 写入 Answer 结论：采用 (long minorUnits, CurrencyCode) + ISO 4217 最小单位 + RoundingMode.HALF_EVEN + 原币种层零元兜底
- 更新 Status: open -> resolved
- 向 map.md 的 Decisions so far 追加一行上下文指针（不复制全文）：
  - [跨境多币种最小单位与汇率舍入策略](./issues/01-currency-rounding-policy.md): 各币种按 ISO 4217 最小货币单位整型存储、汇率折算采用 HALF_EVEN，零元兜底在原币种层执行。
- 由此自动解锁前沿：02-customs-clearance-state-machine.md（Blocked by: 01 已解决！）
```

</ReplayTurn>

<ReplayTurn role="system" label="Session 1 建图结束 → /clear 开启 Session 2" meta="单会话纪律">

建图阶段已收工，不在此会话继续手解 02 号原型票。清空窗口后开启新会话进入“逐票消雾模式”。

</ReplayTurn>

<ReplayTurn role="user" meta="Session 2 · 逐票消雾（故意不指定票号）">

/wayfinder sandbox/.scratch/cross-border-fulfillment/map.md

</ReplayTurn>

<ReplayTurn role="agent" meta="Session 2 · 加载低分辨率 Map → 自动认领前沿首票">

我已加载地图 **Wayfinder 探路地图：跨境履约与多币种结算扩展**（仅读低分辨率索引，未拉取无关票全文）。

前沿查询命中唯一未阻塞且未认领的决策票：**[清关状态机与滞留期间退款交互原型验证]**（标签 `Type: prototype`）。

1. **第一动作已认领（Claim）**：已将该票 `Status` 更新为 `claimed`（防止并发会话撞车）；
2. **按类型激活技能**：根据 `Type: prototype` 标签调用 [`prototype`](/01-align-and-model/prototype) 技能（逻辑分支 `LOGIC.md`），先用单文件离线 HTML 模拟正常清关、查验补材料放行、清关退运与滞留退款四条路径，供你和业务方实操证伪假设；
3. 确认状态机无死锁后，我将记录 Resolution 结论、关闭该票、向地图追加一行索引，并评估是否将 Fog of War 中的“跨境税费代扣/到付”毕业为新决策票——**本会话解完这一票立即停止**。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

直接用终端检视本仓库 `sandbox/.scratch/cross-border-fulfillment/` 下真实预置的 Wayfinder 离线样板（包含已解决的 `research` 票与刚解锁的 `prototype` 票）：

```bash
# 1. 查看低分辨率探路地图（重点观察 5 个标准分区与单行上下文指针写法）
cat sandbox/.scratch/cross-border-fulfillment/map.md

# 2. 查看已解决的 research 决策票（注意 Status: resolved，绝无 ready-for-agent）
cat sandbox/.scratch/cross-border-fulfillment/issues/01-currency-rounding-policy.md

# 3. 查看处于前沿待认领的 prototype 决策票
cat sandbox/.scratch/cross-border-fulfillment/issues/02-customs-clearance-state-machine.md

# 4. 对照 GitHub 追踪器下的 Wayfinding 原生认领/闭环操作约定
tail -n 15 docs/agents/issue-tracker.md
```

**验收标准**：
- 确认 `map.md` 中**没有列出 Open 子票**，仅在 `Decisions so far` 保留“带链接标题 + 一行结论”的低分辨率索引；
- 确认 `01` 与 `02` 号子票均无 `ready-for-agent` 标签，且没有任何生产业务代码；
- 明确记住最终出口：当所有决策票关闭、迷雾清零后，在新窗口执行 **`/to-spec #<map>`** 坍缩为规格，正式汇入主干流。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **把 `/wayfinder` 当成“超级 `/to-tickets`”，给决策票打上 `ready-for-agent` 或直接写生产代码**
   - 后果：AFK 实施 Agent 误把尚未拍板的开放问题抢去瞎写一通业务代码，直接翻车。
   - 正解：决策票只产出**决策**，只挂 `wayfinder:*` 标签；真的到了写代码阶段，先通过 `/to-spec #<map>` → `/to-tickets` 转入主干实施票。
2. **Planmaxxing（妄图在建图时把整套 V1 产品未来 30 张票一次性全画完）**
   - 症状：花了两小时写 30 张细节票，结果解完第 3 张票发现底层假设错了，后面 27 张全废。
   - 正解：官方明言 **"`/wayfinder` 是 prototypemaxxing，不是 planmaxxing"**——地图锚定单一有界 Epic，说不清的统统留在 `Not yet specified` 战争迷雾里，高频借助 `prototype` 票提前证伪高风险假设！
3. **清完地图后跳过 `/to-spec #<map>`，直接丢地图链接给 `/implement`**
   - 后果：决策分散在十几张已关闭子票的评论与分支链接里，`/implement` 既缺乏统一测试接缝确认，也极易漏读关键细节。
   - 正解：清图后（除非探索完发现改动极小）**必须先跑 `/to-spec #<map>` 坍缩**。
4. **建图时在第一遍就手填预测的 `#42`、`#43` 阻塞编号，或汇报时满屏裸 `#42, #43, #44`**
   - 正解：严格两遍法（先创建拿真实 ID，再第二遍连边）；面向人类一律“**按标题名称引用（Refer by name）**”，把编号/链接包在可读标题里面。

### 上下游联动

- **内部显式调用的 4 个 01 阶段原语**：[`grilling`](/01-align-and-model/grilling)、[`domain-modeling`](/01-align-and-model/domain-modeling)、[`research`](/01-align-and-model/research)、[`prototype`](/01-align-and-model/prototype)
- **小需求替代入口（无迷雾时退回）**：[/grill-with-docs · 仓库内需求拷打](/01-align-and-model/grill-with-docs)
- **清图后的强制主干汇入口**：[/to-spec · 同窗综合规格与前置接缝](/02-plan-and-slice/to-spec)
