---
title: 剧本 5 · 迷雾大项目探路匝道（/wayfinder）
order: 6
description: 基于 sandbox/.scratch/cross-border-fulfillment/ 完整演练超单会话容量迷雾大项目探路流：Chart 建图 + research 并行烧票 + 每会话 /clear 逐票消雾与 Fog of War 毕业 + 清图后汇入 /to-spec 坍缩。
---

# 剧本 5 · 迷雾大项目探路匝道（`/wayfinder`）

> **一句话心智**：当一个大目标充满未知，**连“把需求和架构定下来”本身都远超单个 150k 聪明区会话容量**时，别拿 `/grill-with-docs` 硬扛，也别用 `/to-tickets` 提前画一墙注定作废的瀑布开发票。切入汇入匝道 1——`/wayfinder`，**先产出决策地图、高频用 `research` 与 `prototype` 证伪假设，直到迷雾散尽再经 `/to-spec` 汇入主干流**。

## 1. 剧本任务书与多会话边界全景

| 维度 | 说明 |
| :--- | :--- |
| **靶场锚点** | `sandbox/.scratch/cross-border-fulfillment/`（真实离线地图 `map.md` + 决策票 `01-currency-rounding-policy.md` & `02-customs-clearance-state-machine.md`） |
| **实战目标** | 在不动一行生产业务代码的前提下，跨越多个独立会话逐票收敛“跨境多币种舍入策略”“清关滞留期退款状态机”与战争迷雾中的“跨境税费口径”，最终清图坍缩进主干流 |
| **核心技能组合** | **Session 1（Chart 建图）**：[`/wayfinder`](/02-plan-and-slice/wayfinder)（双调 [`grilling`](/01-align-and-model/grilling) + [`domain-modeling`](/01-align-and-model/domain-modeling) → 两遍法建票 → 并发派生 [`research`](/01-align-and-model/research) 子代理烧完调研票）<br>**Session 2..N（逐票消雾，每窗 `/clear` 严格只解 1 票）**：`/wayfinder #<map>` → 认领 [`prototype`](/01-align-and-model/prototype) / `grilling` / `task` 票 → `Fog of War` 毕业<br>**清图汇入主干**：[`/to-spec`](/02-plan-and-slice/to-spec) `#<map>` → 同窗 [`/to-tickets`](/02-plan-and-slice/to-tickets) → `/clear` → [`/implement`](/03-build-and-debug/implement) 或 [`/implement-spec`](/03-build-and-debug/implement-spec) |
| **绝对红线** | 地图与子决策票只挂 `wayfinder:*` 标签，**严禁打 `ready-for-agent`**；清图前绝不交付业务代码；面向人类一律按标题名称引用 |

```mermaid
flowchart TB
    Fog["起点：模糊大目标（规划本身跨越多会话，存在大量 Fog of War）"] --> S1["Session 1 · Chart 建图：/wayfinder {跨境履约扩展}<br/>1. 双调 grilling + domain-modeling 钉死 Destination<br/>2. 广度优先扫描（若无迷雾立即停手改回 /grill-with-docs）<br/>3. 创建 low-res 索引地图 map.md（不列 Open 子票）<br/>4. 两遍法建首批清晰决策票 + 挂阻塞边（绝不打 ready-for-agent）<br/>5. 唯一并发例外：立刻并行派 research 子代理烧完所有 research 票<br/>   并推送至不合并分支 research/{name} → Session 1 到此止步"]

    S1 --> Clear1["★ 阶段边界：/clear"]

    Clear1 --> S2["Session 2 · 逐票消雾（严格 1 会话 1 票）：/wayfinder #{map}<br/>• 加载低分辨率 Map → 自动抓取前沿首票（清关状态机原型）<br/>• 第一动作 Claim 认领 → 按 Type: prototype 造抛弃式逻辑原型证伪<br/>• 写 Resolution Comment → 关票 → Map Decisions so far 追加 1 行指针<br/>• 毕业 Fog of War 中的“跨境税费口径”为新决策票 / 越界项移入 Out of scope"]

    S2 --> More{"还有未关闭决策票<br/>或待毕业迷雾?"}
    More -- "是（每张票 /clear 开全新会话）" --> S2
    More -- "否（地图清空，路径彻底清晰）" --> ClearEnd["★ 阶段边界：/clear 进入主干坍缩"]

    ClearEnd --> Spec["必须经由 /to-spec #{map} 坍缩全部分散决策与原型指针<br/>→ 同窗 /to-tickets 拆实施切片 → /clear → /implement 或 /implement-spec"]
```

---

## 2. 跨会话串联核心实录（建图 → 并发烧调研 → 逐票原型消雾 → 坍缩进 `/to-spec`）

<AgentReplay
  title="跨境履约多币种迷雾探路：跨 3 个独立会话清空地图并汇入主干实录"
  skill="/wayfinder → /to-spec"
  badge="sandbox/.scratch/cross-border-fulfillment/"
  caption="核心看点：重点看 Session 1 建图后如何自动并发烧完调研票并立刻停手，以及 Session 2/3 如何始终只读低分辨率 Map 并在清图后强制经 /to-spec 坍缩。"
