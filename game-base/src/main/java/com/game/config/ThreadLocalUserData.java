package com.game.config;

import com.game.enums.ServiceErrorCode;
import com.game.err.EadException;
import com.game.err.ServiceBaseException;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;

import java.util.HashMap;
import java.util.Map;

/**
 * @author Guijing
 */
public class ThreadLocalUserData {

    public static final String USER = "user";
    public static final String USER_IP = "userIP";
    public static final String USER_ORIGIN = "origin";
    public static final String USER_EAD = "ead";
    public static final String AGENT = "agent";
    public static final String UN_KNOW = "UnKnow";

    public static final String H_AGENT_ID = "h_agent_id";

    public static final String H_WORKER_ID = "h_worker_id";

    private static final ThreadLocal<Map<String, Object>> MAP_THREAD_LOCAL = new ThreadLocal<>();

    static {
        MAP_THREAD_LOCAL.set(new HashMap<>());
    }

    /**
     * 获取登录用户的userId
     *
     * @return userId
     */
    public static PlayerRedisEntity getUser() {
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(USER) && MAP_THREAD_LOCAL.get().get(USER) != null) {
            return (PlayerRedisEntity) MAP_THREAD_LOCAL.get().get(USER);
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR4013);
        }
    }

    /**
     * 获取登录用户的IP
     *
     * @return IP
     */
    public static String getUserIp() {
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(USER_IP) && MAP_THREAD_LOCAL.get().get(USER_IP) != null) {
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
    public static String getUserOrigin() {
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(USER_ORIGIN) && MAP_THREAD_LOCAL.get().get(USER_ORIGIN) != null) {
            return (String) MAP_THREAD_LOCAL.get().get(USER_ORIGIN);
        } else {
            return UN_KNOW;
        }
    }

    /**
     * 获取登录用户的加密常量
     *
     * @return 加密常量
     */
    public static String getEad() {
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(USER_EAD) && MAP_THREAD_LOCAL.get().get(USER_EAD) != null) {
            return (String) MAP_THREAD_LOCAL.get().get(USER_EAD);
        } else {
            throw new EadException();
        }
    }

    /**
     * 获取请求的agent
     *
     * @return 加密常量
     */
    public static AgentInfo getAgent() {
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(AGENT) && MAP_THREAD_LOCAL.get().get(AGENT) != null) {
            return (AgentInfo) MAP_THREAD_LOCAL.get().get(AGENT);
        } else {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1005);
        }
    }

    public static Long getHAgentId(){
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(H_AGENT_ID) && MAP_THREAD_LOCAL.get().get(H_AGENT_ID) != null) {
            return Long.valueOf((String) MAP_THREAD_LOCAL.get().get(H_AGENT_ID));
        }
        return null;
    }


    public static Long getHWorkerId(){
        if (MAP_THREAD_LOCAL.get() != null && MAP_THREAD_LOCAL.get().containsKey(H_WORKER_ID) && MAP_THREAD_LOCAL.get().get(H_WORKER_ID) != null) {
            return Long.valueOf((String) MAP_THREAD_LOCAL.get().get(H_WORKER_ID));
        }
        return null;
    }

    /**
     * 设置当前线程的存的变量 userId
     */
    public static void setUser(PlayerRedisEntity player) {
        if (player != null) {
            if (MAP_THREAD_LOCAL.get() == null) {
                MAP_THREAD_LOCAL.set(new HashMap<String, Object>(1) {{
                    put(USER, player);
                }});
            } else {
                MAP_THREAD_LOCAL.get().put(USER, player);
            }
        }
    }

    /**
     * 设置当前线程的存的变量 userIp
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
     * 设置当前线程的存的变量 origin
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
     * 设置当前线程的存的变量 ead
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
     * 设置当前线程的存的变量 agent
     */
    public static void setAgent(AgentInfo agentInfo) {
        if (agentInfo != null) {
            if (MAP_THREAD_LOCAL.get() == null) {
                MAP_THREAD_LOCAL.set(new HashMap<String, Object>(1) {{
                    put(AGENT, agentInfo);
                }});
            } else {
                MAP_THREAD_LOCAL.get().put(AGENT, agentInfo);
            }
        }
    }
    public static void setHAgentId(String hAgentId) {
        if(StringUtils.isNotBlank(hAgentId)){
            if (MAP_THREAD_LOCAL.get() == null) {
                MAP_THREAD_LOCAL.set(new HashMap<String, Object>(1) {{
                    put(H_AGENT_ID, hAgentId);
                }});
            } else {
                MAP_THREAD_LOCAL.get().put(H_AGENT_ID, hAgentId);
            }
        }
    }
    public static void setHWorkerId(String hWorkerId) {
        if(StringUtils.isNotBlank(hWorkerId)){
            if (MAP_THREAD_LOCAL.get() == null) {
                MAP_THREAD_LOCAL.set(new HashMap<String, Object>(1) {{
                    put(H_WORKER_ID, hWorkerId);
                }});
            } else {
                MAP_THREAD_LOCAL.get().put(H_WORKER_ID, hWorkerId);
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
