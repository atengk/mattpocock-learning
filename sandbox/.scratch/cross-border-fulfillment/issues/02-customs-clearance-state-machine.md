# 02: 清关状态机与滞留期间退款交互原型验证

Type: prototype
Status: open
Blocked by: 01

## Question

在现有履约状态机 `CREATED → PAID → ALLOCATED → SHIPPED → COMPLETED` 之间引入跨境清关（`CUSTOMS_CLEARING` / `CUSTOMS_HOLD`）后，若包裹在清关查验滞留期间买家申请全额退款，状态流转是否直观无死锁？

## Goal

构建一个抛弃式单文件 HTML 逻辑原型，模拟正常清关、查验补材料放行、清关退运与滞留退款四条路径，邀请业务方实操确认后再收口状态机定稿并汇入 `/to-spec`。
