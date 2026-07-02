package com.aicourse.common.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单号生成工具
 * 格式：yyyyMMddHHmmss（14位）+ userId后4位（4位）+ 随机数（4位）= 22位
 * 示例：20260606153022000100089
 * 保证：同毫秒内同用户极低概率重复（业务量级满足需求，高并发可替换为雪花算法）
 */
public class OrderNoUtil {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoUtil() {}

    /**
     * 生成订单号
     *
     * @param userId 用户 ID
     * @return 22位订单号字符串
     */
    public static String generate(Long userId) {
        String date  = LocalDateTime.now().format(FORMATTER);
        String uid   = String.format("%04d", userId % 10000);
        String rand  = String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
        return date + uid + rand;
    }
}
