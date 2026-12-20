# 仓库协同与 Agent 开发规范 (Agent Guidelines)

本项目是【Matt Pocock Skills 实战手册 (`mattpocock-learning`)】，基于 VitePress Zenith（VitePress 1.6+ / Vue 3.5 / UnoCSS / Mermaid 12 / Markmap）与 Java 21 + Spring Boot 3 实战靶场构建，全面覆盖上游 `mattpocock/skills` `v1.3.2` 的 27 个正式版技能。

---

## 1. 文档站点架构约定 (`docs/`)

- **主题扩展入口**：`docs/.vitepress/theme/index.ts`，所有交互组件免 `import` 全局注册（含 Zenith 原生 `<VpImage>`、`<VpCard>`、`<VpTimeline>` 等及后续扩展的 `<AgentReplay>` 对话实录组件）。
- **子路径安全**：GitHub Pages 部署路径为 `/mattpocock-learning/`（`docs/.vitepress/config.ts` 中 `base = process.env.BASE_PATH || (process.env.CI ? '/mattpocock-learning/' : '/')`）。站内插图统一经 `<VpImage>` 或相对路径引用，确保 `/` 与 `/mattpocock-learning/` 双环境零 404。
- **7 阶段自动化侧边栏**：`docs/00-quickstart/` 至 `docs/06-capstone-lab/` 下任意 Markdown 文件通过 Frontmatter 的 `title` 与 `order` 自动纳入统一侧边栏。
- **单篇技能写作准则（多实践、少理论）**：
  1. 30 秒速查卡（何时用 / User-invoked 或 Model-invoked / 触发指令 / 产物 / 上游 `SKILL.md` 直链）
  2. 一图看懂流程（Draw.io 导出图或原生 Mermaid）
  3. 沙盒实战剧本（真实 Prompt、多轮对话与 Diff）
  4. 动手任务与 `mvn test` 验收标准
  5. 避坑清单与上下游 Combo 连招

---

## 2. 工程质量红线

- **零绝对路径**：仓库内 Markdown 正文严禁写入 `file:///` 或宿主机盘符（如 `C:/`、`D:/`），站内链接一律使用相对路径或路由路径。
- **测试隔离原则（`sandbox/`）**：默认 `mvn test` 必须 100% 绿灯；排障与 TDD 变红练习通过 JUnit 5 `@Tag` 与 Maven Profile（`-Plab-bug` / `-Plab-tdd`）隔离；参考答案放于 `sandbox/solutions/` 不干扰默认编译。
- **SSR 安全防御**：自定义 Vue 组件访问 `window` / `document` / `navigator` 前必须加 `typeof window !== 'undefined'` 守卫。

---

## 3. 领域文档与协作工作流

- **统一词汇表**：根目录 [GLOSSARY.md](./GLOSSARY.md)（文档体系词汇）与 `sandbox/GLOSSARY.md`（订单履约业务词汇）；详见 [docs/agents/domain.md](./docs/agents/domain.md)。
- **架构决策记录**：`docs/adr/` 目录按编号沉淀不可逆架构决策。
- **工单追踪规范**：通过 GitHub Issues 与 `gh` CLI 协作，详见 [docs/agents/issue-tracker.md](./docs/agents/issue-tracker.md) 与 [docs/agents/triage-labels.md](./docs/agents/triage-labels.md)。

---

## 4. 常用开发与验证命令

```bash
# 本地开发预览
pnpm dev

# TypeScript 严格类型诊断
pnpm typecheck

# 默认生产构建 & GitHub Pages 子路径构建
pnpm build
pnpm build:pages

# 预览静态产物
pnpm preview
```

---

## Agent skills

### Issue tracker

工单与规格通过本仓库的 GitHub Issues（`atengk/mattpocock-learning`）及 `gh` CLI 管理。详见 `docs/agents/issue-tracker.md`。

### Triage labels

采用 5 个默认标准分流标签：`needs-triage`、`needs-info`、`ready-for-agent`、`ready-for-human`、`wontfix`。详见 `docs/agents/triage-labels.md`。

### Domain docs

单上下文布局（`single-context`）：根目录 `GLOSSARY.md` 搭配 `docs/adr/`。详见 `docs/agents/domain.md`。
