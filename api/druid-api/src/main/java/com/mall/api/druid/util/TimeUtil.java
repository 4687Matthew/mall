package com.mall.api.druid.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TimeUtil {

    /* =========================  格式常量  ========================= */
    public static final String FORMAT_DATETIME       = "yyyy-MM-dd HH:mm:ss";
    public static final String FORMAT_DATE           = "yyyy-MM-dd";
    public static final String FORMAT_DATETIME_CN    = "yyyy年MM月dd日 HH时mm分ss秒";
    public static final String FORMAT_DATE_CN        = "yyyy年MM月dd日";

    /* =========================  单位常量  ========================= */
    public static final String UNIT_HOUR = "hour";
    public static final String UNIT_DAY  = "day";

    /* =========================  毫秒常量  ========================= */
    private static final long MS_PER_HOUR = 3_600_000L;
    private static final long MS_PER_DAY  = 24 * MS_PER_HOUR;

    /**
     * 获取“当前时间 - offset” 的格式化字符串
     *
     * @param unit   回退单位  "hour" / "day" （大小写不敏感）
     * @param offset 回退量，必须 ≥ 0
     * @param pattern 输出格式，推荐用本类定义的 FORMAT_*
     * @return 格式化后的时间字符串
     * @throws IllegalArgumentException 单位非法或 offset < 0
     */
    public static String formatOffsetTime(String unit, int offset, String pattern) {
        if (offset < 0) {
            throw new IllegalArgumentException("offset must be >= 0");
        }

        long millis;
        if (UNIT_HOUR.equalsIgnoreCase(unit)) {
            millis = offset * MS_PER_HOUR;
        } else if (UNIT_DAY.equalsIgnoreCase(unit)) {
            millis = offset * MS_PER_DAY;
        } else {
            throw new IllegalArgumentException("unsupported unit: " + unit);
        }

        LocalDateTime target = LocalDateTime.now().minusNanos(millis * MS_PER_HOUR);
        return target.format(DateTimeFormatter.ofPattern(pattern));
    }

    /* =========================  快速重载  ========================= */
    /** 默认返回 yyyy-MM-dd HH:mm:ss 格式 */
    public static String formatOffsetTime(String unit, int offset) {
        return formatOffsetTime(unit, offset, FORMAT_DATETIME);
    }

    /* =========================  使用示例  ========================= */
    public static void main(String[] args) {
        System.out.println(formatOffsetTime(UNIT_HOUR, 3));                  // 3 小时前，默认格式
        System.out.println(formatOffsetTime(UNIT_DAY,  1, FORMAT_DATE_CN));  // 1 天前，中文日期
    }
}
