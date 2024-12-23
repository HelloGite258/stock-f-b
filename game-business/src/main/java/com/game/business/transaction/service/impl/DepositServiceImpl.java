package com.game.business.transaction.service.impl;

import com.YLZ.game.constants.BaseConstants;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.bankInfo.BankInfoService;
import com.game.business.base.job.common.CommonService;
import com.game.business.transaction.dto.DepositInDto;
import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;
import com.game.business.transaction.service.DepositService;
import com.game.common.constant.StaticConstant;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.ExchangeRate;
import com.game.utils.MD5Util;
import com.game.utils.RedisUtil;
import com.game.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.utils.TimeUtils;
import org.jeecg.modules.brazil.exchangeRate.dto.GetExchangeRateDto;
import org.jeecg.modules.system.dto.QueryDepositBankInfoInDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.mapper.brazil.currency.entity.CurrencyInfo;
import org.jeecg.modules.system.mapper.brazil.currency.mapper.BrazilCurrencyInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

@Service
@Slf4j
public class DepositServiceImpl implements DepositService {

    @Resource
    private RedisUtil redisUtil;
    @Resource
    ExchangeRate exchangeRate;
    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;
    @Resource
    private BrazilPlayerAttachVirtualInfoMapper brazilPlayerAttachVirtualInfoMapper;
    @Resource
    private BankInfoService bankInfoService;
    @Resource
    private BrazilTranscationLogInfoMapper brazilTranscationLogInfoMapper;
    @Resource
    private BrazilVirtualExchangeLogInfoMapper brazilVirtualExchangeLogInfoMapper;
    @Resource
    private BrazilVirtualPayInfoMapper brazilVirtualPayInfoMapper;
    @Resource
    private BrazilCurrencyInfoMapper brazilCurrencyInfoMapper;
    @Resource
    private BrazilVirtualPayConfigInfoMapper brazilVirtualPayConfigInfoMapper;
    @Autowired
    @Qualifier("restTemplate")
    private RestTemplate restTemplate;

