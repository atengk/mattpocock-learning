# 仓库协同与 Agent 开发规范 (Agent Guidelines)

本项目是【Matt Pocock Skills 实战手册 (`mattpocock-learning`)】，基于 VitePress Zenith 与 Java 21 + Spring Boot 3 + H2 实战靶场构建，全面覆盖上游 `mattpocock/skills` `v1.3.2` 的 27 个正式版技能。

---

## 1. 必读上下文指针（按任务分支按需加载）

- **编写技能页、阶段导览、总图或组合剧本前**：先读 [docs/research/mattpocock-skills-workflows.md](./docs/research/mattpocock-skills-workflows.md)（锚定 `v1.3.2`「1 主干 + 3 匝道 + 1 周期养护 + 底层双词表」、聪明区 ~150k tokens、5 选 1 阶段边界与 27 技能源码级调用拓扑）。
- **设计或改动 `sandbox/` 靶场、测试隔离、`.scratch/` 与文档站架构前**：先读 [docs/adr/0001-init-mattpocock-learning.md](./docs/adr/0001-init-mattpocock-learning.md) 与 [docs/adr/0002-sandbox-isolation-and-scratch-convention.md](./docs/adr/0002-sandbox-isolation-and-scratch-convention.md)。
- **在任意文档或工单中使用方法论与架构术语前**：遵循根目录 [GLOSSARY.md](./GLOSSARY.md)（特别注意 `Seam` 不译作“边界”以避免与 DDD 重载）。

---

## 2. 文档站点与双轴内容约定 (`docs/`)

- **双轴结构**：`docs/00-quickstart/` 至 `docs/05-collab-and-meta/` 严格 1 技能 1 页覆盖 27 个正式技能（`in-progress` / `misc` 仅在 `00-quickstart` 保留精简边界表）；`docs/06-capstone-lab/` 聚焦 **6 套忠于官方拓扑的真实项目组合剧本**，并与单技能页双向互链。所有页面通过 Frontmatter `title` 与 `order` 自动纳入统一侧边栏。
- **单技能页固定 5 段（多实践、少理论）**：
  1. **30 秒速查卡**：官方角色（主干编排 / 汇入匝道 / 底层纪律 / 独立工具）、源码调用关系（调谁 / 被谁调）、阶段边界守则（Continue / `/clear` / `/handoff` / Subagent / `/compact`）、触发指令、产物、上游 `v1.3.2` `SKILL.md` 直链及所属组合剧本入口；
  2. **一图看懂流程**：Draw.io 导出图或原生 Mermaid；
  3. **沙盒实战剧本**：使用全局免导入的声明式插槽组件 `<AgentReplay>` + `<ReplayTurn>` 呈现真实多轮对话、可复制 Prompt 与原生 Shiki Diff；
  4. **动手任务与验收**：靶场命令与真实终端截图对照；
  5. **避坑清单与上下游联动**。
- **组件与子路径安全**：所有自定义组件在 `docs/.vitepress/theme/index.ts` 全局注册，访问 `window`/`document`/`navigator` 前加 `typeof window !== 'undefined'` 守卫；站内静态资源经 `<VpImage>` 或 `withBase()` 引用，保证 `/` 与 `/mattpocock-learning/` 双环境零 404。
- **视觉资产与离线演示铁律**：
  - AI 阶段插图（`docs/public/images/`）保持纯概念无复杂中文文字；
  - Draw.io 工程图（`docs/diagrams-src/` → `docs/public/diagrams/`）维护**单份高对比浅色源图**，深色模式依靠统一画板衬底，导出后逐张视觉自检无裁切重叠；
  - 交互式演示页（`docs/public/demos/*.html`）必须 **100% 零外部 CDN 纯自包含**；
  - PWA 仅预缓存核心壳资源，大图片与 HTML 演示页走按需运行期缓存。

---

## 3. 工程质量与靶场隔离红线

- **零绝对路径 & 零跨根死链**：仓库 Markdown 正文严禁出现 `file:///` 或本地盘符（`C:/`、`D:/`）；`docs/` 内页面严禁用相对路径跳出 `docs/` 根目录（如 `../../GLOSSARY.md` 会触发 VitePress 死链报错），引用仓库根文件改用行内代码或 GitHub URL。
- **`sandbox/` 四包自治与嵌套现场（遵循 ADR-0002）**：
  - `order/`（深模块 + 内存/H2 双适配器）、`coupon/`（TDD 4 切片）、`buggy/`（高并发超核销排障）、`legacy/`（浅模块上帝类重构）四个业务包刻意自治解耦，仅共享无状态 `Money`，严禁以“消除重复”为由跨包合并状态；
  - `sandbox/` 作为独立嵌套示范现场维护专属 `sandbox/GLOSSARY.md`、`sandbox/AGENTS.md`、`sandbox/docs/adr/` 与 `sandbox/.scratch/` 离线样板；
  - 默认 `mvn test` 保持 100% 绿灯；TDD 与排障变红实验通过 JUnit 5 `@Tag` + Maven Profile（`-Plab-tdd` / `-Plab-bug`）隔离；参考答案放在脱离编译路径的 `sandbox/solutions/`。
- **`.scratch/` 边界**：仓库 `.gitignore` 放行 `.scratch/` 用于随仓分发 `sandbox/.scratch/` 教学样板；Agent 自身临时排查脚本仍写入宿主会话隔离区，不散落于仓库根目录。
- **CI 门禁与发布**：仅保留 GitHub Pages 部署与双门禁 CI（前端 `typecheck`/`build` + 零绝对路径扫描 + `sandbox/` Java 21 `mvn test`），不维护冗余 Docker 分发配置。

---

## 4. 常用验证命令

```bash
# 站点开发、类型检查与双路径构建
pnpm dev
pnpm typecheck
pnpm build
pnpm build:pages
pnpm preview

# Java 靶场默认绿灯与隔离实验 Profile（在 sandbox/ 目录执行）
mvn test
mvn test -Plab-tdd
mvn test -Plab-bug
```

---

## Agent skills

### Issue tracker

工单与规格通过本仓库的 GitHub Issues（`atengk/mattpocock-learning`）及 `gh` CLI 管理。详见 `docs/agents/issue-tracker.md`。

### Triage labels

采用 5 个默认标准分流标签：`needs-triage`、`needs-info`、`ready-for-agent`、`ready-for-human`、`wontfix`。详见 `docs/agents/triage-labels.md`。

### Domain docs

单上下文布局（`single-context`）：根目录 `GLOSSARY.md` 搭配 `docs/adr/`（`sandbox/` 作为独立嵌套示范现场见 `ADR-0002`）。详见 `docs/agents/domain.md`。
