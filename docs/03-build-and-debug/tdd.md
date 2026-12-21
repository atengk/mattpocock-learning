---
title: tdd · 公共接缝红绿垂直切片
order: 4
description: 掌握 mattpocock/skills v1.3.2 的测试驱动开发核心纪律：只在预约定公共接缝上做垂直切片红→绿循环、三大反模式打击、边界 Mock 守则与为何砍掉 Refactor 阶段，结合 sandbox/coupon 4 切片与 2x 终端红绿截图实操。
---

# `tdd` · 公共接缝红绿垂直切片

很多人对 TDD 的阴影来自“一改内部代码，200 个满屏 Mock 的单测全红”——那根本不是 TDD 的错，而是写错了测试位置与切片方式。`mattpocock/skills` `v1.3.2` 的 `tdd` 技能把整套纪律极度提纯为**三根支柱**：**只在预约定公共接缝（Seam）施测**、**每次只走一个垂直切片红→绿循环**、以及**彻底砍掉名存实亡的 Refactor 阶段**。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 可复用工程纪律（Reference Discipline）· **Model-invoked**（无前导 `/`；构建功能、修 Bug 提测试先行或写集成测试时激活） |
| **源码调用关系** | **显式调用谁**：当接口形态或接缝落位存疑时调用 [04 阶段 `codebase-design`](/04-review-and-evolve/)（全库唯一一条 `Model → Model` 显式调用边，且仅作词表查阅，绝不另起重构会话）<br>**被谁显式调用**：[`/implement`](/03-build-and-debug/implement) 与 [`/implement-spec`](/03-build-and-debug/implement-spec)（子代理） |
| **阶段边界守则** | 嵌入实施周期每轮红→绿循环中实时参照（**循环前后都要对照，绝非写完代码再补测**）；本身不触发切窗，随当前工单完成并评审提交后整体 **`/clear`** |
| **触发指令** | 通常由 `/implement` 或 `/implement-spec` 自动拉起；单独练手时直接说“请按 `tdd` 纪律在 `CouponPricingSeam` 上逐片实现切片 01–04” |
| **核心产物** | 抗重构、只观测公共行为的垂直切片规格测试与最小达标实现（重构清理统一交由后续 `code-review` 执行） |
| **上游 `v1.3.2` 源码** | [`SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/tdd/SKILL.md) · [`tests.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/tdd/tests.md) · [`mocking.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/tdd/mocking.md) |
| **所属组合剧本** | [剧本 1 · 主干直通（`sandbox/order`）](/06-capstone-lab/playbook-01-single-session-main-flow) · [剧本 2 · 跨会话 4 切片（`sandbox/coupon`）](/06-capstone-lab/playbook-02-multi-session-and-concurrency) |

---

## 2. 一图看懂流程：预约定接缝的垂直切片红→绿循环（无 Refactor）

```mermaid
flowchart TB
    Start["进入编码实现（单票或单功能）"] --> ReadDoc["被动读取 GLOSSARY.md 与 ADR<br/>统一测试命名与领域语言"]
    ReadDoc --> SeamCheck{"测试接缝（Seam）是否已在<br/>/to-spec 或与人类提前拍板?"}
    SeamCheck -- "否（严禁对未确认接缝写测）" --> AskSeam["列出拟测接缝（每项附 1 行：能抓什么/会漏什么）<br/>若接口形态存疑，调 codebase-design 查阅词表<br/>等人类确认接缝后再动笔"]
    SeamCheck -- "是" --> Slice
    AskSeam --> Slice["取第 N 个垂直切片（严禁水平一次性写完所有测试！）"]

    Slice --> Red["RED：在公共接缝写 1 个精准失败测试<br/>• 只测外部可观测行为（WHAT 而非 HOW）<br/>• 预期值取独立字面量/规格算例（禁套套逻辑）<br/>• 仅在外部系统边界 Mock（绝不 Mock 内部类）"]
    Red --> RunRed["运行该单测，亲眼确认因目标能力缺失而变红"]
    RunRed --> Green["GREEN：编写刚好让本切片变绿的最小实现<br/>（不提前猜测未来切片，不加投机抽象）"]
    Green --> RunGreen["重跑测试验绿（同时确保已有切片零回归）"]
    RunGreen --> More{"本工单还有下一个垂直切片?"}
    More -- "是" --> Slice
    More -- "否" --> HandReview["循环结束：不做循环内 Refactor！<br/>把结构打磨与坏味道清理移交 04 阶段 code-review"]
```

### 必背 4 条反常识源码纪律（`SKILL.md` + `tests.md` + `mocking.md`）

1. **为什么砍掉了经典 Red-Green-Refactor 中的 Refactor？**
   - 源码 `Rules of the loop` 明言：*“Refactoring is not part of the loop. It belongs to the review stage (see the `code-review` skill)”*。原因非常现实：实战中 Agent 在红→绿循环里几乎不会认真执行重构，留在提示词里反而变成废话；集中移交拥有 Fowler 12 种代码坏味道清单的独立评审阶段（只看干净 Diff、上下文压力最小）效果好得多。
2. **严打“套套逻辑测试（Tautological Tests）”**
   - 反例：`expected = original.subtract(discount); assertThat(res.payable()).isEqualTo(expected);` —— 测试复算了一遍被测代码自己的公式，哪怕业务规则错了也能“自洽通过”。
   - 正解：预期值必须来自独立算例字面量（如 `CouponPricingSeamTest` 中写死的 `原价 300.00 叠满 200 减 30 + 直减 15 → 优惠 45.00、实付 255.00`）。
3. **严打“水平切片（Horizontal Slicing）”**
   - 一次性把 20 个测试全写完再写实现，只会让你把测试锁死在“拍脑袋臆想的内部结构”上；每次只写 1 个切片的测试、立刻实现转绿，让上一片的体感反馈指导下一片。
4. **Mock 极简边界（`mocking.md`）**
   - 只允许在**系统外部边界**（外部支付/邮件 API、时间与随机源、必要时的文件系统或数据库）使用依赖注入 + SDK 风格明确接口 Mock；**严禁 Mock 自己掌控的内部类与协作者**（如 `sandbox/coupon` 只需直接把 `Instant evaluatedAt` 作为确定性参数传入 `CouponPricingSeam.price`，连时间框架都不必 Mock！）。

---

## 3. 沙盒实战剧本：`sandbox/coupon` 4 个垂直切片红→绿实录

本仓库在 `sandbox/src/test/.../coupon/CouponPricingSeamTest.java` 中预置了对应 4 张切片工单的 4 个纯黑盒公共接缝测试（全部通过 `CouponPricingSeam.price(buyerId, originalAmount, userCoupons, evaluatedAt)` 施测，零内部 Mock），并在 `DefaultCouponPricingSeam.java` 中留好了抛出 `UnsupportedOperationException` 的初始骨架。

### 3.1 实跑红灯基线 vs 四切片转绿终端对照

<VpImage
  src="/screenshots/sandbox-tdd-red.png"
  alt="sandbox/coupon 运行 mvn test -Plab-tdd 精准 4/4 变红的 2x 终端截图"
  caption="RED 阶段实景：在初始骨架上执行 mvn test -Plab-tdd，4 个垂直切片规格测试精准变红，而默认 mvn test 仍保持 26/26 全绿不受干扰。"
/>

<VpImage
  src="/screenshots/sandbox-tdd-green.png"
  alt="sandbox/coupon 完成 4 个垂直切片后运行 mvn test -Plab-tdd 4/4 全绿的 2x 终端截图"
  caption="GREEN 阶段实景：逐片实现门槛校验、归属/状态/有效期拦截、1 平台 + 1 店铺叠加与零元兜底后，4 个垂直切片全部变绿通过。"
/>

### 3.2 四轮垂直切片多轮交互实录

<AgentReplay
  title="在单一公共接缝 CouponPricingSeam 上逐片红→绿推进实录"
  skill="tdd"
  badge="sandbox/coupon · -Plab-tdd"
  caption="核心看点：每一轮只让当前这一片变绿，绝不写未确认的内部私有方法测试，且用独立字面量算例断言预期结果。"
>

<ReplayTurn role="user" meta="Round 1 · 先确认公共接缝">

请激活 `tdd` 帮我完成 `sandbox/coupon` 优惠券叠加计价功能，参考 `sandbox/.scratch/coupon-stacking/spec.md`。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 写代码前先拍板接缝">

在写任何测试或实现代码之前，先按 `tdd` 纪律确认**唯一测试接缝（Pre-agreed Seam）**：

- **拟测接缝**：`CouponPricingSeam.price(String buyerId, Money originalAmount, List<UserCoupon> userCoupons, Instant evaluatedAt)`
  - **能抓什么**：单券门槛、归属与闭区间有效期拦截、1 平台 + 1 店铺叠加、重复券去重、零元兜底与不可变结果契约；
  - **故意不测什么**：内部校验器拆分方式、临时集合类型与辅助私有方法（保证重构自由度）。

由于评估时刻 `evaluatedAt` 已经显式注入为参数，本模块**无需任何 Mock 框架**。请确认是否按此接缝依次走完切片 01 → 04 的垂直红→绿循环？

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

确认！直接按切片 01 到 04 逐片红→绿推进。

</ReplayTurn>

<ReplayTurn role="tool" summary="切片 01→02→03→04 逐片红→绿迭代并校验独立字面量算例" meta="Vertical Slicing · Red → Green">

```java
// 切片 01 独立算例：原价 200.00 恰好达门槛减 30.00 -> 实付字面量 170.00；199.99 -> THRESHOLD_NOT_MET
// 切片 02 独立算例：非本人 NOT_OWNER / 非 AVAILABLE 状态 COUPON_UNAVAILABLE / 超出 [validFrom, validUntil] COUPON_EXPIRED
// 切片 03 独立算例：1 平台(减30) + 1 店铺(减15) 作用 300.00 -> 优惠 45.00、实付 255.00；两张同类型 -> STACKING_LIMIT_EXCEEDED；重复券 -> DUPLICATE_COUPON
// 切片 04 独立算例：叠加面额 33.00 作用 25.00 -> 总优惠截顶 25.00、实付 Money.zero()；单券 50.00 作用 30.00 -> 优惠 30.00、实付 Money.zero()

// DefaultCouponPricingSeam.java 关键零元兜底实现（切片 04 落地）
Money effectiveDiscount = rawDiscount.isGreaterThanOrEqualTo(originalAmount)
        ? originalAmount
        : rawDiscount;
Money payable = originalAmount.subtractFloorZero(effectiveDiscount);
return new CouponPricingResult(originalAmount, effectiveDiscount, payable, appliedIds);
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · 4 切片全绿，不抢跑 Refactor">

全部 4 个垂直切片均已在 `CouponPricingSeam` 公共接缝上完成红→绿闭环：
- `mvn test -Plab-tdd`：**4/4 全绿**；
- `mvn test`（默认基线）：**26/26 全绿**，零跨包影响。

按 `tdd` 纪律，我不在本循环内额外发散重构；你可以直接进入 `code-review` 审视代码结构与坏味道。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

直接在本地 `sandbox/` 目录完整跑一遍“先亲眼看红 → 自己动手写或对照参考答案 → 全绿验收 → 干净还原”：

```bash
cd sandbox

# 1. 第一步 RED：确认 4 个垂直切片精准变红
mvn test -Plab-tdd

# 2. 第二步 GREEN：自行补全 DefaultCouponPricingSeam.java，或复制外置参考答案体验转绿
cp solutions/coupon/DefaultCouponPricingSeam.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/coupon/DefaultCouponPricingSeam.java
mvn clean test -Plab-tdd

# 3. 核验默认主干测试依然 26/26 全绿
mvn test

# 4. 演练完毕还原练手骨架（保持仓库默认初始状态）
git checkout -- src/main/java/io/github/atengk/mattpocock/sandbox/coupon/DefaultCouponPricingSeam.java
```

**验收标准**：
- 替换前 `mvn test -Plab-tdd` 精确呈现 `Tests run: 4, Failures: 1, Errors: 3`（`slice02` 首句异常断言捕获未实现异常计 1 Failure，另 3 片计 3 Errors，与上方 RED 截图一致）；
- 实现或替换参考答案后 `mvn clean test -Plab-tdd` 呈现 `Tests run: 4, Failures: 0, Errors: 0`（与上方 GREEN 截图一致）；
- 打开 `CouponPricingSeamTest.java` 通读一遍，确认零 Mockito 内部打桩、零私有方法调用、零复算公式套套逻辑。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **绕过公共接口、直接查 H2 数据库表来断言结果（侧信道验证反模式）**
   - 反例：调完 `placeOrder` 后用 `JdbcTemplate` 直接 `SELECT * FROM t_order` 查表字段。
   - 正解：通过同一模块的公共读接口（如 `FulfillmentOrderModule.getOrder(orderId)`）验证外部可观测状态——这样你把持久化从内存换到 H2 或重写表结构，测试一行不改照样全绿！
2. **还没跟人类确认接缝就先写了一堆针对内部工具类的细碎单测**
   - 后果：后续重构内部实现时，核心业务没坏，内部单测碎了一地。
   - 正解：死守“**No test is written at an unconfirmed seam**”，把测试能量集中砸在最少、最高层公共接缝上。
3. **看到“接口好别扭、接缝不好定”时硬写丑测试凑合过关**
   - 正解：这恰恰说明模块设计太浅！按 `tdd` 源码提示，此刻立刻查阅 [04 阶段 `codebase-design`](/04-review-and-evolve/) 词表校准深模块接口与接缝落位。
4. **复制参考实现后直接 `mvn test -Plab-tdd` 却依然报旧错**
   - 提醒：部分系统 `cp` 会保留源文件的旧修改时间戳，导致 Maven 增量编译跳过重编译；养成加上 `clean`（`mvn clean test -Plab-tdd`）的好习惯即可避免。

### 上下游联动

- **前置钉死接缝的上游**：[`/to-spec · 同窗综合规格与前置接缝`](/02-plan-and-slice/to-spec)
- **直接驱动 `tdd` 的两位编排者**：[`/implement`](/03-build-and-debug/implement) 与 [`/implement-spec`](/03-build-and-debug/implement-spec)
- **接口存疑时的底层词表**：[04 阶段 `codebase-design`](/04-review-and-evolve/)（唯一 `Model → Model` 调用边）
- **承接原 Refactor 职责的下游**：[04 阶段 `code-review`](/04-review-and-evolve/)