    @Autowired(required = false)
    @Qualifier("restTemplateOfServe")
    private RestTemplate restTemplateOfServe;
    @Resource
    CommonService commonService;
    @Value("${game.pixPayBaseUrl}")
    String pixPayBaseUrl;
    @Value("${game.idaPayBaseUrl}")
    String idaPayBaseUrl;
    @Value("${game.idaPay2BaseUrl}")
    String idaPay2BaseUrl;
    @Value("${game.idaPay3BaseUrl}")
    String idaPay3BaseUrl;
    @Value("${game.idaPaySmileBaseUrl}")
    String idaPaySmileBaseUrl;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public QueryDwDetailInfoOutDto submitDeposit(DepositInDto dto) {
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
            // 校验充值金额必须大于0
            if (dto.getDepositAmount().compareTo(BigDecimal.ZERO) < 1) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1044);
            }
            // 限额判断
            BrazilPayBankLimitInfo limitInfo = bankInfoService.queryBankLimit(player.getAgentId(), dto.getChannelType().equals("USDT") ? 2 : 1);
            if (limitInfo.getDepositMin().compareTo(dto.getDepositAmount()) > 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1089, limitInfo.getDepositMin().toString());
            }
            if (limitInfo.getDepositMax().compareTo(dto.getDepositAmount()) < 0) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1090, limitInfo.getDepositMax().toString());
            }
            QueryDwDetailInfoOutDto outDto = null;
            if (dto.getChannelType().equals("USDT") && dto.getPayId() != null) {
                outDto = createVirtualCurrencyOrder(dto, player);
            } else if (dto.getChannelType().equals("BANK") && dto.getPayId() != null) {
                outDto = createBankOrder(dto, player);
            } else if (dto.getChannelType().equals("PIX")) {
                outDto = createPixDepositOrder(dto, player);
            } else if (dto.getChannelType().equals("PAY")
                    || dto.getChannelType().equals("QRIS")
                    || dto.getChannelType().contains("VNPAY1")
                    || dto.getChannelType().contains("PAY1-PIX")) {
                outDto = createIdaDepositOrder(dto, player);
            } else if (dto.getChannelType().indexOf("PAY2")!=-1) {
                outDto = createIdaDepositOrder2(dto, player);
            } else if (dto.getChannelType().indexOf("PAY3")!=-1) {
                outDto = createIdaPayDepositOrder3(dto, player);
            }else if (dto.getChannelType().equals("PAY4-PaySmile".toUpperCase())) {
                outDto = createIdaPaySmileDepositOrder(dto, player);
            } else {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1041);
            }
            outDto.setOrderTimeStr(TimeUtils.dateToStr(outDto.getOrderTime()));
            outDto.setAgentId(player.getAgentId());
            //订单推送到后台
            commonService.pushOrder(outDto);
            return outDto;
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
    }

    private QueryDwDetailInfoOutDto createBankOrder(DepositInDto dto, BrazilPlayerInfo player) {
        Date reqDate = new Date();
        // 获取校验玩家的银行卡信息
        BrazilPlayerAttachBankInfo playerAttachBankInfo = brazilPlayerAttachBankInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                        .eq(BrazilPlayerAttachBankInfo::getPlayerId, player.getId())
                        .eq(BrazilPlayerAttachBankInfo::getId, dto.getPayId())
        );
        if (playerAttachBankInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1041);
        }
        // 校验对应充值银行是否可用
        if (!bankInfoService.queryDepositBankAvailable(player.getAgentId(), playerAttachBankInfo.getBankName())) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1037);
        }
        // 根据玩家分组随机获取对应的卡池
        QueryDepositBankInfoInDto depositBankInfoInDto = new QueryDepositBankInfoInDto();
        depositBankInfoInDto.setAgentId(player.getAgentId());
        //depositBankInfoInDto.setBankName(playerAttachBankInfo.getBankName());
        depositBankInfoInDto.setPlayerGroup(player.getPlayerGroup());
        depositBankInfoInDto.setChannelType(playerAttachBankInfo.getChannelType());
        BrazilPayBankListInfo brazilPayBankListInfo = bankInfoService.queryDepositBankInfo(depositBankInfoInDto);
        if (brazilPayBankListInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1042);
        }
        AgentInfo agent = ThreadLocalUserData.getAgent();
        CurrencyInfo currencyInfo = brazilCurrencyInfoMapper.selectById(agent.getCurrency());
        // 生成订单信息
        BrazilTranscationLogInfo log = new BrazilTranscationLogInfo();
        log.setPlayerId(player.getId());
        log.setChannelType(playerAttachBankInfo.getChannelType());
        log.setPlayerAccount(player.getCustId());
        log.setAgentId(player.getAgentId());
        log.setOperateAmount(dto.getDepositAmount());
        log.setOperateTime(reqDate);
        log.setCurrency(currencyInfo.getCurrencyCode());
        log.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
        log.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        //是否参加投资理财
        log.setIsInvestment(dto.getIsInvestment());
        // 玩家银行信息
        log.setOperateSourceBank(playerAttachBankInfo.getBankName());
        log.setOperateSourceBankAccountName(playerAttachBankInfo.getRealName());
        log.setOperateSourceBankAccountNum(playerAttachBankInfo.getBankCode());
        log.setOperateSourceBankAccountPix(playerAttachBankInfo.getPix());
        // 代理银行信息
        log.setTargetSourceBank(brazilPayBankListInfo.getBankType());
        log.setTargetSourceBankAccountName(brazilPayBankListInfo.getRealName());
        log.setTargetSourceBankAccountNum(brazilPayBankListInfo.getBankCode());
        log.setTargetSourceBankAccountPix(brazilPayBankListInfo.getPix());
        // 设置订单id
        String txid = MD5Util.MD5Encode(player.getId() + ":" + new Date().getTime(), "utf8");
        log.setTransactionId(txid);
        log.setProcessGroupIdx(player.getPlayerGroup());
        log.setJoinDepositCarouse(dto.getJoinCarouse());
        log.setPlayerIp(ThreadLocalUserData.getUserIp());
        log.setDeviceId(ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
        log.setOperateSource(dto.getOperateSource());
        brazilTranscationLogInfoMapper.insert(log);
        //返回dto
        return new QueryDwDetailInfoOutDto(log);
    }


    private QueryDwDetailInfoOutDto createVirtualCurrencyOrder(DepositInDto dto, BrazilPlayerInfo player) {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        Date reqDate = new Date();
        BrazilVirtualExchangeLogInfo brazilVirtualExchangeLogInfo = new BrazilVirtualExchangeLogInfo();
        brazilVirtualExchangeLogInfo.setAgentId(agent.getId());
        brazilVirtualExchangeLogInfo.setPlayerId(player.getId());
        brazilVirtualExchangeLogInfo.setPlayerAccount(player.getCustId());
        brazilVirtualExchangeLogInfo.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
        brazilVirtualExchangeLogInfo.setOperateStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
        brazilVirtualExchangeLogInfo.setOperateTime(reqDate);
        brazilVirtualExchangeLogInfo.setVirtualProtocolType(dto.getVirtualProtocolType());
        //是否参加投资理财
        brazilVirtualExchangeLogInfo.setIsInvestment(dto.getIsInvestment());
        BrazilPlayerAttachVirtualInfo brazilPlayerAttachVirtualInfo = brazilPlayerAttachVirtualInfoMapper.selectOne(new LambdaQueryWrapper<BrazilPlayerAttachVirtualInfo>()
                .eq(BrazilPlayerAttachVirtualInfo::getId, dto.getPayId())
                .eq(BrazilPlayerAttachVirtualInfo::getPlayerId, player.getId()));
        if (brazilPlayerAttachVirtualInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1045);
        }
        brazilVirtualExchangeLogInfo.setOperateSourceAddress(brazilPlayerAttachVirtualInfo.getAddress());

        BrazilVirtualPayConfigInfo brazilVirtualPayConfigInfo = brazilVirtualPayConfigInfoMapper.selectOne(new LambdaQueryWrapper<BrazilVirtualPayConfigInfo>()
                .eq(BrazilVirtualPayConfigInfo::getAgentId, agent.getId())
                // 1 为充值
                .eq(BrazilVirtualPayConfigInfo::getVirtualExchangeGroupType, 1));

        if (brazilVirtualPayConfigInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1046);
        }
        // 随机一个虚拟货币地址
        BrazilVirtualPayInfo randomOne = brazilVirtualPayInfoMapper.getRandomOne(player.getPlayerGroup(), agent.getId(), dto.getCurrencyCode());
        if (randomOne == null) {
            // 暂无可用虚拟货币地址
            throw new ServiceBaseException(ServiceErrorCode.ERROR1047);
        }
        brazilVirtualExchangeLogInfo.setProcessGroupIdx(player.getPlayerGroup());
        brazilVirtualExchangeLogInfo.setTargetSourceAddress(randomOne.getVirtualAddress());

        CurrencyInfo currencyInfo = brazilCurrencyInfoMapper.selectById(agent.getCurrency());
        brazilVirtualExchangeLogInfo.setCurrencyIn(dto.getCurrencyCode());
        brazilVirtualExchangeLogInfo.setCurrencyOut(currencyInfo.getCurrencyCode());
        // 判断配置的是实际汇率（用户自定义）2 还是 实时汇率 1
        if (brazilVirtualPayConfigInfo.getVirtualExchangeType() == 1) {
            GetExchangeRateDto target = exchangeRate.getExchangeRate(currencyInfo.getCurrencyCode(), dto.getCurrencyCode());
            brazilVirtualExchangeLogInfo.setExchangeRate(target.getExchangeRate());
        } else {
            brazilVirtualExchangeLogInfo.setExchangeRate(brazilVirtualPayConfigInfo.getVirtualExchangeRealRate());
        }
        // 设置手续费
        brazilVirtualExchangeLogInfo.setExchangeFee(dto.getDepositAmount().multiply(brazilVirtualPayConfigInfo.getVirtualExchangeFeeRate().divide(new BigDecimal(100), 4, RoundingMode.UNNECESSARY)));
        // 真实金额 - 手续费
        brazilVirtualExchangeLogInfo.setOperateAmount(dto.getDepositAmount().subtract(brazilVirtualExchangeLogInfo.getExchangeFee()));
        BigDecimal multiply = dto.getDepositAmount().multiply(brazilVirtualExchangeLogInfo.getExchangeRate());
        // 需要充值的虚拟币数量
        brazilVirtualExchangeLogInfo.setOperateRealAmount(multiply.setScale(6, RoundingMode.CEILING));
        //设置订单id
        String txid = MD5Util.MD5Encode(player.getId() + ":" + new Date().getTime(), "utf8");
        brazilVirtualExchangeLogInfo.setTransactionId(txid);
        brazilVirtualExchangeLogInfo.setJoinDepositCarouse(dto.getJoinCarouse());
        brazilVirtualExchangeLogInfo.setPlayerIp(ThreadLocalUserData.getUserIp());
        brazilVirtualExchangeLogInfo.setDeviceId(ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
        brazilVirtualExchangeLogInfoMapper.insert(brazilVirtualExchangeLogInfo);
        // 返回dto
        return new QueryDwDetailInfoOutDto(brazilVirtualExchangeLogInfo);
    }

    private QueryDwDetailInfoOutDto createPixDepositOrder(DepositInDto dto, BrazilPlayerInfo player) {
        String reqUrl = pixPayBaseUrl + "/createOrder";
        HttpHeaders headers = new HttpHeaders();
        headers.add(StaticConstant.X_ACCESS_TOKEN, ThreadLocalUserData.getUser().getToken());
        JSONObject reqData = new JSONObject();
        reqData.put("depositAmount", dto.getDepositAmount().setScale(2, BigDecimal.ROUND_UP));
        reqData.put("joinCarouse", dto.getJoinCarouse());
        reqData.put("playerIp", ThreadLocalUserData.getUserIp());
        reqData.put("homeUrl", dto.getHomeUrl());
        reqData.put("payChannel","18002");
        reqData.put("operateSource",dto.getOperateSource());
        HttpEntity<JSONObject> httpEntity = new HttpEntity<JSONObject>(reqData, headers);
        try {
            ResponseEntity<JSONObject> rsp = restTemplate.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
            JSONObject data = rsp.getBody();
            if (!data.getInteger("code").equals(200)) {
                log.error("代收请求失败，请求成功-返回错误,dto:{}", data);
                throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
            }
            JSONObject result = data.getJSONObject("result");
            QueryDwDetailInfoOutDto outDto = new QueryDwDetailInfoOutDto();
            outDto.setOpAmount(dto.getDepositAmount());
            outDto.setCodeUrl(result.getString("payUrl"));
            outDto.setQrCode(result.getString("qrCode"));
            outDto.setChannelType(dto.getChannelType());
            outDto.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
            outDto.setOrderStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
            outDto.setOrderTime(new Date());
            outDto.setCurrency(player.getCurrencyCode());
            outDto.setTxid(result.getString("txid"));
            outDto.setPlayerAccount(player.getCustId());
            //是否参加投资理财
            outDto.setIsInvestment(dto.getIsInvestment());
            return outDto;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
        }
    }

    private QueryDwDetailInfoOutDto createIdaPayDepositOrder3(DepositInDto dto, BrazilPlayerInfo player) {
        String reqUrl = idaPay3BaseUrl + "/createOrder";
        HttpHeaders headers = new HttpHeaders();
        headers.add(StaticConstant.X_ACCESS_TOKEN, ThreadLocalUserData.getUser().getToken());
        JSONObject reqData = new JSONObject();
        reqData.put("depositAmount", dto.getDepositAmount().setScale(2, BigDecimal.ROUND_UP));
        reqData.put("joinCarouse", dto.getJoinCarouse());
        reqData.put("playerIp", ThreadLocalUserData.getUserIp());
        reqData.put("deviceId", ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
        reqData.put("businessType", dto.getChannelType().replace("PAY3-",""));
        reqData.put("name", player.getCustId().replaceAll("_",""));
        reqData.put("operateSource",dto.getOperateSource());
        HttpEntity<JSONObject> httpEntity = new HttpEntity<JSONObject>(reqData, headers);
        try {
            ResponseEntity<JSONObject> rsp = restTemplateOfServe.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
            JSONObject data = rsp.getBody();
            if (!data.getInteger("code").equals(200)) {
                log.error("代收请求失败，请求成功-返回错误,dto:{}", data);
                throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
            }
            JSONObject result = data.getJSONObject("result");
            QueryDwDetailInfoOutDto outDto = new QueryDwDetailInfoOutDto();
            outDto.setOpAmount(dto.getDepositAmount());
            outDto.setCodeUrl(result.getString("payUrl"));
            outDto.setQrCode(result.getString("qrCode"));
            outDto.setChannelType(dto.getChannelType());
            outDto.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
            outDto.setOrderStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
            outDto.setOrderTime(new Date());
            outDto.setCurrency(player.getCurrencyCode());
            outDto.setTxid(result.getString("txid"));
            outDto.setPlayerAccount(player.getCustId());
            //是否参加投资理财
            outDto.setIsInvestment(dto.getIsInvestment());
            return outDto;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
        }
    }
    private QueryDwDetailInfoOutDto createIdaPaySmileDepositOrder(DepositInDto dto, BrazilPlayerInfo player) {
        String reqUrl = idaPaySmileBaseUrl + "/payInCreate";
        HttpHeaders headers = new HttpHeaders();
        headers.add(StaticConstant.X_ACCESS_TOKEN, ThreadLocalUserData.getUser().getToken());
        JSONObject reqData = new JSONObject();
        reqData.put("depositAmount", dto.getDepositAmount().setScale(2, BigDecimal.ROUND_UP));
        reqData.put("joinCarouse", dto.getJoinCarouse());
        reqData.put("playerIp", ThreadLocalUserData.getUserIp());
        reqData.put("deviceId", ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
        reqData.put("businessType", dto.getChannelType().replace("PAY3-",""));
        reqData.put("name", player.getCustId().replaceAll("_",""));
        reqData.put("operateSource",dto.getOperateSource());
        HttpEntity<JSONObject> httpEntity = new HttpEntity<JSONObject>(reqData, headers);
        try {
            ResponseEntity<JSONObject> rsp = restTemplateOfServe.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
            JSONObject data = rsp.getBody();
            if (!data.getInteger("code").equals(200)) {
                log.error("代收请求失败，请求成功-返回错误,dto:{}", data);
                throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
            }
            JSONObject result = data.getJSONObject("result");
            QueryDwDetailInfoOutDto outDto = new QueryDwDetailInfoOutDto();
            outDto.setOpAmount(dto.getDepositAmount());
            outDto.setCodeUrl(result.getString("payUrl"));
            outDto.setQrCode(result.getString("qrCode"));
            outDto.setChannelType(dto.getChannelType());
            outDto.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
            outDto.setOrderStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
            outDto.setOrderTime(new Date());
            outDto.setCurrency(player.getCurrencyCode());
            outDto.setTxid(result.getString("txid"));
            outDto.setPlayerAccount(player.getCustId());
            //是否参加投资理财
            outDto.setIsInvestment(dto.getIsInvestment());
            return outDto;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
        }
    }

    private QueryDwDetailInfoOutDto createIdaDepositOrder(DepositInDto dto, BrazilPlayerInfo player) {
        String reqUrl = idaPayBaseUrl + "/createPayInOrder";
        HttpHeaders headers = new HttpHeaders();
        headers.add(StaticConstant.X_ACCESS_TOKEN, ThreadLocalUserData.getUser().getToken());
        JSONObject reqData = new JSONObject();
        reqData.put("depositAmount", dto.getDepositAmount().setScale(2, BigDecimal.ROUND_UP));
        reqData.put("joinCarouse", dto.getJoinCarouse());
        reqData.put("playerIp", ThreadLocalUserData.getUserIp());
        reqData.put("deviceId", ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
        reqData.put("homeUrl", dto.getHomeUrl());
        reqData.put("payChannel", dto.getChannelType());
        reqData.put("payType", dto.getChannelType().contains("VNPAY1")?2:1);
        reqData.put("operateSource",dto.getOperateSource());
        HttpEntity<JSONObject> httpEntity = new HttpEntity<JSONObject>(reqData, headers);
        try {
            ResponseEntity<JSONObject> rsp = restTemplateOfServe.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
            JSONObject data = rsp.getBody();
            if (!data.getInteger("code").equals(200)) {
                log.error("代收请求失败，请求成功-返回错误,dto:{}", data);
                throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
            }
            JSONObject result = data.getJSONObject("result");
            QueryDwDetailInfoOutDto outDto = new QueryDwDetailInfoOutDto();
            outDto.setOpAmount(dto.getDepositAmount());
            outDto.setCodeUrl(result.getString("payUrl"));
            outDto.setQrCode(result.getString("qrCode"));
            outDto.setChannelType(dto.getChannelType());
            outDto.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
            outDto.setOrderStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
            outDto.setOrderTime(new Date());
            outDto.setCurrency(player.getCurrencyCode());
            outDto.setTxid(result.getString("txid"));
            outDto.setPlayerAccount(player.getCustId());
            //是否参与投资理财
            outDto.setIsInvestment(dto.getIsInvestment());
            return outDto;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
        }
    }

    private QueryDwDetailInfoOutDto createIdaDepositOrder2(DepositInDto dto, BrazilPlayerInfo player) {
        String reqUrl = idaPay2BaseUrl + "/createPayInOrder";
        HttpHeaders headers = new HttpHeaders();
        headers.add(StaticConstant.X_ACCESS_TOKEN, ThreadLocalUserData.getUser().getToken());
        JSONObject reqData = new JSONObject();
        reqData.put("depositAmount", dto.getDepositAmount().setScale(2, BigDecimal.ROUND_UP));
        reqData.put("joinCarouse", dto.getJoinCarouse());
        reqData.put("playerIp", ThreadLocalUserData.getUserIp());
        reqData.put("deviceId", ThreadLocalUserData.getUser().getDeviceInfo().getDeviceId());
        reqData.put("homeUrl", dto.getHomeUrl());
        reqData.put("operateSource",dto.getOperateSource());
        String channel="104001";
        switch ( dto.getChannelType()){
            case "PAY2":
                channel="104001";
                break;
            case "PAY2-QRIS":
                channel="104004";
                break;
            case "PAY2-BLD":
                channel="104002";
                break;
            case "PAY2-DANA":
                channel="104003";
                break;
            case "PAY2-PIX":
                channel="106001";
                break;
            default:
                channel="104001";
                break;
        }
        reqData.put("payChannel", channel);
        HttpEntity<JSONObject> httpEntity = new HttpEntity<JSONObject>(reqData, headers);
        try {
            ResponseEntity<JSONObject> rsp = restTemplateOfServe.exchange(reqUrl, HttpMethod.POST, httpEntity, JSONObject.class);
            JSONObject data = rsp.getBody();
            if (!data.getInteger("code").equals(200)) {
                log.error("代收请求失败，请求成功-返回错误,dto:{}", data);
                throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
            }
            JSONObject result = data.getJSONObject("result");
            QueryDwDetailInfoOutDto outDto = new QueryDwDetailInfoOutDto();
            outDto.setOpAmount(dto.getDepositAmount());
            outDto.setCodeUrl(result.getString("payUrl"));
            outDto.setQrCode(result.getString("qrCode"));
            outDto.setChannelType(dto.getChannelType());
            outDto.setOrderType(BaseConstants.DW_COMMON_DEPOSIT);
            outDto.setOrderStatus(BaseConstants.COMMON_ORDER_STATUS_WAIT);
            outDto.setOrderTime(new Date());
            outDto.setCurrency(player.getCurrencyCode());
            outDto.setTxid(result.getString("txid"));
            outDto.setPlayerAccount(player.getCustId());
            return outDto;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1083);
        }
    }

}
