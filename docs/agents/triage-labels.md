# 分流标签规范 (Triage Labels)

工程技能以五大标准分流角色协同。本文档定义各标准角色与本仓库任务追踪器中实际标签字符串的映射关系。

| mattpocock/skills 标准角色 | 本仓库实际标签    | 含义说明                             |
| -------------------------- | ----------------- | ------------------------------------ |
| `needs-triage`             | `needs-triage`    | 维护者需要评估该工单                 |
| `needs-info`               | `needs-info`      | 等待提报人补充更多信息               |
| `ready-for-agent`          | `ready-for-agent` | 规格已完备，可交由自主 Agent 执行    |
| `ready-for-human`          | `ready-for-human` | 需要人工开发者介入实现               |
| `wontfix`                  | `wontfix`         | 经评估不予处理                       |

当技能提及某一角色（例如“应用待 Agent 执行标签 / apply the AFK-ready triage label”）时，使用上表中对应的实际标签字符串。

如需改用本仓库自定义的标签命名，直接修改「本仓库实际标签」列即可。
