# 0001. 初始化 `mattpocock-learning` 架构底座与演练体系

为了打造一套图文并茂、多实践少理论的 `mattpocock/skills`（`v1.3.2`）中文实战学习站点与可运行代码靶场，我们确立以下初始架构决策。

## 核心决策

1. **文档框架**：基于本地 `vitepress-zenith`（`v1.4.3`）智能派生，完整复用 Mermaid 12、Markmap、`<VpImage>`、高清灯箱、命令面板与 Zen Mode 能力，同时裁剪无关的博客流与多版本归档模块。
2. **GitHub Pages 子路径兼容**：配置 `base = process.env.BASE_PATH || (process.env.CI ? '/mattpocock-learning/' : '/')`，并增强 `<VpImage>` 与 `<VpCommandPalette>` 自动调用 VitePress `withBase()`，保证本地 `/` 预览与线上 `/mattpocock-learning/` 部署零 404。
3. **统一 7 阶段侧边栏**：按真实开发流水线（`00-quickstart` → `06-capstone-lab`）通过 `scanDirectory` 自动构建全局统一侧边栏，确保在任意技能页均可随时跳转上下游技能。
4. **4 层视觉资产策略**：AI 封面/阶段场景插图（无复杂中文小字）+ Draw.io 单源高对比浅色工程图（`.drawio` 源码 + 导出高清图，深色模式配柔和画板衬底）+ Zenith 原生 Mermaid/Markmap + 沙盒真实运行终端截屏、零外部 CDN 纯自包含 HTML 演示产物与插槽式 `<AgentReplay>` 对话实录组件。
5. **Java Spring Boot 多场景靶场隔离**：`sandbox/` 采用 Java 21 + Spring Boot 3 + H2 + JUnit 5（零外部中间件），通过 JUnit 5 `@Tag` 与 Maven Profile 保证默认 `mvn test` 全绿，`-Plab-bug` / `-Plab-tdd` 按实验精准变红练手（四包自治拓扑、嵌套示范文档与 `.scratch/` 放行细节见 [ADR-0002](./0002-sandbox-isolation-and-scratch-convention.md)）。

## 产生的后果

- 站点开发与发布流程开箱具备 TypeScript 严格检查、GitHub Pages 自动部署、PWA 精简核心壳预缓存（避免大媒体触发上限）与子路径安全校验能力；
- CI 需同时覆盖文档站构建与 `sandbox/` 的 Java 21 + `mvn test` 门禁，并清理非必要的容器化分发流水线；
- `.gitignore` 显式放行 `sandbox/` 源码与 `.scratch/` 本地工单样板，仅忽略 `sandbox/target/` 等构建产物。
