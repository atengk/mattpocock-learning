---
title: /improve-codebase-architecture · 周期性架构养护
order: 4
description: 全程不改一行代码的周期性深模块巡检编排器：YAGNI 热点定向、生成可视化对比 HTML 报告、单项拷打收敛并汇入主干流，内置 sandbox/legacy 零 CDN 诊断报告直链与浅→深对比图。
---

# `/improve-codebase-architecture` · 周期性架构养护

代码库不会因为单次提交瞬间烂掉，而是会在一周又一周的新需求叠加中悄然长出五层透传的浅模块。`/improve-codebase-architecture` 不是主干研发里的某道固定工序，而是一把每隔几天、或在大需求动手前拔出来巡检一次的“**架构体检听诊器**”——**它全程绝不修改一行生产源码**，只负责找出最具杠杆的深化候选项、画出直观对比报告，并陪你拷打收敛其中 1 项成为可进入主干流的清晰重构方案。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 代码库周期养护编排器（Codebase Health）· **User-invoked**（`disable-model-invocation: true`，**只出报告与决策，全程不改业务源码**） |
| **源码调用关系** | **显式调用谁**：<br>① [`codebase-design`](/04-review-and-evolve/codebase-design)（架构词表 + 删除测试 + 可选 `Design It Twice`）；<br>② 选定 1 项后双调 [`grilling`](/01-align-and-model/grilling) + [`domain-modeling`](/01-align-and-model/domain-modeling)（同步更新 `GLOSSARY.md` 与拒选项防复提 ADR）。<br>（内置全新窗口探索子代理；软依赖 `GLOSSARY.md` 与 `docs/adr/`）<br>**被谁调用**：无（仅由人类周期性触发，或在 `diagnosing-bugs` Phase 5 暴露缺少可测接缝后由人类另起） |
| **阶段边界守则** | **每次会话严格只挑 1 个候选项拷打收敛**；收敛后产出一个已对齐的重构想法——跨会话重构直接同窗 **`Continue`** 汇入 [`/to-spec`](/02-plan-and-slice/to-spec) → [`/to-tickets`](/02-plan-and-slice/to-tickets)（全库机械改名走 `Expand–Contract`），随后 **`/clear`** 进入实现期；小规模局部深化可直接同窗 **`Continue`** 进 [`/implement`](/03-build-and-debug/implement) |
| **触发指令** | `/improve-codebase-architecture`（自动按近期 `git log` 热点扫描）或定向指定范围：`/improve-codebase-architecture 聚焦 sandbox/legacy/ 结账链路` |
| **核心产物** | 可视化前后对比 HTML 诊断报告（上游默认落盘系统临时目录 `$TMPDIR`/`%TEMP%` 零污染仓库）+ 选定单项的收敛决策 + 按需更新的 `GLOSSARY.md` / 防复提 ADR |
| **上游 `v1.3.2` 源码** | [`skills/engineering/improve-codebase-architecture/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/improve-codebase-architecture/SKILL.md) · [`HTML-REPORT.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/improve-codebase-architecture/HTML-REPORT.md) |
| **所属组合剧本** | [剧本 4 · 存量架构养护与宽重构（`sandbox/legacy`）](/06-capstone-lab/playbook-04-legacy-architecture-evolution) · [剧本 3 · 缺接缝条件分支](/06-capstone-lab/playbook-03-hard-bug-closed-loop) |

---

## 2. 一图看懂流程与浅→深模块架构对比

### 2.1 三阶段巡检与单项拷打闭环

