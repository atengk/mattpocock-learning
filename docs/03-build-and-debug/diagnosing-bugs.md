---
title: diagnosing-bugs · 6 阶段强门禁排障匝道
order: 5
description: 疑难 Bug、偶发并发缺陷与性能退化的 6 阶段强门禁排障匝道：强制先造秒级必红闭环再读代码、最小化、3–5 个可证伪假设、[DEBUG-xxxx] 单变量探针与正确接缝锁回归，结合 sandbox/buggy 16 线程并发超核销红绿截图实战。
---

# `diagnosing-bugs` · 6 阶段强门禁排障匝道

面对偶发并发超核销、难以复现的生产故障或莫名变慢的接口，AI（乃至很多人类工程师）最容易犯的致命错误就是：**连复现命令都还没造出来，就一头扎进代码里拍脑袋猜原因、连改三处碰运气**。`diagnosing-bugs` 是官方第三条汇入匝道——它用一套带铁血硬门禁的 6 阶段排查纪律，彻底终结“盲猜改代码”。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 汇入匝道 3 · 疑难 Bug 与性能退化强门禁排障器（On-ramp 3）· **Model-invoked**（无前导 `/`；当用户说“排查/调试/报错/挂了/变慢”时由模型自主激活，也可显式唤起） |
| **源码调用关系** | **显式调用谁**：**无**（**版本纠偏**：`v1.3.0`–`v1.3.1` PR #880/#1121 已正式移除旧版 Phase 6 自动交接 `/improve-codebase-architecture` 的违规指令，严守 Model-invoked 绝不可调用 User-invoked 的架构不变量）<br>**被谁调用**：无（自主激活，或经 [`/triage`](/02-plan-and-slice/triage) 浅复现后转入深查） |
| **阶段边界守则** | 全部 6 阶段在**同一未打断窗口**内完成；**Phase 6 清理提交完毕后，先别 `/clear`！** 趁排查踩坑的一手过程仍留在聪明区内，立刻同窗 **`Continue`** 运行 [04 阶段 `/retro`](/04-review-and-evolve/) 把根因沉淀为永久防线；**仅当 Phase 5 暴露出“代码缺少正确公共接缝无法锁住回归测试”时，才由人类另起 [04 阶段 `/improve-codebase-architecture`](/04-review-and-evolve/)** |
| **触发指令** | 直接描述故障现象并点名调试（如“请用 `diagnosing-bugs` 排查 `sandbox/buggy` 并发核销同一张券偶尔产生多条记录的问题”） |
| **核心产物** | 秒级必红复现闭环 → 正确接缝上的永久回归测试 → 精准修复与清理干净 `[DEBUG-xxxx]` 探针的提交（Commit 正文须写明命中的真实假设） |
| **上游 `v1.3.2` 源码** | [`skills/engineering/diagnosing-bugs/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/diagnosing-bugs/SKILL.md) |
| **所属组合剧本** | [剧本 3 · 疑难 Bug 闭环排障匝道（`sandbox/buggy`）](/06-capstone-lab/playbook-03-hard-bug-closed-loop) |

---

## 2. 一图看懂流程：前置脱敏红线 + 6 阶段强门禁（含性能退化分支）

```mermaid
flowchart TB
    Start["疑难 Bug / 偶发并发 Flake / 性能退化<br/>※ 全程前置 Redact 脱敏：凭据一律替换为 REDACTED 占位，用环境变量跑闭环"] --> P1["Phase 1 · 构造 Tight + Red-Capable 反馈闭环（决定 90% 成败！）<br/>10 级手段：单测→curl→CLI→无头浏览器→trace重放→桩→模糊→bisect→差分→HITL脚本<br/>偶发 Bug 需循环/并发/加压拉高复现率；贴出已跑且必红命令前严禁读代码猜因！"]
    P1 --> Gate1{"已跑出确定性、秒级、<br/>可无人值守的必红命令?"}
    Gate1 -- "穷尽手段仍无法构造" --> StopLoop["明确停手列明已试方案<br/>向人类申请环境/脱敏抓取日志/临时埋点许可<br/>（绝不无闭环盲猜！）"]
    Gate1 -- "是（放行！）" --> P2["Phase 2 · 稳定复现 + 最小化（Minimise）<br/>确认精确命中用户症状 → 逐项删减要素直到每项皆为承重墙"]
    P2 --> P3["Phase 3 · 输出 3–5 个带可证伪预测的排序假设<br/>格式：“若原因 X 成立，则改 Y 会消失 / 改 Z 会恶化”<br/>※ 唯一人工检查点（先给人类过目，人类 AFK 不阻塞）"]
    P3 --> P4{"属于功能错误<br/>还是性能退化?"}
    P4 -- "功能/并发 Bug" --> P4a["Phase 4 · 单变量插桩探测<br/>调试器优先于日志；所有临时日志必带唯一前缀 [DEBUG-xxxx]"]
    P4 -- "性能退化" --> P4b["Phase 4（性能分支）<br/>先建基准计时/Profile/执行计划再二分（先测后改，禁盲打日志）"]
    P4a --> P5
    P4b --> P5["Phase 5 · 在正确公共接缝（Seam）先写回归测试 → 施修 → 验绿<br/>• 强制变异造红必须 diff 验真；修完重跑原未最小化闭环<br/>• 若发现代码缺乏正确接缝：记录为架构发现，事后交人处理"]
    P5 --> P6["Phase 6 · 彻底清理与 Commit 留痕<br/>• 重跑原闭环确认消失 + grep 删尽所有 [DEBUG-xxxx] 与临时桩<br/>• Commit/PR 明确写出命中的真实假设"]
    P6 --> Next1["推荐闭环：同窗不 /clear 直接跑 /retro（沉淀永久防线）"]
    P6 -.->|"仅当 Phase 5 缺可测接缝"| Next2["人类另起 /improve-codebase-architecture"]
```

---

## 3. 沙盒实战剧本：`sandbox/buggy` 16 线程并发超核销 6 阶段排障实录

靶场 `sandbox/buggy` 的 `CouponRedemptionService.redeem` 刻意埋入了一处极具代表性的后端高并发缺陷：先非原子读取并校验 `RedeemableUserCoupon` 为 `AVAILABLE`，经 `5ms` 模拟持久化窗口后分别写回状态与核销记录（典型 Check-Then-Act 竞态）。如果只用单线程写测试，它永远 100% 绿灯；只有借助 `CyclicBarrier` 并发冲锋才能把偶发竞态变成秒级 100% 必红闭环！

### 3.1 实跑必红闭环 vs 原子互斥修复 2x 终端对照

<VpImage
  src="/screenshots/sandbox-bug-red.png"
  alt="sandbox/buggy 运行 mvn test -Plab-bug 经 16 线程屏障秒级必红的 2x 终端截图"
  caption="Phase 1–2 实景：使用 CyclicBarrier 同步 16 线程并发冲锋 3 轮，执行 mvn test -Plab-bug 在秒级内 100% 稳定复现同一用户券被超核销的缺陷。"
/>

<VpImage
  src="/screenshots/sandbox-bug-green.png"
  alt="sandbox/buggy 应用 ConcurrentHashMap.compute 单券键级原子互斥后运行 mvn test -Plab-bug 全绿的 2x 终端截图"
  caption="Phase 5–6 实景：将券快照与核销记录收口为不可变 CouponState 并通过 ConcurrentHashMap.compute 实现单券键级原子互斥后，16 线程 × 3 轮压测 100% 稳定转绿。"
/>

### 3.2 严格按 Phase 1 → Phase 6 推进的排障实录

<AgentReplay
  title="高并发优惠券超核销：严格遵守 6 阶段门禁排障实录"
  skill="diagnosing-bugs"
  badge="sandbox/buggy · -Plab-bug"
  caption="核心看点：注意 Phase 1 在读源码猜因前先拿到必红命令、Phase 3 先给 3 条可证伪假设请人过目、Phase 4 强制带 [DEBUG-7f2a] 标签、Phase 6 清净探针并把真实根因写进 Commit。"
>

<ReplayTurn role="user" meta="Round 1 · 提报并发偶发缺陷">

我们压测 `sandbox/buggy` 的优惠券核销时，发现高并发下同一张 `RedeemableUserCoupon` 会被扣多次、生成多条 `RedemptionRecord`，但单线程测怎么都复现不了。请按 `diagnosing-bugs` 彻底排查修复。

</ReplayTurn>

<ReplayTurn role="tool" summary="Phase 1–2：不急着猜因，先用 CyclicBarrier 16 线程 × 3 轮压测拿到秒级确定性必红命令并最小化" meta="Phase 1–2 · Tight Red Loop">

```bash
# Phase 1：执行紧反馈并发复现命令（秒级、确定性必红、零外部依赖）
cd sandbox
mvn test -Plab-bug -Dtest=CouponRedemptionConcurrencyTest#shouldAllowOnlyOneRedemptionUnderConcurrentContention

# [ERROR] Failures: 1
# 第 1 轮同一用户券 UC-CONC-ROUND-1 并发核销成功次数必须严格等于 1
# expected: 1
#  but was: 16
```

最小化核验：固定时钟 `FIXED_CLOCK`、单张 `AVAILABLE` 券、16 线程屏障同步只调用单一公共接缝 `CouponRedemptionService.redeem(...)`；去掉 `CyclicBarrier`（改为单线程）测试立即转绿，证实“多线程同时进入 `redeem`”为最小承重条件。

</ReplayTurn>

<ReplayTurn role="agent" meta="Phase 3 · 输出 3 条可证伪排序假设（人工检查点）">

Phase 1–2 已拿到秒级 100% 必红且最小化的复现命令（实测 16 线程同时成功，期望 `1` 实得 `16`）。在插桩前，我列出 **3 条带可证伪预测的排序假设**供你复核（如果你有补充线索可直接重排）：

1. **假设 H1（最可能）：`redeem` 存在非原子 Check-Then-Act 窗口**
   - *可证伪预测*：在读状态和写状态两处打 `[DEBUG-7f2a]` 探针，将观测到多个线程在任何线程写回 `REDEEMED` 之前同时读到 `AVAILABLE`；若把读写收口进单券键原子操作，并发超核销将 100% 消失。
2. **假设 H2：`RedeemableUserCoupon` 比较或 Map 键归一化不一致**
   - *可证伪预测*：若不同线程生成的 `normalizedCouponId` 哈希键不同，探针将打印出不同 Map Key；若 Key 完全一致则证伪 H2。
3. **假设 H3：核销记录容器 `redemptions` 与 `coupons` 两张 Map 更新失步导致重复追加**
   - *可证伪预测*：若 `coupons` 状态已原子切为 `REDEEMED` 仅 `redemptions` 多写，那么探针只会记录 1 次状态修改却有多次记录追加；否则证伪 H3。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

H1 高度可疑，直接按排序探测验证！

</ReplayTurn>

<ReplayTurn role="tool" summary="Phase 4：单变量注入 [DEBUG-7f2a] 探针命中 H1，证伪 H2/H3" meta="Phase 4 · Tagged Instrumentation">

```text
[DEBUG-7f2a] key=UC-CONC-ROUND-1 thread=pool-1-thread-3 readStatus=AVAILABLE
[DEBUG-7f2a] key=UC-CONC-ROUND-1 thread=pool-1-thread-7 readStatus=AVAILABLE
[DEBUG-7f2a] key=UC-CONC-ROUND-1 thread=pool-1-thread-1 readStatus=AVAILABLE
...（16 个线程使用完全相同的 key=UC-CONC-ROUND-1，全部在 5ms 模拟落库窗口前同时读到 AVAILABLE 并通过检查！）
=> 实锤命中 H1（Check-Then-Act 竞态），同时证伪 H2（键完全一致）与 H3（16 线程全部穿透状态检查）。
```

</ReplayTurn>

<ReplayTurn role="tool" summary="Phase 5–6：锁定公共接缝回归测试 → 应用单券键原子 compute 修复 → 验绿 → grep 清理全部 [DEBUG-7f2a]" meta="Phase 5–6 · Fix & Cleanup">

```diff
- private final Map<String, RedeemableUserCoupon> coupons = new ConcurrentHashMap<>();
- private final Map<String, List<RedemptionRecord>> redemptions = new ConcurrentHashMap<>();
+ private final Map<String, CouponState> couponStates = new ConcurrentHashMap<>();

  public RedemptionRecord redeem(String userCouponId, String buyerId, String orderId) {
-     RedeemableUserCoupon current = coupons.get(normalizedCouponId); // 非原子 Check
-     // ...校验后经过 5ms 持久化窗口，多线程同时通过检查
-     coupons.put(normalizedCouponId, current.markRedeemed());        // 非原子 Act
-     redemptions.computeIfAbsent(normalizedCouponId, ...).add(record);
+     couponStates.compute(normalizedCouponId, (key, state) -> {
+         // 在单券键临界区内原子完成 Check（存在性/归属/过期/ALREADY_REDEEMED）与 Act
+         ...
+         return new CouponState(current.markRedeemed(), List.of(record));
+     });
  }
```

```bash
# 1. 重跑并发回归测试 + 完整 -Plab-bug + 默认基线 mvn test（当前已在 sandbox/ 目录）
mvn clean test -Plab-bug   # Tests run: 2, Failures: 0, Errors: 0 — BUILD SUCCESS
mvn test                   # Tests run: 26, Failures: 0, Errors: 0 — BUILD SUCCESS

# 2. 清理全部调试探针并跨平台 git grep 零残留确认
git grep -n "DEBUG-7f2a" src/   # （无任何输出）

# 3. Commit 正文写明命中的真实假设 H1
git commit -m "fix(buggy): 通过单券键原子 compute 消除并发核销 Check-Then-Act 超核销缺陷"
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Phase 6 收尾 · 提醒同窗运行 /retro">

全部 6 阶段排查与清理均已闭环：
- 原 16 线程 × 3 轮并发复现命令已 100% 转绿，默认基线 `26/26` 全绿，`[DEBUG-7f2a]` 探针已清零；
- `CouponRedemptionService` 本身就是合格的高层公共接缝，无需额外拆接缝重构。

> **下一步阶段边界建议**：趁这次排查的一手挣扎过程还留在当前窗口，**先不要 `/clear`**，建议立刻同窗运行 [04 阶段 `/retro`](/04-review-and-evolve/)，把“多 Map 非原子 Check-Then-Act 并发防线”沉淀到评审标准或静态检查中。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

亲手在 `sandbox/` 跑一遍 Phase 1 必红复现与 Phase 5 参考修复转绿（体验零外部中间件下的秒级并发确定性）：

```bash
cd sandbox

# 1. Phase 1 必红闭环：16 线程 × 3 轮并发屏障冲锋（预期稳定 Failures: 1）
mvn test -Plab-bug

# 2. 对照外置参考修复（将双 Map 合并为 CouponState + ConcurrentHashMap.compute 原子更新）
cp solutions/buggy/CouponRedemptionService.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/buggy/CouponRedemptionService.java
mvn clean test -Plab-bug

# 3. 验证默认基线仍 26/26 全绿
mvn test

# 4. 演练完毕还原埋雷代码供后续复练
git checkout -- src/main/java/io/github/atengk/mattpocock/sandbox/buggy/CouponRedemptionService.java
```

**验收标准**：
- 修复前 `mvn test -Plab-bug` 每次运行均稳定复现并发超核销失败（与上方 RED 截图一致），而非“跑 10 次才偶发 1 次”；
- 替换参考修复后 `mvn clean test -Plab-bug` 输出 `Tests run: 2, Failures: 0, Errors: 0`（与上方 GREEN 截图一致），且 `CouponRedemptionService` 使用按券键隔离的 `compute` 而非全局粗粒度 `synchronized`。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **还没跑出红灯复现命令就开始通读源码、顺手改两行“看起来像 Bug 的代码”**
   - 后果：可能改错了地方、掩盖了真症状，或者修完根本无法证明 Bug 真消失了。
   - 正解：死守 Phase 1 门禁——**No red-capable command, no Phase 2**。实在构造不出闭环时坦诚停手向用户要环境或脱敏 Trace，绝不瞎猜。
2. **沿用旧资料，修完 Bug 后等着 `diagnosing-bugs` 自动启动 `/improve-codebase-architecture`**
   - 正解：上游 `v1.3.0`–`v1.3.1`（PR #880 & #1121）已明确移除此自动交接；现行标准动作是修完后**同窗跑 `/retro`**，仅当 Phase 5 明确暴露“缺乏可测接缝无法落回归测试”时，才由人类另起架构巡检。
3. **随手打了一堆 `System.out.println("here 1")` 忘了删干净，或把真实 Token 印进终端日志**
   - 正解：所有临时探针强制携带唯一前缀 `[DEBUG-xxxx]`，Phase 6 一条 `grep` 清零；任何命令与抓包输出先做 `<REDACTED>` 脱敏。
4. **遇到性能退化也套用“狂打调试日志”套路**
   - 正解：日志本身就会扭曲耗时！性能问题走 Phase 4 **性能分支**——先搭基准计时/Profile/查询计划，再做变量二分或 `git bisect`。

### 上下游联动

- **上游可能来源**：[`/triage · 外来工单与外部 PR 分流`](/02-plan-and-slice/triage)（浅复现后转入深度排障）或线上告警直接切入
- **必选推荐下游（清窗前同窗）**：[04 阶段 `/retro`（复盘防线与环境升级）](/04-review-and-evolve/)
- **条件分支下游（仅当 Phase 5 缺正确接缝）**：[04 阶段 `/improve-codebase-architecture`](/04-review-and-evolve/)
- **写回归测试的测试观参照**：[`tdd · 公共接缝红绿垂直切片`](/03-build-and-debug/tdd)
