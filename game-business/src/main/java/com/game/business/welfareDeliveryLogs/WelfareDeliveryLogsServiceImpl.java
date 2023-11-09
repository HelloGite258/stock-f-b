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
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.MD5Util;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.brazil.referral.mapper.BrazilReferralBenefitMapper;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerVipInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerVipInfoMapper;
import org.springframework.stereotype.Service;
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
    private BrazilReferralBenefitMapper brazilReferralBenefitMapper;

    public static final DateTimeFormatter COMMON_YDM_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public IPage<WelfareDeliveryLogsOutDto> getMyWelfareReceive(WelfareDeliveryLogsInDto welfareDeliveryLogsInDto) {
        return welfareDeliveryLogsMapper.getMyWelfareReceive(new Page<>(welfareDeliveryLogsInDto.getPageNo(),
                welfareDeliveryLogsInDto.getPageSize()), welfareDeliveryLogsInDto, ThreadLocalUserData.getUser().getPlayerId());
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
        return clickWelfareReceive(brazilWelfareDeliveryLogsEntity, rate);
    }

    @Override
    @Transactional
    public WelfareDeliveryLogsOutDto clickWelfareReceive(BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity, BigDecimal rate) {
        if (brazilWelfareDeliveryLogsEntity == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1030);
        }
        if (brazilWelfareDeliveryLogsEntity.getIsClick()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
        }
//        if (!brazilWelfareDeliveryLogsEntity.getStatisticalDate().isEqual(LocalDate.now())) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1032);
//        }

        Long ipClick = welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                .eq(BrazilWelfareDeliveryLogsEntity::getStatisticalDate, LocalDate.now())
                .eq(BrazilWelfareDeliveryLogsEntity::getClickIp, ThreadLocalUserData.getUserIp()));
        if (ipClick > 0) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1031);
        }
        //设置订单id
        String txid = MD5Util.MD5Encode(brazilWelfareDeliveryLogsEntity.getPlayerId() + ":" + new Date().getTime(), "utf8");
        brazilWelfareDeliveryLogsEntity.setTxid(txid);
        brazilWelfareDeliveryLogsEntity.setIsClick(true);
        brazilWelfareDeliveryLogsEntity.setClickIp(ThreadLocalUserData.getUserIp());
        brazilWelfareDeliveryLogsEntity.setClickTime(LocalDateTime.now());
        welfareDeliveryLogsMapper.updateById(brazilWelfareDeliveryLogsEntity);
        // 更新钱包数据-上分
        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
        opPlayerBalanceInDto.setTransactionId(txid);
        opPlayerBalanceInDto.setPlayerId(brazilWelfareDeliveryLogsEntity.getPlayerId());
        opPlayerBalanceInDto.setAgentId(brazilWelfareDeliveryLogsEntity.getAgentId());
        opPlayerBalanceInDto.setOpAmount(brazilWelfareDeliveryLogsEntity.getOperateAmount());
        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_REWARD);
        OpPlayerBalanceOutDto outDto = playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);

        verificationOfWithdrawalLogService.upVerificationOfWithdrawal(brazilWelfareDeliveryLogsEntity.getAgentId(),
                brazilWelfareDeliveryLogsEntity.getPlayerId(), BigDecimal.ZERO, brazilWelfareDeliveryLogsEntity.getOperateAmount(),
                BigDecimal.ZERO, rate, brazilWelfareDeliveryLogsEntity.getId());

        WelfareDeliveryLogsOutDto welfareDeliveryLogsOutDto = new WelfareDeliveryLogsOutDto();
        welfareDeliveryLogsOutDto.setId(brazilWelfareDeliveryLogsEntity.getId());
        welfareDeliveryLogsOutDto.setClickTime(brazilWelfareDeliveryLogsEntity.getClickTime());
        welfareDeliveryLogsOutDto.setStatus(1);
        welfareDeliveryLogsOutDto.setWelfareType(brazilWelfareDeliveryLogsEntity.getWelfareType());
        if (WelfareConstants.WELFARE_TYPE_REFERRAL_TYPE.equals(brazilWelfareDeliveryLogsEntity.getWelfareType())) {
            brazilReferralBenefitMapper.updateCompleteReferral(brazilWelfareDeliveryLogsEntity.getPlayerId(), brazilWelfareDeliveryLogsEntity.getStatisticalDate().format(COMMON_YDM_FORMATTER));
        }
        return welfareDeliveryLogsOutDto;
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
            last.eq(BrazilWelfareDeliveryLogsEntity::getIsClick, false);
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
            clickWelfareReceive(brazilWelfareDeliveryLogsEntity, rate);
        }
    }


}
