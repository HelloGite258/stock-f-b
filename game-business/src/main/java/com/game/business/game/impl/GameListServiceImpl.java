package com.game.business.game.impl;

import com.YLZ.game.constants.CacheConstant;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.game.business.game.GameListService;
import com.game.utils.RedisUtil;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoEntity;
import org.jeecg.modules.system.mapper.brazil.AgentGameMapper;
import org.jeecg.modules.system.mapper.brazil.GameInfoMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Yu
 * date 2023-10-21 16:27
 * Version 1.0
 * @ClassName GameListServiceImpl
 * @Description TODO
 */
@Service
public class GameListServiceImpl implements GameListService {

    @Resource
    GameInfoMapper gameInfoMapper;

    @Resource
    AgentGameMapper agentGameMapper;
    @Resource
    RedisUtil redisUtil;

    @Override
    public List<GameInfoEntity> gameList(Integer brandId) {
        String cacheKey=CacheConstant.API_GAME_LIST_CACHE+brandId;
        List<GameInfoEntity> list=new ArrayList<>();
        if(redisUtil.hasKey(cacheKey)){
            Object obj=redisUtil.get(cacheKey);
            if(obj!=null){
                list= JSONArray.parseArray(obj.toString(),GameInfoEntity.class);
            }
        }
        if(list==null||list.size()==0){
            list=gameInfoMapper.queryGameList(brandId);
            if(list!=null&&list.size()>0){
                redisUtil.set(cacheKey, JSONObject.toJSONString(list),3600);
            }
        }
        return list;
    }

    @Override
    public List<AgentGameEntity> agentGameList(Long agentId) {
        String cacheKey=CacheConstant.API_GAME_AGENT_LIST_CACHE+agentId;
        List<AgentGameEntity> list=new ArrayList<>();
        if(redisUtil.hasKey(cacheKey)){
            Object obj=redisUtil.get(cacheKey);
            if(obj!=null){
                list= JSONArray.parseArray(obj.toString(),AgentGameEntity.class);
            }
        }
        if(list==null||list.size()==0){
             list=agentGameMapper.queryAgentGameList(agentId);
            if(list!=null&&list.size()>0){
                redisUtil.set(cacheKey, JSONObject.toJSONString(list),3600);
            }
        }
        return list;
    }
}
