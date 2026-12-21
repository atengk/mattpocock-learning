---
title: wizard · 人机密钥墙交互式 Bash 向导
order: 5
description: 当研发或部署撞上只有人类能执行的第三方控制台点击、API 密钥申请或 CI Secrets 配置墙时，由模型自动基于固定 template.sh 生成交互式 Bash 向导——本地盲输密钥直落 .env 与 gh secret，密钥永不进入模型上下文。
---

# `wizard` · 人机密钥墙交互式 Bash 向导

研发推进到对接支付网关、配置云平台 OAuth、申请通知 Webhook 或设置 GitHub Actions Secrets 时，AI 常常撞上一堵无法逾越的墙：**登录第三方控制台、点按钮开启测试模式、复制私钥并写进本地 `.env` 与 CI Secrets——这些步骤只能人类亲手做，但既繁琐又绝不能把明文密钥粘贴进 AI 聊天框！**

`wizard` 给出了极其优雅的工程解法：**让 Agent 生成一份基于统一交互库的 Bash 向导脚本，然后由你自己在本地终端运行**——脚本自动逐页弹开浏览器、分屏指引每一步点击、隐藏输入（盲输）密钥并幂等落盘到 `.env` 与 `gh secret`，**全程密钥零接触模型上下文**。

## 1. 30 秒速查卡

