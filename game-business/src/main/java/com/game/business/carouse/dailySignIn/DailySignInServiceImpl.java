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
import com.game.err.ServiceBaseException;
import com.game.utils.RedisUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.jeecg.modules.brazil.carouse.dto.rewardParam.signIn.SignInParamDto;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static com.game.enums.ServiceErrorCode.*;

@Service
public class DailySignInServiceImpl implements DailySignInService {

    @Resource
    WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Resource
    GameCarouseInfoService gameCarouseInfoService;

    @Resource
    BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Resource
    WelfareDeliveryLogsService welfareDeliveryLogsService;

    @Resource
    PlayerService playerService;

    @Resource
    RedisUtil redisUtil;

    private final static String PLAYER_SIGN_IN_IP_KEY = "PLAYER_SIGN_IN_IP_KEY:";
    DateTimeFormatter fmt_day_time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public DailySignInOutDto getMySignInToday() {
        DailySignInOutDto dto = new DailySignInOutDto();
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        // 获取奖励项目
        List<SignInParamDto> paramList = getSignInReward();
        // 代码方法可以放到登录判断
        // 判断今日签是否到过，进行判断昨日签到状态，验证是否重置签到天数
        if (user.getPlayerInfo().getSignInDate() == null || !user.getPlayerInfo().getSignInDate().isAfter(LocalDate.now().atStartOfDay())) {
            // 判断昨天是否签到过
            if (user.getPlayerInfo().getSignInDate() == null || user.getPlayerInfo().getSignInDate().isBefore(LocalDate.now().minusDays(1).atStartOfDay())) {
                if (user.getPlayerInfo().getSignInDay() != 0) {
                    user.getPlayerInfo().setSignInDay(0);
                    // 更新玩家天数为零
                    brazilPlayerInfoMapper.update(null, new LambdaUpdateWrapper<BrazilPlayerInfo>()
                            .eq(BrazilPlayerInfo::getId, user.getPlayerId()).set(BrazilPlayerInfo::getSignInDay, 0));
                }
            } else {
                paramList.sort(Comparator.comparing(SignInParamDto::getSignInDay));
                if (!paramList.isEmpty()) {
                    // 获取配置的最高天数
                    SignInParamDto signInParamDto = paramList.get(paramList.size() - 1);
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
            int signInDay = user.getPlayerInfo().getSignInDay() + 1;
            paramList.sort(Comparator.comparing(SignInParamDto::getSignInDay));
            SignInParamDto signInReward;
            // 获取当前奖励
            for (SignInParamDto inReward : paramList) {
                if (signInDay == inReward.getSignInDay()) {
                    signInReward = inReward;
                    dto.setBetAmountLimit(signInReward.getBetAmountLimit());
                    dto.setRewardMoney(signInReward.getRewardMoney());
                    return dto;
                }
            }
            return dto;
        }
        // 判断今天的奖励是否领取
        BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity = welfareDeliveryLogsMapper.selectOne(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                .eq(BrazilWelfareDeliveryLogsEntity::getStatisticalDate, LocalDate.now())
                .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, WelfareConstants.WELFARE_TYPE_CHECK_IN_REWARDS)
                .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, user.getPlayerId()));
        WelfareDeliveryLogsOutDto welfareDeliveryLogsOutDto = new WelfareDeliveryLogsOutDto();
        if (brazilWelfareDeliveryLogsEntity == null) {
            return dto;
        }
        welfareDeliveryLogsOutDto.setId(brazilWelfareDeliveryLogsEntity.getId());
        welfareDeliveryLogsOutDto.setOperateAmount(brazilWelfareDeliveryLogsEntity.getOperateAmount());
        welfareDeliveryLogsOutDto.setStatus(brazilWelfareDeliveryLogsEntity.getStatus());
        welfareDeliveryLogsOutDto.setTxid(brazilWelfareDeliveryLogsEntity.getTxid());
        welfareDeliveryLogsOutDto.setClickTime(brazilWelfareDeliveryLogsEntity.getClickTime());
        dto.setRewardEntity(welfareDeliveryLogsOutDto);
        return dto;
    }

