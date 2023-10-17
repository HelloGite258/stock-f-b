package com.game.business.exchange;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.exchange.dto.in.ExchangeInDto;
import com.game.business.exchange.dto.in.QueryExchangeGiftListInDto;
import com.game.business.exchange.dto.out.QueryExchangeGiftListOutDto;
import com.game.business.exchange.mapper.ExchangeMapper;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.common.constant.StaticConstant;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.err.NoAgentInfoException;
import com.game.err.NoLoginException;
import com.game.err.ServiceException;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import org.jeecg.modules.brazil.base.constants.BaseConstants;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilCoinChangeLog;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilAgentGameDomainNameBaseMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilCoinChangeLogMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWalletInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.entity.GiftPackUsageRecord;
import org.jeecg.modules.system.mapper.brazil.area.entity.GiftPackageCode;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilGiftPackUsageRecordMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilGiftPackageCodeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author lw
 */
@Service
public class ExchangeServiceImpl implements ExchangeService {

    @Resource
    private BrazilGiftPackUsageRecordMapper brazilGiftPackUsageRecordMapper;


    @Resource
    private BrazilGiftPackageCodeMapper giftPackageCodeMapper;


    @Resource
    private BrazilAgentGameDomainNameBaseMapper brazilAgentGameDomainNameBaseMapper;

    @Resource
    BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private ExchangeMapper exchangeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exchangeCode(HttpServletRequest request, ExchangeInDto exchangeInDto) {
        if(StringUtils.isEmpty(exchangeInDto.getGiftPackageCode())){
            throw new ServiceException("Code is empty!");
        }
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        if (agentInfo == null) {
            throw new NoAgentInfoException("Agent Info error!");
        }
        LambdaQueryWrapper<GiftPackageCode> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(GiftPackageCode::getGiftPackageCode, exchangeInDto.getGiftPackageCode());
        lambdaQueryWrapper.eq(GiftPackageCode::getAgentId, agentInfo.getId());
        GiftPackageCode gift = giftPackageCodeMapper.selectOne(lambdaQueryWrapper);
        if(gift==null){
            throw new ServiceException("Code is invalid!");
        }
        //判断使用状态
        if (!gift.getEnableState()) {
            throw new ServiceException("Code is used!");
        }

        if (BrazilConstants.ES_SEND_STATUS.equals(gift.getGiftPackageType())) {
            //判断使用次数
            if (gift.getUsedTimes() >= gift.getUsableTimes()) {
                throw new ServiceException("Code is invalid!");
            }
            //获取登录用户
            PlayerRedisEntity player = ThreadLocalUserData.getUser();
            Integer count = brazilGiftPackUsageRecordMapper.giftPackUsageRecord(player.getPlayerId(), gift.getId());
            if (count > 0) {
                throw new ServiceException("Code is used!");
            }
            this.giftPackUsageRecordUpdate(player, gift);
        }
    }

    @Override
    public IPage<QueryExchangeGiftListOutDto> queryExchangeList(Page<QueryExchangeGiftListOutDto> page, QueryExchangeGiftListInDto dto) {
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        dto.setPlayerId(player.getPlayerId());
        dto.setAgentId(player.getAgentId());
        IPage<QueryExchangeGiftListOutDto> pageList=exchangeMapper.queryExchangeList(page,dto);
        return pageList;
    }

    /**
     * 操作兑换码使用记录和玩家余额
     *
     * @param brazilPlayerInfo
     * @param giftPackageCode
     */
    private void giftPackUsageRecordUpdate(PlayerRedisEntity brazilPlayerInfo, GiftPackageCode giftPackageCode) {
        //设置订单id
        String txid = MD5Util.MD5Encode(brazilPlayerInfo.getPlayerId() + ":" + System.currentTimeMillis(), "utf8");
        //操作用户余额
        BigDecimal opAmount=giftPackageCode.getAmountOfMoney();
        OpPlayerBalanceInDto dto=new OpPlayerBalanceInDto();
        dto.setTransactionId(txid);
        dto.setPlayerId(brazilPlayerInfo.getPlayerId());
        dto.setAgentId(brazilPlayerInfo.getAgentId());
        dto.setOpAmount(opAmount);
        dto.setOperateType(BrazilConstants.GIFT_PAC_CODE);
        dto.setOperateSource("Gift Pack Redemption");
        brazilPlayerWalletInfoService.opPlayerBalance(dto);
        //添加使用记录
        GiftPackUsageRecord giftPackUsageRecord = new GiftPackUsageRecord();
        giftPackUsageRecord.setGiftPackageCodeId(giftPackageCode.getId());
        giftPackUsageRecord.setGiftPackageCode(giftPackageCode.getGiftPackageCode());
        giftPackUsageRecord.setCustId(brazilPlayerInfo.getCustId());
        giftPackUsageRecord.setPlayerId(brazilPlayerInfo.getPlayerId());
        giftPackUsageRecord.setAgentId(brazilPlayerInfo.getAgentId());
        giftPackUsageRecord.setGiftAmount(opAmount);
        brazilGiftPackUsageRecordMapper.giftPackUsageRecordInsert(giftPackUsageRecord);
        //修改礼包码状态
        giftPackageCodeMapper.giftPackageCodeUadateById(giftPackageCode.getId());
    }
}
