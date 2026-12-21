---
title: 剧本 6 · 外来工单分流与独立工具锦囊
order: 7
description: 覆盖最后一条汇入匝道 /triage（外来 Issue 与外部 PR 分流 → 持久化 Agent Brief → /implement）以及三大高频独立微剧本：wizard 密钥盲输向导、/handoff + /teach 跨仓补课与 /grill-me 无仓立项。
---

# 剧本 6 · 外来工单分流与独立工具锦囊

> **一句话心智**：真实工程除了自己主动发起的功能、排障、重构与探路，还有四类高频“计划外入口”——**别人提进来的 Issue/PR、撞上第三方控制台密钥墙、中途暴露底层知识盲区、以及建仓前的空白纯构思**。本剧本把汇入匝道 2（`/triage`）与剩余全部独立工具完整串通，为你补齐 27 技能的最后一块拼图。

## 1. 主线 A · 外来工单与外部 PR 分流匝道（`/triage` → `/implement` → `pr`）

| 维度 | 说明 |
| :--- | :--- |
| **适用边界** | **仅面向他人提交进来的原始 Issue 与（开启开关后的）外部 PR**；严禁拿自己经 [`/to-tickets`](/02-plan-and-slice/to-tickets) 拆出的工单重跑 `/triage`（两条车道在 `ready-for-agent` 平行汇合） |
| **仓库真实配置** | `docs/agents/issue-tracker.md`（外部 PR 开关默认 `no`，开源项目可改为 `yes`）+ `docs/agents/triage-labels.md`（5 大标准分流标签） |
| **核心技能组合** | [`/triage`](/02-plan-and-slice/triage)（双查重 + 先复现 + 按需双调 [`grilling`](/01-align-and-model/grilling) & [`domain-modeling`](/01-align-and-model/domain-modeling) → 贴持久化 `Agent Brief`）→ **`/clear`** → [`/implement`](/03-build-and-debug/implement) → [`pr`](/04-review-and-evolve/pr) |

```mermaid
flowchart LR
    Ext["外部用户/社区提交<br/>原始 Issue / 外部 PR"] --> Tri["1. /triage 分流状态机<br/>• 代码库查重 + .out-of-scope/*.md 概念查重<br/>• 先复现验证（Bug 跑测 / PR 拉分支跑测）<br/>• 信息不足双调 grilling + domain-modeling<br/>• 评论全部置顶 AI 分流声明"]
    Tri --> Res{"分流落盘（唯一分类 + 唯一状态）"}
    Res -- "被拒增强需求" --> OOS["写入 .out-of-scope/{concept}.md<br/>附链接关闭（已实现功能绝不写入！）"]
    Res -- "缺关键信息" --> NeedInfo["贴 Triage Notes 等提报人补充"]
    Res -- "规格完备可委派" --> Ready["打 ready-for-agent + 贴持久化 Agent Brief<br/>（只写接口契约与验收标准，禁文件路径与行号）"]
    Ready --> Clear["★ 阶段边界：/clear 开全新窗口"]
    Clear --> Impl["2. /implement #{issue} → pr"]
```

<AgentReplay
  title="外来工单分流到独立窗口交付：双查重 + 抗过期 Agent Brief → /implement"
  skill="/triage → /implement"
  badge="汇入匝道 2 · 外来输入闭环"
  caption="核心看点：分流窗口绝不顺手改代码，而是把问题收敛为脱离易过期行号的持久化 Agent Brief 后 /clear 交给 /implement。"
>

<ReplayTurn role="user" meta="分流窗口 · Round 1">

/triage 帮我处理外部提报的 `#91`（请求叠加 3 张平台券）和 `#92`（压测反馈优惠券并发超核销）。

</ReplayTurn>

<ReplayTurn role="tool" summary="#91 命中叠加红线写入 .out-of-scope/ 并关单；#92 实跑 mvn test -Plab-bug 确认复现并生成持久化 Agent Brief" meta="/triage 双查重 + 先复现">

```text
- #91 [enhancement + wontfix]：与 sandbox/GLOSSARY.md 同类型禁叠加规则冲突 -> 新建 .out-of-scope/multi-platform-coupon-stacking.md 并附 AI 分流声明评论关闭
- #92 [bug + ready-for-agent]：已通过 `mvn test -Plab-bug` 复现 16 线程并发超核销 -> 发布带 AI 声明的持久化 Agent Brief（只写 CouponRedemptionService / RedemptionRecord 契约与验收标准，零文件路径与行号）
```

</ReplayTurn>

<ReplayTurn role="system" label="阶段边界动作：/clear → 新窗 /implement #92" meta="跨窗交接执行期">

清空分流会话后开启全新窗口运行 `/implement #92`：实现 Agent 仅凭持久化 Agent Brief 即可探索当前最新代码、按 `tdd` 修复并双轴 `code-review`，最后按 `pr` 规范输出变更故事与风险定级（详细过程见 [`/triage` 实战页](/02-plan-and-slice/triage)）。

