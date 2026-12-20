# Wayfinder 探路地图：跨境履约与多币种结算扩展

## Destination

在正式拆解代码实施工单前，收敛跨境履约扩展中的两大核心不确定性（币种舍入策略与清关状态机边界），形成可直接汇入 `/to-spec` 的清晰决策结论。

## Notes

- 严守 `wayfinder` 原则：本地图仅产出决策票（Decision Tickets），严禁在此阶段编写业务代码或标记 `ready-for-agent`。
- 涉及金额规则必须与 `GLOSSARY.md` 中禁止浮点运算、零元兜底的原则保持一致。

## Decisions so far

- [跨境多币种最小单位与汇率舍入策略](./issues/01-currency-rounding-policy.md): 各币种按 ISO 4217 最小货币单位整型存储、汇率折算采用 `HALF_EVEN`，零元兜底在原币种层执行。

## Not yet specified (Fog of War)

- 跨境税费由平台代扣还是到付，暂待清关状态机原型收敛后再决定是否毕业为新决策票。

## Out of scope

- 本期不涉及真实第三方报关网关对接与外汇对冲清分。