    @Override
    public List<SignInParamDto> getSignInReward() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        for (GameCarouseInfoOutDto carouseInfoOutDto : gameCarouseInfoService.gameCarouseInfoList(agentInfo.getId())) {
            if (carouseInfoOutDto.getActivityType().equals(BaseConstants.CAROUSE_TYPE_SIGN)) {
                return JSONObject.parseArray(carouseInfoOutDto.getParams(), SignInParamDto.class);
            }
        }
        return new ArrayList<>();
    }

    @Override
    @Transactional
    public WelfareDeliveryLogsOutDto getMySignInReward() {
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        QueryPlayerPageListOutDto playerInfo = user.getPlayerInfo();
        AgentInfo agent = ThreadLocalUserData.getAgent();
        DailySignInOutDto mySignInToday = getMySignInToday();
        if (mySignInToday.isSign()) {
            throw new ServiceBaseException(ERROR1031);
        }
        String SIGN_IN_IP_KEY = PLAYER_SIGN_IN_IP_KEY + ThreadLocalUserData.getUserIp();
        // 判断玩家签到操作ip是否重复
        if (redisUtil.hasKey(SIGN_IN_IP_KEY)) {
            throw new ServiceBaseException(ERROR1078);
        }
        // 获取奖励项目
        List<SignInParamDto> paramList = getSignInReward();
        // 当前天
        int signInDay = playerInfo.getSignInDay() + 1;
        paramList.sort(Comparator.comparing(SignInParamDto::getSignInDay));
        SignInParamDto signInReward = null;
        // 获取当前奖励
        for (SignInParamDto inReward : paramList) {
            if (signInDay == inReward.getSignInDay()) {
                signInReward = inReward;
                break;
            }
        }
        WelfareDeliveryLogsOutDto welfareDeliveryLogsOutDto = null;
        // 正好等于的时候 下发奖励
        if (signInReward != null && signInReward.getSignInDay().equals(signInDay)) {
            // 判断条件  获取活动进行判断 金额
            CoinPlayerComputeDto playerValidBetDataToDay = playerService.getPlayerValidBetDataToDay();
            if (playerValidBetDataToDay.getSum().compareTo(signInReward.getBetAmountLimit()) <= 0) {
                throw new ServiceBaseException(ERROR1072);
            }
            BrazilWelfareDeliveryLogsEntity welfareDeliveryLogsEntity = new BrazilWelfareDeliveryLogsEntity();
            welfareDeliveryLogsEntity.setPlayerId(user.getPlayerId());
            welfareDeliveryLogsEntity.setAgentId(agent.getId());
            welfareDeliveryLogsEntity.setStatus(0);
            welfareDeliveryLogsEntity.setWelfareType(WelfareConstants.WELFARE_TYPE_CHECK_IN_REWARDS);
            welfareDeliveryLogsEntity.setStatisticalDate(LocalDate.now());
            welfareDeliveryLogsEntity.setStatisticalTime(LocalDateTime.now());
            welfareDeliveryLogsEntity.setOperateAmount(signInReward.getRewardMoney());
//            welfareDeliveryLogsEntity.setWelfareId(signInRewardParamDto.getId());
            // 下发奖励
            welfareDeliveryLogsMapper.insert(welfareDeliveryLogsEntity);
            // 领取掉下发奖励
            welfareDeliveryLogsOutDto = welfareDeliveryLogsService.clickWelfareReceive(welfareDeliveryLogsEntity, signInReward.getBetAmountLimit());
        }
        // 奖励为空也可以进行签到 根据后续业务调整
        // 使用缓存进行签到存储
        LocalDateTime end = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        long todayEndSeconds = Duration.between(LocalDateTime.now(), end).getSeconds();
        // 使用缓存进行签到IP存储
        redisUtil.set(SIGN_IN_IP_KEY, LocalDateTime.now().format(fmt_day_time), todayEndSeconds);
        // 进行签到 + 1
        playerInfo.setSignInDay(signInDay);
        playerInfo.setSignInDate(LocalDateTime.now());
        brazilPlayerInfoMapper.updateById(playerInfo);
        return welfareDeliveryLogsOutDto;
    }
}