</ReplayTurn>

</AgentReplay>

---

## 2. 独立情境微剧本 B · 撞上人机密钥墙（`wizard`）

- **触发情境**：任何剧本推进到接入第三方云服务、支付 API Key、飞书 Webhook 或配置 GitHub Actions Secrets 时，必须人类点浏览器控制台且**严禁把明文密钥贴进 AI 对话**。
- **标准微剧本（3 步零泄露）**：
  1. **自动激活 [`wizard`](/05-collab-and-meta/wizard)**：扫描仓库 `.env.example` 与 `.github/workflows/*` 抽清所有 `secrets.*` / `vars.*`，向你确认阶段顺序；
  2. **仅编 `STAGES` + 静态验证**：原样复用固定公共库 `template.sh`（不改库代码），写出 `open_url` + `ask_secret` + `write_env`（`0600` 权限）+ `set_secret`，跑 `bash -n` 静态检错且**绝不由 Agent 试跑**；
  3. **人类本地终端盲输落地**：你在本地运行 `bash scripts/setup-xxx-wizard.sh`，真实密钥经隐藏终端直落 `.env.local` 与 `gh secret`，全程 0 字节进入模型上下文；一次性脚本用完即删。

---

## 3. 独立情境微剧本 C · 跨目录系统补课与无仓库立项（`/handoff` + `/teach` · `/grill-me`）

### 微剧本 C1：工程中途暴露知识盲区 → `/handoff` 跳出 `/teach` 补课再回主线

1. 在主仓拷打或排障时，若发现自己并非“听不懂 AI 表达”（那该用 [`/wait-what`](/01-align-and-model/wait-what)），而是**对底层原理存在系统性盲区**（例如 `ConcurrentHashMap.compute` 桶锁或 Git Worktree 对象模型）；
2. **绝不在业务代码仓库根目录运行 `/teach`**！在原工程会话执行 [`/handoff`](/05-collab-and-meta/handoff) 生成 OS 临时目录交接稿；
3. 切换到个人独立学习仓库（如 `~/learning-java-concurrency/`），开新会话运行 [`/teach`](/05-collab-and-meta/teach) 建立 `MISSION.md`、`RESOURCES.md`、5 分钟微课与 `learning-records/`，通过提取练习建立真实**存储强度**；
4. 学通后直接回到原业务工程窗口继续推进。

### 微剧本 C2：尚未建仓的纯构思立项 → `/grill-me` → `/handoff` 带入新仓库

1. 还没有代码仓库、只需要收敛产品定位、技术栈或架构方向时，使用无状态拷打入口 [`/grill-me`](/01-align-and-model/grill-me)（仅委托 [`grilling`](/01-align-and-model/grilling)，不生成词表/ADR）；
2. 设计树前沿收敛并拍板后，用 [`/handoff`](/05-collab-and-meta/handoff) 把立项结论写入系统临时目录；
3. 初始化代码仓并运行一次 [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills) 并 `/clear` 后，再带着交接稿进入 [`/grill-with-docs`](/01-align-and-model/grill-with-docs) 开启正式研发主干流！

---

## 4. 动手核验与全站收官自检

```bash
# 1. 核对本仓库分流标签与外部 PR 分流开关配置
cat docs/agents/triage-labels.md
cat docs/agents/issue-tracker.md | head -n 35

# 2. 验证本机 gh CLI 与 Bash 环境均已就绪（供 /triage 与 wizard 本地执行）
bash --version
gh label list --repo atengk/mattpocock-learning
```

### 恭喜通关！下一步行动建议

你已经走完了 `mattpocock/skills` `v1.3.2` 全站 **27 个正式技能** 与 **6 套真实项目多技能组合剧本**。建议立刻挑一个你手头正在开发的真实仓库：

1. 运行一次 [`/setup-matt-pocock-skills`](/00-quickstart/setup-matt-pocock-skills) 接通追踪器与领域配置；
2. 遇到不确定走哪条路时，随时向 [`/ask-matt`](/00-quickstart/ask-matt) 提问，或回到 [27 技能全景导图与统一术语速查](/00-quickstart/skills-map-and-glossary) 5 秒定位工具；
3. 从今天起，让每一轮编码都走在紧反馈闭环与 ~150k 聪明区之内。

### 关联单技能精读

- **本剧本涉及单技能**：[`/triage`](/02-plan-and-slice/triage) · [`/implement`](/03-build-and-debug/implement) · [`pr`](/04-review-and-evolve/pr) · [`wizard`](/05-collab-and-meta/wizard) · [`/handoff`](/05-collab-and-meta/handoff) · [`/teach`](/05-collab-and-meta/teach) · [`/grill-me`](/01-align-and-model/grill-me) · [`grilling`](/01-align-and-model/grilling) · [`domain-modeling`](/01-align-and-model/domain-modeling)
- **回到总览**：[06 · 真实项目多技能实战剧本总览](/06-capstone-lab/)