| 维度 | 说明 |
| :--- | :--- |
| **官方角色** | 人机边界向导生成器（Interactive Wizard Generator）· **Model-invoked**（无前导 `/`；遇到基建开通、凭据/CI Secrets 配置、第三方控制台操作或一次性切换时由模型自动激活；**严禁用于 Agent 自己能做的步骤**） |
| **源码调用关系** | **显式调用谁**：无（严格复制同目录固定公共库 `template.sh`，**绝不手改 `STAGES` 标记上方任何库代码**，只编写 `run_wizard()` 里的阶段步骤）<br>**被谁调用**：无（自主激活） |
| **阶段边界守则** | 在主干研发或部署途中撞上人工操作墙时同窗生成并静态检查，随后由人类在独立本地终端执行；脚本默认**一次性抛弃**（用完即删），仅当团队需要长期复用的新员工初始化向导时才提交入库并挂进 `README` |
| **触发指令** | 无需背命令，遇到人工控制台/密钥配置墙时直接说“帮我用 `wizard` 生成一个配置 Stripe / 飞书 Webhook 与 GitHub Secrets 的交互式 Bash 向导” |
| **核心产物** | 可执行的交互式 Bash 脚本（一次性放临时/scratch 路径，复用放 `scripts/setup-*.sh`），经 `bash -n` 与 `shellcheck` 静态验证，**Agent 绝不自己运行** |
| **上游 `v1.3.2` 源码** | [`skills/engineering/wizard/SKILL.md`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/wizard/SKILL.md) · [`template.sh`](https://github.com/mattpocock/skills/blob/v1.3.2/skills/engineering/wizard/template.sh) |
| **所属组合剧本** | [剧本 6 · 独立工具锦囊（`wizard` 零泄露密钥向导）](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit) |

---

## 2. 一图看懂流程：4 步生成流与“密钥永不进模型上下文”隔离架构

```mermaid
flowchart TB
    Wall["开发/部署撞上人工墙：<br/>第三方控制台点击 / 申请 API 密钥 / 配置 CI Secrets / 不可逆切换"] --> Check{"这一步 Agent 自己能完成吗?"}
    Check -- "能（如写代码/跑测试/建分支）" --> NoWizard["严禁调用 wizard！<br/>直接由 Agent 自己完成"]
    Check -- "不能（必须人类点网页或输私钥）" --> S1["Step 1 · 盘点仓库现状（绝不冷问）<br/>扫描 .env.example / README / docker-compose / .github/workflows/*<br/>抽清所有 secrets.* 与 vars.*，向人类确认阶段顺序与落位"]

    S1 --> S2["Step 2 · 精确映射每阶段点击路径<br/>URL → 点击路径 → 取值位置 → 目标变量（不确定的 UI 先问不瞎编）"]
    S2 --> S3["Step 3 · 基于固定 template.sh 编写 STAGES：<br/>※ 严禁修改 STAGES 上方库代码，全部放进 run_wizard() 内<br/>• open_url（支持 WSL/Windows/macOS/Linux）先开网页再提问<br/>• ask_secret 盲输私钥 + write_env（0600 幂等写 .env）<br/>• set_secret / set_var 仅写 CI 真需要的项（无 gh 自动降级清单）<br/>• 不可逆动作前强制 confirm 二次确认"]

    S3 --> S4["Step 4 · 静态核验并交接（Agent 绝不端到端试跑！）<br/>• bash -n + shellcheck + chmod +x<br/>• 静态核对每个 set_secret 名与 CI 中 secrets.* 100% 一致"]

    S4 --> HumanRun["人类在本地终端亲手运行 ./scripts/setup-xxx.sh：<br/>浏览器自动打开 → 终端静默盲输 → 直落 .env (0600) & gh secret<br/>★ 真实密钥全程 0 字节进入 AI 对话与上下文！"]
```

### `template.sh` 开箱即用的 15 个内置助手原语（严禁手改库代码）

| 助手函数 | 工程细节与安全保障 |
| :--- | :--- |
| `banner` / `stage` / `finish` | 每次进入新阶段自动清屏保持单步聚焦；支持随时 `Ctrl-C` 中断重跑并自动记住已存值；结尾汇总写入项与跳过待办 |
| `say` / `step` / `note` / `warn` | 统一对齐与终端色彩排版，非 TTY 管道输出自动降级无乱码 |
| `open_url` | 跨平台自动拉起浏览器（依次探测 `wslview`、`explorer.exe`、`xdg-open`、`open`） |
| `ask` / `ask_secret` | 读取 `.env` 已有值供回车保留；**`ask_secret` 使用 `read -rs` 静默盲输不回显** |
| `write_env` | 首次创建自动 `umask 077` 锁定 **`0600` 仅本人可读权限**，单引号安全转义并幂等覆盖旧值 |
| `set_secret` / `set_var` | 通过 `printf '%s' "$val" \| gh secret set` 管道安全写入 GitHub Secrets（不把密钥暴露在进程命令行参数里）；`gh` 未就绪时记入 `SKIPPED` 清单优雅降级 |
| `pause` / `confirm` | 等待人类在浏览器操作完成，或在不可逆变更前强制 `[y/N]` 门禁确认 |

---

## 3. 沙盒实战剧本：为 GitHub CI 通知接入生成密钥零泄露向导

假设我们后续计划给 `mattpocock-learning` 的部署流水线增加飞书群机器人通知（需要 `FEISHU_WEBHOOK_URL` Webhook 凭据地址与 `FEISHU_SIGNING_SECRET` 签名密钥写入本地 `.env.local` 与 GitHub Actions Secrets）。看 `wizard` 如何避免把真实 Webhook 和签名密钥贴进对话框。

<AgentReplay
  title="撞上通知密钥配置墙：wizard 扫描 CI 引用并生成零泄露 Bash 向导实录"
  skill="wizard"
  badge="scripts/setup-notify-wizard.sh"
  caption="核心看点：Agent 先读工作流文件确认确切的 secrets 键名、只改 template.sh 下半段 STAGES、仅跑 bash -n 静态检查而不私自运行，密钥全程由人类在本地终端盲输落盘。"
>

<ReplayTurn role="user" meta="Round 1 · 撞上人工控制台与密钥配置墙">

我想给仓库部署流程接一个飞书群发布通知，需要在飞书群里建自定义机器人、开签名校验，然后把 Webhook 地址和签名密钥配到 `.env.local` 和 GitHub Actions Secrets。请用 `wizard` 给我生成一个交互式配置向导，注意不要让我把真实密钥贴在对话框里。

</ReplayTurn>

<ReplayTurn role="tool" summary="Step 1：扫描 .github/workflows/* 与 .env.example 核实 CI 所需的精确密钥变量名" meta="盘点现状 · 不冷问">

```text
扫描完成：
- 本地目标文件：ENV_FILE=.env.local（已被 .gitignore 忽略，防止误提交）
- GitHub Actions 目标密钥：FEISHU_WEBHOOK_URL（密）、FEISHU_SIGNING_SECRET（密）
- 可选公开变量：NOTIFY_ENV_LABEL（写入 GitHub Repository Variable）
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 1 · 先请人类确认阶段顺序与每项归属">

已盘点仓库配置需求，拟定 **2 个阶段** 的交互向导，请确认顺序与落位：

1. **Stage 1 · 飞书自定义机器人与签名密钥**：
   - 取值来源：飞书群设置 → 群机器人 → 添加自定义机器人 → 勾选“签名校验”；
   - 产出：`FEISHU_WEBHOOK_URL`（盲输，写 `.env.local` + GitHub Secret）、`FEISHU_SIGNING_SECRET`（盲输，写 `.env.local` + GitHub Secret）。
2. **Stage 2 · 发布通知环境标识（非机密）**：
   - 取值来源：人工确认环境名（如 `production`）；
   - 产出：`NOTIFY_ENV_LABEL`（可见输入，写 `.env.local` + GitHub Variable）。

确认后我基于 `template.sh` 生成脚本并做 `bash -n` 静态核验；用完如无需保留给团队可直接删除。是否确认？

</ReplayTurn>

<ReplayTurn role="user" meta="Round 2">

确认，做成团队可复用的脚本放在 `scripts/setup-notify-wizard.sh`。

</ReplayTurn>

<ReplayTurn role="tool" summary="复制 template.sh（严禁改动 STAGES 上方公共库），编写 2 个 Stage 并执行 bash -n 静态验证" meta="Step 3–4 · Author & Static Check">

```bash
# 仅展示 STAGES 标记下方编写的 run_wizard() 内容（上方公共库保持与 template.sh 逐字节一致）
run_wizard() {
# 注意：上方 template.sh 已先执行 ENV_FILE="${ENV_FILE:-.env}"，此处须直接显式覆盖而非用 :- 默认语法
ENV_FILE=".env.local"
TOTAL_STAGES=2

banner "mattpocock-learning 发布通知密钥配置向导"

stage "飞书自定义机器人与签名校验"
say "本阶段将引导你创建群机器人，并以盲输方式安全写入 .env.local 与 GitHub Secrets。"
open_url "https://open.feishu.cn/document/client-docs/bot-v3/add-custom-bot"
step "在目标飞书群打开：群设置 → 群机器人 → 添加机器人 → 自定义机器人。"
step "开启「安全设置 → 签名校验」，先复制 Webhook 地址，再复制签名密钥。"
ask_secret FEISHU_WEBHOOK_URL "请粘贴 Webhook 地址（输入隐藏）:"
ask_secret FEISHU_SIGNING_SECRET "请粘贴签名密钥（输入隐藏）:"
write_env FEISHU_WEBHOOK_URL "$FEISHU_WEBHOOK_URL"
write_env FEISHU_SIGNING_SECRET "$FEISHU_SIGNING_SECRET"
set_secret FEISHU_WEBHOOK_URL "$FEISHU_WEBHOOK_URL"
set_secret FEISHU_SIGNING_SECRET "$FEISHU_SIGNING_SECRET"

stage "发布通知环境标识"
say "配置通知卡片中展示的环境名称（非机密，写入 GitHub Repository Variable）。"
ask NOTIFY_ENV_LABEL "请输入环境标签（例如 production）:"
write_env NOTIFY_ENV_LABEL "$NOTIFY_ENV_LABEL"
set_var NOTIFY_ENV_LABEL "$NOTIFY_ENV_LABEL"

finish
}

# Step 4：仅执行静态校验，绝不试跑交互脚本
bash -n scripts/setup-notify-wizard.sh && chmod +x scripts/setup-notify-wizard.sh
# （exit code 0：语法检查通过，变量名与目标 Secrets 100% 匹配）
```

</ReplayTurn>

<ReplayTurn role="agent" meta="Round 2 · 交由人类在本地终端运行">

脚本已生成并通过 `bash -n` 静态校验与变量名核对（按规范我**没有试跑它**，以免挂起等待输入）。

请在你的本地终端（Windows 推荐使用 Git Bash 或 WSL）亲自运行：

```bash
bash scripts/setup-notify-wizard.sh
```

全程密钥只经过你本机的隐藏终端输入直落 `0600` 权限 `.env.local` 与 `gh secret`，**绝不进入本会话上下文**。

</ReplayTurn>

</AgentReplay>

---

## 4. 动手任务与验收

如果你在团队项目里有需要新人手动配置 API Key 或 GitHub Secrets 的重复场景，可以直接试试触发 `wizard`；或者先做一道实操安全自检，验证你对 `wizard` 四条铁律的掌握：

```bash
# 1. 确认本机 Bash（Git Bash / WSL / macOS / Linux）与 gh CLI 就绪，以便后续运行向导脚本
bash --version
gh auth status
```

**生成任何 `wizard` 脚本后的 4 项验收清单**：
1. **`STAGES` 上方公共库零手改**：确保 `template.sh` 提供的 `open_url`、`ask_secret`、`write_env`（`0600` 权限）、`set_secret` 完整原样保留；
2. **先开网页再提问，机密一律走 `ask_secret`**：绝不对 Token/Secret/Webhook URL 使用明文 `ask`；
3. **只做静态校验，不让 Agent 亲自执行**：必须通过 `bash -n <script>`（有条件跑 `shellcheck`）并静态核对每个 `set_secret` 键名与 `.github/workflows/*.yml` 里的 `secrets.*` 完全一致；
4. **生命周期自觉**：一次性迁移脚本跑完即删；需要留仓复用的脚本记得写进 `README.md`，让下一位同事直接跑脚本而不必再问 AI。

---

## 5. 避坑清单与上下游联动

### 高频避坑清单

1. **把 Agent 自己能直接跑完的本地初始化命令（如 `pnpm install`、`mvn test`）塞进 `wizard`**
   - 正解：`wizard` 只包**必须人类出面**的步骤（点网页、登 OAuth、复私钥、拍板不可逆切换）；Agent 能自己做的直接让 Agent 做。
2. **Agent 偷懒没读第三方文档，就瞎编“点击 Dashboard → Settings → Magic Key”的过时按钮路径**
   - 正解：源码第 29 行明令禁止——不知道当前控制台真实 UI 路径时，必须坦诚告知用户或先查官方文档（甚至派 [`research`](/01-align-and-model/research) 查证），绝不编造不存在的菜单项。
3. **忍不住在 AI 工具里试跑刚生成的交互式向导，结果后台进程死锁挂起**
   - 正解：任何包含 `read` 交互输入的脚本都不能由 Agent 在非交互终端试跑——静态校验完毕后直接把启动命令交由人类在终端执行。
4. **用 `write_env` 写入 `.env` 却忘了确认该文件已在 `.gitignore` 中**
   - 安全底线：落盘任何真实凭据前，务必确认目标 `.env` / `.env.local` 已被 `.gitignore` 忽略且未被 Git 跟踪，防止误推送泄漏凭据。

### 上下游联动

- **不确定第三方控制台最新菜单步骤时的调研伙伴**：[`research · 后台一手信源调研子代理`](/01-align-and-model/research)
- **在 `/wayfinder` 探路遇到“需人类先开账号/领 Key 才能继续决策”时**：对应 [`/wayfinder`](/02-plan-and-slice/wayfinder) 的 `task`（HITL）决策票
- **回到全局实战串联**：[剧本 6 · 外来工单分流与独立工具锦囊](/06-capstone-lab/playbook-06-triage-and-standalone-toolkit)
