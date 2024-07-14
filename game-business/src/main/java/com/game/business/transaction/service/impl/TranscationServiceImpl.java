package com.game.business.transaction.service.impl;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.transaction.dto.*;
import com.game.business.transaction.mapper.GameBetLogMapper;
import com.game.business.transaction.mapper.TransactionMapper;
import com.game.business.transaction.service.TranscationService;
import com.game.common.constant.StaticConstant;
import com.game.utils.login.dto.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.TimeQueryUtil;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.brazil.base.utils.TimeUtils;
import org.jeecg.modules.system.entity.brazil.BrazilTranscationLogInfo;
import org.jeecg.modules.system.entity.brazil.BrazilVirtualExchangeLogInfo;
import org.jeecg.modules.system.entity.brazil.GameBrandEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilTranscationLogInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilVirtualExchangeLogInfoMapper;
import org.jeecg.modules.system.mapper.brazil.GameBrandMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Yu
 * date 2023-10-16 10:45
 * Version 1.0
 */
@Service
public class TranscationServiceImpl implements TranscationService {
    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;
    @Resource
    private BrazilVirtualExchangeLogInfoMapper brazilVirtualExchangeLogInfoMapper;
    @Resource
    private TransactionMapper transactionMapper;
    @Resource
    private GameBetLogMapper gameBetLogMapper;
    @Resource
    private GameBrandMapper gameBrandMapper;

    @Override
    @Cacheable(value = CacheConstant.API_COIN_OP_TYPE_SELECT_LIST_CACHE,key="1",unless = "#result == null or #result.size()==0 " )
    public List<QueryCoinTranscationOpTypeSelectListOutDto> queryCoinTranscationOpTypeSelectList() {
        return transactionMapper.queryCoinTranscationOpTypeSelectList();
    }

    @Override
    public IPage<QueryTranscationCoinLogOutDto> queryCoinTranscationLog(Page<QueryTranscationCoinLogOutDto> page, QueryTranscationCoinLogInDto dto) {
        // 获取玩家信息
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        if(player==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        dto.setPlayerId(player.getPlayerId());
        dto.setAgentId(player.getAgentId());
        IPage<QueryTranscationCoinLogOutDto> pageList=transactionMapper.queryCoinTranscationLog(page,dto);
        return pageList;
    }

    @Override
    public IPage<QueryTranscationDwLogOutDto> queryTranscationDwLog(Page<QueryTranscationDwLogOutDto> page, QueryTranscationDwLogInDto dto) {
         // 获取玩家信息
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        if(player==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        dto.setPlayerId(player.getPlayerId());
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(dto.getSearchDay());
        dto.setAgentId(player.getAgentId());
        dto.setStartDate(timeQuery.getStartTime());
        dto.setEndDate(timeQuery.getEndTime());
        IPage<QueryTranscationDwLogOutDto> pageList;
        if(dto.getOrderType().equals(StaticConstant.TRANSCATION_SELECT_TYPE_DEPOSIT)
                ||dto.getOrderType().equals(StaticConstant.TRANSCATION_SELECT_TYPE_WITHDRAW)
                ||dto.getOrderType().equals(StaticConstant.TRANSCATION_SELECT_TYPE_SYS_DEPOSIT)
                ||dto.getOrderType().equals(StaticConstant.TRANSCATION_SELECT_TYPE_SYS_WITHDRAW))
        {
            pageList=transactionMapper.queryTranscationDwLog(page,dto);
        }else if(dto.getOrderType().equals(StaticConstant.TRANSCATION_SELECT_TYPE_TRANSFER)){
            dto.setViewName("transaction_view_3");
            pageList=transactionMapper.queryTranscationOtherLog(page,dto);
        }else if(dto.getOrderType().equals(StaticConstant.TRANSCATION_SELECT_TYPE_RECHANGE_REWARD)) {
            dto.setViewName("transaction_view_4");
            dto.setTransferType(BaseConstants.CAROUSE_TYPE_DEPOSIT);
            pageList = transactionMapper.queryTranscationOtherLog(page,dto);
        }else{
            throw new ServiceBaseException(ServiceErrorCode.ERROR1023);
        }
        return pageList;
    }

    @Override
    public QueryDwDetailInfoOutDto queryDwDetailInfo(QueryDwDetailInfoInDto dto) {
        // 获取玩家信息
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        if(player==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        QueryDwDetailInfoOutDto outDto;
        //根据交易类型查询对应的记录表
        if(dto.getTransferType()==1){//银行转账
            BrazilTranscationLogInfo transcationLogInfo=brazilTranscationLogInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                            .eq(BrazilTranscationLogInfo::getTransactionId,dto.getTxid())
                            .eq(BrazilTranscationLogInfo::getPlayerId,player.getPlayerId())
                            .eq(BrazilTranscationLogInfo::getAgentId,player.getAgentId())
            );
            if(transcationLogInfo==null){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1024);
            }
            outDto=new QueryDwDetailInfoOutDto(transcationLogInfo);
        }else  if(dto.getTransferType()==2){//虚拟货币
            BrazilVirtualExchangeLogInfo virtualLogInfo=brazilVirtualExchangeLogInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilVirtualExchangeLogInfo>()
                            .eq(BrazilVirtualExchangeLogInfo::getTransactionId,dto.getTxid())
                            .eq(BrazilVirtualExchangeLogInfo::getPlayerId,player.getPlayerId())
                            .eq(BrazilVirtualExchangeLogInfo::getAgentId,player.getAgentId())
            );
            if(virtualLogInfo==null){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1024);
            }
            outDto=new QueryDwDetailInfoOutDto(virtualLogInfo);
        }else{
            throw new ServiceBaseException(ServiceErrorCode.ERROR1025);
        }

