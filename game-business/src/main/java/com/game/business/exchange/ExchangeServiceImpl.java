package com.game.business.exchange;


import com.YLZ.game.constants.BaseConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.exchange.dto.in.ExchangeInDto;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.utils.login.dto.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import com.game.utils.StringUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.area.entity.GiftPackUsageRecord;
import org.jeecg.modules.system.mapper.brazil.area.entity.GiftPackageCode;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilGiftPackUsageRecordMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilGiftPackageCodeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;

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
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;


    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exchangeCode(ExchangeInDto exchangeInDto, Long agentId) {
        if (StringUtils.isEmpty(exchangeInDto.getGiftPackageCode())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1038);
        }
        LambdaQueryWrapper<GiftPackageCode> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(GiftPackageCode::getGiftPackageCode, exchangeInDto.getGiftPackageCode());
        lambdaQueryWrapper.eq(GiftPackageCode::getAgentId, agentId);
        GiftPackageCode gift = giftPackageCodeMapper.selectOne(lambdaQueryWrapper);
        if (gift == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1039);
        }
        //判断使用状态
        if (!gift.getEnableState()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1040);
        }
        //判断使用次数
        if (gift.getUsedTimes() >= gift.getUsableTimes()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1039);
        }
        //获取登录用户
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        //当兑换码为指定玩家非指定玩家领取
        if (BrazilConstants.BIND_SINGLE_PLAYER_NAME_APPOINT.equals(gift.getGiftPackageType()) && !gift.getSinglePlayer().equals(player.getPlayerId())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1039);
        }
        //判断当前玩家是否已使用
        Integer count = brazilGiftPackUsageRecordMapper.giftPackUsageRecord(player.getPlayerId(), gift.getId());
        if (count > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1040);
        }
        //同Ip限制
        Integer iPCount = brazilGiftPackUsageRecordMapper.giftPackUsageRecordIp(player.getPlayerId(), gift.getId(), agentId, ThreadLocalUserData.getUserIp());
        if (iPCount > 0) {
            //添加使用记录
            getUsageRecord(player, gift, String.format("Same ip %s is click!", ThreadLocalUserData.getUserIp()));
            throw new ServiceBaseException(ServiceErrorCode.ERROR1040);
        }
        this.giftPackUsageRecordUpdate(player, gift);
    }

    /**
     * 操作兑换码使用记录和玩家余额
     *
     * @param player          玩家信息
     * @param giftPackageCode 礼包码信息
     */
    private void giftPackUsageRecordUpdate(PlayerRedisEntity player, GiftPackageCode giftPackageCode) {
        //设置订单id
        String txId = MD5Util.MD5Encode(player.getPlayerId() + ":" + System.currentTimeMillis(), "utf8");
        //操作用户余额
        BigDecimal opAmount = giftPackageCode.getAmountOfMoney();
        OpPlayerBalanceInDto dto = new OpPlayerBalanceInDto();
        dto.setTransactionId(txId);
        dto.setPlayerId(player.getPlayerId());
        dto.setAgentId(player.getAgentId());
        dto.setOpAmount(opAmount);
        dto.setOperateType(BaseConstants.GIFT_PAC_CODE);
        dto.setOperateSource("Gift Pack Redemption");
        brazilPlayerWalletInfoService.opPlayerBalance(dto);
        //添加使用记录
        getUsageRecord(player, giftPackageCode, null);
        //修改礼包码状态
        giftPackageCodeMapper.giftPackageCodeUpdateById(giftPackageCode.getId());
        if (giftPackageCode.getRate() != null && giftPackageCode.getRate().compareTo(new BigDecimal(0)) > 0) {
            //增加打码量
            verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                    player.getAgentId(),
                    player.getPlayerId(),
                    opAmount,
                    BigDecimal.ZERO,
                    giftPackageCode.getRate(),
                    BaseConstants.CAROUSE_TYPE_EXCHANGE_CODE,
                    false);
        }
    }

    /**
     * 添加礼包码使用记录
     *
     * @param player          玩家信息
     * @param giftPackageCode 礼包码信息
     * @param remark          备注
     */
    private void getUsageRecord(PlayerRedisEntity player, GiftPackageCode giftPackageCode, String remark) {
        //添加使用记录
        GiftPackUsageRecord giftPackUsageRecord = new GiftPackUsageRecord();
        giftPackUsageRecord.setGiftPackageCodeId(giftPackageCode.getId());
        giftPackUsageRecord.setGiftPackageCode(giftPackageCode.getGiftPackageCode());
        giftPackUsageRecord.setCustId(player.getCustId());
        giftPackUsageRecord.setPlayerId(player.getPlayerId());
        giftPackUsageRecord.setAgentId(player.getAgentId());
        giftPackUsageRecord.setGiftAmount(giftPackageCode.getAmountOfMoney());
        giftPackUsageRecord.setClickIp(ThreadLocalUserData.getUserIp());
        giftPackUsageRecord.setRemark(remark);
        brazilGiftPackUsageRecordMapper.giftPackUsageRecordInsert(giftPackUsageRecord);
    }
}
