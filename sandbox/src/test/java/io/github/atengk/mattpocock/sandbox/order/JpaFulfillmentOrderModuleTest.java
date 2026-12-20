package io.github.atengk.mattpocock.sandbox.order;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * H2/JPA 数据库适配器（JpaOrderStore）契约测试：在真实 Spring + H2 事务下运行与内存适配器完全一致的公共接缝契约
 *
 * @author Ateng
 * @since 2026-12-20
 */
@SpringBootTest
class JpaFulfillmentOrderModuleTest extends FulfillmentOrderModuleContractTest {

    @Autowired
    private FulfillmentOrderModule orderModule;

    @Override
    protected FulfillmentOrderModule module() {
        return orderModule;
    }
}