```mermaid
flowchart TB
    Trigger["触发时机：① 每隔几天例行养护 ② 大需求动手前预重构<br/>③ 接手无文档老库（建议先 /grill-with-docs 建初版词表）<br/>④ diagnosing-bugs Phase 5 暴露缺乏可测接缝"] --> Explore["Step 1 · YAGNI 热点定向探索<br/>• 若人类指定方向直接聚焦；否则读近期 git log 找高频变动热点<br/>• 先读 GLOSSARY.md 与 docs/adr/<br/>• 派全新窗口探索子代理结合 codebase-design + 删除测试找 5 类摩擦点"]

    Explore --> Report["Step 2 · 生成可视化对比 HTML 报告（不提接口细节、不改源码）<br/>• 写到系统临时目录并自动打开（本手册提供离线零 CDN 演示标本）<br/>• 每项含 Files / Problem / Solution / Benefits / Before-After 图<br/>  + 强度徽章（Strong / Worth exploring / Speculative）+ ADR 冲突警示<br/>• 文末给出 Top recommendation，暂停问人类：“想探索哪一项？”"]

    Report --> Pick["人类选定 1 项候选项（每次会话只推 1 项）"]
    Pick --> Grill["Step 3 · 单项拷打环：grilling + domain-modeling<br/>• 补全/锐化 GLOSSARY.md 领域术语<br/>• 若人类以长期承重理由拒绝某项 → 提议写 ADR 防未来复提<br/>• 若需对比多种新接口 → 调用 codebase-design 的 Design It Twice"]

    Grill --> MainFlow["产出已收敛重构方案 → 重新汇入主干流：<br/>同窗 Continue → /to-spec → /to-tickets（宽重构走 Expand–Contract）→ /clear → 实现"]
```

### 2.2 靶场实景对比：五层浅模块（`legacy/`）vs 单一接缝深模块（`order/`）

<VpImage
  src="/diagrams/05-shallow-vs-deep-module.png"
  alt="Spring Boot 实战靶场对比：浅模块五层透传（legacy/）vs 深模块单一接缝（order/）"
  caption="直观对照两种架构形态：左侧 sandbox/legacy 五层透传且层层只有单一实现；右侧 sandbox/order 用极小公共接口收口复杂性，并以内存 + H2 双适配器证明 OrderStore 接缝真实成立。"
/>

---

## 3. 沙盒实战剧本：离线 HTML 架构诊断报告与单项拷打实录

### 3.1 零 CDN 离线 HTML 诊断报告：立即点开实景体验

> **关于离线化说明**：上游原版报告写到系统临时目录并使用 Tailwind/Mermaid CDN 方便即看即扔；本手册按离线演示铁律将其制作成 **100% 零外部 CDN 纯自包含 HTML 产物**，完整收录针对 `sandbox/legacy/` 的 **3 张诊断候选卡片**（候选 1 收敛五层透传 `Strong`、候选 2 收敛 13 参数宽接口为 `CheckoutCommand` `Strong`、候选 3 剥离 `LegacyCheckoutRepository` 伪接缝 `Worth exploring`）与 `Top Recommendation`：

<VpLinkCard
  title="立即打开：commerce-sandbox 架构深化诊断报告（sandbox/legacy/ 离线演示）"
  desc="100% 零外部 CDN 纯单文件 HTML · 内置五层横截面、内联 SVG 质量对比图、调用图坍缩对比与 ADR-0002 约束提示"
  href="/demos/legacy-architecture-report.html"
  icon="i-lucide-file-bar-chart-2"
  badge="离线可点 · 新窗打开"
/>

<VpImage
  src="/screenshots/demo-legacy-architecture-report.png"
  alt="sandbox/legacy 零 CDN 离线架构深化诊断报告 2x 实景截图"
  caption="实景预览：顶部指标带一眼量化 5 层→1 层、13 参→1 对象、4 处弱类型 Map→0 处与 5/5 回归安全网，下方卡片清晰呈现重构前后横截面与删除测试收益。"
/>

### 3.2 YAGNI 扫描 → HTML 报告审批 → 单项拷打与防复提 ADR 实录

<AgentReplay
  title="聚焦 sandbox/legacy 执行 /improve-codebase-architecture 并收敛候选 1+2 实录"
  skill="/improve-codebase-architecture"
  badge="sandbox/legacy/"
  caption="核心看点：Agent 在 Step 2 坚决不提接口代码、不改源码，只让你看完可视化报告挑 1 项；对触碰 ADR-0002 的跨包复用念头主动标黄警示。"