>

<ReplayTurn role="user" meta="Session 1 · Chart 建图">

/wayfinder 我们要在电商履约体系上规划“跨境履约与多币种结算”扩展（涉及非两位小数币种、汇率舍入、清关滞留期退款与跨境税费），请先帮我建决策地图。

</ReplayTurn>

<ReplayTurn role="tool" summary="Session 1 收尾：建 map.md + 两遍法建 2 张子决策票 + 并发派生 research 子代理烧完 01 号货币调研票" meta="Chart + Concurrent Research Exception">

```text
已创建地图：sandbox/.scratch/cross-border-fulfillment/map.md
首批决策票（仅标 Type:，严禁标记 ready-for-agent）：
- [跨境多币种最小单位与汇率舍入策略调研] (Type: research) -> 已由独立窗口子代理并发调研完结（Status: resolved），回填 ISO 4217 最小单位 + HALF_EVEN + 原币种零元兜底结论至 map.md 索引
- [清关状态机与滞留期间退款交互原型验证] (Type: prototype, Blocked by: 01) -> 已随 01 解决自动解锁进入 Frontier！
战争迷雾（Not yet specified）：跨境税费由平台代扣还是到付（待清关原型收口后再毕业）
明确超界（Out of scope）：本期不涉及真实第三方报关网关对接与外汇对冲清分
```

</ReplayTurn>

<ReplayTurn role="system" label="Session 1 止步 → /clear 开启 Session 2" meta="每会话最多解 1 票">

建图阶段严格到此结束，不手解 02 号原型票。执行 `/clear` 开全新窗口推进下一票。

</ReplayTurn>

<ReplayTurn role="user" meta="Session 2 · 逐票消雾（不指定票号）">

/wayfinder sandbox/.scratch/cross-border-fulfillment/map.md

</ReplayTurn>

<ReplayTurn role="agent" meta="Session 2 · 认领前沿首票 → prototype 证伪 → 毕业迷雾新票">

已加载低分辨率地图并认领前沿首票 **[清关状态机与滞留期间退款交互原型验证]**（`Status: claimed`）。

1. 按 `Type: prototype` 调用 [`prototype`](/01-align-and-model/prototype) 生成单文件逻辑原型，与业务方实操确认：`CUSTOMS_HOLD` 查验滞留期内允许买家申请全额退款且自动发退运指令，状态机无死锁；
2. 已将结论与归档原型分支指针写入 Resolution，关闭该票并在 `map.md` 的 `Decisions so far` 追加 1 行指针；
3. 原来挂在 `Not yet specified` 的战争迷雾“跨境税费代扣还是到付”此刻已清晰到可以精确发问——已将其**毕业**为新决策票 `03`（`Type: grilling`）并从迷雾区清除。

本会话已解完 1 张票，按纪律在此停止；请 `/clear` 开启 Session 3 收口最后 1 张税费决策票。

</ReplayTurn>

<ReplayTurn role="system" label="Session 3 解决完 03 号票、地图清空 → /clear 后坍缩进主干流" meta="清图交接主干">

地图中已无任何 Open 子票与待毕业迷雾。开启全新窗口执行 `/to-spec sandbox/.scratch/cross-border-fulfillment/map.md`：Agent 沿着 `map.md` 里的上下文指针逐一读取全部已关闭决策票的 Answer 与原型状态机片段，一次性无损坍缩成完整规格并前置钉死公共测试接缝，接着同窗跑 `/to-tickets` 正式进入代码实施期！

</ReplayTurn>

</AgentReplay>

---

## 3. 靶场离线样板检视与验收命令

```bash
# 1. 检视低分辨率探路地图（确认只留 5 大分区与 1 行指针，绝不内联答案全文）
cat sandbox/.scratch/cross-border-fulfillment/map.md

# 2. 检视已闭环的 research 决策票与前沿待认领的 prototype 决策票
cat sandbox/.scratch/cross-border-fulfillment/issues/01-currency-rounding-policy.md
cat sandbox/.scratch/cross-border-fulfillment/issues/02-customs-clearance-state-machine.md
```

### 关联单技能精读与下一剧本

- **本剧本涉及单技能**：[`/wayfinder`](/02-plan-and-slice/wayfinder) · [`grilling`](/01-align-and-model/grilling) · [`domain-modeling`](/01-align-and-model/domain-modeling) · [`research`](/01-align-and-model/research) · [`prototype`](/01-align-and-model/prototype) · [`/to-spec`](/02-plan-and-slice/to-spec) · [`/to-tickets`](/02-plan-and-slice/to-tickets) · [`/implement`](/03-build-and-debug/implement) · [`/implement-spec`](/03-build-and-debug/implement-spec)
- **下一剧本**：如何处理外部提报的杂乱工单/PR，以及在研发途中撞上密钥墙或知识盲区怎么办？进入压轴篇 [剧本 6 · 外来工单分流与独立工具锦囊](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit)
