package com.game.business.exchange;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.exchange.dto.in.ExchangeInDto;
import com.game.common.constant.StaticConstant;
import com.game.err.NoLoginException;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import org.jeecg.modules.system.entity.brazil.BrazilCoinChangeLog;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilCoinChangeLogMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWalletInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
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
    private RedisUtil redisUtil;

    @Resource
    private BrazilGiftPackUsageRecordMapper brazilGiftPackUsageRecordMapper;


    @Resource
    private BrazilGiftPackageCodeMapper giftPackageCodeMapper;

    @Resource
    private BrazilPlayerInfoMapper playerInfoMapper;

    @Resource
    BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;

    @Resource
    private BrazilCoinChangeLogMapper brazilCoinChangeLogMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean exchangeCode(HttpServletRequest request, ExchangeInDto exchangeInDto) {
        LambdaQueryWrapper<GiftPackageCode> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(GiftPackageCode::getGiftPackageCode,
                exchangeInDto.getGiftPackageCode());
        GiftPackageCode giftPackageCode = giftPackageCodeMapper.selectOne(lambdaQueryWrapper);
        //判断兑换码是否存在
        if (giftPackageCode != null) {
            String token = request.getHeader("X-T");
            if (StringUtils.isEmpty(token)) {
                throw new NoLoginException("Not Login!");
            }

            String s = (String) redisUtil.get(StaticConstant.PREFIX_USER_TOKEN + token);
            if (StringUtils.isEmpty(s)) {
                throw new NoLoginException("Login expires!");
            }

            //判断使用状态
            if (!giftPackageCode.getEnableState()) {
                return false;
            }

            //获取登录用户
            BrazilPlayerInfo brazilPlayerInfo = JSONObject.parseObject(s, BrazilPlayerInfo.class);
            brazilPlayerInfo = playerInfoMapper.queryByVcustId(brazilPlayerInfo.getVCustId());
            if (BrazilConstants.DELETE_DEL_FLAG.equals(giftPackageCode.getGiftPackageType())) {
                /*if (giftPackageCode.getOnState()) {
                    return false;
                }*/
                this.giftPackUsageRecordUpdate(brazilPlayerInfo, giftPackageCode);
                return true;
            }

            if (BrazilConstants.ES_SEND_STATUS.equals(giftPackageCode.getGiftPackageType())) {
                if (giftPackageCode.getUsedTimes() >= giftPackageCode.getUsableTimes()) {
                    return false;
                }
                Integer count = brazilGiftPackUsageRecordMapper.giftPackUsageRecord(brazilPlayerInfo.getId(), giftPackageCode.getId());
                if (count > 0) {
                    return false;
                }
                this.giftPackUsageRecordUpdate(brazilPlayerInfo, giftPackageCode);
                return true;
            }
        }
        return false;
    }

    /**
     * 操作兑换码使用记录和玩家余额
     *
     * @param brazilPlayerInfo
     * @param giftPackageCode
     */
    private void giftPackUsageRecordUpdate(BrazilPlayerInfo brazilPlayerInfo, GiftPackageCode giftPackageCode) {
        BigDecimal balanceAfter = brazilPlayerInfo.getMoney().add(giftPackageCode.getAmountOfMoney());
        //添加使用记录
        GiftPackUsageRecord giftPackUsageRecord = new GiftPackUsageRecord();
        giftPackUsageRecord.setGiftPackageCodeId(giftPackageCode.getId());
        giftPackUsageRecord.setGiftPackageCode(giftPackageCode.getGiftPackageCode());
        giftPackUsageRecord.setCustId(brazilPlayerInfo.getCustId());
        giftPackUsageRecord.setUserId(brazilPlayerInfo.getId());
        giftPackUsageRecord.setCreateBy(brazilPlayerInfo.getCustId());
        brazilGiftPackUsageRecordMapper.giftPackUsageRecordInsert(giftPackUsageRecord);
        //修改礼包码状态
        giftPackageCodeMapper.giftPackageCodeUadateById(giftPackageCode.getId());
        //操作用户余额
        brazilPlayerWalletInfoMapper.updateMoney(giftPackageCode.getAmountOfMoney(), brazilPlayerInfo.getId());
        //设置订单id
        String txid = MD5Util.MD5Encode(brazilPlayerInfo.getId() + ":" + System.currentTimeMillis(), "utf8");
        //创建金币日志
        BrazilCoinChangeLog logEntity = new BrazilCoinChangeLog();
        logEntity.setPlayerId(brazilPlayerInfo.getId());
        logEntity.setAgentId(brazilPlayerInfo.getAgentId());
        logEntity.setBalanceBefore(brazilPlayerInfo.getMoney());
        logEntity.setOperateAmount(giftPackageCode.getAmountOfMoney());
        logEntity.setBalanceAfter(balanceAfter);
        logEntity.setOperateType(BrazilConstants.GIFT_PAC_CODE);
        logEntity.setOperator(brazilPlayerInfo.getCustId());
        logEntity.setOperateTime(new Date());
        logEntity.setOperateDate(logEntity.getOperateTime());
        logEntity.setOperateSource("Gift Pack Redemption");
        logEntity.setGameTransactionPkId(txid);
        brazilCoinChangeLogMapper.insert(logEntity);
    }
}
