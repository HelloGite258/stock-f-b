package com.game.business.welfareDeliveryLogs;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.verificationOfWithdrawalLog.service.VerificationOfWithdrawalLogService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsInDto;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.utils.TimeQueryUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.brazil.referral.mapper.BrazilReferralBenefitMapper;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilWelfareDeliveryLogsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

@Service
public class WelfareDeliveryLogsServiceImpl implements WelfareDeliveryLogsService {

    @Resource
    WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;
    @Resource
    BrazilPlayerWalletInfoService playerWalletInfoService;
    @Resource
    VerificationOfWithdrawalLogService verificationOfWithdrawalLogService;
    @Resource
    private BrazilPlayerVipInfoMapper brazilPlayerVipInfoMapper;
    @Resource
    BrazilWelfareDeliveryLogsMapper brazilWelfareDeliveryLogsMapper;

    @Resource
    private BrazilReferralBenefitMapper brazilReferralBenefitMapper;

    public static final DateTimeFormatter COMMON_YDM_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public IPage<WelfareDeliveryLogsOutDto> getMyWelfareReceive(WelfareDeliveryLogsInDto welfareDeliveryLogsInDto) {
        try {
            TimeQueryUtil.TimeQuery timeQuery = TimeQueryUtil.timeQuery(welfareDeliveryLogsInDto.getSearchDay());
            return welfareDeliveryLogsMapper.getMyWelfareReceive(new Page<>(welfareDeliveryLogsInDto.getPageNo(), welfareDeliveryLogsInDto.getPageSize()), welfareDeliveryLogsInDto, ThreadLocalUserData.getUser().getPlayerId(), timeQuery.getStartTime(), timeQuery.getEndTime());
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    @Transactional
    public WelfareDeliveryLogsOutDto clickWelfareReceive(Long id) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity = welfareDeliveryLogsMapper.selectOne(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, player.getPlayerId())
                .eq(BrazilWelfareDeliveryLogsEntity::getId, id).last(" FOR UPDATE"));
        List<BrazilPlayerVipInfo> brazilPlayerVipInfos = brazilPlayerVipInfoMapper.queryPlayerVipList(ThreadLocalUserData.getAgent().getId());
        BigDecimal rate = new BigDecimal(1);
        for (BrazilPlayerVipInfo brazilPlayerVipInfo : brazilPlayerVipInfos) {
            if (player.getPlayerInfo().getStatus().equals(brazilPlayerVipInfo.getVipLevel())) {
                rate = brazilPlayerVipInfo.getRate();
                break;
            }
        }
        brazilWelfareDeliveryLogsEntity.setClickIp(ThreadLocalUserData.getUserIp());
        return clickWelfareReceive(brazilWelfareDeliveryLogsEntity, rate);
    }

    @Override
    @Transactional
    public WelfareDeliveryLogsOutDto clickWelfareReceive(BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity, BigDecimal rate) {
        if (brazilWelfareDeliveryLogsEntity == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
        }
        if (brazilWelfareDeliveryLogsEntity.getStatus() == 1) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
        }
        if (brazilWelfareDeliveryLogsEntity.getStatus() == 2) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1032);
        }
