package com.game.config;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Setter
@Getter
public class MyLogbackAppender extends UnsynchronizedAppenderBase<ILoggingEvent> {

    String environment = "unknown";

    Layout<ILoggingEvent> layout;

    @Override
    public void start() {
        super.start();
    }

    @Override
    public void stop() {
        //释放相关资源，如数据库连接，redis线程池等等
        System.out.println("logback-stop方法被调用");
        if (!isStarted()) {
            return;
        }
        super.stop();
    }

    Map<Integer, String> timeColorMap = new HashMap<Integer, String>() {{
        put(Level.INFO_INT, ANSIConstants.ESC_START + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END);
        put(Level.DEBUG_INT, ANSIConstants.ESC_START + ANSIConstants.MAGENTA_FG + ANSIConstants.ESC_END);
        put(Level.WARN_INT, ANSIConstants.ESC_START + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END);
        put(Level.ERROR_INT, ANSIConstants.ESC_START + ANSIConstants.RED_FG + ANSIConstants.ESC_END);
        put(Level.TRACE_INT, ANSIConstants.ESC_START + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END);
    }};

    Map<Integer, String> threadNameColorMap = new HashMap<Integer, String>() {{
        put(Level.INFO_INT, ANSIConstants.ESC_START + ANSIConstants.CYAN_FG + ANSIConstants.ESC_END);
        put(Level.DEBUG_INT, ANSIConstants.ESC_START + ANSIConstants.MAGENTA_FG + ANSIConstants.ESC_END);
        put(Level.WARN_INT, ANSIConstants.ESC_START + ANSIConstants.CYAN_FG + ANSIConstants.ESC_END);
        put(Level.ERROR_INT, ANSIConstants.ESC_START + ANSIConstants.RED_FG + ANSIConstants.ESC_END);
        put(Level.TRACE_INT, ANSIConstants.ESC_START + ANSIConstants.CYAN_FG + ANSIConstants.ESC_END);
    }};

    Map<Integer, String> levelColorMap = new HashMap<Integer, String>() {{
        put(Level.INFO_INT, ANSIConstants.ESC_START + ANSIConstants.GREEN_FG + ANSIConstants.ESC_END);
        put(Level.DEBUG_INT, ANSIConstants.ESC_START + ANSIConstants.MAGENTA_FG + ANSIConstants.ESC_END);
        put(Level.WARN_INT, ANSIConstants.ESC_START + ANSIConstants.YELLOW_FG + ANSIConstants.ESC_END);
        put(Level.ERROR_INT, ANSIConstants.ESC_START + ANSIConstants.RED_FG + ANSIConstants.ESC_END);
        put(Level.TRACE_INT, ANSIConstants.ESC_START + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END);
    }};

    Map<Integer, String> loggerColorMap = new HashMap<Integer, String>() {{
        put(Level.INFO_INT, ANSIConstants.ESC_START + ANSIConstants.CYAN_FG + ANSIConstants.ESC_END);
        put(Level.DEBUG_INT, ANSIConstants.ESC_START + ANSIConstants.MAGENTA_FG + ANSIConstants.ESC_END);
        put(Level.WARN_INT, ANSIConstants.ESC_START + ANSIConstants.CYAN_FG + ANSIConstants.ESC_END);
        put(Level.ERROR_INT, ANSIConstants.ESC_START + ANSIConstants.RED_FG + ANSIConstants.ESC_END);
        put(Level.TRACE_INT, ANSIConstants.ESC_START + ANSIConstants.CYAN_FG + ANSIConstants.ESC_END);
    }};

    Map<Integer, String> msgColorMap = new HashMap<Integer, String>() {{
        put(Level.INFO_INT, ANSIConstants.ESC_START + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END);
        put(Level.DEBUG_INT, ANSIConstants.ESC_START + ANSIConstants.MAGENTA_FG + ANSIConstants.ESC_END);
        put(Level.WARN_INT, ANSIConstants.ESC_START + ANSIConstants.YELLOW_FG + ANSIConstants.ESC_END);
        put(Level.ERROR_INT, ANSIConstants.ESC_START + ANSIConstants.RED_FG + ANSIConstants.ESC_END);
        put(Level.TRACE_INT, ANSIConstants.ESC_START + ANSIConstants.DEFAULT_FG + ANSIConstants.ESC_END);
    }};

    String end = ANSIConstants.ESC_START + "0" + ANSIConstants.ESC_END;

    @Override
    public void append(ILoggingEvent event) {
        if (event == null || !isStarted()) {
            return;
        }
        Level level = event.getLevel();
        String formatStr = layout.doLayout(event);
        String[] split = formatStr.split("#--#");
        StringBuffer out = new StringBuffer("environment");
        out.append("[").append(environment).append("]");
        String time = timeColorMap.get(level.levelInt) + split[0] + end;
        out.append(" - ").append(time);
        String threadName = threadNameColorMap.get(level.levelInt) + split[1] + end;
        out.append(" [").append(threadName).append("] ");
        String levelStr = levelColorMap.get(level.levelInt) + split[2] + end;
        out.append(levelStr);
//        Object[] argumentArray = event.getArgumentArray();
        String loggerName = loggerColorMap.get(level.levelInt) + split[3] + end;
        out.append(" ").append(loggerName);
        if (split[4].startsWith("Logic SQL") || split[4].startsWith("Actual SQL")) {
            split[4] = '\n' + split[4];
        }
        String formattedMessage = msgColorMap.get(level.levelInt) + split[4] + end;
        if (level.levelInt == Level.ERROR_INT) {
            System.out.print(out + " - ");
            System.err.println(formattedMessage);
        } else {
            out.append(" - ").append(formattedMessage);
            System.out.println(out);
        }
    }
}
