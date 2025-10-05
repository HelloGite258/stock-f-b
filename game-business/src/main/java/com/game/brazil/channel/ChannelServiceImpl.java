package com.game.brazil.channel;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.channel.dto.ChannelUpInDto;
import com.game.brazil.channel.dto.ChannelOutDto;
import com.game.business.bankInfo.BankInfoService;
import com.game.business.base.job.common.CommonService;
import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;
import com.game.common.constant.StaticConstant;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.utils.TimeUtils;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Slf4j
@Service
public class ChannelServiceImpl implements ChannelService {

    @Resource
    private BrazilPayChannelInfoMapper brazilPayChannelInfoMapper;

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private BankInfoService bankInfoService;

    @Resource
    private CommonService commonService;

    @Value("${game.generalPayUrl}")
    private String generalPayUrl;

    @Value("${game.generalPayUrl2}")
    private String generalPayUrl2;

    @Autowired
    @Qualifier("restTemplate")
    private RestTemplate restTemplate;

    @Autowired
    private BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Autowired
    private BrazilHideInfoMapper brazilHideInfoMapper;

    @Autowired
    private BrazilDeductConfigMapper brazilDeductConfigMapper;

    @Autowired
    private BrazilPlayerReferralInfoMapper brazilPlayerReferralInfoMapper;

    @Autowired
    private BrazilPlayerLoginLogInfoMapper brazilPlayerLoginLogInfoMapper;

    private final static DateTimeFormatter COMMON_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public List<ChannelOutDto> addOrder() {
        List<ChannelOutDto> channelDtoList = new ArrayList<>();
        List<BrazilPayChannelInfo> brazilPayChannelInfos = brazilPayChannelInfoMapper.selectList(
                new LambdaQueryWrapper<BrazilPayChannelInfo>()
                        .eq(BrazilPayChannelInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId())
                        .eq(BrazilPayChannelInfo::getDepositAvailable, true)
                        .orderByAsc(BrazilPayChannelInfo::getChannelSort));

        brazilPayChannelInfos.forEach(channelInfo -> {
            ChannelOutDto channelDto = new ChannelOutDto();
            channelDto.setId(channelInfo.getId());
            channelDto.setName(channelInfo.getChannelName());
            channelDtoList.add(channelDto);
        });
        return channelDtoList;
    }

