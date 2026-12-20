# Commerce Sandbox Agent 协同规范

本工程是 `mattpocock-learning` 的独立嵌套演练靶场（Java 21 + Spring Boot 3 + H2 + JUnit 5，零外部中间件依赖），用于实操 `mattpocock/skills`（`v1.3.2`）工程工作流。

## 1. 架构与实验隔离红线

- **四包自治**：`order/`（深模块主干）、`coupon/`（TDD 练手区）、`buggy/`（并发排障区）、`legacy/`（浅模块重构靶子）刻意相互自治解耦，仅共享 `shared.Money` 无状态值对象；严禁以“消除重复”为由跨包共享可变状态或强行合并。
- **默认绿灯与 Profile 隔离**：默认 `mvn test` 必须保持 100% 绿灯；TDD 与并发排障变红练习通过 JUnit 5 `@Tag("lab-tdd")` / `@Tag("lab-bug")` 隔离。
- **参考实现外置**：实验参考代码放在脱离 Maven 编译路径的 `solutions/` 目录，不参与默认编译。
- **领域与接口纪律**：先读 [GLOSSARY.md](./GLOSSARY.md) 与 `docs/adr/`；测试仅打在公共接缝（Seam），严禁断言内部表结构或私有方法；金额统一使用 `Money`（禁止浮点类型）。

## 2. 常用命令

```bash
# 默认全绿基线测试
mvn test

# 精准运行 TDD 垂直切片练习（4 切片初始变红）
mvn test -Plab-tdd

# 精准运行高并发超核销排障复现（初始稳定变红）
mvn test -Plab-bug
```

## Agent skills

### Issue tracker

本靶场采用本地 Markdown 离线追踪模式，规格、单文件工单与 `/wayfinder` 探路地图存放于 `.scratch/<feature-slug>/`。详见 `docs/agents/issue-tracker.md`。

### Triage labels

采用 5 个默认标准分流标签：`needs-triage`、`needs-info`、`ready-for-agent`、`ready-for-human`、`wontfix`。详见 `docs/agents/triage-labels.md`。

### Domain docs

单上下文布局（`single-context`）：靶场根目录 `GLOSSARY.md` 搭配 `docs/adr/`。详见 `docs/agents/domain.md`。
