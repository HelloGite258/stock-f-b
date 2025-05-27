package com.game.brazil.game;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.config.SystemConfigService;
import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.game.dto.GiftOutDto;
import com.game.brazil.game.dto.UserInviteConfigDto;
import com.game.brazil.game.dto.UserInviteParamConfigDto;
import com.game.business.carouse.mapper.GameCarouseInfoMapper;
import com.game.business.game.brand.GameBrandService;
import com.game.business.referral.ChangePlayerInfoService;
import com.game.business.referral.dto.InviteConfigDto;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.business.welfareDeliveryLogs.mapper.WelfareDeliveryLogsMapper;
import com.game.common.constant.StaticConstant;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.entity.brazil.BrazilWelfareDeliveryLogsEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoSwitchingEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerReferralInfoMapper;
import org.jeecg.modules.system.util.InternalApiUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.*;

@Slf4j
@Service
public class UserGameServiceImpl implements UserGameService {

    @Value("${game.brGameBaseUrl}")
    private String brGameBaseUrl;

    @Resource
    private GameBrandService gameBrandService;

    @Resource
    private GameCarouseInfoMapper gameCarouseInfoMapper;

    @Resource
    private ChangePlayerInfoService changePlayerInfoService;

    @Resource
    private SystemConfigService systemConfigService;

    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplateOfServe") // 表示根据名称来找bean
    private RestTemplate restTemplateOfServe;

    @Resource
    private WelfareDeliveryLogsMapper welfareDeliveryLogsMapper;

    @Resource
    BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;
    @Resource
    RedisUtil redisUtil;

    @Resource
    private BrazilPlayerWalletInfoService playerWalletInfoService;
    private DataSourceAutoConfiguration dataSourceAutoConfiguration;


    @Override
    public List<GameInfoDto> getGameSlotList() {
        //获取列表
        return gameBrandService.getBrBrandList();
    }

    @Override
    public List<GameInfoDto> getGameTypeList(String playType) {
        if (playType.equals("Slots")) {
            return getGameSlotList();
        } else {
            return gameBrandService.getBrBrandList(playType);
        }
    }

    @Override
    public List<GiftOutDto> getGift() {
        List<GiftOutDto> list = new ArrayList<>();
        List<BrazilGameCarouseInfo> bannerChartConfigs = gameCarouseInfoMapper.selectList(new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                .eq(BrazilGameCarouseInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId())
                .eq(BrazilGameCarouseInfo::getAvailable, true)
                .orderByAsc(BrazilGameCarouseInfo::getSort));
        if (bannerChartConfigs != null && !bannerChartConfigs.isEmpty()) {
            for (BrazilGameCarouseInfo bar : bannerChartConfigs) {
                GiftOutDto gift = new GiftOutDto();
                gift.setId(Long.valueOf(bar.getActivityType()));
                gift.setImage(bar.getImgUrl());
                gift.setTitle(bar.getActivityName());
                gift.setUrl(bar.getDescription());
                gift.setWeigh(bar.getSort());
                list.add(gift);
            }
        }
        return list;
    }

    @Override
    public String gameUrl(GameInfoDto gameInfoDto) throws UnknownHostException {
        //禁止游戏判断
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        if (player.getPlayerInfo().getGameStatus()) {
            throw new ServiceException("You have been banned from the game!");
        }
        GameInfoSwitchingEntity gameInfoSwitchingEntity = gameBrandService.queryGameSwitchingInfo(gameInfoDto.getGame_code(),
                gameInfoDto.getId());
        if (gameInfoSwitchingEntity != null) {
            gameInfoDto.setGame_code(gameInfoSwitchingEntity.getGameId());
        }
        return getGameUrl(gameInfoDto);
    }

