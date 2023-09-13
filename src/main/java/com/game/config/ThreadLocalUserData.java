package com.game.config;

import com.game.err.EadException;
import com.game.err.ServiceException;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Guijing
 */
public class ThreadLocalUserData {

    public static final String USER_ID = "userId";
    public static final String USER_IP = "userIP";
    public static final String USER_ORIGIN = "origin";
    public static final String USER_EAD = "ead";
    public static final String UN_KNOW = "UnKnow";

    private static final ThreadLocal<Map<String, Object>> MAP_THREAD_LOCAL = new ThreadLocal<>();

    static {
        MAP_THREAD_LOCAL.set(new HashMap<>());
    }

    /**
     * 获取登录用户的userId
     *
     * @return userId
     */
    public static Integer getUserId() throws ServiceException {
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(USER_ID)) {
            return (Integer) MAP_THREAD_LOCAL.get().get(USER_ID);
        } else {
            //throw new ServiceException("未获取到当前用户信息！");
            return 0;
        }
    }

    /**
     * 获取登录用户的IP
     *
     * @return IP
     */
    public static String getUserIp() throws ServiceException {
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(USER_IP)) {
            return (String) MAP_THREAD_LOCAL.get().get(USER_IP);
        } else {
            return UN_KNOW;
        }
    }

    /**
     * 获取登录用户的ORIGIN
     *
     * @return ORIGIN
     */
    public static String getUserOrigin() throws ServiceException {
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(USER_ORIGIN)) {
            return (String) MAP_THREAD_LOCAL.get().get(USER_ORIGIN);
        } else {
            return UN_KNOW;
        }
    }

    /**
     * 获取登录用户的ORIGIN
     *
     * @return ORIGIN
     */
    public static String getEad() throws ServiceException {
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(USER_EAD)) {
            return (String) MAP_THREAD_LOCAL.get().get(USER_EAD);
        } else {
            throw new EadException();
        }
    }

    /**
     * 设置当前线程的存的变量
     */
    public static void setUserId(Integer userId) {
        if (userId != null) {
            if (MAP_THREAD_LOCAL.get() == null) {
                MAP_THREAD_LOCAL.set(new HashMap<String, Object>(1) {{
                    put(USER_ID, userId);
                }});
            } else {
                MAP_THREAD_LOCAL.get().put(USER_ID, userId);
            }
        }
    }

    /**
     * 设置当前线程的存的变量
     */
    public static void setUserIp(String ip) {
        if (ip != null) {
            if (MAP_THREAD_LOCAL.get() == null) {
                MAP_THREAD_LOCAL.set(new HashMap<String, Object>(1) {{
                    put(USER_IP, ip);
                }});
            } else {
                MAP_THREAD_LOCAL.get().put(USER_IP, ip);
            }
        }
    }

    /**
     * 设置当前线程的存的变量
     */
    public static void setOrigin(String origin) {
        if (origin != null) {
            if (MAP_THREAD_LOCAL.get() == null) {
                MAP_THREAD_LOCAL.set(new HashMap<String, Object>(1) {{
                    put(USER_ORIGIN, origin);
                }});
            } else {
                MAP_THREAD_LOCAL.get().put(USER_ORIGIN, origin);
            }
        }
    }

    /**
     * 设置当前线程的存的变量
     */
    public static void setEad(String ead) {
        if (ead != null) {
            if (MAP_THREAD_LOCAL.get() == null) {
                MAP_THREAD_LOCAL.set(new HashMap<String, Object>(1) {{
                    put(USER_EAD, ead);
                }});
            } else {
                MAP_THREAD_LOCAL.get().put(USER_ORIGIN, ead);
            }
        }
    }

    /**
     * 移除当前线程存的变量
     */
    public static void remove() {
        MAP_THREAD_LOCAL.remove();
    }

}