>

<ReplayTurn role="user" meta="Round 1 · 指定痛点方向启动架构巡检">

/improve-codebase-architecture 聚焦 `sandbox/legacy/` 结账模块，每次改一条运费或优惠规则都要连改四五个文件，帮我扫描一下深化机会。

</ReplayTurn>

<ReplayTurn role="tool" summary="读取 sandbox/GLOSSARY.md 与 ADR-0002 → 派生独立新窗口探索子代理扫描 legacy/ → 生成可视化 HTML 报告" meta="Step 1–2 · Explore & HTML Report">

```text
[探索子代理回报]
- 范围已锁定：sandbox/src/main/java/.../legacy/（共 6 个源码文件：5 个五层透传实现类 + 1 个不可变回执 LegacyCheckoutReceipt）
- 已读取约束：ADR-0002 规定 legacy/ 与 order/ 刻意自治解耦，严禁合并状态
- 生成可视化报告（3 张候选卡片）：
  1. [Strong · in-process] 收敛五层透传结账流水线为单一深模块（删除测试可安全删去 4 个浅包装层）
  2. [Strong · in-process] 收敛 13 参数宽接口为强类型 CheckoutCommand + CouponOffer
  3. [Worth exploring · ports & adapters] 剥离 LegacyCheckoutRepository 单适配器伪接缝（已附 ADR-0002 警示，不并入 order/OrderStore）
- 报告已自动在浏览器打开（全程零代码修改）
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 暂停等人类选定 1 项（不抢跑提接口）">

架构深化诊断报告已生成并在浏览器打开（在线离线样板同见上方 `/demos/legacy-architecture-report.html`）。

- **Top recommendation**：优先切入**候选 1（收敛五层透传）**并联合推进**候选 2（引入 `CheckoutCommand`）**，全程受默认全绿的 `LegacyCheckoutFacadeTest`（5/5）黑盒行为锁定护航，收益最大、风险最低；
- 对于候选 3，我已在报告中明确标注了 `ADR-0002` 约束提醒：即使私有化存储，也绝不把 `legacy/` 并入 `order/OrderStore`。

**请问上面 3 个候选项中，你希望先探索哪一项？**（在确认前我不会提出具体接口设计，也不会修改任何代码。）

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

先选候选 1 + 候选 2 联合深化；另外别再建议把 `legacy` 的内存存储抽成 H2 表了，因为我们故意留着它作纯内存浅模块重构演练区。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · 启动 grilling + domain-modeling + 防复提 ADR 提示">

已激活 `grilling` 与 `domain-modeling` 进入候选 1 + 2 的单项拷打环：

1. **针对你刚才拒绝“给 `legacy` 接 H2 表”的长期承重理由**：这非常容易在未来巡检时被新会话反复重提——**需要我把这条原因补充进 ADR 吗？**（好让以后跑 `/improve-codebase-architecture` 时直接避开这条路线。）
2. **候选 1 + 2 前沿决策**：

❓ **Q1** - **旧 13 参数签名 `checkoutOrder(...)` 的去留策略**：为了确保 `LegacyCheckoutFacadeTest` 5 项行为锁定测试零修改保持全绿，我们是否先保留旧 13 参数方法作为薄委托桥转发给新窄接口 `checkout(CheckoutCommand)`，让新调用方渐进迁移？

➡️ 推荐先保留旧签名作薄委托桥（Expand 阶段兼容），立即删掉全部 4 个中间浅包装类，保证删除测试一步到位且现有测试零脆断。

</ReplayTurn>

<ReplayTurn role="user" meta="Round 3">

ADR 已在 ADR-0002 写清了不必再新写一份；Q1 yes！决策已收敛，我准备同窗写规格并落地。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 3 · 收敛完毕，指引汇入主干流">

明白，复用既有 `ADR-0002` 不重复建 ADR。本次架构深化决策已完全收敛：删除 4 个浅包装层、将全部逻辑内聚于 `LegacyCheckoutFacade` 深模块、新增 `CheckoutCommand` + `CouponOffer` 窄入口并保留旧 13 参数薄桥护航既有测试。

现在可直接同窗 **`Continue`** 进入 [`/to-spec`](/02-plan-and-slice/to-spec)（或小改动直接同窗进 [`/implement`](/03-build-and-debug/implement)）正式实施。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

### 体验靶场真实的“删除测试（Deletion Test）”

在 `sandbox/` 目录亲自验证：把五层浅模块替换成深模块参考实现并**直接物理删除 4 个中间浅包装类**后，全部行为锁定测试一行不改照样 100% 绿灯！

```bash
cd sandbox