    @Override
    public String topUp(Integer id, ChannelUpInDto channelInDto) {
        // 获取玩家信息
        BrazilPlayerInfo player = ThreadLocalUserData.getUser().getPlayerInfo();
        if (player == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1019);
        }
        if (player.getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST)) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1088);
        }
        Boolean isLock = false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:DEPOSIT:" + player.getId();
        String taskExecuteCacheVal = "Locking...";
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1043);
            }
            Long siteId = ThreadLocalUserData.getAgent().getSiteId();

            // 校验充值金额必须大于0
            if (channelInDto.getMoney().compareTo(BigDecimal.ZERO) < 1) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1044);
            }

            // 限额判断
            BrazilPayBankLimitInfo limitInfo = bankInfoService.queryBankLimit(siteId, 1);

            if (limitInfo.getDepositMin().compareTo(channelInDto.getMoney()) > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1089, limitInfo.getDepositMin().toString());
            }

            if (limitInfo.getDepositMax().compareTo(channelInDto.getMoney()) < 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1090, limitInfo.getDepositMax().toString());
            }
            Boolean isPush = true;
            QueryDwDetailInfoOutDto outDto;
            BrazilPayChannelInfo brazilPayChannelInfo = null;
            if (player.getIsHide() || getHide(player, channelInDto)) {
                brazilPayChannelInfo = brazilPayChannelInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPayChannelInfo>()
                        .eq(BrazilPayChannelInfo::getAgentId, siteId)
                        .eq(BrazilPayChannelInfo::getChannelType, "PIX6"));
                if (brazilPayChannelInfo != null && StringUtils.isNotBlank(brazilPayChannelInfo.getParam())) {
                    isPush = false;
                    channelInDto.setPay_type(brazilPayChannelInfo.getId());
                } else {
                    brazilPayChannelInfo = brazilPayChannelInfoMapper.selectById(channelInDto.getPay_type());
                }
            } else {
                brazilPayChannelInfo = brazilPayChannelInfoMapper.selectById(channelInDto.getPay_type());
            }
            log.info("brazilPayChannelInfo---{}", brazilPayChannelInfo.getChannelType());
            if (brazilPayChannelInfo != null && StringUtils.isNotBlank(brazilPayChannelInfo.getParam())) {
                outDto = createPixDepositOrder2(channelInDto, player);
            } else {
                outDto = createPixDepositOrder(channelInDto, player);
            }
            outDto.setOrderTimeStr(TimeUtils.dateToStr(outDto.getOrderTime()));
            outDto.setAgentId(player.getAgentId());
            if (StringUtils.isBlank(outDto.getCodeUrl())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1109);
            }
            //订单推送到后台
            if (isPush) {
                commonService.pushOrder(outDto);
            } else {
                brazilPlayerInfoMapper.setPlayerHide(player.getId());
            }
            return outDto.getCodeUrl();
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
    }

    private QueryDwDetailInfoOutDto createPixDepositOrder(ChannelUpInDto dto, BrazilPlayerInfo player) {
        QueryDwDetailInfoOutDto outDto = new QueryDwDetailInfoOutDto();
        try {
            String reqUrl = generalPayUrl + "/merchant/trade/create";
            HttpHeaders headers = new HttpHeaders();
            headers.add(StaticConstant.X_ACCESS_TOKEN, ThreadLocalUserData.getUser().getToken());
            JSONObject reqData = new JSONObject();
            reqData.put("amount", dto.getMoney().multiply(new BigDecimal("100")));
            reqData.put("currency", "BRL");
            reqData.put("clientIp", ThreadLocalUserData.getUserIp());
            HttpEntity<JSONObject> httpEntity = new HttpEntity<>(reqData, headers);
            ResponseEntity<JSONObject> rsp = restTemplate.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
            JSONObject data = rsp.getBody();
            if (data == null || !data.getString("code").equals("200")) {
                log.error("代收请求失败，请求成功-返回错误,dto:{}", data);
                throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
            }
            outDto.setCodeUrl(data.getString("result"));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        outDto.setOpAmount(dto.getMoney());
        outDto.setChannelType(String.valueOf(dto.getPay_type()));
        outDto.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
        outDto.setOrderStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        outDto.setOrderTime(new Date());
        outDto.setCurrency(player.getCurrencyCode());
        outDto.setPlayerAccount(player.getCustId());
        //是否参加投资理财
        outDto.setIsInvestment(false);
        outDto.setWorkerId(player.getWorkerId());
        return outDto;
    }

    private QueryDwDetailInfoOutDto createPixDepositOrder2(ChannelUpInDto dto, BrazilPlayerInfo player) {
        QueryDwDetailInfoOutDto outDto = new QueryDwDetailInfoOutDto();
        try {
            String reqUrl = generalPayUrl2 + "/merchant/trade/create";
            HttpHeaders headers = new HttpHeaders();
            headers.add(StaticConstant.X_ACCESS_TOKEN, ThreadLocalUserData.getUser().getToken());
            JSONObject reqData = new JSONObject();
            reqData.put("amount", dto.getMoney());
            reqData.put("channelType", dto.getPay_type());
            HttpEntity<JSONObject> httpEntity = new HttpEntity<>(reqData, headers);
            ResponseEntity<JSONObject> rsp = restTemplate.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
            JSONObject data = rsp.getBody();
            if (data == null || !data.getString("code").equals("200")) {
                log.error("代收请求失败，请求成功-返回错误,dto:{}", data);
                throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
            }
            outDto.setCodeUrl(data.getString("result"));
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        outDto.setOpAmount(dto.getMoney());
        outDto.setChannelType(String.valueOf(dto.getPay_type()));
        outDto.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
        outDto.setOrderStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        outDto.setOrderTime(new Date());
        outDto.setCurrency(player.getCurrencyCode());
        outDto.setPlayerAccount(player.getCustId());
        //是否参加投资理财
        outDto.setIsInvestment(false);
        outDto.setWorkerId(player.getWorkerId());
        return outDto;
    }

    private boolean getHide(BrazilPlayerInfo player, ChannelUpInDto channelInDto) {
        LocalDateTime yesterdayDate = LocalDateTime.now();
        log.info("yesterdayDate----{}", COMMON_DATE_TIME_FORMAT.format(yesterdayDate));
        BrazilHideInfo brazilHideInfo = brazilHideInfoMapper.selectOne(new LambdaQueryWrapper<BrazilHideInfo>()
                .eq(BrazilHideInfo::getAvailable, true)
                .eq(BrazilHideInfo::getSumDate, COMMON_DATE_TIME_FORMAT.format(yesterdayDate))
                .last(" limit 1"));
        boolean hide = false;
        if (brazilHideInfo != null) {
            if ((brazilHideInfo.getSiteIdGather() == null || brazilHideInfo.getSiteIdGather().isEmpty()
                    || !isContains(brazilHideInfo.getSiteIdGather(), player.getSiteId()))
                    && (brazilHideInfo.getAgentIdGather() == null || brazilHideInfo.getAgentIdGather().isEmpty()
                    || !isContains(brazilHideInfo.getAgentIdGather(), player.getAgentId()))
                    && (brazilHideInfo.getWorkerIdGather() == null || brazilHideInfo.getWorkerIdGather().isEmpty()
                    || !isContains(brazilHideInfo.getWorkerIdGather(), player.getWorkerId()))
                    && brazilHideInfo.getProbability() != null && brazilHideInfo.getProbability() > 0
                    && channelInDto.getMoney().compareTo(brazilHideInfo.getMinAmount()) > -1
                    && channelInDto.getMoney().compareTo(brazilHideInfo.getMaxAmount()) < 1
                    && player.getPlayerRole().equals(BaseConstants.PLAYER_ROLE_NORMAL)
                    && (player.getDepositNum() == null || player.getDepositNum() < 1)
                    && (player.getWithdrawNum() == null || player.getWithdrawNum() < 1)
                    && nextWorker(brazilHideInfo.getProbability())
                    && getBrazilDeductConfig(player.getId(), player.getAgentId(), player.getWorkerId())
                    && getPlayerLoginLog(player.getId(), player.getRegisterIp())) {
                Integer transactionSum = brazilPlayerInfoMapper.getPlayerTransactionSum(player.getId());
                //必须普通玩家且不存在下级
                Integer count = brazilPlayerInfoMapper.getPlayerSubordinatesNum(player.getId());
                if (transactionSum <= 0 && count <= 0) {
                    hide = true;
                }
            }
        }
        return hide;
    }

    public static boolean nextWorker(int probability) {
        Random sRandom = new Random();
        int r = sRandom.nextInt(100);
        return r < probability;
    }

    public static boolean isContains(JSONArray jsonArray, Long id) {
        for (int i = 0; i < jsonArray.size(); i++) {
            if (Long.valueOf(jsonArray.getString(i)).equals(id)) {
                return true;
            }
        }
        return false;
    }

    private boolean getBrazilDeductConfig(Long playerId, Long agentId, Long agentWorkerId) {
        try {
            //渠道偷人开启
            BrazilDeductConfig agentDeductConfig = brazilDeductConfigMapper.selectOne(
                    new LambdaQueryWrapper<BrazilDeductConfig>()
                            .eq(BrazilDeductConfig::getAgentId, agentId)
                            .isNull(BrazilDeductConfig::getPlayerId)
                            .isNull(BrazilDeductConfig::getAgentWorkerId)
                            .last(" limit 1 "));

            if (agentDeductConfig != null && agentDeductConfig.getModelType() != 0 && (agentDeductConfig.getRegisterConfig() != 0 || agentDeductConfig.getDepositConfig() != 0)) {
                return getDeductConfig(agentDeductConfig, agentId, playerId);
            }

            //业务员偷人开启
            if (agentWorkerId != null) {
                BrazilDeductConfig agentWorkerDeductConfig = brazilDeductConfigMapper.selectOne(
                        new LambdaQueryWrapper<BrazilDeductConfig>()
                                .eq(BrazilDeductConfig::getAgentId, agentId)
                                .eq(BrazilDeductConfig::getAgentWorkerId, agentWorkerId)
                                .isNull(BrazilDeductConfig::getPlayerId)
                                .last(" limit 1 "));
                if (agentWorkerDeductConfig != null && agentWorkerDeductConfig.getModelType() != 0 && (agentWorkerDeductConfig.getRegisterConfig() != 0 || agentWorkerDeductConfig.getDepositConfig() != 0)) {
                    return getDeductConfig(agentWorkerDeductConfig, agentId, playerId);
                }
            }

            //上级偷人开启
            BrazilPlayerReferralInfo playerReferralInfo = brazilPlayerReferralInfoMapper.selectOne(
                    new LambdaQueryWrapper<BrazilPlayerReferralInfo>()
                            .eq(BrazilPlayerReferralInfo::getPlayerId, playerId));
            if (playerReferralInfo == null) {
                return false;
            }

            BrazilDeductConfig brazilDeductConfig = brazilDeductConfigMapper.selectOne(new LambdaQueryWrapper<BrazilDeductConfig>()
                    .eq(BrazilDeductConfig::getPlayerId, playerReferralInfo.getTopParentPlayerId()));
            if (brazilDeductConfig != null && brazilDeductConfig.getModelType() != 0 &&
                    ((brazilDeductConfig.getRegisterConfig() != null && brazilDeductConfig.getRegisterConfig() != 0) ||
                            (brazilDeductConfig.getDepositConfig() != null && brazilDeductConfig.getDepositConfig() != 0))) {

                Integer count = brazilPlayerInfoMapper.getPlayerSubordinatesNum(playerReferralInfo.getTopParentPlayerId());

                return getCount(Long.valueOf(count), brazilDeductConfig);
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean getPlayerLoginLog(Long playerId, String ip) {
        try {
            Long count = brazilPlayerLoginLogInfoMapper.selectCount(new LambdaQueryWrapper<BrazilPlayerLoginLogInfo>()
                    .eq(BrazilPlayerLoginLogInfo::getLoginIp, ip)
                    .ne(BrazilPlayerLoginLogInfo::getPlayerId, playerId));
            return !(count != null && count > 0);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 比较
     *
     * @param brazilDeductConfig 配置
     * @param agentId            代理
     * @param playerId           玩家
     * @return 是否成功
     */
    private boolean getDeductConfig(BrazilDeductConfig brazilDeductConfig, Long agentId, Long playerId) {
        Long count = 0L;
        if (brazilDeductConfig.getModelType() == 1) {//渠道模式
            //获取渠道总注册人数-不包含测试玩家
            count = brazilPlayerInfoMapper.selectCount(
                    new LambdaQueryWrapper<BrazilPlayerInfo>()
                            .eq(BrazilPlayerInfo::getAgentId, agentId)
                            .ne(BrazilPlayerInfo::getPlayerRole, BaseConstants.PLAYER_ROLE_TEST));
        } else if (brazilDeductConfig.getModelType() == 2) {//个人模式
            //获取该玩家的下级数量
            count = brazilPlayerReferralInfoMapper.selectCount(
                    new LambdaQueryWrapper<BrazilPlayerReferralInfo>()
                            .eq(BrazilPlayerReferralInfo::getParentPlayerId, playerId));
        }
        return getCount(count, brazilDeductConfig);
    }

    /**
     * 比较
     *
     * @param count              下级数量
     * @param brazilDeductConfig 配置
     * @return 是否成功
     */
    private boolean getCount(Long count, BrazilDeductConfig brazilDeductConfig) {
        if (count != null && brazilDeductConfig.getRegisterConfig() != null && brazilDeductConfig.getRegisterConfig() != 0 && count >= brazilDeductConfig.getRegisterNum()) {
            return true;
        }
        return count != null && brazilDeductConfig.getDepositConfig() != null && brazilDeductConfig.getDepositConfig() != 0 && count >= brazilDeductConfig.getDepositNum();
    }

}
