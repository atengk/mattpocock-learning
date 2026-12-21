---
title: 剧本 4 · 存量架构养护与宽重构（legacy）
order: 5
description: 基于 sandbox/legacy 五层浅模块与零 CDN 离线 HTML 诊断报告，完整演练老库冷启动词表 → /improve-codebase-architecture 报告选型 + Design It Twice → 汇入主干并执行 Expand–Contract 宽重构。
---

# 剧本 4 · 存量架构养护与宽重构（`sandbox/legacy`）

> **一句话心智**：接手一团五层透传、13 参数满天飞的存量代码时，最忌讳直接让 AI “重构一下这个包”——没有领域词汇锚点与范围控制，AI 只会把旧垃圾换成新垃圾。正确打法是**先冷启动词汇表 → 再跑不改一行代码的架构诊断报告挑 1 项拷打收敛 → 用 `Design It Twice` 选出深接口 → 最后汇入主干按 Expand–Contract 安全落地**。

## 1. 剧本任务书与阶段边界全景

| 维度 | 说明 |
| :--- | :--- |
| **靶场锚点** | `sandbox/legacy/`（6 文件五层透传浅模块 + `LegacyCheckoutFacadeTest` 5 项默认绿灯行为锁定测试）+ 零 CDN 诊断报告 `/demos/legacy-architecture-report.html` + `sandbox/solutions/legacy/` |
| **实战目标** | 在零破坏 5 项既有行为锁定测试的前提下，通过删除测试物理移除 4 个零杠杆浅包装类，收敛出高内聚深模块，并演练全库改签名时的 **Expand–Contract** 宽重构切片策略 |
| **核心技能组合** | 老库冷启动 [`/grill-with-docs`](/01-align-and-model/grill-with-docs)（[`domain-modeling`](/01-align-and-model/domain-modeling) 建初版 `GLOSSARY.md`）→ [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture)（[`codebase-design`](/04-review-and-evolve/codebase-design) 词表 + 删除测试 + `Design It Twice` 并发对比）→ 汇入主干 [`/to-spec`](/02-plan-and-slice/to-spec) → [`/to-tickets`](/02-plan-and-slice/to-tickets)（**宽重构 `Expand–Contract` 例外**）→ `/clear` → [`/implement`](/03-build-and-debug/implement)（[`code-review`](/04-review-and-evolve/code-review)）→ [`pr`](/04-review-and-evolve/pr) |

```mermaid
flowchart TB
    Old["起点：五层浅模块老代码（或大需求动手前预重构）"] --> Cold["可选前置（无文档老库）：/grill-with-docs<br/>先梳理初版 GLOSSARY.md（报告质量跃升一个量级）"]
    Cold --> Clear0["/clear 或同窗进入周期养护"]
    Clear0 --> Arch["1. /improve-codebase-architecture（全程不改一行源码！）<br/>• YAGNI 热点定向 + 删除测试扫描<br/>• 生成可视化对比 HTML 报告（3 张候选卡片 + Top Recommendation）<br/>• 人类仅选 1 项进入 grilling + domain-modeling 单项拷打<br/>• 可选触发 codebase-design 的 Design It Twice（3+ 子代理对比新接口）"]

    Arch --> Main["2. 单项决策收敛后重新汇入主干流（同窗 Continue）：<br/>/to-spec（锁行为安全网接缝 LegacyCheckoutFacade）<br/>→ /to-tickets（面对大量旧调用方，启用宽重构 Expand–Contract 例外！）"]

    Main --> EC["Expand–Contract 三段切片：<br/>• 票 1 (Expand)：内部删 4 层浅类收口深模块，新增 CheckoutCommand，<br/>  同时保留旧 13 参 checkoutOrder 作薄委托桥（测试 100% 绿）<br/>• 票 2..K (Migrate)：按目录/包爆炸半径分批迁调用方（批批绿）<br/>• 票 K+1 (Contract)：零旧调用方后删除 13 参旧签名"]

    EC --> Clear1["★ 阶段边界：/clear → 逐票 /implement + code-review → pr (Two-way Door)"]
```

---

## 2. 离线诊断报告与浅→深架构对比可视化锚点

<VpLinkCard
  title="立即体验本剧本诊断产物：commerce-sandbox 架构深化诊断报告（零 CDN）"
  desc="完整呈现 sandbox/legacy/ 的 3 张候选卡片（五层收敛 / 13 参收窄 / 剥离伪接缝）、ADR-0002 警示与 Top Recommendation"
  href="/demos/legacy-architecture-report.html"
  icon="i-lucide-file-bar-chart-2"
  badge="离线可点 · 新窗打开"
/>

<VpImage
  src="/diagrams/05-shallow-vs-deep-module.png"
  alt="浅模块五层透传（legacy/）与深模块单一接缝（order/）架构对比图"
  caption="深化方向标尺：用 Deletion Test 删掉全部零杠杆透传壳，让复杂性收口在极窄高杠杆接口背后。"
/>

---

## 3. 串联核心回合实录（冷启动 → 诊断选型 → `Design It Twice` → `Expand–Contract` 落地）

