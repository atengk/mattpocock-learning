---
title: 剧本 1 · 主干单会话直通流（order）
order: 2
description: 基于 sandbox/order 演示日常最高频的小/中需求主干直通流：/grill-with-docs（含 /wait-what 即时纠偏）→ 同窗 Continue 跳过 Spec/Tickets → /implement（内驱 tdd + code-review）→ pr。
---

# 剧本 1 · 主干单会话直通流（`sandbox/order`）

> **一句话心智**：日常研发 60% 以上都是边界清晰、单个 **~150k 聪明区（Smart Zone）** 就能一口气写完的小/中需求。此刻最专业的做法不是机械补一份 Spec 和 5 张工单，而是**同窗 `Continue` 直通 `/implement`，把零失真的一手推演直接转化为双适配器全绿代码**。

## 1. 剧本任务书与阶段边界全景

| 维度 | 说明 |
| :--- | :--- |
| **靶场锚点** | `sandbox/order/`（深模块 `FulfillmentOrderModule` + `OrderStore` 双适配器 `InMemoryOrderStore` & `JpaOrderStore` + `FulfillmentOrderModuleContractTest` 16 测） |
| **实战目标** | 在既有 `FulfillmentOrderModule` 深模块中补强“支付前撤单释放锁定券 + 终态二次撤单防重”边界，并确保内存与 H2/JPA 双适配器共享契约测试 100% 同步通过 |
| **核心技能组合** | [`/grill-with-docs`](/01-align-and-model/grill-with-docs)（内驱 [`grilling`](/01-align-and-model/grilling) + [`domain-modeling`](/01-align-and-model/domain-modeling)）→ 中途插播 [`/wait-what`](/01-align-and-model/wait-what) → **同窗 `Continue`** → [`/implement`](/03-build-and-debug/implement)（内驱 [`tdd`](/03-build-and-debug/tdd) + [`code-review`](/04-review-and-evolve/code-review)）→ [`pr`](/04-review-and-evolve/pr) |
| **刻意跳过项** | **跳过 `/to-spec` 与 `/to-tickets`**（因无需跨会话保存上下文，强写规格反而引入二手摘要漂移）；**跳过 `/retro`**（若过程丝滑无波折不必强行复盘） |

```mermaid
flowchart LR
    S0["起点：仓库内清晰小需求<br/>（预估整轮总消耗小于 90k tokens）"] --> S1["1. /grill-with-docs<br/>双调 grilling + domain-modeling<br/>Inline 更新 sandbox/GLOSSARY.md"]
    S1 -.->|"AI 突然飙架构黑话"| WW["内联急救：/wait-what<br/>（短句 + 词汇表重述，保持 Continue）"]
    WW -.-> S1
    S1 --> Boundary{"阶段边界判定<br/>5 选 1 顺位 1：Continue"}
    Boundary -->|"同窗不断窗！明示按刚才共识实施<br/>（跳过 /to-spec 与 /to-tickets）"| S2["2. /implement<br/>• 在 FulfillmentOrderModule 公共接缝跑 tdd<br/>• 同步跑通 InMemory + JPA 双适配器契约<br/>• 提交后以固定点跑 code-review 双轴评审"]
    S2 --> S3["3. pr（模型自主触发）<br/>最小视觉 Diff + 双适配器实测 Evidence<br/>+ Two-way Door 评估"]
```

---

## 2. 端到端串联实录（含 `/wait-what` 插播与同窗直通）

<AgentReplay
  title="sandbox/order 主干单会话直通流：拷打 → 纠偏 → 同窗 Continue 直达交付"
  skill="/grill-with-docs → /implement"
  badge="单会话直通 · ~65k tokens 闭环"
  caption="核心看点：重点观察①中途听不懂黑话时零成本插播 /wait-what；②达成共识后绝不 /clear、跳过 Spec/Tickets，且输入 /implement 时显式声明“按刚才对话达成的方案实施”。"
>

<ReplayTurn role="user" meta="Step 1 · 主干入口 /grill-with-docs">

/grill-with-docs 我要在 `sandbox/order` 的 `FulfillmentOrderModule` 上补齐“支付前撤单自动释放锁定券”和“已支付/终态误调撤单拒绝”规则，预计 50 行代码以内，帮我先对齐边界。

</ReplayTurn>

<ReplayTurn role="agent" meta="Step 1 · 拷打中突然冒出一段黑话（触发插播契机）">

为了保障聚合根状态机的逆向幂等补偿与券权益投影一致性，建议在非落账终态迁移管道上对挂接券槽位实施条件回滚释放标记，并阻断落账态之后的非清算撤单通路……

</ReplayTurn>

<ReplayTurn role="user" meta="插播纠偏 · /wait-what（同窗不切窗）">

/wait-what

</ReplayTurn>

<ReplayTurn role="agent" meta="按 sandbox/GLOSSARY.md 短句重述并抛出决策前沿">

抱歉说绕了！按 `sandbox/GLOSSARY.md` 直白说，我们只确认 2 件事（回复 `yes` 即可采纳）：

❓ **Q1** - **支付前撤单（`Cancel Before Payment`）释券标记**：仅当订单处于 `CREATED` 且 `lockedCouponId != null` 时，`cancelBeforePayment` 将状态变为 `CANCELLED` 并把 `couponReleased` 置为 `true`；无锁定券时 `couponReleased` 保持 `false`。是否确认？
➡️ 推荐采纳，精确区分“无券”与“已释券”。

