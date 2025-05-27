package com.game.brazil.channel;

import com.YLZ.game.constants.BaseConstants;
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
import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPayChannelInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPayChannelInfoMapper;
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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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

    @Resource
    @Qualifier("restTemplateOfServe")
    private RestTemplate restTemplateOfServe;

    @Override
    public List<ChannelOutDto> addOrder() {
        List<ChannelOutDto> channelDtoList = new ArrayList<>();
        List<BrazilPayChannelInfo> brazilPayChannelInfos = brazilPayChannelInfoMapper.selectList(
                new LambdaQueryWrapper<BrazilPayChannelInfo>().eq(BrazilPayChannelInfo::getAgentId, ThreadLocalUserData.getAgent().getSiteId()).eq(BrazilPayChannelInfo::getDepositAvailable, true)
        );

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

            QueryDwDetailInfoOutDto outDto = createPixDepositOrder(channelInDto, player);
            outDto.setOrderTimeStr(TimeUtils.dateToStr(outDto.getOrderTime()));
            outDto.setAgentId(player.getAgentId());
            if (StringUtils.isBlank(outDto.getCodeUrl())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1109);
            }
            //订单推送到后台
            commonService.pushOrder(outDto);
            return outDto.getCodeUrl();
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
    }

    @Override
    public String topUp2(Integer id, ChannelUpInDto channelInDto) {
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

            QueryDwDetailInfoOutDto outDto = createPixDepositOrder2(channelInDto, player);
            outDto.setOrderTimeStr(TimeUtils.dateToStr(outDto.getOrderTime()));
            outDto.setAgentId(player.getAgentId());
            if (StringUtils.isBlank(outDto.getCodeUrl())) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1109);
            }
            //订单推送到后台
            commonService.pushOrder(outDto);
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
            ResponseEntity<JSONObject> rsp = restTemplateOfServe.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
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
            reqData.put("amount", dto.getMoney().multiply(new BigDecimal("100")));
            reqData.put("channelType", dto.getPay_type());
            HttpEntity<JSONObject> httpEntity = new HttpEntity<>(reqData, headers);
            ResponseEntity<JSONObject> rsp = restTemplateOfServe.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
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

}
