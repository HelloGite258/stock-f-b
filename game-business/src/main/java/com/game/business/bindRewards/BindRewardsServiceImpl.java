package com.game.business.bindRewards;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.bindRewards.dto.BindRewardsInDto;
import com.game.business.bindRewards.dto.BindRewardsOutDto;
import com.game.business.carouse.GameCarouseInfoService;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilGameCarouseInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerAttachBankInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysSmsCollectionRecord;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BraziSysSmsCollectionRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lw 2023-11-12
 * 查询、领取 绑定奖励
 */
@Service
public class BindRewardsServiceImpl implements BindRewardsService {

    @Resource
    private BrazilGameCarouseInfoMapper brazilGameCarouseInfoMapper;

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Resource
    private BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;

    @Resource
    private VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;

    @Resource
    private WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Override
    public List<BindRewardsOutDto> bindRewardsQuery(Long agentId) {
        BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        List<BindRewardsOutDto> bindRewardsOutDtoList = new ArrayList<>();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getSignInReward(agentId);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            for (int i = 0; i < jsonArray.size(); i++) {
                BindRewardsOutDto bindRewardsOutDto = new BindRewardsOutDto();
                Map<String, Object> map = (Map<String, Object>) jsonArray.get(i);
                String signInDay = map.get("signInDay").toString();
                //判断手机绑定状态
                if (StringUtils.isNotBlank(signInDay) && signInDay.equals("1")) {
                    if (brazilPlayerInfo.getMobile() != null) {
                        bindRewardsOutDto.setBindingStatus(true);
                    }
                }

                //判断邮箱绑定状态
                if (StringUtils.isNotBlank(signInDay) && signInDay.equals("2")) {
                    if (brazilPlayerInfo.getMailAddress() != null) {
                        bindRewardsOutDto.setBindingStatus(true);
                    }
                }
                //判断Telegram绑定状态
                if (StringUtils.isNotBlank(signInDay) && signInDay.equals("3")) {

                }

                //判断银行卡绑定状态
                if (StringUtils.isNotBlank(signInDay) && signInDay.equals("4")) {
                    Long integer = brazilPlayerAttachBankInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                            .eq(BrazilPlayerAttachBankInfo::getAgentId, agentId)
                            .eq(BrazilPlayerAttachBankInfo::getPlayerId, brazilPlayerInfo.getId()));
                    if (integer > 0L) {
                        bindRewardsOutDto.setBindingStatus(true);
                    }
                }
                bindRewardsOutDto.setActivityType(signInDay);
                bindRewardsOutDto.setRewardAmount(new BigDecimal((Integer) map.get("rewardMoney")));
                bindRewardsOutDtoList.add(bindRewardsOutDto);
            }
        }
        return bindRewardsOutDtoList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindRewardsCollection(BindRewardsInDto bindRewardsInDto) {
        BrazilPlayerInfo brazilPlayerInfo = ThreadLocalUserData.getUser().getPlayerInfo();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getSignInReward(bindRewardsInDto.getAgentId());
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            //判断是否为限时活动并在有效时间内
            if (BrazilConstants.ES_LIMITED_TIME_ACTIVITIES.equals(brazilGameCarouseInfo.getTimeLimitType())) {
                Date date = new Date();
                if (!(brazilGameCarouseInfo.getTimeLimitStartDate() != null && brazilGameCarouseInfo.getTimeLimitEndDate() != null &&
                        date.compareTo(brazilGameCarouseInfo.getTimeLimitStartDate()) > 0 && date.compareTo(brazilGameCarouseInfo.getTimeLimitEndDate()) < 0)) {
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1081);
                }
            }
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            for (int i = 0; i < jsonArray.size(); i++) {
                Map<String, Object> map = (Map<String, Object>) jsonArray.get(i);
                String signInDay = map.get("signInDay").toString();
                if (StringUtils.isNotBlank(signInDay) && signInDay.equals(bindRewardsInDto.getActivityType())) {
                    String bindingType = "";
                    if ("1".equals(signInDay)) {
                        if (brazilPlayerInfo.getMailAddress() == null) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
                        }
                        bindingType = "Phone";
                    }
                    if ("2".equals(signInDay)) {
                        if (brazilPlayerInfo.getMailAddress() == null) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
                        }
                        bindingType = "Email";
                    }
                    if ("3".equals(signInDay)) {
                        bindingType = "Telegram";
                        throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
                    }
                    if ("4".equals(signInDay)) {
                        if (brazilPlayerInfo.getMailAddress() == null) {
                            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
                        }
                        bindingType = "Bank Card";
                    }
                    //判断是否已经领取
                    BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity = welfareDeliveryLogsMapper.selectOne(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                            .eq(BrazilWelfareDeliveryLogsEntity::getTxid, brazilPlayerInfo.getAccountId() + brazilGameCarouseInfo.getId() + signInDay)
                            .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, brazilGameCarouseInfo.getActivityType()));
                    if (brazilWelfareDeliveryLogsEntity != null && BrazilConstants.ES_CLAIM_STATUS_IS.equals(brazilWelfareDeliveryLogsEntity.getStatus())) {
                        throw new ServiceBaseException(ServiceErrorCode.ERROR1004);
                    }

                    OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                    BigDecimal rewardAmount = new BigDecimal((Integer) map.get("rewardMoney"));
                    if (rewardAmount == null) {
                        rewardAmount = new BigDecimal(0);
                    }
                    opPlayerBalanceInDto.setAgentId(bindRewardsInDto.getAgentId());
                    opPlayerBalanceInDto.setPlayerId(brazilPlayerInfo.getId());
                    opPlayerBalanceInDto.setOpAmount(rewardAmount);
                    opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_ADD_BIND);
                    opPlayerBalanceInDto.setOperator("Bind Gift Package");
                    opPlayerBalanceInDto.setCarouseId(brazilGameCarouseInfo.getId());
                    opPlayerBalanceInDto.setCarouseType(brazilGameCarouseInfo.getActivityType());
                    opPlayerBalanceInDto.setOperateSource("Bind" + bindingType);
                    opPlayerBalanceInDto.setTransactionId(brazilPlayerInfo.getAccountId() + brazilGameCarouseInfo.getId() + signInDay);
                    opPlayerBalanceInDto.setRewardLevel(brazilPlayerInfo.getStatus());
                    opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                    //金币 福利日志 修改余额
                    brazilPlayerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                    //增加打码
                    verificationOfWithdrawalLogService.upVerificationOfWithdrawal(brazilPlayerInfo.getAgentId(), brazilPlayerInfo.getId(), BigDecimal.ZERO, rewardAmount, BigDecimal.ZERO, new BigDecimal(map.get("betAmountLimit").toString()), null);
                }
            }
        }

    }

    /**
     * 获取绑定活动
     *
     * @param agentId
     * @return
     */
    private BrazilGameCarouseInfo getSignInReward(Long agentId) {
        BrazilGameCarouseInfo gameCarouseInfoOutDto = brazilGameCarouseInfoMapper.queryInviteNumCarouse(WelfareConstants.WELFARE_TYPE_CHECK_IN_BINDING, agentId);
        return gameCarouseInfoOutDto;
    }
}
