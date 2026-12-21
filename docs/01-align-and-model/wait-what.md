---
title: /wait-what · 对话失焦即时重述纠偏
order: 6
description: 源码仅 3 行的对话内联急救器：当 AI 开始堆砌架构黑话或让你瞬间迷失上下文时当场打断，强制用简化技术表达与 GLOSSARY.md 统一领域语言重述。
---

# `/wait-what` · 对话失焦即时重述纠偏

写代码或拷打需求到第 6 轮时，AI 常常突然进入“架构师附体”状态——一口气抛出一大段塞满抽象名词、自造缩写与跨层隐喻的长回复。此时不要硬着头皮点 `yes`（带着误解继续跑只会让后面全盘歪掉），直接甩一句 **`/wait-what`** 让它立刻踩刹车、说人话。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 独立情境工具 · 对话内联急救器（Standalone Inline Interjection）· **User-invoked**（`disable-model-invocation: true`） |
| **源码调用关系** | **显式调用谁**：无（被动读取根目录 `GLOSSARY.md`，多上下文仓库按 `GLOSSARY-MAP.md` 定位子域词表）<br>**被谁调用**：无（由人类在任意技能执行中途发现听不懂时随时插播） |
| **阶段边界守则** | **永远 `Continue`**。它是一个轻量级会话内插播动作，用来校准人类与 AI 的同频认知，绝不要因为一时没听懂就慌忙 `/clear` 或 `/compact` 丢掉一手上下文 |
| **触发指令** | `/wait-what`（可附加你卡壳的具体句子，例如 `/wait-what 刚才“逆向状态补偿与锁券投影”到底在说什么？`） |
| **核心产物** | 无文件落盘；产出一段附带少量前情上下文、采用简化技术表达且严格对齐 `GLOSSARY.md` 术语的重述说明 |
| **上游 `v1.3.2` 源码** | [`skills/productivity/wait-what/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/productivity/wait-what/SKILL.md) |
| **所属组合剧本** | [剧本 1 · 主干单会话直通流（中途插播示范）](/06-capstone-lab/playbook-01-single-session-main-flow) |

---

## 2. 一图看懂流程：3 行源码背后的两个强约束

上游 `wait-what/SKILL.md` 全文只有一句干脆的提示词，却藏着两条极精准的表达纪律：

1. **ASD-STE100 简化技术英语（Simplified Technical English）风格**：航空航天维修手册用来消除歧义的写作标准——**短句（每句一个动作）、主动语态、一词一义、拒绝花哨同义词替换与嵌套从句**（在中文协作中即大白话短句 + 明确主语与动作）；
2. **强制锚定 `GLOSSARY.md` 统一领域语言**：把 AI 刚才自造的黑话全部翻译回项目词汇表里已经约定好的规范名词。

```mermaid
flowchart LR
    Drift["任意技能中途<br/>AI 输出堆砌黑话 / 跳过前情 / 自造别名"] --> Stop["人类当场输入 /wait-what<br/>（绝不盲目回复 yes）"]
    Stop --> ReadGloss["Agent 被动读取 GLOSSARY.md<br/>（多上下文则按 GLOSSARY-MAP.md 查子域）"]
    ReadGloss --> Repitch["按 3 条铁律重新表达：<br/>1. 补一小段前情上下文<br/>2. 简化技术表达（短句 / 主动语态 / 零黑话）<br/>3. 强制替换回统一领域术语"]
    Repitch --> Align{"人类彻底听懂?"}
    Align -- "否（再追问细节）" --> Stop
    Align -- "是" --> Continue["原会话 Continue 回到被打断的技能主线"]
```

---

## 3. 沙盒实战剧本：刹住“架构黑话”，拉回 `sandbox/GLOSSARY.md`

下面还原在 `sandbox/` 讨论订单与优惠券联动时，Agent 突然开始飙一串“Saga 补偿、券资产投影、终态幂等收敛”黑话，开发者果断输入 `/wait-what` 将对话一秒拉回清晰可控状态的真实回合。

<AgentReplay
  title="拷打中途打断黑话，强制对齐 sandbox/GLOSSARY.md 重述"
  skill="/wait-what"
  badge="sandbox/order & sandbox/coupon"
  caption="对比上下两段 Agent 回复：技术事实分毫不差，但去掉抽象黑话并严格套用词汇表后，理解成本瞬间下降 80%。"
>

<ReplayTurn role="agent" meta="触发前 · 失焦长难句与黑话堆砌">

为了保证优惠资产投影在分布式履约生命周期中的最终一致性，我们建议在订单聚合根的逆向状态机迁移钩子中引入幂等补偿编排：当上游触发取消指令时，基于支付态分水岭做条件路由——未落账前执行预占券权益的原子回滚释放并跃迁至中止态，已落账后则屏蔽取消通道并收敛至全额资金逆向清算终态，同时确保折扣核算管道对超额面值实施非负截断保护。

</ReplayTurn>

<ReplayTurn role="user" meta="当场踩刹车">

/wait-what

</ReplayTurn>

<ReplayTurn role="tool" summary="读取 sandbox/GLOSSARY.md 对齐规范术语" meta="被动消费词表">

```text
命中规范术语：
- 履约订单（FulfillmentOrder）
- 支付前撤单（Cancel Before Payment）  [_Avoid_: 取消订单]
- 支付后全额退款（Full Refund）
- 用户券实例（UserCoupon）
- 零元兜底（Zero-Floor Protection）      [_Avoid_: 负金额截断]
```

</ReplayTurn>

<ReplayTurn role="agent" meta="重述后 · 前情 + 短句 + 统一领域语言">

抱歉，我刚才说太绕了。先补一下前情：我们正在确认**履约订单**（`FulfillmentOrder`）在取消和算价时的 3 条底线规则。用 `sandbox/GLOSSARY.md` 里的词直白说，只有这 3 件事：

1. **还没付钱时取消**：叫**支付前撤单**（`Cancel Before Payment`）。订单从 `CREATED` 变成 `CANCELLED`，系统把已经锁住的**用户券实例**（`UserCoupon`）释放回 `AVAILABLE`，买家还能再用。
2. **已经付钱后取消**：禁止走撤单，必须走**支付后全额退款（`Full Refund`）**。订单在 `PAID`、`ALLOCATED` 或 `SHIPPED` 状态都可以整单退款并变成 `REFUNDED` 终态，不做部分退款。
3. **优惠券面额比商品贵时**：触发**零元兜底（`Zero-Floor Protection`）**。实际优惠最多扣到和商品原价相等，买家实付 `0.00`，绝不会算出负数。

这样表述清楚了吗？没问题的话，我们继续刚才的问题。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

下次你在任何工程会话（无论是 `/grill-with-docs`、`diagnosing-bugs` 还是 `code-review`）里遇到 AI 给出让你皱眉的长段抽象回复时，立刻停下来演练 `/wait-what`；你也可以现在就在本仓库的 `sandbox/` 里主动制造一次对照实验：

```text
# 1. 先故意让 AI 用复杂词汇解释 sandbox/order 的双适配器设计
请从六边形架构与依赖倒置理论角度阐述 sandbox/order 中 OrderStore 的抽象意义。

# 2. 收到回复后，只发这一句
/wait-what
```

**验收标准**：
- 重述回复开头用 1–2 句交代了“我们刚才在讨论什么”（不默认你还记得三轮前的细节）；
- 全部长从句被拆成短句和编号条目，不再出现未定义的新黑话；
- 文中引用的核心名词（如“接缝（Seam）”“适配器（Adapter）”“履约订单”）与 `GLOSSARY.md` / `sandbox/GLOSSARY.md` 完全一致。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **听得一知半解却碍于省事直接回 `yes`**
   - 后果：你点头放行了一条自己都没完全明白的隐性假设，等到实现阶段才发现和业务预期南辕北辙。
   - 正解：只要脑子里闪过一秒“它这段到底啥意思”，立刻 `/wait-what`——零成本换取彻底同频。
2. **仓库里还没有 `GLOSSARY.md` 时担心 `/wait-what` 会报错**
   - 正解：`/wait-what` 对 `GLOSSARY.md` 是**软依赖**；即使词表不存在，它也会照常以简明直白短句重述，不会报错。
3. **用 `/wait-what` 来代替系统补课**
   - 症状：你不是没听懂 AI 的表述，而是根本不了解某个底层技术原理（比如 Spring 事务传播级别或 H2 行锁机制），连发 5 次 `/wait-what` 依然迷糊。
   - 正解：如果发现是自身知识盲区需要系统学习，请按官方路径用 [05 阶段 `/handoff` + `/teach`](/05-collab-and-meta/) 切去独立学习目录补课，而不是在业务窗口里无限追问概念课。

### 上下游联动

- **高频联用词表**：[domain-modeling · 统一词汇与三门禁 ADR](/01-align-and-model/domain-modeling)（词汇表越干净，`/wait-what` 重述越精准）
- **常见插入现场**：[/grill-with-docs · 仓库内需求拷打](/01-align-and-model/grill-with-docs)、[03 · 编码实现与闭环排障](/03-build-and-debug/)、[04 · 评审重构与架构演进](/04-review-and-evolve/)
- **知识盲区补课出口**：[05 · 跨会话协作与元技能（`/handoff` + `/teach`）](/05-collab-and-meta/)
