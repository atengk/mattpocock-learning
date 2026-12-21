---
title: /retro · 会话复盘与环境复利进化
order: 6
description: 在清窗前对有波折的编码或排障会话进行复盘，显式调用 writing-for-agents，按“实现最挤、评审最轻”分流哲学输出环境升级提案——机械进 Linter/CI、判断进评审标准、AGENTS.md 反向瘦身。
---

# `/retro` · 会话复盘与环境复利进化

绝大多数开发者遇到 AI 犯错后的本能反应，是随手往 `AGENTS.md` 或 `CLAUDE.md` 里追加一行“以后千万别再犯 X！”——三个月后，根指引文件膨胀到 800 行，每次对话还没干活就白烧数万 tokens，AI 反而越来越糊涂。**`/retro`** 彻底扭转了这种恶性循环：**复盘的对象是 Agent 所处的工程环境，目标是用确定性检查与评审分流制造复利，同时让 `AGENTS.md` 反向越变越瘦。**

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 会话复盘与环境进化编排器（Retrospective）· **User-invoked**（`disable-model-invocation: true`，**只按严重度提出环境改进提案，绝不擅自自动改动文件**） |
| **源码调用关系** | **显式调用谁**：[05 阶段 `writing-for-agents`](/05-collab-and-meta/)（Step 1 强制先加载 Agent 文档写作与减脂指南）<br>**被谁调用**：无（由人类在有波折的开发或排障会话收尾主动触发） |
| **阶段边界守则** | **黄金触发时机 = 清窗前的同一会话（`Continue`）**！趁刚刚踩过的坑、走过的弯路和工具报错仍作为一手源留在聪明区里，直接执行 `/retro`；若窗口已经 `/clear` 或早已撑爆，则新开窗口并显式提供旧会话日志路径让它读取一手记录 |
| **触发指令** | `/retro`（默认复盘当前会话）或指定历史会话：`/retro 复盘昨天排查并发超核销的会话日志 <path>` |
| **核心产物** | 按严重度排序的 7 类环境改进提案清单（经你逐条审批后，再将采纳项落盘到 CI/Linter、`CODING_STANDARDS.md` 或瘦身后的 `AGENTS.md`） |
| **上游 `v1.3.2` 源码** | [`skills/engineering/retro/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/retro/SKILL.md) |
| **所属组合剧本** | [剧本 2 · 主干跨会话流收尾](/06-capstone-lab/playbook-02-multi-session-and-concurrency) · [剧本 3 · 并发排障同窗复盘](/06-capstone-lab/playbook-03-hard-bug-closed-loop) |

---

## 2. 一图看懂核心分流哲学：实现窗口最挤，评审窗口最轻

理解 `/retro` 最值钱的一条架构洞见（源自 `retro/SKILL.md` `Implementation vs Review` 节）：

- **实现阶段（Implementation）上下文压力最大**：实现 Agent 要同时探索代码、理解业务、编写实现、调试测试失败，每一行无关的全局规则都在挤占它的聪明区；
- **评审阶段（Review）上下文压力最小**：评审 Agent 只接手一份干净的 `git diff`，不需要探索也不需要排障，天然适合背负需要判断力的编码标准！

```mermaid
flowchart TB
    Start["刚经历波折的编码 / 排障会话结束<br/>※ 在 /clear 之前同窗输入 /retro（或新窗指定旧会话日志路径）"] --> Load["Step 1–2：显式调用 Skill tool: writing-for-agents<br/>读取本会话（或指定日志）一手挣扎过程"]
    Load --> Audit["Step 3 · 沿 7 大维度筛查环境摩擦：<br/>1. Navigation 导航盲区    2. Automated checks 缺失/未接线门禁<br/>3. Coding standards 评审漏抓  4. Global AGENTS.md 过重膨胀<br/>5. Tool economy 高耗工具   6. No-ops 无效废话指令<br/>7. Information access 信息不可见"]

    Audit --> Route{"发现的违规或教训应该落位去哪儿?"}
    Route -- "机械违规<br/>（固定语法/禁用API/盘符路径/文件位置）" --> CI["首选：写进确定性自动化检查<br/>Linter / Pre-commit / CI 脚本<br/>（先查仓库已有脚本是否未接线或静默失效！）"]
    Route -- "需要判断力的规范<br/>（跨文件一致/风格契合/结构取舍）" --> Std["写入 CODING_STANDARDS.md<br/>专供 code-review 评审期读取<br/>（超 1000 行则拆文件夹指针）"]
    Route -- "目录与资料寻路困难" --> Ptr["在 AGENTS.md 仅追加 1 行导航指针<br/>（Context Pointer）指向独立参考文档"]
    Route -- "AGENTS.md 里已有过时/无效/可迁移条文" --> Slim["反向瘦身：直接删掉 No-ops<br/>把能机器查的迁去 CI、能评审查的迁去标准文档"]

    CI --> Rank["Step 4 · 按严重度排序呈现提案清单<br/>（等待人类逐项拍板，绝不私自静默改文件）"]
    Std --> Rank
    Ptr --> Rank
    Slim --> Rank
```

---

## 3. 沙盒实战剧本：基于本仓库真实踩坑经历运行 `/retro`

下面还原在本手册真实开发过程中遇到的经典摩擦（Mermaid 尖括号占位符被 `DOMPurify` 清洗、`<ReplayTurn>` 缩进导致构建报错、以及根指引文件逐渐变厚）后，在清窗前同窗执行 `/retro` 产出高杠杆环境升级提案的真实推演。

<AgentReplay
  title="清窗前同窗复盘：把文档踩坑机械化下沉为脚本门禁并反向瘦身 AGENTS.md"
  skill="/retro"
  badge="mattpocock-learning · 环境复利复盘"
  caption="核心看点：注意 /retro 没有建议“往 AGENTS.md 再加 5 条警告”，而是把机械规则直接升级成确定性脚本检查，反而提议给 AGENTS.md 减脂！"
>

<ReplayTurn role="user" meta="清窗前同窗 Continue · Round 1">

/retro 刚才连续写完好几篇技能实战页，中间踩过两次坑：一是 Mermaid 节点写了尖括号占位符被 DOMPurify 清洗截断，二是之前差点把 `<ReplayTurn>` 闭合标签缩进导致构建报错；另外我感觉仓库 `AGENTS.md` 也在越写越长。帮我做一次彻底复盘。

</ReplayTurn>

<ReplayTurn role="tool" summary="Step 1–3：加载 writing-for-agents → 扫描 scripts/check-docs-hygiene.mjs、package.json、AGENTS.md 与本会话一手踩坑记录" meta="加载写作准则 + 检查现有门禁脚本">

```text
[现有门禁审计结果]
- package.json 已挂载 `pnpm run check:docs` -> `scripts/check-docs-hygiene.mjs`（目前检查绝对路径与跨根死链）
- 缺失机械检查：尚未校验 Mermaid 代码块内非 <br/> 尖括号占位符，也尚未校验 <ReplayTurn> 顶格与前后空行红线
- 导航指引现状：AGENTS.md 含少量可由脚本确定性拦截的细则，以及可下沉至专属参考文档的段落
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Step 4 · 按严重度排序的环境升级提案（不擅自修改文件）">

已加载 `writing-for-agents` 并复盘本会话一手记录。按严重度从高到低提出 **4 项环境改进提案**（等待你确认采纳项后再动手）：

1. **P1 · Automated checks（机械违规 → 升级既有 `scripts/check-docs-hygiene.mjs`，绝不靠提示词硬背）**
   - **问题**：Mermaid 节点误写 `<slug>`/`<script>` 以及 `<ReplayTurn>` 缩进报错都是 **100% 确定性的固定语法模式**。继续靠人工记忆或往 `AGENTS.md` 写红线，治标不治本。
   - **提案**：直接扩展已接线的 `scripts/check-docs-hygiene.mjs`，新增两条秒级正则门禁：① 扫描所有 `mermaid` 代码块拦截除 `<br/>` 外的尖括号标签；② 校验所有 `<ReplayTurn` / `</ReplayTurn>` 必须 0 缩进且前后留空行。

2. **P2 · Coding standards（判断型规范 → 独立评审标准文档，释放实现期聪明区）**
   - **问题**：诸如“单技能页实战实录是否忠于真实靶场类与算例、避坑项是否有干货而非凑字数”属于需要判断力的标准，实现期塞满提示词会挤压上下文。
   - **提案**：将文案质感与源码对齐核查清单沉淀至独立评审参考文档（如 `CODING_STANDARDS.md`），仅在 `code-review` 双轴评审期按指针加载。

3. **P3 · Global `AGENTS.md` 反向瘦身（去除已机械化条文 + 仅留 Context Pointers）**
   - **问题**：一旦 P1 的两条红线落地到 `check:docs` 脚本，继续在 `AGENTS.md` 里长篇重复描述就会退化成低信噪比噪音。
   - **提案**：遵照 `writing-for-agents` 精简原则，将 `AGENTS.md` 中可由工具自动守卫的细则删薄，只保留指向 `docs/research/`、`docs/adr/`、`GLOSSARY.md` 与 `scripts/` 的极简导航指针。

4. **P4 · Information access（消除测试输出盲区）**
   - **问题**：无头浏览器验收时，需要手动确认懒加载截图与子路径静态资源状态。
   - **提案**：在后续总验收阶段将常用校验脚本沉淀为一键复查命令，让 Agent 一条指令即可观测全部 HTTP 状态与 SVG 渲染健康度。

请问你要采纳哪几项？你拍板后我再按需落盘。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

下次你在任何工程会话中遇到哪怕一次“Agent 兜了 3 圈才找到文件”或“评审时才发现违背了团队约定”的波折，**千万别直接关掉窗口或顺手 `/clear`**——立刻在同一会话末尾敲一句：

```text
/retro
```

也可以现在就对本仓库自检一次现有自动化门禁（对应 `/retro` 第 2 项“先看已有检查是否齐全且已接线”的习惯）：

```bash
# 查看当前仓库已接线的全部检查与构建脚本
cat package.json
cat scripts/check-docs-hygiene.mjs
```

**验收标准**：
- `/retro` 第一步先调用了 `writing-for-agents`；
- 输出的每条提案都严格区分了**机械违规（落 Linter/CI）**与**判断型规范（落 `CODING_STANDARDS.md`）**；
- 提案按严重度排序，且包含检查 `AGENTS.md` 是否存在可瘦身/No-op 废话的审计；
- 在你明确拍板前，Agent **没有**自作主张改动任何文件。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **一遇踩坑就往 `AGENTS.md` 塞十行“严禁……必须……”的补丁**
   - 后果：每次实现会话上下文都被海量历史补丁淹没，真正关键的指令反而被淹死在退化区（Dumb Zone）。
   - 正解：机械问题全进自动化脚本/CI，判断问题全进 `CODING_STANDARDS.md` 给评审 Agent 看，`AGENTS.md` 越瘦越好！
2. **平平稳稳一次就写完的顺风会话也机械式硬跑 `/retro`**
   - 正解：没有遇到明显摩擦或失误时，根本不需要强行复盘凑提案——只在“确实绕了弯路、踩了坑、发现了环境盲区”的会话末尾跑 `/retro`。
3. **还没复盘就手快 `/clear`，结果下个窗口复盘时啥都不记得**
   - 补救办法：如果已经不小心清空窗口，别靠脑补描述经过，直接把该历史会话的本地一手日志路径交给新窗口的 `/retro` 读取分析。
4. **重复造一个新检查脚本，却没发现仓库里早就有一个坏掉或没接进 CI 的旧脚本**
   - 正解：遵守源码 Automated checks 铁律——**先读仓库既有 `package.json` / `pom.xml` / `.github/workflows/`**，把“已有却未接线或静默失效的检查”修通，远比另起炉灶更有价值。

### 上下游联动

- **第 1 步显式调用的元技能**：[05 阶段 `writing-for-agents`（Agent 文档写作与减脂法则）](/05-collab-and-meta/)
- **最常见的两大上游触发点**：[`pr · 视觉摘要与单/双向门风险评估`](/04-review-and-evolve/pr)（主干交付尾声）与 [`diagnosing-bugs · 6 阶段强门禁排障匝道`](/03-build-and-debug/diagnosing-bugs)（修完并发/疑难缺陷后清窗前同窗必跑）
- **承接评审期判断规范的消费者**：[`code-review · 双轴并行代码评审`](/04-review-and-evolve/code-review)