# 1. 替换深模块参考实现，并一口气删掉 4 个零杠杆浅包装类
cp solutions/legacy/LegacyCheckoutFacade.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyCheckoutFacade.java
rm src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyCheckoutManager.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyDiscountHelper.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyOrderValidator.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyCheckoutRepository.java

# 2. 全量干净编译并运行测试（验证 5 项行为锁定 + 全套默认 26/26 全绿！）
mvn clean test

# 3. 演练完毕一键还原 5 层浅模块原貌供后续复练
git checkout -- src/main/java/io/github/atengk/mattpocock/sandbox/legacy/
```

**验收标准**：
- 点开上方离线 HTML 诊断报告 `/demos/legacy-architecture-report.html`，切换深浅主题并浏览全部 3 张卡片与 `Top Recommendation`；
- 执行删除测试命令后，`LegacyCheckoutFacadeTest` 5/5 与默认基线 **26/26 全绿**，零编译错误；
- 执行 `git checkout` 还原后工作区干干净净。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **看完 HTML 报告太兴奋，让 Agent 一次性把 3 个候选项全重构了**
   - 后果：多个架构级改动搅在一个会话里，上下文迅速撑爆，Diff 混杂根本无法审阅和回滚。
   - 正解：死守“**每次巡检会话只选 1 项拷打收敛**”，做完汇入主干安全合入后再挑下一项。
2. **对完全没有 `GLOSSARY.md` 的混乱老仓库直接裸跑 `/improve-codebase-architecture`**
   - 症状：报告里充斥着代码原生的 `FooBarHelper`、`OrderMgr` 等烂名字，很难对焦真正的业务接缝。
   - 正解：官方文档强推的冷启动组合——先用 [`/grill-with-docs`](/01-align-and-model/grill-with-docs) 扫出初版 `GLOSSARY.md`，再跑 `/improve-codebase-architecture`，报告质量会跃升一个量级。
3. **对着八百年没人动过的稳定冷代码猛做深化**
   - 正解：紧扣 Step 1 的 **YAGNI 热点原则**——深化的回报来自“让未来的改动变容易”，只值得花在近期 `git log` 高频变动区或下一个大需求即将触碰的区域（*“Make the change easy, then make the easy change”*）。
4. **看到旧版博客说 `/improve-codebase-architecture` 会直接帮你改好代码并提 PR**
   - 正解：`v1.3.2` 明确规定它只产出报告与已收敛决策，**绝不改源码**；真正的落地永远经由主干流（`/to-spec` → `/to-tickets` → `/implement`）受控交付。

### 上下游联动

- **核心底层词表与并发接口设计**：[`codebase-design · 深模块与接缝底层词表`](/04-review-and-evolve/codebase-design)
- **老库冷启动前置组合**：[`/grill-with-docs · 仓库内需求拷打`](/01-align-and-model/grill-with-docs)
- **单项收敛后汇入主干**：[`/to-spec`](/02-plan-and-slice/to-spec) → [`/to-tickets`](/02-plan-and-slice/to-tickets) → [`/implement`](/03-build-and-debug/implement)
- **条件触发来源**：[`diagnosing-bugs`](/03-build-and-debug/diagnosing-bugs)（仅当 Phase 5 发现缺可测接缝时由人类另起）
