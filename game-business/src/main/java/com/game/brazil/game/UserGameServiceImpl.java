package com.game.brazil.game;


import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.game.brazil.game.dto.*;
import com.game.brazil.take.dto.OrderHistoryInDto;
import com.game.brazil.take.dto.OrderHistoryOutDto;
import com.game.common.constant.StaticConstant;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.StringUtils;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.util.InternalApiUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
public class UserGameServiceImpl implements UserGameService {

    @Value("${game.brGameBaseUrl}")
    private String brGameBaseUrl;

    @Value("${game.brGameBaseUrl2}")
    private String brGameBaseUrl2;

    @Value("${game.brGameBaseUrl3}")
    private String brGameBaseUrl3;

    @Autowired
    @Qualifier("restTemplate")
    private RestTemplate restTemplate;

    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplateOfServe") // 表示根据名称来找bean
    private RestTemplate restTemplateOfServe;

    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;


    @Override
    public OrderHistoryOutDto getWithdrawalOrder() {
        OrderHistoryOutDto orderHistoryOutDto = new OrderHistoryOutDto();
        BrazilTranscationLogInfo brazilTranscationLogInfo = brazilTranscationLogInfoMapper.selectOne(new LambdaQueryWrapper<BrazilTranscationLogInfo>()
                .eq(BrazilTranscationLogInfo::getPlayerId, ThreadLocalUserData.getUser().getPlayerId())
                .eq(BrazilTranscationLogInfo::getOrderType, 2)
                .eq(BrazilTranscationLogInfo::getOperateStatus, 0)
                .orderByDesc(BrazilTranscationLogInfo::getOperateTime)
                .last(" limit 1"));
        if (brazilTranscationLogInfo != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if (brazilTranscationLogInfo.getOperateTime() != null) {
                orderHistoryOutDto.setCreate_time(dateFormat.format(brazilTranscationLogInfo.getOperateTime()));
            }
            orderHistoryOutDto.setId(brazilTranscationLogInfo.getId());
            orderHistoryOutDto.setAdd_order(brazilTranscationLogInfo.getTransactionId());
            orderHistoryOutDto.setTake_order(brazilTranscationLogInfo.getThirdTransactionId());
            orderHistoryOutDto.setMoney(brazilTranscationLogInfo.getOperateAmount());
            orderHistoryOutDto.setStatus(brazilTranscationLogInfo.getOperateStatus());
            orderHistoryOutDto.setCard(brazilTranscationLogInfo.getTargetSourceBankAccountNum().substring(0, 4) + "****");
            orderHistoryOutDto.setTrue_money(brazilTranscationLogInfo.getOperateRealAmount());
        }
        return orderHistoryOutDto;
    }

    @Override
    public void getWithdrawalOrder(OrderHistoryInDto orderHistoryInDto) {
        brazilTranscationLogInfoMapper.withdrawalOrder(orderHistoryInDto.getId());
    }

    private String getGameUrl(GameInfoDto dto) throws UnknownHostException {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        JSONObject reqDto = new JSONObject();
        String url = "";
        if (dto.getGame_type().equals(2)) {
            url = brGameBaseUrl2 + "/yllwin/getGameLink";
            reqDto.put("platform", dto.getName());
        } else if (dto.getGame_type().equals(3)) {
            url = brGameBaseUrl2 + "/pg/getGameLink";
        } else if (dto.getGame_type().equals(4)) {
            url = brGameBaseUrl2 + "/pp/getGameLink";
        } else {
            url = brGameBaseUrl + "/br/getGameLink";
        }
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
        ResponseEntity<JSONObject> response = restTemplate.postForEntity(url, entity, JSONObject.class);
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
