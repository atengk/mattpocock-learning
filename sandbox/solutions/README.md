# 靶场实验参考实现目录 (`sandbox/solutions/`)

本目录刻意位于 Maven 主编译路径（`sandbox/src/`）之外（遵循 `ADR-0002`），避免与练手骨架或埋雷代码产生重复类名冲突，同时保持默认 `mvn test` 100% 绿灯。

## 包含的参考实现

| 实验包 | 参考文件 | 对应实验 Profile | 预期行为 |
| :--- | :--- | :--- | :--- |
| `coupon` | `solutions/coupon/DefaultCouponPricingSeam.java` | `mvn test -Plab-tdd` | 替换前 4 个垂直切片全部变红；替换后 4/4 转绿 |
| `buggy` | `solutions/buggy/CouponRedemptionService.java` | `mvn test -Plab-bug` | 替换前 16 线程并发超核销稳定变红；替换后 2/2 转绿 |
| `legacy` | `solutions/legacy/LegacyCheckoutFacade.java` | `mvn test`（默认全绿） | 替换并删除 4 层浅包装类后，`LegacyCheckoutFacadeTest` 行为锁定测试仍 100% 全绿 |

## 本地快速对照验证命令（在 `sandbox/` 目录执行）

> 提示：复制参考文件后建议使用 `mvn clean test` 触发完整重编译，避免部分系统复制保留旧时间戳导致 Maven 增量编译跳过源码更新。

```bash
# 1. 验证 TDD 参考答案转绿（验证后用 git checkout 还原练手骨架）
cp solutions/coupon/DefaultCouponPricingSeam.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/coupon/DefaultCouponPricingSeam.java
mvn clean test -Plab-tdd

# 2. 验证高并发排障参考修复转绿（验证后用 git checkout 还原埋雷代码）
cp solutions/buggy/CouponRedemptionService.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/buggy/CouponRedemptionService.java
mvn clean test -Plab-bug

# 3. 验证 legacy 深模块重构并通过删除测试（可同时删掉 4 个浅包装类）
cp solutions/legacy/LegacyCheckoutFacade.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyCheckoutFacade.java
rm src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyCheckoutManager.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyDiscountHelper.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyOrderValidator.java \
   src/main/java/io/github/atengk/mattpocock/sandbox/legacy/LegacyCheckoutRepository.java
mvn clean test
```
