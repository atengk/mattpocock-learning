package io.github.atengk.mattpocock.sandbox.legacy;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 浅模块反面案例第 5 层：直接暴露可变 Map 内部存储结构的单一硬耦合仓库
 * 架构病灶：全局仅存在 1 个内存实现（伪接缝），却把字符串键名的 Map 数据袋直接暴露给外层调用者
 *
 * @author Ateng
 * @since 2026-12-20
 */
public class LegacyCheckoutRepository {

    private final Map<String, Map<String, Object>> rawRecords = new ConcurrentHashMap<>();

    /**
     * 写入原始键值记录
     *
     * @param checkoutId 结账单标识
     * @param record     可变键值上下文
     */
    public void saveRaw(String checkoutId, Map<String, Object> record) {
        rawRecords.put(checkoutId, record);
    }

    /**
     * 读取原始键值记录（直接暴露内部可变 Map，破坏封装局部性）
     *
     * @param checkoutId 结账单标识
     * @return 原始 Map 或 null
     */
    public Map<String, Object> findRawById(String checkoutId) {
        return rawRecords.get(checkoutId);
    }

    /**
     * 返回底层可变存储表引用（反面示范：内部表示泄露）
     *
     * @return 可变存储表
     */
    public Map<String, Map<String, Object>> unsafeBackingMap() {
        return rawRecords;
    }
}
