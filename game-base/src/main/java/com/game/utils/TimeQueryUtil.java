package com.game.utils;

import lombok.Getter;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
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

    public static long getTimestampInMillis(String time) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 解析时间字符串
        LocalDateTime dateTime = LocalDateTime.parse(time, formatter);
        // 转换为Instant（时间戳）
        long timestampInMillis = dateTime.toInstant(ZoneOffset.UTC).toEpochMilli();
        return timestampInMillis;
    }
}
