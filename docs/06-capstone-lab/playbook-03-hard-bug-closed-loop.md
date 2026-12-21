---
title: 剧本 3 · 疑难 Bug 闭环排障匝道（buggy）
order: 4
description: 基于 sandbox/buggy 16 线程并发超核销埋雷区，完整演练 diagnosing-bugs 6 阶段强门禁排障 → 同窗清窗前 /retro 沉淀永久防线，以及缺接缝时另起架构巡检的条件分支。
---

# 剧本 3 · 疑难 Bug 闭环排障匝道（`sandbox/buggy`）

> **一句话心智**：面对高并发超核销或偶发线上故障，**千万别先走 `/grill-with-docs`，更别没造出红灯闭环就乱改代码**。直接切入汇入匝道 3——`diagnosing-bugs`；修完后也别傻等它自动跳架构重构（`v1.3.0`–`v1.3.1` 已正式移除该非法交接），而是**在清窗前同窗执行 `/retro`**，把这颗雷永远挡在门外。

## 1. 剧本任务书与阶段边界全景

| 维度 | 说明 |
| :--- | :--- |
| **靶场锚点** | `sandbox/buggy/`（`CouponRedemptionService` Check-Then-Act 埋雷实现 + `CouponRedemptionConcurrencyTest` 16 线程 × 3 轮 `CyclicBarrier` + `sandbox/solutions/buggy/` 参考修复） |
| **实战目标** | 用零猜想的 6 阶段门禁锁定并根治同一张 `RedeemableUserCoupon` 并发产生多条 `RedemptionRecord` 的严重资损缺陷，并将并发防线转化为环境复利 |
| **核心技能组合** | 汇入匝道 3 [`diagnosing-bugs`](/03-build-and-debug/diagnosing-bugs)（6 阶段门禁，前置 `<REDACTED>` 脱敏）→ **同窗不 `/clear`** → [`/retro`](/04-review-and-evolve/retro)（显式调用 [`writing-for-agents`](/05-collab-and-meta/writing-for-agents)）<br>**条件分支**：仅当 Phase 5 发现代码缺乏可测公共接缝无法落回归测试时，由人类另起 [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture) |

```mermaid
flowchart TB
    Bug["起点：压测/线上出现高并发超核销缺陷<br/>（单线程永绿，多线程偶发双扣）"] --> D1["1. diagnosing-bugs（全 6 阶段同窗闭环）<br/>• Phase 1：死磕出秒级必红命令（16 线程 CyclicBarrier）<br/>  ※ 无必红命令前严禁读源码猜因<br/>• Phase 2：最小化复现（确认多线程冲锋是最小承重条件）<br/>• Phase 3：输出 3–5 个可证伪排序假设请人过目<br/>• Phase 4：单变量 [DEBUG-xxxx] 探针精准命中根因<br/>• Phase 5：在 CouponRedemptionService 接缝先锁回归 → compute 原子修复<br/>• Phase 6：git grep 清光探针 + Commit 写明命中的真实假设"]

    D1 --> SeamCheck{"Phase 5 是否发现<br/>缺少正确可测接缝?"}
    SeamCheck -- "否（本靶场已有清晰公共接缝）" --> Retro["2. 清窗前同窗 Continue → /retro<br/>• 加载 writing-for-agents<br/>• 将并发竞态审查规则落入评审标准/静态检查<br/>• 绝不把长篇排障细节塞进 AGENTS.md"]
    SeamCheck -- "是（架构缺陷阻断回归锁死）" --> Arch["条件分支：修完本轮后由人类另起<br/>/improve-codebase-architecture 专项深化接缝"]
    Retro --> Clear["采纳环境改进后 /clear 结束闭环"]
```

---

## 2. 必红复现 vs 原子修复 2x 终端实景对照

<VpImage
  src="/screenshots/sandbox-bug-red.png"
  alt="sandbox/buggy 16 线程并发超核销 Phase 1 必红 2x 终端截图"
  caption="Phase 1 紧闭环实证：借助 CyclicBarrier 将低概率偶发并发 Bug 放大为秒级 100% 稳定必红信号。"
/>

<VpImage
  src="/screenshots/sandbox-bug-green.png"
  alt="sandbox/buggy 采用 ConcurrentHashMap.compute 单券键原子互斥后全绿 2x 终端截图"
  caption="Phase 5–6 验收实证：合并为不可变 CouponState + ConcurrentHashMap.compute 单券键级原子互斥后，16 线程 × 3 轮全绿。"
/>

---

## 3. 端到端串联实录（`diagnosing-bugs` → 同窗 `/retro` → 条件分支判断）

