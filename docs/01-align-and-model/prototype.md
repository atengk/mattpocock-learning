---
title: prototype · 抛弃式逻辑与 UI 原型验证
order: 9
description: 遇到靠聊天拍不了板（Ungrillable）的状态机或界面设计时，用 prototype 走 LOGIC.md 单文件离线 HTML 或 UI.md 多变体路由快速证伪，并内置零 CDN 订单优惠券交互原型直接体验。
---

# `prototype` · 抛弃式逻辑与 UI 原型验证

有些设计问题，纸上谈兵聊十轮依然觉得发虚——比如“订单 7 个状态机叠加上平台券/店铺券/撤单释券/零元兜底，有没有什么组合点起来反直觉？”，或者“这个工作台页面到底该做三栏布局还是抽屉布局？”。上游把这类问题叫做 **Ungrillable（聊不清的问题）**。此刻请立刻停掉空谈，让 **`prototype`** 用极低成本造一个**天生抛弃、点一下就能亲眼验证**的可运行原型。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 独立验证插曲（Throwaway Prototype）· **Model-invoked**（无前导 `/`；验证状态机/逻辑手感或探索 UI 布局时激活） |
| **源码调用关系** | **显式调用谁**：无（按验证问题严格分流加载附属规范 `LOGIC.md` 或 `UI.md`）<br>**被谁显式调用**：[02 阶段 `/wayfinder`](/02-plan-and-slice/)（执行 `wayfinder:prototype` 决策票）；在主干流中由人类在拷打中途经 `/handoff` 绕道独立目录触发 |
| **阶段边界守则** | 在主干流 `/grill-with-docs` 中途撞上聊不清的问题时，严格走 **`/handoff`（跨目录迁移）→ 独立目录新会话跑 `prototype` → `/handoff` 带回已验证结论与分支指针**；**验完把原型归档至 `prototype/<name>` 抛弃分支作为一手证据，`main` 只吸收验证后的决策或纯逻辑模块** |
| **触发指令** | 明确说明要验证的问题类型（如“帮我用 `prototype` 做一个单文件 HTML 逻辑原型，验证订单状态机与优惠券叠加边界”或“用 `prototype` 为当前页面生成 3 套结构迥异的 UI 变体”） |
| **核心产物** | **逻辑分支**：零依赖双击即开的纯单文件 HTML（内含可移植纯逻辑模块 + 引导场景 + 自由操作）；<br>**UI 分支**：同路由 `?variant=A/B/C` 切换的 3 套结构迥异变体 + 底部悬浮切换条；<br>最终均归档于 `prototype/<name>` 分支 |
| **上游 `v1.3.2` 源码** | [`SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/prototype/SKILL.md) · [`LOGIC.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/prototype/LOGIC.md) · [`UI.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/prototype/UI.md) |
| **所属组合剧本** | [剧本 2 · 跨会话主干流（绕道逻辑原型）](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 5 · 迷雾探路（原型票证伪假设）](/06-capstone-lab/playbook-05-wayfinder-fog-exploration) |

---

## 2. 一图看懂流程：双分支严格分流与 6 条抛弃式铁律

源码第一条警告极其严厉：**两个分支产出的形态天差地别，选错分支等于整轮原型白做**。

```mermaid
flowchart TB
    Start["拷打遇到聊不清的问题（Ungrillable）"] --> Branch{"你想验证的究竟是什么?"}

    Branch -- "“这套逻辑 / 状态机<br/>跑起来对不对?”" --> Logic["LOGIC.md · 逻辑原型分支<br/>1. 顶部用人话明示验证问题<br/>2. 独立 script 模块隔离纯逻辑（零 DOM 耦合）<br/>3. 零框架/零构建/零 CDN 单文件 HTML<br/>4. 实时状态面板 + 自由按钮 + Tab 引导场景"]

    Branch -- "“这个界面 / 交互<br/>应该长什么样?”" --> UI["UI.md · UI 原型分支<br/>• 优先 Sub-shape A（寄生现有真实路由，?variant=A/B/C）<br/>• 万不得已才 Sub-shape B（独立 /prototype/ 路由）<br/>• 生成 3 套结构/层级迥异的变体（非换皮肤）<br/>• 底部悬浮切换条（键盘 ←/→，生产构建隐藏）"]

    Logic --> Play["交给自己 / PM / 领域专家亲手点击试错<br/>捕捉“咦，这步不该允许！”的真需求漏洞"]
    UI --> Play

    Play --> Capture["验证收口（Capture as Primary Source）：<br/>• 抛弃式完整原型提交到 prototype/{name} 分支留证<br/>• main 主干只吸收已验证决策 / 可移植纯逻辑模块<br/>• 绝不把 HTML 外壳或变体切换条合入生产代码"]
```

### 两条分支共同遵守的 6 条源码铁律

1. **第一天起就标明“抛弃式”**：放得离真实模块足够近、命名清晰标出 `prototype`，绝不伪装成生产代码；
2. **零门槛一键运行**：逻辑原型双击单 HTML 即开，UI 原型一条既有命令即起，不折腾构建脚手架；
3. **默认纯内存无持久化**：除非验证目标本身就是数据库行为，否则严禁连接真实库；
4. **跳过打磨与测试**：**不写单测、不做过度抽象**——需要写测试的原型已经不再是原型；
5. **每次动作暴露完整状态**：每点一次按钮或切一个变体，把完整状态清晰打印/渲染在眼前，绝不藏在控制台里；
6. **验完归档不扔垃圾桶，但绝不污染 `main`**：完整原型提交到 `prototype/<name>` 分支充当**一手源**（Primary Source）并在 Spec/Issue 留下分支指针，而 `main` 分支只吸收验证后的业务决策或纯逻辑模块。

---

## 3. 沙盒实战剧本：离线逻辑原型实景与绕道验证实录

### 3.1 零 CDN 离线逻辑原型：立刻点开亲手体验

本手册直接基于 `sandbox/order` 与 `sandbox/coupon` 真实领域规则，严格按照 `LOGIC.md` 规范制作了一份 **100% 零外部 CDN、断网也能双击打开** 的交互式逻辑原型（纯逻辑模块 `OrderCouponMachine` 与页面 DOM 零耦合）：

<VpLinkCard
  title="立即打开：履约订单（7 状态机）与优惠券叠加计价逻辑原型"
  desc="100% 零外部 CDN 纯单文件 HTML · 内置 4 组引导式验证场景、自由操作区、实时审计日志与深浅主题切换"
  href="/demos/order-coupon-prototype.html"
  icon="i-lucide-flask-conical"
  badge="离线可点 · 新窗打开"
/>

<VpImage
  src="/screenshots/demo-order-coupon-prototype.png"
  alt="履约订单与优惠券叠加状态机零 CDN 离线逻辑原型实景截图"
  caption="实景预览：顶部明示验证问题，上方实时重绘订单状态进度、用户券钱包（AVAILABLE → LOCKED → REDEEMED / 释放）与审计日志，下方左侧为 4 组引导场景 Tab，右侧为随时可越级试探的自由操作区。"
/>

### 3.2 拷打受阻 → `/handoff` 绕道 `prototype` → 带回一手结论实录

下面还原在主干流 `/grill-with-docs` 拷打优惠券叠加与撤单边界时，团队对“支付前撤单释券 vs 支付后全额退款 + 零元兜底”的组合边界心里发虚，如何按官方拓扑经 `/handoff` 绕道 `prototype` 验证后再安全回归主线。

<AgentReplay
  title="主干流绕道 prototype 逻辑验证并归档 prototype/ 分支实录"
  skill="prototype"
  badge="sandbox/order & sandbox/coupon"
  caption="核心看点：重点学习“纯逻辑模块与 UI 壳解耦”以及“验完归档 prototype/<name> 分支，绝不把原型 HTML 壳塞进业务生产目录”的完整闭环。"
>

<ReplayTurn role="user" meta="Round 1 · 经 /handoff 切入独立原型会话">

我们在 `/grill-with-docs` 讨论 `sandbox/order` 和 `sandbox/coupon` 的交互边界时，光靠文字总觉得有盲区（比如叠加两张券后支付前撤单、支付后误点撤单、订单 25 元用 50 元券触发零元兜底）。请激活 `prototype` 做一个逻辑原型，让我和业务方能亲手点一遍再拍板。

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 判定 LOGIC.md 分支并声明设计方案">

已识别你的验证问题是“**状态机跃迁与优惠叠加边界是否符合业务直觉**”，严格命中 **`LOGIC.md` 逻辑原型分支**（不选 `UI.md`）。

按规范我将交付单个零依赖离线 HTML 文件，包含 4 个核心层次：
1. **顶部明确验证问题**（非开发者也能一眼看懂要验证什么）；
2. **纯可移植逻辑模块 `OrderCouponMachine`**（单独放在 `<script id="pure-domain-module">`，零 `document`/`window` 耦合，金额内部全部用整数分）；
3. **实时状态面板**（每次点击立即高亮状态机进度、用户券实例状态变化与规则审计日志）；
4. **4 组引导式验证场景 Tab + 自由操作区**（1. 正常叠加履约 / 2. 撤单释券 vs 退款 / 3. 违规叠加与越级拦截 / 4. 零元兜底保护）。

不写单测、不接真实 H2 数据库，现在开始构建。

</ReplayTurn>

<ReplayTurn role="tool" summary="生成纯逻辑模块 + 零 CDN 单文件 HTML：order-coupon-prototype.html" meta="LOGIC.md 实现要点">

```js
// <script id="pure-domain-module"> 内部零 DOM 耦合，验证后可直接映射为 Java 领域状态机
const floored = rawDiscount > next.originalCents;
next.totalDiscountCents = floored ? next.originalCents : rawDiscount;
next.payableCents = Math.max(0, next.originalCents - next.totalDiscountCents);

// 支付前撤单（仅 CREATED 态合法）：自动将全部 LOCKED 用户券实例还原为 AVAILABLE
if (action.type === 'CANCEL_BEFORE_PAYMENT') {
  if (next.status !== 'CREATED') {
    return reject(state, '禁止支付后撤单', '订单已支付，请改走“支付后全额退款（refund）”分支。');
  }
  next.status = 'CANCELLED';
  // ...释放锁定券并置 couponReleased = true
}
```

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2 · 亲手点完 4 组场景后的反馈">

刚把 4 组引导场景和自由越级按钮都点了一遍！亲眼看到“小额订单 ¥25.00 用 ¥50.00 店铺直减券后有效优惠截顶为 ¥25.00、实付归零 ¥0.00”以及“支付后点撤单被直接拦住并提示改走全额退款”，业务方也确认完全符合直觉。接下来怎么收口？

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · 按铁律 6 归档原型为一线证据并带回主干">

验证闭环达成！按 `prototype` 收口纪律执行两件事：

1. **留证不污染 `main`**：把这份离线原型提交到独立抛弃分支 `prototype/order-coupon-state-machine`，并记下该分支指针与结论（4 条状态/叠券/零元兜底边界全部确认通过）；`main` 业务工程目录不保留抛弃式 HTML 壳（本教程站点因用于公开演示，另行发布在文档静态目录 `docs/public/demos/`）；
2. **用 `/handoff` 回归主干线程**：把“已验证的 4 条边界规则 + `prototype/order-coupon-state-machine` 分支引用”带回原 `/grill-with-docs` 窗口，直接进入 `/to-spec`（官方允许在 `/to-spec` 中破例内联原型验证过的精简状态机规则片段）。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

请直接点击上方卡片打开 **`/demos/order-coupon-prototype.html`**，亲手完成下面 4 项验收操作（每步不超过 10 秒）：

1. **演练场景 2（撤单释券 vs 退款）**：依次点击引导按钮，观察用户券 `UC-PLAT-200` 状态如何从 `AVAILABLE → LOCKED`，并在点击“支付前撤单”后自动弹回 `AVAILABLE`；
2. **演练场景 3（违规叠加与越级拦截）**：尝试叠第 2 张平台满减券、使用他人券（Bob）以及未支付就点“出库发货”，观察顶部结果横幅与底部审计日志的精准拦截；
3. **演练场景 4（零元兜底保护）**：对 `¥25.00` 小额订单使用 `¥50.00` 店铺直减券，核验“有效优惠”是否截顶为 `¥25.00`、“最终实付”是否稳稳归零 `¥0.00`；
4. **切深浅主题 + 展开 JSON 快照**：点击右上角“切换深浅主题”，再展开页面中部的“完整不可变状态快照”，对照 `sandbox/GLOSSARY.md` 领域概念与 `OrderSnapshot` 业务语义（例如原型为完整演练两券叠加使用 `appliedCouponIds` / `totalDiscount`，而 `sandbox/order` 深模块快照对应为 `lockedCouponId` / `discountAmount`）。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **UI 原型做成“3 套换配色皮肤的卡片网格”**
   - 症状：Variant A 蓝色卡片、Variant B 绿色卡片、Variant C 紫色卡片——这叫壁纸微调，不叫原型。
   - 正解：`UI.md` 明确要求 3 套变体必须在**布局结构、信息层级与核心交互方式**上彻底迥异，且默认走 **Sub-shape A（挂在真实已有路由上借用真实头部/侧栏/真实数据）**，避免在真空空白页里产生“看着都不错”的错觉。
2. **逻辑原型图省事把业务逻辑直接写进按钮 `onclick` 里**
   - 后果：逻辑和 DOM 缠成一团，验证完根本没法把状态机提炼进真实模块。
   - 正解：严格遵守 `LOGIC.md` 第 2 步——把纯逻辑隔离在零 DOM 耦合的独立 `<script>` 模块里。
3. **验证完直接把原型代码“修修补补上线生产”**
   - 后果：原型刻意跳过了测试、错误处理与抽象边界，直接升格生产代码等于给主干埋下巨型技术债。
   - 正解：把原型推到 `prototype/<name>` 分支留档作一手证据，在 `main` 中通过正规 `/to-spec` → `/implement` + `tdd` 重新高质量落盘。
4. **为了一个逻辑原型在项目里装一套 React + Vite 脚手架**
   - 正解：`LOGIC.md` 反模式明令禁止——逻辑原型必须是**零框架、零打包器、双击可开、发给非技术同事邮件/IM 就能直接点**的单文件 HTML。

### 上下游联动

- **主干流来回切换桥梁**：[/grill-with-docs · 仓库内需求拷打](/01-align-and-model/grill-with-docs) ↔ [05 阶段 `/handoff`](/05-collab-and-meta/)
- **迷雾大项目中的原型票**：[02 阶段 `/wayfinder`](/02-plan-and-slice/)（`wayfinder:prototype` 决策票高频证伪假设，践行 *prototypemaxxing*）
- **验证通过后的主干下游**：[02 · 规格拆解与任务规划（`/to-spec` → `/to-tickets`）](/02-plan-and-slice/)
