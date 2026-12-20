# 01: 跨境多币种最小单位与汇率舍入策略调研

Type: research
Status: resolved
Blocked by: None

## Question

跨境履约引入非两位小数币种（如 JPY 为 0 位小数、KWD 为 3 位小数）时，是否继续沿用固定两位小数的整型分模型，以及汇率换算采用何种舍入模式才能兼顾对账一致性与零浮点误差？

## Answer

经核对 ISO 4217 货币最小单位规范与电商跨境清结算惯例，确立以下决策：

1. 扩展多币种时采用 `(long minorUnits, CurrencyCode currency)` 组合模型，以 ISO 4217 默认小数位数解释最小单位，杜绝浮点类型；
2. 汇率折算统一采用 `RoundingMode.HALF_EVEN`（银行家舍入）降低大样本累计偏差；
3. 零元兜底保护在订单计价币种层完成，禁止先折算后产生负差额。