//        if (!brazilWelfareDeliveryLogsEntity.getStatisticalDate().isEqual(LocalDate.now())) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1032);
//        }

        Long ipClick = welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                .eq(BrazilWelfareDeliveryLogsEntity::getStatisticalDate, LocalDate.now())
                .eq(BrazilWelfareDeliveryLogsEntity::getClickIp, ThreadLocalUserData.getUserIp()));
        if (ipClick > 0) {
            this.welfareDeliveryInvaild(brazilWelfareDeliveryLogsEntity);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
        }
        //设置订单id
        String txid = MD5Util.MD5Encode(brazilWelfareDeliveryLogsEntity.getPlayerId() + ":" + new Date().getTime(), "utf8");
        brazilWelfareDeliveryLogsEntity.setTxid(txid);
        brazilWelfareDeliveryLogsEntity.setStatus(1);
        brazilWelfareDeliveryLogsEntity.setClickTime(LocalDateTime.now());
        welfareDeliveryLogsMapper.updateById(brazilWelfareDeliveryLogsEntity);
        // 更新钱包数据-上分
        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setTransactionId(txid);
        opPlayerBalanceInDto.setPlayerId(brazilWelfareDeliveryLogsEntity.getPlayerId());
        opPlayerBalanceInDto.setAgentId(brazilWelfareDeliveryLogsEntity.getAgentId());
        opPlayerBalanceInDto.setOpAmount(brazilWelfareDeliveryLogsEntity.getOperateAmount());
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_REWARD);
        //限制返利福利类型 不增加打码
        if (!WelfareConstants.WELFARE_TYPE_REFERRAL_TYPE.equals(brazilWelfareDeliveryLogsEntity.getWelfareType())) {
            verificationOfWithdrawalLogService.upVerificationOfWithdrawal(
                    brazilWelfareDeliveryLogsEntity.getAgentId(),
                    brazilWelfareDeliveryLogsEntity.getPlayerId(),
                    brazilWelfareDeliveryLogsEntity.getOperateAmount(),
                    BigDecimal.ZERO,
                    rate,
                    brazilWelfareDeliveryLogsEntity.getWelfareType(),
                    false);
        }


        WelfareDeliveryLogsOutDto welfareDeliveryLogsOutDto = new WelfareDeliveryLogsOutDto();
        welfareDeliveryLogsOutDto.setId(brazilWelfareDeliveryLogsEntity.getId());
        welfareDeliveryLogsOutDto.setOperateAmount(brazilWelfareDeliveryLogsEntity.getOperateAmount());
        welfareDeliveryLogsOutDto.setClickTime(brazilWelfareDeliveryLogsEntity.getClickTime());
        welfareDeliveryLogsOutDto.setStatus(1);
        welfareDeliveryLogsOutDto.setWelfareType(brazilWelfareDeliveryLogsEntity.getWelfareType());
//        if (WelfareConstants.WELFARE_TYPE_REFERRAL_TYPE.equals(brazilWelfareDeliveryLogsEntity.getWelfareType())) {
//            opPlayerBalanceInDto.setOperator("Subordinate Betting Rebate");
//            opPlayerBalanceInDto.setOperateSource("Rebate Date " + brazilWelfareDeliveryLogsEntity.getStatisticalDate());
//            brazilReferralBenefitMapper.updateCompleteReferral(brazilWelfareDeliveryLogsEntity.getPlayerId(), brazilWelfareDeliveryLogsEntity.getStatisticalDate().format(COMMON_YDM_FORMATTER));
//        }
        playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
        return welfareDeliveryLogsOutDto;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void welfareDeliveryInvaild(BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity) {
        // 如果同ip领取则将奖励直接过期
        brazilWelfareDeliveryLogsEntity.setStatus(2);
        welfareDeliveryLogsMapper.updateById(brazilWelfareDeliveryLogsEntity);
    }

    @Override
    @Transactional
    public void clickAllWelfareReceive(Integer type) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity> last = new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, player.getPlayerId())
                .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, type)
                .last(" FOR UPDATE");
        if (type != null) {
            last.eq(BrazilWelfareDeliveryLogsEntity::getStatus, 1);
        }
        BigDecimal rate = new BigDecimal(1);
        List<BrazilPlayerVipInfo> brazilPlayerVipInfos = brazilPlayerVipInfoMapper.queryPlayerVipList(ThreadLocalUserData.getAgent().getId());
        for (BrazilPlayerVipInfo brazilPlayerVipInfo : brazilPlayerVipInfos) {
            if (player.getPlayerInfo().getStatus().equals(brazilPlayerVipInfo.getVipLevel())) {
                rate = brazilPlayerVipInfo.getRate();
                break;
            }
        }
        List<BrazilWelfareDeliveryLogsEntity> brazilWelfareDeliveryLogsEntityList = welfareDeliveryLogsMapper.selectList(last);
        for (BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity : brazilWelfareDeliveryLogsEntityList) {
            brazilWelfareDeliveryLogsEntity.setClickIp(ThreadLocalUserData.getUserIp());
            clickWelfareReceive(brazilWelfareDeliveryLogsEntity, rate);
        }
    }

    @Override
    public Boolean ipIsClick(Long agentId, Long playerId, String ip, Integer carouseType) {
        //查询注册ip是否领取
        Integer count=brazilWelfareDeliveryLogsMapper.queryClickNumByCarouseOfIp2(carouseType,ip,agentId);
        if(count>0){
            return true;
        }
        //查询玩家登录日志 同ip领取情况
        Integer count2=brazilWelfareDeliveryLogsMapper.queryClickRewardCountByPlayerLoginLog(agentId,playerId,carouseType);
        if(count2>0){
            return true;
        }
        return false;

    }


}