❓ **Q2** - **已支付或终态调用撤单**：处于 `PAID` / `ALLOCATED` / `SHIPPED` / `COMPLETED` / `CANCELLED` / `REFUNDED` 时调用 `cancelBeforePayment`，一律抛 `InvalidOrderTransitionException`（不静默转调支付后全额退款）。是否确认？
➡️ 推荐采纳，与严格状态机及 `sandbox/GLOSSARY.md` 完全一致。

</ReplayTurn>

<ReplayTurn role="user" meta="Step 2 · 达成共识，阶段边界选 Continue（跳过 Spec/Tickets）">

Q1 yes，Q2 yes！现在窗口才用了 35k tokens，不需要写 Spec 或拆票了。`/implement` 按刚才对话达成的方案实施。

</ReplayTurn>

<ReplayTurn role="tool" summary="调用 tdd 在 FulfillmentOrderModule 公共接缝写契约测试 → 双适配器同跑转绿 → 提交后相对基线跑双轴 code-review" meta="Step 2 · /implement（tdd + code-review）">

```bash
# 1. 在 FulfillmentOrderModuleContractTest 中新增撤单释券与非法跃迁契约断言（零 Mock、零直查 H2 表）
# 2. 在 FulfillmentOrder.cancelBeforePayment 落盘最小实现，分别通过 InMemory 与 JpaOrderStore 双适配器运行
cd sandbox
mvn test -Dtest=InMemoryFulfillmentOrderModuleTest,JpaFulfillmentOrderModuleTest
# Tests run: 16, Failures: 0, Errors: 0 — BUILD SUCCESS

# 3. 跑默认完整套件确认零跨包回归
mvn test
# Tests run: 26, Failures: 0, Errors: 0 — BUILD SUCCESS

# 4. 提交至当前分支，随后以开工前 Commit 为固定点并行执行 Standards + Spec 双轴 code-review（零阻断项）
git commit -m "feat(order): 完善支付前撤单释券标记与终态非法撤单拦截"
```

</ReplayTurn>

<ReplayTurn role="user" meta="Step 3 · 生成 PR 正文（自动触发 pr 规范）">

很好，按 `pr` 规范帮我生成这份提交的 PR 正文（不要替我 push）。

</ReplayTurn>

<ReplayTurn role="agent" meta="Step 3 · 输出最小视觉 Summary + Evidence + Two-way Door">

已按 `pr` 规范生成正文：Summary 用 4 行状态跃迁 Diff 讲清 `CREATED → CANCELLED (couponReleased)` 规则；Evidence 附 `InMemoryFulfillmentOrderModuleTest` + `JpaFulfillmentOrderModuleTest` 双适配器 16/16 与全套基线 26/26 实测输出；Merge Danger 定级为 **`Door: two-way`**、**`Blast Radius: isolated`**（仅限 `sandbox/order/` 自治包）。

</ReplayTurn>

</AgentReplay>

---

## 3. 靶场亲手验收与复盘要点

立即在 `sandbox/` 运行双适配器共享契约测试，感受单一公共接缝（`FulfillmentOrderModule`）+ 内存/H2 双适配器（`OrderStore`）的高杠杆：

```bash
cd sandbox

# 1. 单独跑内存与 H2/JPA 双适配器共享契约测试（各跑 8 项契约 = 16 测全绿）
mvn test -Dtest=InMemoryFulfillmentOrderModuleTest,JpaFulfillmentOrderModuleTest

# 2. 跑通完整默认基线（26/26 全绿）
mvn test
```

<VpImage
  src="/screenshots/sandbox-default-green.png"
  alt="sandbox 默认基线测试 26/26 全绿终端截图"
  caption="默认基线实景对照：包含 order 双适配器契约 16 测、legacy 行为锁定 5 测与 Money 值对象 5 测，100% 绿灯。"
/>

### 本剧本 3 条核心防踩坑总结

1. **绝不为小改动生造 Spec 与工单**：聪明区余量充足且单会话能落地时，同窗 `Continue` 保留一手源才是最优解；
2. **同窗接 `/implement` 必带一句引导**：写明“按刚才对话达成的方案实施”，防止模型四处寻找不存在的工单文件；
3. **听不懂当场 `/wait-what`，绝不带着糊涂回 `yes`**：3 秒钟重述省下整轮返工。

### 关联单技能精读与下一剧本

- **本剧本涉及单技能**：[`/grill-with-docs`](/01-align-and-model/grill-with-docs) · [`grilling`](/01-align-and-model/grilling) · [`domain-modeling`](/01-align-and-model/domain-modeling) · [`/wait-what`](/01-align-and-model/wait-what) · [`/implement`](/03-build-and-debug/implement) · [`tdd`](/03-build-and-debug/tdd) · [`code-review`](/04-review-and-evolve/code-review) · [`pr`](/04-review-and-evolve/pr)
- **下一剧本**：需求大到单窗口写不完怎么办？进入 [剧本 2 · 主干跨会话串行 vs 并发流（`coupon`）](/06-capstone-lab/playbook-02-multi-session-and-concurrency)
