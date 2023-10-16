package com.game.business.transaction.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.transaction.dto.*;
import com.game.business.transaction.mapper.GameBetLogMapper;
import com.game.business.transaction.mapper.TransactionMapper;
import com.game.business.transaction.service.TranscationService;
import com.game.common.constant.CacheConstant;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceException;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.GameBrandEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.GameBrandMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Yu
 * date 2023-10-16 10:45
 * Version 1.0
 * @ClassName TranscationServiceImpl
 * @Description TODO
 */
@Service
public class TranscationServiceImpl implements TranscationService {

    @Resource
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    @Resource
    private TransactionMapper transactionMapper;
    @Resource
    private GameBetLogMapper gameBetLogMapper;
    @Resource
    private GameBrandMapper gameBrandMapper;

    @Override
    @Cacheable(value = CacheConstant.API_COIN_OP_TYPE_SELECT_LIST_CACHE,key="1")
    public List<QueryCoinTranscationOpTypeSelectListOutDto> queryCoinTranscationOpTypeSelectList() {
        return transactionMapper.queryCoinTranscationOpTypeSelectList();
    }

    @Override
    public IPage<QueryTranscationCoinLogOutDto> queryCoinTranscationLog(Page<QueryTranscationCoinLogOutDto> page, QueryTranscationCoinLogInDto dto) {
        // 获取玩家信息
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        if(player==null){
            throw new ServiceException("Player is not exist!");
        }
        dto.setPlayerId(player.getPlayerId());
        dto.setAgentId(player.getAgentId());
        IPage<QueryTranscationCoinLogOutDto> pageList=transactionMapper.queryCoinTranscationLog(page,dto);
        return pageList;
    }

    @Override
    public IPage<QueryTranscationBetLogOutDto> queryTranscationBetLog(Page<QueryTranscationBetLogOutDto> page, QueryTranscationBetLogInDto dto) {
        // 获取玩家信息
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        if(player==null){
            throw new ServiceException("Player is not exist!");
        }
        dto.setPlayerId(player.getPlayerId());
        dto.setAgentId(player.getAgentId());
        //获取品牌信息
        GameBrandEntity brandEntity=gameBrandMapper.selectById(dto.getGameBrandId());
        if(brandEntity==null){
            throw new ServiceException("Unknow game!");
        }
        dto.setGameBrandName(brandEntity.getBrandName());
        IPage<QueryTranscationBetLogOutDto> pageList=null;
        switch (dto.getGameBrandId()){
            case 2://PG
                pageList=gameBetLogMapper.queryPgBetGameLog(page,dto);
                break;
            default:
                throw new ServiceException("Unknow game!");
        }
        return pageList;
    }
}
