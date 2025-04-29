package com.game.utils;

import com.game.err.ServiceBaseException;
import lombok.Getter;

import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * @author lw
 * @version 1.0
 * @since 2023-11-05
 */
public class TimeQueryUtil {
    @Getter
    public static class TimeQuery {
        public TimeQuery(String startTime, String endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }

        String startTime;
        String endTime;
    }

    private static Integer YESTERDAY_TYPE = 1;
    private static Integer DAYS_TYPE = 2;
    private static Integer FIFTEEN_DAYS_TYPE = 3;
    private static Integer THIRTY_DAYS_TYPE = 4;

    /**
     * 日期判断
     *
     * @param searchDay
     * @return
     */
    public static TimeQuery timeQuery(Integer searchDay) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Calendar calendarStartTime = Calendar.getInstance();
        Calendar calendarEndTime = Calendar.getInstance();
        String startTime;
        String endTime;
        if (YESTERDAY_TYPE.equals(searchDay)) {
            //获取昨天时间
            calendarStartTime.add(Calendar.DATE, -1);
            startTime = sdf.format(calendarStartTime.getTime());
            calendarEndTime.add(Calendar.DATE, -1);
            endTime = sdf.format(calendarEndTime.getTime());
            return new TimeQuery(startTime, endTime);
        } else if (DAYS_TYPE.equals(searchDay)) {
            //获取7天时间
            calendarStartTime.add(Calendar.DATE, -6);
            startTime = sdf.format(calendarStartTime.getTime());
            endTime = sdf.format(calendarEndTime.getTime());
            return new TimeQuery(startTime, endTime);
        } else if (FIFTEEN_DAYS_TYPE.equals(searchDay)) {
            //获取15时间
            calendarStartTime.add(Calendar.DATE, -14);
            startTime = sdf.format(calendarStartTime.getTime());
            endTime = sdf.format(calendarEndTime.getTime());
            return new TimeQuery(startTime, endTime);
        } else if (THIRTY_DAYS_TYPE.equals(searchDay)) {
            //获取30时间
            calendarStartTime.add(Calendar.DATE, -29);
            startTime = sdf.format(calendarStartTime.getTime());
            endTime = sdf.format(calendarEndTime.getTime());
            return new TimeQuery(startTime, endTime);
        } else {
            //获取当天时间
            startTime = sdf.format(calendarStartTime.getTime());
            endTime = sdf.format(calendarEndTime.getTime());
            return new TimeQuery(startTime, endTime);
        }
    }

    /**
     * 日期判断
     *
     * @param searchDay
     * @return
     */
    public static TimeQuery timeQuery2(Integer searchDay) {
        // 当前日期
        LocalDate today = LocalDate.now();
        // 格式化为 yyyy-MM-dd
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String startTime;
        String endTime;
        if (0==searchDay) {
            // 昨天
            LocalDate yesterday = today.minusDays(1);
            startTime = yesterday.format(formatter);
            endTime = yesterday.format(formatter);
            return new TimeQuery(startTime, endTime);
        }else if (1==searchDay) {
            //获取当天时间
            startTime = today.format(formatter);
            endTime = today.format(formatter);
            return new TimeQuery(startTime, endTime);
        } else if (2==searchDay) {
            //本星期
            // 获取本周的周一（开始）
            LocalDate startOfWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            // 获取本周的周日（结束）
            LocalDate endOfWeek = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
            startTime = startOfWeek.format(formatter);
            endTime = endOfWeek.format(formatter);
            return new TimeQuery(startTime, endTime);
        } else if (3==searchDay) {//上星期
            // 获取本周的周一
            LocalDate thisWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

            // 上周的周一和周日
            LocalDate lastWeekStart = thisWeekStart.minusWeeks(1);
            LocalDate lastWeekEnd = thisWeekStart.minusDays(1); // 或者 lastWeekStart.with(DayOfWeek.SUNDAY)

            startTime = lastWeekStart.format(formatter);
            endTime = lastWeekEnd.format(formatter);
            return new TimeQuery(startTime, endTime);
        } else if (4==searchDay) {//本月
            // 本月开始时间：设置为1号
            LocalDate monthStart = today.withDayOfMonth(1);

            // 本月结束时间：设置为本月的最后一天
            LocalDate monthEnd = today.withDayOfMonth(today.lengthOfMonth());
            startTime = monthStart.format(formatter);
            endTime = monthEnd.format(formatter);
            return new TimeQuery(startTime, endTime);
        } else if(5==searchDay) {
            // 上个月今天
            LocalDate lastMonthToday = today.minusMonths(1);

            // 上个月开始时间：上个月的1号
            LocalDate lastMonthStart = lastMonthToday.withDayOfMonth(1);

            // 上个月结束时间：上个月的最后一天
            LocalDate lastMonthEnd = lastMonthStart.withDayOfMonth(lastMonthStart.lengthOfMonth());
            startTime = lastMonthStart.format(formatter);
            endTime = lastMonthEnd.format(formatter);
            return new TimeQuery(startTime, endTime);
        }else{
            throw new ServiceBaseException("Unknow time type!");
        }
    }

    public static long getTimestampInMillis(String time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 解析时间字符串
        LocalDateTime dateTime = LocalDateTime.parse(time, formatter);
        // 转换为Instant（时间戳）
        long timestampInMillis = dateTime.toInstant(ZoneOffset.UTC).toEpochMilli();
        return timestampInMillis;
    }
}
