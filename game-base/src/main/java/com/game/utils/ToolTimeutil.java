package com.game.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ToolTimeutil {
    public static String getStartTime(String startTime) throws ParseException {
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        if (StringUtils.isNotEmpty(startTime)) {
            date = sdf.parse(startTime);
        }
        startTime = sdf.format(date);
        startTime = startTime + " 00:00:00";
        return startTime;
    }

    public static String getEndTime(String endTime) throws ParseException {
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        if (StringUtils.isNotEmpty(endTime)) {
            date = sdf.parse(endTime);
        }
        endTime = sdf.format(date);
        endTime = endTime + " 23:59:59";
        return endTime;
    }
}
