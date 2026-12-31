package com.jiaodian.jiaodian.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.Date;

import com.jiaodian.jiaodian.common.BusinessException;

/** 统计与台账接口的时间范围解析工具。 */
public final class DateRangeUtil {
    private static final ZoneId ZONE = ZoneId.systemDefault();

    private DateRangeUtil() {
    }

    /**
     * 默认统计起点：当前自然年 1 月 1 日 00:00:00。
     *
     * @return 本年度起点
     */
    public static Date defaultStart() {
        return Date.from(LocalDate.now().withDayOfYear(1).atStartOfDay(ZONE).toInstant());
    }

    /**
     * 解析前端传入的时间字符串，支持 yyyy-MM-dd 与 yyyy-MM-dd HH:mm:ss（或 T 分隔）。
     *
     * @param value 时间字符串，可为空
     * @param endOfDay 仅传日期时是否取当天 23:59:59
     * @return 解析结果；入参为空时返回 null
     * @throws BusinessException 格式无法解析时抛出 400
     */
    public static Date parse(String value, boolean endOfDay) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String text = value.trim();
        try {
            if (text.length() == 10) {
                LocalDate date = LocalDate.parse(text);
                LocalDateTime time = endOfDay ? date.atTime(23, 59, 59) : date.atStartOfDay();
                return Date.from(time.atZone(ZONE).toInstant());
            }
            return Date.from(LocalDateTime.parse(text.replace(' ', 'T')).atZone(ZONE).toInstant());
        } catch (DateTimeParseException e) {
            throw new BusinessException(400, "时间格式不正确，应为 yyyy-MM-dd 或 yyyy-MM-dd HH:mm:ss");
        }
    }
}