        return outDto;
    }

    @Override
    public IPage<QueryTranscationBetLogOutDto> queryTranscationBetLog(Page<QueryTranscationBetLogOutDto> page, QueryTranscationBetLogInDto dto) {
        // 获取玩家信息
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        if(player==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        dto.setPlayerId(player.getPlayerId());
        dto.setAgentId(player.getAgentId());

        if(dto.getSearchDay()==null&&StringUtils.isBlank(dto.getSearchDate())){
            //为空默认查询当日数据
            dto.setSearchDate(TimeUtils.getNowTime());
        }else{
            TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(dto.getSearchDay());
            dto.setStartDate(timeQuery.getStartTime());
            dto.setEndDate(timeQuery.getEndTime());
        }
        //获取品牌信息
        GameBrandEntity brandEntity=gameBrandMapper.selectById(dto.getGameBrandId());
        if(brandEntity==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1026);
        }
        dto.setGameBrandName(brandEntity.getBrandName());
        switch (dto.getGameBrandId()){
            case 1://LOTTERY
                dto.setViewName("game_log_1");
                break;
            case 2://PG
                dto.setViewName("game_log_2");
                break;
            case 3://PP
                dto.setViewName("game_log_3");
                break;
            case 4://T1
                dto.setViewName("game_log_4");
                break;
            case 5://发财
                dto.setViewName("game_log_5");
                break;
            case 6://TADA
                dto.setViewName("game_log_6");
                break;
            case 7://JILI
                dto.setViewName("game_log_7");
                break;
            case 8://SBO
                dto.setViewName("game_log_8");
                break;
            case 9://cq9
                dto.setViewName("game_log_9");
                break;
            case 10://BPG
                dto.setViewName("game_log_10");
                break;
            case 12://Live22
                dto.setViewName("game_log_12");
                break;
            default:
                //throw new ServiceBaseException(ServiceErrorCode.ERROR1026);
                return null;
        }
        IPage<QueryTranscationBetLogOutDto> pageList=gameBetLogMapper.queryBetGameLog(page,dto);
        return pageList;
    }

    @Override
    public Map<String, QueryTranscationBetStatic> queryTranscationBetStatic(QueryTranscationBetLogInDto dto) {
        // 获取玩家信息
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        dto.setPlayerId(player.getPlayerId());
        dto.setAgentId(player.getAgentId());
        //时间条件
        TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(dto.getSearchDay());
        dto.setStartDate(timeQuery.getStartTime());
        dto.setEndDate(timeQuery.getEndTime());
        switch (dto.getGameBrandId()){
            case 2://PG
                dto.setViewName("game_log_2");
                break;
            case 3://PP
                dto.setViewName("game_log_3");
                break;
            case 4://T1
                dto.setViewName("game_log_4");
                break;
            case 5://发财
                dto.setViewName("game_log_5");
                break;
            case 6://TADA
                dto.setViewName("game_log_6");
                break;
            case 7://JILI
                dto.setViewName("game_log_7");
                break;
            case 8://SBO
                dto.setViewName("game_log_8");
                break;
            case 9://cq9
                dto.setViewName("game_log_9");
                break;
            case 10://SBO
                dto.setViewName("game_log_10");
                break;
            case 12://Live22
                dto.setViewName("game_log_12");
                break;
            default:
                return null;
        }
        List<QueryTranscationBetStatic> queryTranscationBetStatics=gameBetLogMapper.queryTranscationBetStatic(dto);
        Map<String, QueryTranscationBetStatic> outMap=new HashMap<>();
        QueryTranscationBetStatic all=new QueryTranscationBetStatic();
        for (QueryTranscationBetStatic data : queryTranscationBetStatics) {
            outMap.put(data.getGameDate(),data);
            //统计数据统计
            all.setBetCount(all.getBetCount()+data.getBetCount());
            all.setTotalBet(all.getTotalBet().add(data.getTotalBet()));
            all.setTotalWinlose(all.getTotalWinlose().add(data.getTotalWinlose()));
        }
        outMap.put(all.getGameDate(),all);
        return outMap;
    }
}