<AgentReplay
  title="sandbox/buggy 并发排障闭环：6 阶段强门禁 + 清窗前同窗 /retro 沉淀防线"
  skill="diagnosing-bugs → /retro"
  badge="sandbox/buggy · 匝道 3 闭环"
  caption="核心看点：重点看 Phase 6 结束后为什么不要急着 /clear，以及 /retro 如何把本次排障教训精准分流到评审标准而非撑爆 AGENTS.md。"
>

<ReplayTurn role="user" meta="Step 1 · 直接切入 diagnosing-bugs 匝道">

`sandbox/buggy` 在并发压测时同一张用户券实例被核销多次，请用 `diagnosing-bugs` 严格按 6 阶段门禁定位修复。

</ReplayTurn>

<ReplayTurn role="tool" summary="Phase 1–6 全程闭环：CyclicBarrier 必红 → 最小化 → 3 条排序假设 → [DEBUG-7f2a] 命中 Check-Then-Act → CouponState + compute 修复 → 清理探针并提交" meta="diagnosing-bugs Phase 1..6">

```bash
cd sandbox
# Phase 1 必红命令
mvn test -Plab-bug   # Failures: 1（期望成功 1 次，实得 16 次）

# Phase 4 探针实锤 H1：16 线程在 5ms 模拟落库窗口前同时读到 AVAILABLE
# Phase 5 施修：将 coupons + redemptions 双 Map 合并为不可变 CouponState，用 couponStates.compute(...) 单券键原子更新
mvn clean test -Plab-bug   # Tests run: 2, Failures: 0, Errors: 0 — BUILD SUCCESS
mvn test                   # 默认基线 26/26 全绿

# Phase 6 零探针残留确认 + Commit 写明命中的真实假设
git grep -n "DEBUG-7f2a" src/   # 空输出
```

</ReplayTurn>

<ReplayTurn role="user" meta="Step 2 · Phase 6 刚落地，绝不 /clear，立刻同窗跑 /retro">

修得非常干净！先不清窗，直接 `/retro` 复盘这次高并发排障，帮我们把防线沉淀到工程环境里。

</ReplayTurn>

<ReplayTurn role="agent" meta="Step 2 · 加载 writing-for-agents 并按“实现最挤、评审最轻”精准分流">

已调用 `writing-for-agents` 并回顾本窗口完整排障一手过程，按严重度提出 **2 项环境升级提案**（不自动改文件，等你确认）：

1. **P1 · Coding standards（判断型并发审查 → 沉淀进独立评审标准供 `code-review` 读取）**：
   - 新增一条面向评审 Agent 的高杠杆检查项：“凡存在跨多集合或先读后写（`get` → 校验 → `put`）的状态修改路径，核查是否存在竞态窗口，优先采用按键原子 `compute` 或数据库行锁收口”。放在评审阶段检查而不塞进实现期 `AGENTS.md`，避免增加常规开发上下文税。
2. **P2 · Automated checks（测试隔离防回归）**：
   - `sandbox/pom.xml` 已通过 `@Tag("lab-bug")` 精准隔离该压测；若这是真实线上服务而非教学靶场，应将该并发回归测试正式纳入默认 CI 必跑套件，防止未来重构悄悄引入回退。

至于架构接缝层面：本次 `CouponRedemptionService` 公共接缝清晰可直测，**无需**另起 `/improve-codebase-architecture`（若将来遇到业务代码把锁、HTTP、SQL 死死揉在一起导致 Phase 5 根本写不出并发回归测试，那才是另起架构巡检的真正信号）。

</ReplayTurn>

</AgentReplay>

---

## 4. 靶场亲手验收命令

```bash
cd sandbox

# 1. 复现 Phase 1 必红（16 线程 × 3 轮并发冲锋）
mvn test -Plab-bug

# 2. 应用参考修复（单券键级 ConcurrentHashMap.compute 原子更新）并验绿
cp solutions/buggy/CouponRedemptionService.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/buggy/CouponRedemptionService.java
mvn clean test -Plab-bug
mvn test

# 3. 演练完毕还原埋雷代码
git checkout -- src/main/java/io/github/atengk/mattpocock/sandbox/buggy/CouponRedemptionService.java
```

### 关联单技能精读与下一剧本

- **本剧本涉及单技能**：[`diagnosing-bugs`](/03-build-and-debug/diagnosing-bugs) · [`/retro`](/04-review-and-evolve/retro) · [`writing-for-agents`](/05-collab-and-meta/writing-for-agents) · [`/improve-codebase-architecture`](/04-review-and-evolve/improve-codebase-architecture)（缺接缝条件分支）
- **下一剧本**：如何系统性拯救臃肿的五层浅模块存量代码？进入 [剧本 4 · 存量架构养护与宽重构（`legacy`）](/06-capstone-lab/playbook-04-legacy-architecture-evolution)
