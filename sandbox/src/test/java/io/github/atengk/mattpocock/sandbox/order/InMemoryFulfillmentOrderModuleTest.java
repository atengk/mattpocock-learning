package io.github.atengk.mattpocock.sandbox.order;

import io.github.atengk.mattpocock.sandbox.order.adapter.InMemoryOrderStore;
import org.junit.jupiter.api.BeforeEach;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

/**
 * 内存适配器（InMemoryOrderStore）契约测试：毫秒级验证 FulfillmentOrderModule 公共行为
 *
 * @author Ateng
 * @since 2026-12-20
 */
class InMemoryFulfillmentOrderModuleTest extends FulfillmentOrderModuleContractTest {

    private FulfillmentOrderModule orderModule;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneOffset.UTC);
        this.orderModule = new FulfillmentOrderModule(new InMemoryOrderStore(), fixedClock);
    }

    @Override
    protected FulfillmentOrderModule module() {
        return orderModule;
    }
}
