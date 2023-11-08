package com.game.business.carouse.dailySignIn;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.carouse.GameCarouseInfoService;
import com.game.business.carouse.dailySignIn.dto.SignInRewardParamDto;
import com.game.business.carouse.dto.out.GameCarouseInfoOutDto;
import com.game.business.coinLog.dto.CoinPlayerComputeDto;
import com.game.business.player.PlayerService;
import com.game.business.welfareDeliveryLogs.WelfareDeliveryLogsService;
import com.game.business.welfareDeliveryLogs.dto.WelfareDeliveryLogsOutDto;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceBaseException;
import com.game.utils.RedisUtil;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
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

    private final static String PLAYER_SIGN_IN_KEY = "PLAYER_SIGN_IN_KEY:";
    private final static String PLAYER_SIGN_IN_IP_KEY = "PLAYER_SIGN_IN_IP_KEY:";
    DateTimeFormatter fmt_day_time = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public WelfareDeliveryLogsOutDto getMySignInToday() {
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        BrazilWelfareDeliveryLogsEntity brazilWelfareDeliveryLogsEntity = welfareDeliveryLogsMapper.selectOne(new LambdaQueryWrapper<BrazilWelfareDeliveryLogsEntity>()
                .eq(BrazilWelfareDeliveryLogsEntity::getStatisticalDate, LocalDate.now())
                .eq(BrazilWelfareDeliveryLogsEntity::getWelfareType, WelfareConstants.WELFARE_TYPE_CHECK_IN_REWARDS)
                .eq(BrazilWelfareDeliveryLogsEntity::getPlayerId, user.getPlayerId()));
        WelfareDeliveryLogsOutDto welfareDeliveryLogsOutDto = null;
        if (brazilWelfareDeliveryLogsEntity != null) {
            welfareDeliveryLogsOutDto = new WelfareDeliveryLogsOutDto();
            welfareDeliveryLogsOutDto.setId(brazilWelfareDeliveryLogsEntity.getId());
            welfareDeliveryLogsOutDto.setStatus(brazilWelfareDeliveryLogsEntity.getIsClick() ? 1 : 0);
            welfareDeliveryLogsOutDto.setTxid(brazilWelfareDeliveryLogsEntity.getTxid());
            welfareDeliveryLogsOutDto.setClickTime(brazilWelfareDeliveryLogsEntity.getClickTime());
        } else if (redisUtil.hasKey(PLAYER_SIGN_IN_KEY + ThreadLocalUserData.getAgent().getId() + ":" + user.getPlayerId())) {
            welfareDeliveryLogsOutDto = new WelfareDeliveryLogsOutDto();
        }
        return welfareDeliveryLogsOutDto;
    }

    @Override
    public GameCarouseInfoOutDto getSignInReward() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        GameCarouseInfoOutDto gameCarouseInfoOutDto = new GameCarouseInfoOutDto();
        for (GameCarouseInfoOutDto carouseInfoOutDto : gameCarouseInfoService.gameCarouseInfoList(agentInfo.getId())) {
            if (carouseInfoOutDto.getActivityType().equals(BaseConstants.CAROUSE_TYPE_SIGN)) {
                gameCarouseInfoOutDto = carouseInfoOutDto;
                break;
            }
        }
        return gameCarouseInfoOutDto;
    }

    @Override
    @Transactional
    public WelfareDeliveryLogsOutDto getMySignInReward() {
        String SIGN_IN_IP_KEY = PLAYER_SIGN_IN_IP_KEY + ThreadLocalUserData.getUserIp();
        if (redisUtil.hasKey(SIGN_IN_IP_KEY)) {
            throw new ServiceBaseException(ERROR1078);
        }
        PlayerRedisEntity user = ThreadLocalUserData.getUser();
        QueryPlayerPageListOutDto playerInfo = user.getPlayerInfo();
        AgentInfo agent = ThreadLocalUserData.getAgent();
        WelfareDeliveryLogsOutDto welfareDeliveryLogsOutDto = getMySignInToday();
        if (welfareDeliveryLogsOutDto != null) {
            throw new ServiceBaseException(ERROR1031);
        }
        // 获取活动进行判断 金额
        GameCarouseInfoOutDto signInRewardCarouse = getSignInReward();
        if (signInRewardCarouse == null) {
            throw new ServiceBaseException(ERROR1076);
        }
        List<SignInRewardParamDto> paramDtoList = JSONObject.parseArray(signInRewardCarouse.getParams()).toJavaList(SignInRewardParamDto.class);
        SignInRewardParamDto signInRewardParamDto = paramDtoList.get(0);
        // 判断条件
        CoinPlayerComputeDto playerValidBetDataToDay = playerService.getPlayerValidBetDataToDay();
        if (playerValidBetDataToDay.getCount() < signInRewardParamDto.getBetNum()) {
            throw new ServiceBaseException(ERROR1072);
        }
        // 当前天
        int signInDay = playerInfo.getSignInDay() + 1;
        // 无论如何都能签到
        playerInfo.setSignInDay(signInDay);
        brazilPlayerInfoMapper.updateById(playerInfo);
        // 获取奖励项目
        List<SignInRewardParamDto.SignInReward> paramList = signInRewardParamDto.getParamList();
        paramList.sort(Comparator.comparing(SignInRewardParamDto.SignInReward::getSignInDay));
        SignInRewardParamDto.SignInReward signInReward = null;
        // 获取当前区间
        for (SignInRewardParamDto.SignInReward inReward : paramList) {
            if (signInDay >= inReward.getSignInDay()) {
                signInReward = inReward;
                break;
            }
        }
        // 正好等于的时候 下发奖励
        if (signInReward != null && signInReward.getSignInDay().equals(playerInfo.getSignInDay())) {
            BrazilWelfareDeliveryLogsEntity welfareDeliveryLogsEntity = new BrazilWelfareDeliveryLogsEntity();
            welfareDeliveryLogsEntity.setPlayerId(user.getPlayerId());
            welfareDeliveryLogsEntity.setAgentId(agent.getId());
            welfareDeliveryLogsEntity.setIsClick(false);
            welfareDeliveryLogsEntity.setWelfareType(WelfareConstants.WELFARE_TYPE_CHECK_IN_REWARDS);
            welfareDeliveryLogsEntity.setStatisticalDate(LocalDate.now());
            welfareDeliveryLogsEntity.setStatisticalTime(LocalDateTime.now());
            welfareDeliveryLogsEntity.setOperateAmount(signInReward.getRewardMoney());
            welfareDeliveryLogsEntity.setWelfareId(signInRewardCarouse.getId());
            // 下发奖励
            welfareDeliveryLogsMapper.insert(welfareDeliveryLogsEntity);
            // 领取掉下发奖励
            welfareDeliveryLogsOutDto = welfareDeliveryLogsService.clickWelfareReceive(welfareDeliveryLogsEntity, signInReward.getBetAmountLimit());
        }
        // 使用缓存进行签到存储
        LocalDateTime end = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        String key = PLAYER_SIGN_IN_KEY + ThreadLocalUserData.getAgent().getId() + ":" + user.getPlayerId();
        long todayEndSeconds = Duration.between(LocalDateTime.now(), end).getSeconds();
        redisUtil.set(key, LocalDateTime.now().format(fmt_day_time), todayEndSeconds);
        // 使用缓存进行签到存储
        redisUtil.set(SIGN_IN_IP_KEY, LocalDateTime.now().format(fmt_day_time), todayEndSeconds);
        return welfareDeliveryLogsOutDto;
    }
}