    @Override
    public UserInviteConfigDto getInvite() {
        UserInviteConfigDto userInviteConfigDto = new UserInviteConfigDto();
        //获取下级达标配置
        JSONObject agentConfig = systemConfigService.getSystemConfig(ThreadLocalUserData.getAgent().getSiteId(), "agentConfig");
        BigDecimal needDeposit = agentConfig.getBigDecimal("agent_activation_deposit_amount");
        BigDecimal needBet = agentConfig.getBigDecimal("agent_effective_turnover");

        userInviteConfigDto.setDepositSum(needDeposit);
        userInviteConfigDto.setTotalSum(needBet);
        //获取活动配置
        BrazilGameCarouseInfo info = gameCarouseInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                        .eq(BrazilGameCarouseInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId())
                        .eq(BrazilGameCarouseInfo::getActivityType, BaseConstants.CAROUSE_TYPE_INVITE)
                        .eq(BrazilGameCarouseInfo::getAvailable, true)
                        .last(" limit 1 ")
        );
        if (info != null&& org.apache.commons.lang3.StringUtils.isNotBlank(info.getParams())) {
            userInviteConfigDto.setId(info.getId());
            List<JSONObject> parmList = JSONObject.parseArray(info.getParams()).toJavaList(JSONObject.class);
            if (parmList != null && parmList.size() > 0) {
                JSONObject paramDto = parmList.get(0).getJSONObject("paramList");
                JSONArray paramList = paramDto.getJSONArray("player");//默认获取玩家的
                List<JSONObject> list = paramList.toJavaList(JSONObject.class);
                List<BrazilWelfareDeliveryLogsEntity> invites = new ArrayList<>();
                Integer fCount = 0;
                try {
                    //获取玩家
                    PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
                    //查询达标玩家数量
                    fCount = brazilPlayerReferralInfoMapper.queryBaoxiangFinishChildCount(needDeposit, needBet, playerRedisEntity.getPlayerId());

                    //查询已领取的数量
                    invites = welfareDeliveryLogsMapper.queryInviteWelfareList(
                            playerRedisEntity.getPlayerId(),
                            BaseConstants.CAROUSE_TYPE_INVITE
                    );
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
                for (JSONObject jsonObject : list) {
                    UserInviteParamConfigDto userInviteParamConfigDto = new UserInviteParamConfigDto();
                    userInviteParamConfigDto.setId(jsonObject.getInteger("inviteNum"));
                    //0 未开 1 可以开 2 已经开了
                    Integer status = 0;
                    if (fCount >= jsonObject.getInteger("inviteNum")) {
                        status = 1;
                        //判断是否领取过
                        for (BrazilWelfareDeliveryLogsEntity invite : invites) {
                            if (invite.getRewardLevel() == jsonObject.getInteger("inviteNum")) {
                                status = 2;
                                break;
                            }
                        }
                    }
                    userInviteParamConfigDto.setOpen(status);
                    userInviteParamConfigDto.setPrize(jsonObject.getBigDecimal("rewardMoney"));
                    userInviteParamConfigDto.setNum(jsonObject.getInteger("inviteNum"));
                    userInviteConfigDto.getData().add(userInviteParamConfigDto);
                }
            }

        }
        return userInviteConfigDto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void getInvite(Integer inviteNum, HttpServletRequest request) {
        //获取玩家
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        Boolean isLock = false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:getBoxiangReward:" + playerRedisEntity.getPlayerId();
        String taskExecuteCacheVal = "Locking...";
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1043);
            }
            UserInviteConfigDto dto = getInvite();
            for (UserInviteParamConfigDto datum : dto.getData()) {
                if (inviteNum == datum.getId()) {
                    if (datum.getOpen() == 1) {//领取奖励
                        //设置订单id
                        String txid = MD5Util.MD5Encode(playerRedisEntity.getPlayerId() + "getbaoxiangreward" + new Date().getTime(), "utf8");
                        //发送对应奖励
                        OpPlayerBalanceInDto opPlayerBalanceInDto = new OpPlayerBalanceInDto();
                        opPlayerBalanceInDto.setTransactionId(txid);
                        opPlayerBalanceInDto.setPlayerId(playerRedisEntity.getPlayerId());
                        opPlayerBalanceInDto.setAgentId(playerRedisEntity.getAgentId());
                        opPlayerBalanceInDto.setOpAmount(datum.getPrize());
                        opPlayerBalanceInDto.setOperateType(BaseConstants.WALLET_LOG_INVITE_NUM_REWARD);
                        opPlayerBalanceInDto.setOperateSource("邀请宝箱");
                        opPlayerBalanceInDto.setCarouseId(dto.getId());
                        opPlayerBalanceInDto.setCarouseType(BaseConstants.CAROUSE_TYPE_INVITE);
                        opPlayerBalanceInDto.setRewardLevel(datum.getNum());
                        opPlayerBalanceInDto.setClickIp(ThreadLocalUserData.getUserIp());
                        playerWalletInfoService.opPlayerBalance(opPlayerBalanceInDto);
                    }
                }
            }
        } catch (ServiceBaseException e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException("Unknow error!");
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException("Unknow error!");
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }

    }

    @Override
    public JSONArray getGiftParams(Integer id) {
        BrazilGameCarouseInfo data=gameCarouseInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilGameCarouseInfo>()
                        .eq(BrazilGameCarouseInfo::getAgentId,ThreadLocalUserData.getAgent().getSiteId())
                        .eq(BrazilGameCarouseInfo::getActivityType,id)
                        .eq(BrazilGameCarouseInfo::getAvailable,true)
                        .last("limit 1")
        );
        if(data!=null&& org.apache.commons.lang3.StringUtils.isNotBlank(data.getParams())){
            return JSONArray.parseArray(data.getParams());
        }
        return null;
    }

    private String getGameUrl(GameInfoDto dto) throws UnknownHostException {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        JSONObject reqDto = new JSONObject();
        reqDto.put("gameId", dto.getGame_code());
        if (!ThreadLocalUserData.getUserIp().equals("0:0:0:0:0:0:0:1")) {
            reqDto.put("ip", ThreadLocalUserData.getUserIp());
        } else {
            reqDto.put("ip", InetAddress.getLocalHost().getHostAddress());
        }
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(InternalApiUtil.getParam(reqDto), httpHeaders);
        ResponseEntity<JSONObject> response = restTemplateOfServe.postForEntity(brGameBaseUrl + "/br/getGameLink", entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        if (StringUtils.isEmpty(result.getString("result"))) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1108);
        }
        return result.getString("result");
    }

}
