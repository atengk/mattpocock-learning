# 02: 用户券实例归属、状态与有效期拦截

**What to build:** 在计价入口强制拦截非本人持有的用户券实例、非 `AVAILABLE` 状态的券实例以及超出模板有效时间窗的过期券。

**Blocked by:** 01

**Status:** ready-for-agent

- [ ] 使用他人账户下的 `UserCoupon` 时被拒绝
- [ ] 使用 `LOCKED`、`REDEEMED` 或 `EXPIRED` 状态的用户券实例时被拒绝
- [ ] 依据注入的评估时刻判定超出有效期的券时被拒绝，确保测试时间完全确定
