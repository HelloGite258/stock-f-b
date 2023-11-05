package com.game.utils;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author lw
 * @version 1.0
 * @since 2023-11-05
 */
public class TimeQueryUtil {
    private static Integer YESTERDAY_TYPE = 2;
    private static Integer DAYS_TYPE = 3;
    private static Integer THIRTY_DAYS_TYPE = 4;

    /**
     * 日期判断
     *
     * @param searchDay
     * @return
     */
    public static Map<String, String> timeQuery(Integer searchDay) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Map<String, String> map = new HashMap<>(0);
        Calendar calendarStartTime = Calendar.getInstance();
        Calendar calendarEndTime = Calendar.getInstance();
        String startTime;
        String endTime;
        Boolean result = true;
        if (null == searchDay) {
            result = false;
        }
        if (result && searchDay.equals(YESTERDAY_TYPE)) {
            //获取昨天时间
            calendarStartTime.add(Calendar.DATE, -1);
            startTime = sdf.format(calendarStartTime.getTime());

            calendarEndTime.add(Calendar.DATE, -1);
            endTime = sdf.format(calendarEndTime.getTime());
            map.put("startTime", startTime);
            map.put("endTime", endTime);

        } else if (result && searchDay.equals(DAYS_TYPE)) {
            //获取7天时间
            calendarStartTime.add(Calendar.DATE, -6);
            startTime = sdf.format(calendarStartTime.getTime());
            map.put("startTime", startTime);

            endTime = sdf.format(calendarEndTime.getTime());
            map.put("endTime", endTime);
        } else if (result && searchDay.equals(THIRTY_DAYS_TYPE)) {
            //获取30时间
            calendarStartTime.add(Calendar.DATE, -29);
            startTime = sdf.format(calendarStartTime.getTime());
            map.put("startTime", startTime);

            endTime = sdf.format(calendarEndTime.getTime());
            map.put("endTime", endTime);
        } else {
            //获取当天时间
            startTime = sdf.format(calendarStartTime.getTime());
            endTime = sdf.format(calendarEndTime.getTime());
            map.put("startTime", startTime);
            map.put("endTime", endTime);
        }
        return map;
    }
}
