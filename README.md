# Matt Pocock Skills 实战手册 (`mattpocock-learning`)

> 基于 [mattpocock/skills](https://github.com/mattpocock/skills) 官方 `v1.3.2` 的**图文并茂、多实践少理论**中文实战教程与 Java Spring Boot 演练靶场。

在线站点：<https://atengk.github.io/mattpocock-learning/>

---

## 快速启动

### 1. 文档站点（基于 VitePress Zenith）

```bash
# 安装依赖
pnpm install

# 启动本地热更新预览 (http://localhost:5173)
pnpm dev

# 严格 TypeScript 类型检查
pnpm typecheck

# 本地构建（默认 base='/'）
pnpm build

# 模拟 GitHub Pages 子路径构建（base='/mattpocock-learning/'）
pnpm build:pages

# 预览静态构建产物
pnpm preview
```

### 2. Java Spring Boot 实战演练靶场（`sandbox/`，即将构建）

```bash
cd sandbox

# 默认验证：主干订单履约测试全绿
mvn test

# 排障实验：精准变红复现优惠券超核销 Bug（配套 /diagnosing-bugs）
mvn test -Plab-bug

# TDD 实验：按切片逐个从红变绿（配套 /tdd）
mvn test -Plab-tdd
```

---

## 目录结构规划

```text
mattpocock-learning/
├── docs/                       # 基于 VitePress Zenith 的实战图文站点
│   ├── .vitepress/             # 主题扩展、全局开关、自动化侧边栏与组件
│   ├── diagrams-src/           # Draw.io 可编辑 .drawio 源文件
│   ├── public/                 # 本地化视觉资产（images / diagrams / screenshots / demos）
│   ├── 00-quickstart/          # 00 · 开箱上手与技能路由
│   ├── 01-align-and-model/     # 01 · 需求对齐与领域建模
│   ├── 02-plan-and-slice/      # 02 · 规格拆解与任务规划
│   ├── 03-build-and-debug/     # 03 · 编码实现与闭环排障
│   ├── 04-review-and-evolve/   # 04 · 评审重构与架构演进
│   ├── 05-collab-and-meta/     # 05 · 跨会话协作与元技能
│   └── 06-capstone-lab/        # 06 · 端到端综合实战演练
├── sandbox/                    # Java 21 + Spring Boot 3 + H2 多场景演练靶场
├── GLOSSARY.md                 # 站点统一领域词汇表
├── AGENTS.md                   # 仓库开发与 AI 协同规范
└── package.json
```

---

## 许可协议

本项目文档与工程代码基于 [Apache-2.0](./LICENSE) 协议开源；所剖析的技能方法论对齐上游 [mattpocock/skills](https://github.com/mattpocock/skills)（MIT License）。
