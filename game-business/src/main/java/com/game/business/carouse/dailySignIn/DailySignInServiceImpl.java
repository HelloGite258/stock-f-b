package com.game.business.carouse.dailySignIn;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.game.business.carouse.GameCarouseInfoService;
import com.game.business.carouse.dailySignIn.dto.DailySignInOutDto;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.coinLog.dto.CoinPlayerComputeDto;
import com.game.business.player.PlayerService;
import com.game.business.welfareDeliveryLogs.WelfareDeliveryLogsService;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.RedisUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.log4j.Log4j2;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.signIn.SignInParamConfigDto;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.signIn.SignInParamDto;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilGameCarouseInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Objects;

import static com.game.enums.ServiceErrorCode.*;

@Service
@Log4j2
public class DailySignInServiceImpl implements DailySignInService {

    private final static String PLAYER_SIGN_IN_IP_KEY = "PLAYER_SIGN_IN_IP_KEY:";
    DateTimeFormatter fmt_day_time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private @Resource WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;
    private @Resource GameCarouseInfoService gameCarouseInfoService;
    private @Resource BrazilPlayerInfoMapper brazilPlayerInfoMapper;
    private @Resource WelfareDeliveryLogsService welfareDeliveryLogsService;
    private @Resource PlayerService playerService;
    private @Resource RedisUtil redisUtil;