<AgentReplay
  title="sandbox/legacy 周期养护与宽重构串联实录"
  skill="/improve-codebase-architecture → /to-tickets (Expand–Contract)"
  badge="sandbox/legacy · 架构养护闭环"
  caption="核心看点：重点看“巡检不改代码、每次只推 1 项”如何避免失控大改，以及 Expand–Contract 如何让全库改签名保持批批绿灯。"
>

<ReplayTurn role="user" meta="Step 1 · 架构巡检（已提前有 sandbox/GLOSSARY.md 与 ADR-0002）">

/improve-codebase-architecture 聚焦 `sandbox/legacy/`，我想在大需求动手前先把它从五层透传理顺。

</ReplayTurn>

<ReplayTurn role="agent" meta="Step 1 · 输出可视化报告并暂停等挑 1 项">

离线诊断报告已生成（3 项候选 + 零源码改动）：**Top Recommendation** 为联合深化**候选 1**（删 4 层浅包装类收口深模块）与**候选 2**（收窄 13 参数宽接口）；候选 3（剥离单适配器伪 Repository）已标明遵守 `ADR-0002` 不并入 `order/OrderStore`。请问选哪一项深入？

</ReplayTurn>

<ReplayTurn role="user" meta="Step 2 · 选中候选 1+2 并要求 Design It Twice 对比接口">

选候选 1 + 2！用 `codebase-design` 的 `Design It Twice` 给我并发出 3 套新接口方案对比，再直接同窗进 `/to-spec` 和 `/to-tickets`（假设外部还有上百处旧调用方在调 `checkoutOrder` 13 参数签名）。

</ReplayTurn>

<ReplayTurn role="tool" summary="3 个独立子代理并发完成 Design It Twice → 拍板强类型 CheckoutCommand + 旧签名薄桥 → 同窗 /to-spec 与 /to-tickets（Expand–Contract）" meta="Design It Twice + Expand–Contract">

```text
[Design It Twice 胜出方案]
- 保留单一公共接缝 LegacyCheckoutFacade，删除全部 4 个浅包装类（Manager / DiscountHelper / Validator / Repository）
- 新增强类型 CheckoutCommand + CouponOffer 不可变记录作为主接口
- 旧 13 参数 checkoutOrder(...) 退化为薄委托桥，确保 LegacyCheckoutFacadeTest 5 项行为锁定零修改全绿

[/to-tickets 宽重构切片方案（Expand–Contract）]
- Ticket 01 [Expand]：落地深模块内部收敛 + 删除 4 个浅类 + 保留旧 13 参薄桥（CI 全绿）
- Ticket 02 [Migrate · Batch A]：按调用包分批迁移调用方至 checkout(CheckoutCommand)（Blocked by: 01，CI 保持全绿）
- Ticket 03 [Contract]：确认零旧调用方后删除 13 参数旧方法（Blocked by: 02，CI 全绿）
```

</ReplayTurn>

<ReplayTurn role="system" label="阶段边界动作：/clear 后逐票 /implement → pr" meta="受控交付">

清窗后执行 Ticket 01，删除 4 个中间类后 `mvn clean test` 依旧 26/26 全绿，最终按 `pr` 规范输出文件树/调用链 Diff 与 `Two-way Door` 评估（参见 [`pr` 实战页完整 PR 正文范例](/04-review-and-evolve/pr)）。

</ReplayTurn>

</AgentReplay>

---

## 4. 靶场删除测试（Deletion Test）亲手验收命令

```bash
cd sandbox

# 1. 落地 Ticket 01（Expand 阶段）：替换深模块并物理删除全部 4 个浅包装类
cp solutions/legacy/LegacyCheckoutFacade.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyCheckoutFacade.java
rm src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyCheckoutManager.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyDiscountHelper.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyOrderValidator.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyCheckoutRepository.java

# 2. 零修改 LegacyCheckoutFacadeTest 跑全量回归，验证 5/5 行为锁定 + 26/26 全绿！
mvn clean test

# 3. 演练完毕一键还原靶场原貌
git checkout -- src/main/java/io/github/atengk/mattpocock/sandbox/legacy/
```

### 关联单技能精读与下一剧本

- **本剧本涉及单技能**：[`/grill-with-docs`](/01-align-and-model/grill-with-docs) · [`domain-modeling`](/01-align-and-model/domain-modeling) · [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture) · [`codebase-design`](/04-review-and-evolve/codebase-design) · [`/to-spec`](/02-plan-and-slice/to-spec) · [`/to-tickets`](/02-plan-and-slice/to-tickets) · [`/implement`](/03-build-and-debug/implement) · [`code-review`](/04-review-and-evolve/code-review) · [`pr`](/04-review-and-evolve/pr)
- **下一剧本**：如果面临的是跨越数天、迷雾重重的超大型新领域探索？进入 [剧本 5 · 迷雾大项目探路匝道（`/wayfinder`）](/06-capstone-lab/playbook-05-wayfinder-fog-exploration)
