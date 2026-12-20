# 电商订单履约与优惠券核销领域词汇表

本词汇表定义 `commerce-sandbox` 靶场内所有订单履约与优惠券计价的统一领域语言，确保代码命名、工单规格与测试用例口径一致。

## 订单履约 (Order Fulfillment)

**履约订单 (FulfillmentOrder)**:
买家下单后进入履约全生命周期的交易聚合，正向状态严格按 `CREATED → PAID → ALLOCATED → SHIPPED → COMPLETED` 流转。
_Avoid_: 普通单据, 交易记录, 购物车

**支付前撤单 (Cancel Before Payment)**:
订单在尚未支付（`CREATED`）时主动终止履约进入 `CANCELLED` 状态，并同步释放已锁定的用户券实例。
_Avoid_: 取消订单（未区分支付前后）, 退款

**支付后全额退款 (Full Refund)**:
订单在已支付、已占库或已发货（`PAID` / `ALLOCATED` / `SHIPPED`）阶段触发的逆向全额退回，进入 `REFUNDED` 终态；本靶场不拆分部分退款。
_Avoid_: 撤单, 部分退货

## 优惠券与核销 (Coupon & Redemption)

**优惠券模板 (CouponTemplate)**:
由运营定义的优惠规则资产，包含券类型（平台满减券或店铺直减券）、使用门槛、固定面额与有效时间窗。
_Avoid_: 优惠券（泛指）, 活动配置

**用户券实例 (UserCoupon)**:
依据优惠券模板发放到特定买家账户下的单张归属凭证，拥有独立状态机 `AVAILABLE → LOCKED → REDEEMED / EXPIRED`。
_Avoid_: 优惠券（与模板混淆）, 折扣码

**核销记录 (Redemption)**:
用户券实例被具体订单成功核销时生成的不可变审计凭证，一张用户券实例至多产生一条有效核销记录。
_Avoid_: 核销日志, 扣减标记

**优惠叠加规则 (Stacking Rule)**:
单笔订单计价时的用券组合约束：最多同时使用 1 张平台满减券与 1 张店铺直减券，严禁同类型多张叠加。
_Avoid_: 任意叠加, 组合折扣

**零元兜底 (Zero-Floor Protection)**:
当订单可用优惠总额超过订单原始金额时，最终实付金额固定归零（`0.00`），严禁产生负实付金额或倒贴余额。
_Avoid_: 负金额截断, 价格修正