    @Override
    public DailySignInOutDto getSignInReward() {
        DailySignInOutDto dto = new DailySignInOutDto();
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        for (GameCarouseInfoOutDto carouseInfoOutDto : gameCarouseInfoService.gameCarouseInfoList(agentInfo.getId())) {
            if (carouseInfoOutDto.getActivityType().equals(BaseConstants.CAROUSE_TYPE_SIGN)) {
                dto.setDescription(carouseInfoOutDto.getDescription());
                try {
                    SignInParamConfigDto signInParamConfigDto = JSONObject.parseArray(carouseInfoOutDto.getParams(), SignInParamConfigDto.class).get(0);
                    dto.setBetAmount(signInParamConfigDto.getBetAmount());
                    dto.setDepositAmount(signInParamConfigDto.getDepositAmount());
                    dto.setSignInParam(signInParamConfigDto.getParamDtoList());
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            }
        }
        dto.getSignInParam().sort(Comparator.comparing(SignInParamDto::getSignInDay));
        try {
            PlayerRedisEntity user = ThreadLocalUserData.getUser();
            CoinPlayerComputeDto playerValidBetDataToDay = playerService.getPlayerValidBetDataToDay();
            dto.setBetToday(playerValidBetDataToDay.getSum());
            dto.setDepositToday(playerValidBetDataToDay.getDepositAmount());

            if (user.getPlayerInfo().getSignInDate() == null) {
                dto.setIsSignIn(false);
                return dto;
            } else if (user.getPlayerInfo().getSignInDate().isAfter(LocalDate.now().atStartOfDay())) {
                dto.setIsSignIn(true);
            } else {
                // 判断玩家的上次签到时间是否超过一天
                if (user.getPlayerInfo().getSignInDate().isBefore(LocalDate.now().minusDays(1).atStartOfDay())) {
                    // 更新玩家天数 0
                    brazilPlayerInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerInfo>()
                            .eq(BrazilPlayerInfo::getId, user.getPlayerId()).set(BrazilPlayerInfo::getSignInDate, LocalDateTime.now())
                            .set(BrazilPlayerInfo::getSignInDay, 0));
                    user.getPlayerInfo().setSignInDay(0);
                } else {
                    if (!dto.getSignInParam().isEmpty()) {
                        // 获取配置的最高天数
                        SignInParamDto signInParamDto = dto.getSignInParam().get(dto.getSignInParam().size() - 1);
                        // 如果当前天数大于等于最高天数则重置为零
                        if (user.getPlayerInfo().getSignInDay() >= signInParamDto.getSignInDay()) {
                            if (user.getPlayerInfo().getSignInDay() != 0) {
                                user.getPlayerInfo().setSignInDay(0);
                                // 更新玩家天数为零
                                brazilPlayerInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerInfo>()
                                        .eq(BrazilPlayerInfo::getId, user.getPlayerId()).set(BrazilPlayerInfo::getSignInDay, 0));
                            }
                        }
                    }
                }
                dto.setIsSignIn(false);
            }
            dto.setSignInDay(user.getPlayerInfo().getSignInDay());
            dto.setSignInDate(user.getPlayerInfo().getSignInDate());
            dto.setClaimRewards(welfareDeliveryLogsMapper.selectCount(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                    .eq(BrazilWelfareDeliveryLogsEntity::getAgentId, ThreadLocalUserData.getAgent().getId())
                    .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, WelfareConstants.WELFARE_TYPE_CHECK_IN_REWARDS)
                    .eq(BrazilWelfareDeliveryLogsEntity::getStatisticalDate, user.getPlayerInfo().getSignInDate().toLocalDate())
                    .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, user.getPlayerId())) > 0);
        }catch (ServiceBaseException e){
            if(!e.getErrorId().equals(ERROR4013.errorCode)){
                throw new ServiceBaseException(e.getErrorId(),e.getMessage());
            }
        }
        catch (Exception e){
            throw new ServiceBaseException(ERROR500);
        }
        return dto;
    }

    @Override
    public void clickSignIn() {
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        if (user.getPlayerInfo().getSignInDate() != null && user.getPlayerInfo().getSignInDate().isAfter(LocalDateTime.now().toLocalDate().atStartOfDay())) {
            throw new ServiceBaseException(ERROR1093);
        }
        DailySignInOutDto signInReward = getSignInReward();
        // 判断是否达标
        if (signInReward.getBetAmount().compareTo(signInReward.getBetToday()) > 0
                || signInReward.getDepositAmount().compareTo(signInReward.getDepositToday()) > 0) {
            throw new ServiceBaseException(ERROR1072);
        }
        // 更新玩家天数
        brazilPlayerInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerInfo>()
                .eq(BrazilPlayerInfo::getId, user.getPlayerId())
                .set(BrazilPlayerInfo::getSignInDate, LocalDateTime.now())
                .set(BrazilPlayerInfo::getSignInDay, user.getPlayerInfo().getSignInDay() + 1));
    }

    @Override
    @Transactional
    public WelfareDeliveryLogsOutDto getMySignInReward() {
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        QueryPlayerPageListOutDto playerInfo = user.getPlayerInfo();
        AgentInfo agent = ThreadLocalUserData.getAgent();
        // 获取奖励项目
        DailySignInOutDto signInReward = getSignInReward();
        // 判断是否已经签到
        if (!signInReward.getIsSignIn()) {
            throw new ServiceBaseException(ERROR1095);
        }
        // 判断是否已经签到
        if (signInReward.getClaimRewards()) {
            throw new ServiceBaseException(ERROR1031);
        }
        String SIGN_IN_IP_KEY = PLAYER_SIGN_IN_IP_KEY + ThreadLocalUserData.getUserIp();
        // 判断玩家签到操作ip是否重复
        if (redisUtil.hasKey(SIGN_IN_IP_KEY)) {
            throw new ServiceBaseException(ERROR1078);
        }
        // 当前天
        signInReward.getSignInParam().sort(Comparator.comparing(SignInParamDto::getSignInDay));
        // 获取当前奖励
        for (SignInParamDto inReward : signInReward.getSignInParam()) {
            if (Objects.equals(playerInfo.getSignInDay(), inReward.getSignInDay())) {
                BrazilWelfareDeliveryLogsEntity welfareDeliveryLogsEntity = new BrazilWelfareDeliveryLogsEntity();
                welfareDeliveryLogsEntity.setPlayerId(user.getPlayerId());
                welfareDeliveryLogsEntity.setAgentId(agent.getId());
                welfareDeliveryLogsEntity.setStatus(0);
                welfareDeliveryLogsEntity.setWelfareType(WelfareConstants.WELFARE_TYPE_CHECK_IN_REWARDS);
                welfareDeliveryLogsEntity.setStatisticalDate(LocalDate.now());
                welfareDeliveryLogsEntity.setStatisticalTime(LocalDateTime.now());
                welfareDeliveryLogsEntity.setOperateAmount(inReward.getRewardMoney());
//            welfareDeliveryLogsEntity.setWelfareId(signInRewardParamDto.getId());
                // 下发奖励
                welfareDeliveryLogsMapper.insert(welfareDeliveryLogsEntity);
                // 领取掉下发奖励
                WelfareDeliveryLogsOutDto welfareDeliveryLogsOutDto = welfareDeliveryLogsService.clickWelfareReceive(welfareDeliveryLogsEntity, inReward.getBetAmountLimit());
                // 使用缓存进行签到存储
                LocalDateTime end = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
                long todayEndSeconds = Duration.between(LocalDateTime.now(), end).getSeconds();
                // 使用缓存进行签到IP存储
                redisUtil.set(SIGN_IN_IP_KEY, LocalDateTime.now().format(fmt_day_time), todayEndSeconds);
                return welfareDeliveryLogsOutDto;
            }
        }
        return null;
    }
}
