package com.game.business.game.impl;

import com.YLZ.game.constants.CacheConstant;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.game.GameListService;
import com.game.business.game.dto.GameOrBrandDtoOut;
import com.game.business.game.dto.QueryAllGameInDto;
import com.game.config.ThreadLocalUserData;
import com.game.utils.RedisUtil;
import org.apache.ibatis.annotations.Param;
import org.jeecg.modules.system.dto.AgentGameQueryInDto;
import org.jeecg.modules.system.dto.GameInfoInDto;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoEntity;
import org.jeecg.modules.system.mapper.brazil.AgentGameMapper;
import org.jeecg.modules.system.mapper.brazil.GameInfoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * @author Yu
 * date 2023-10-21 16:27
 * Version 1.0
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
    public List<GameInfoEntity> gameList(Long agentId, Integer brandId) {
        String cacheKey = CacheConstant.API_GAME_LIST_CACHE + agentId + ":" + brandId;
        List<GameInfoEntity> list = new ArrayList<>();
        if (redisUtil.hasKey(cacheKey)) {
            Object obj = redisUtil.get(cacheKey);
            if (obj != null) {
                list = JSONArray.parseArray(obj.toString(), GameInfoEntity.class);
                return list;
            }
        }
        if (list == null || list.size() == 0) {
            list = gameInfoMapper.queryGameList(brandId, agentId);
            if (list != null && list.size() > 0) {
                redisUtil.set(cacheKey, JSONObject.toJSONString(list));
            }
        }
        return list;
    }

    @Override
    public List<AgentGameEntity> agentGameList(Long agentId) {
        String cacheKey = CacheConstant.API_GAME_AGENT_LIST_CACHE + agentId;
        List<AgentGameEntity> list = new ArrayList<>();
        if (redisUtil.hasKey(cacheKey)) {
            Object obj = redisUtil.get(cacheKey);
            if (obj != null) {
                list = JSONArray.parseArray(obj.toString(), AgentGameEntity.class);
                return list;
            }
        }
        if (list == null || list.size() == 0) {
            list = agentGameMapper.queryAgentGameList(agentId);
            if (list != null && list.size() > 0) {
                redisUtil.set(cacheKey, JSONObject.toJSONString(list));
            }
        }
        return list;
    }

    @Override
    public IPage<GameOrBrandDtoOut> queryGameListForAll(QueryAllGameInDto dto) {
        AgentGameQueryInDto agentGameQueryInDto = new AgentGameQueryInDto();
        agentGameQueryInDto.setAgentId(ThreadLocalUserData.getAgent().getId());
        agentGameQueryInDto.setGameName(dto.getGameName().replaceAll(" ", "").toLowerCase(Locale.ROOT));
        agentGameQueryInDto.setIsHot(dto.getIsHot());
        agentGameQueryInDto.setGameBrand(dto.getGameBrand());
        agentGameQueryInDto.setGameCategory(dto.getGameCategory());
        IPage<AgentGameEntity> pagelist = agentGameMapper.getAgentGamePageList(new Page<AgentGameEntity>(dto.getPageNo(), dto.getPageSize()), agentGameQueryInDto);
        IPage<GameOrBrandDtoOut> outList = new Page<>();
        BeanUtils.copyProperties(pagelist, outList);
        List<GameOrBrandDtoOut> list = new ArrayList<>();
        for (AgentGameEntity record : pagelist.getRecords()) {
            GameOrBrandDtoOut out = new GameOrBrandDtoOut(record);
            list.add(out);
        }
        outList.setRecords(list);
        return outList;
    }

/*    @Override
    public List<GameOrBrandDtoOut> queryGameListForAll(Long agentId) {
        List<GameInfoEntity> gameList=gameList(0);
        List<AgentGameEntity> agentGameList=agentGameList(agentId);
        List<GameOrBrandDtoOut> list=new ArrayList<>();
        for (GameInfoEntity gameInfoEntity : gameList) {
            GameOrBrandDtoOut out = new GameOrBrandDtoOut(gameInfoEntity);
            Boolean isClose = false;
            for (AgentGameEntity agentGameEntity : agentGameList) {
                if (agentGameEntity.getGameRealId().equals(gameInfoEntity.getId())) {
                    out.setGameOrder(agentGameEntity.getGameOrder());
                    out.setIsHot(agentGameEntity.getIsHot());
                    isClose = agentGameEntity.getGameStatus();
                }
            }
            if (!isClose) {
                list.add(out);
            }
        }
        list.sort(Comparator.comparing(GameOrBrandDtoOut::getGameOrder));
        list.sort(Comparator.comparing(GameOrBrandDtoOut::getIsHot).reversed());
        return list;
    }*/
}
