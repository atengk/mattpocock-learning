# 领域文档规范 (Domain Docs)

定义工程技能在探索代码库时如何读取并遵循本仓库的领域文档。

## 探索代码前的必读清单

- 仓库根目录下的 **`GLOSSARY.md`**，或
- 若仓库根目录存在 **`GLOSSARY-MAP.md`**：它指向每个上下文各自独立的 `GLOSSARY.md`，阅读与当前主题相关的全部上下文词汇表。
- **`docs/adr/`**：阅读涉及当前工作区域的架构决策记录（ADR）。在多上下文仓库中，同时查阅 `src/<context>/docs/adr/` 下的局部架构决策。

若上述文件尚不存在，**静默继续推进**。不要提示其缺失，也不要预先建议创建它们。`/domain-modeling` 技能（经由 `/grill-with-docs` 与 `/improve-codebase-architecture` 触发）会在术语或架构决策真正敲定时按需延迟创建。

## 目录结构布局

单上下文仓库（本仓库采用此布局，适用于绝大多数项目）：

```text
/
├── GLOSSARY.md
├── docs/adr/
│   ├── 0001-event-sourced-orders.md
│   └── 0002-postgres-for-write-model.md
└── src/
```

多上下文仓库（根目录存在 `GLOSSARY-MAP.md`）：

```text
/
├── GLOSSARY-MAP.md
├── docs/adr/                          ← 系统全局架构决策
└── src/
    ├── ordering/
    │   ├── GLOSSARY.md
    │   └── docs/adr/                  ← 上下文专属架构决策
    └── billing/
        ├── GLOSSARY.md
        └── docs/adr/
```

## 严格使用词汇表术语

当你的输出提及领域概念时（包括工单标题、重构提案、排障假说、测试用例名称等），必须使用 `GLOSSARY.md` 中定义的标准术语，严禁漂移到词汇表明确规避的同义词。

若你需要的概念尚未收录于词汇表，这是一个明确信号：要么你在创造项目并不使用的自造词（需重新审视），要么领域建模存在真实缺口（记录下来留待 `/domain-modeling` 补齐）。

## 显式标出 ADR 冲突

若你的方案或输出与既有 ADR 冲突，必须显式指出，严禁静默覆盖：

> _与 ADR-0007（事件溯源订单模型）冲突，但值得重新讨论，因为……_
