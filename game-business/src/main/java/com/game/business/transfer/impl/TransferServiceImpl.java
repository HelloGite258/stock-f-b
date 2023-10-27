package com.game.business.transfer.impl;

import com.alibaba.fastjson.JSONObject;
import com.game.business.game.GameService;
import com.game.business.game.dto.GameBrandSelectListOutDto;
import com.game.business.transfer.TransferService;
import com.game.business.transfer.dto.TransferInDto;
import com.game.common.constant.StaticConstant;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.dto.QueryPlayerPageListOutDto;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerWalletInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * @author Yu
 * date 2023-10-27 15:22
 * Version 1.0
 * @ClassName TransferServiceImpl
 * @Description TODO
 */
@Service
@Slf4j
public class TransferServiceImpl implements TransferService {

    @Resource
    private RestTemplate restTemplate;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private GameService gameService;

    @Value("${game.fullgameBaseUrl}")
    String fullgameBaseUrl;


    @Override
    public List<JSONObject> queryAllBalance() {
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        //判断是否存在缓存
        String cacheKey="FB:QUERY:AllBalance:"+player.getPlayerId();
        if(redisUtil.hasKey(cacheKey)){
            Object obj=redisUtil.get(cacheKey);
            List<JSONObject> list=JSONObject.parseArray((String) obj,JSONObject.class);
            return list;
        }
        String url=fullgameBaseUrl+"/queryAllBalance";
        //设置头部信息
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(StaticConstant.X_ACCESS_TOKEN,player.getToken());
        //body
        HttpEntity<String> request = new HttpEntity<>(headers);
        //发送请求
        ResponseEntity<JSONObject> entity=restTemplate.postForEntity(url,request,JSONObject.class);
        if(entity==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1067);
        }
        JSONObject result=entity.getBody();
        if(!result.containsKey("success")||!result.getBoolean("success")){
            log.error(result.getString("message"));
            throw new ServiceBaseException(ServiceErrorCode.ERROR1067);
        }
        JSONObject allResult=result.getJSONObject("result");
        //获取游戏品牌列表
        List<GameBrandSelectListOutDto> brandList=gameService.queryBrandSelectList();
        List<JSONObject> list=new ArrayList<>();
        for (GameBrandSelectListOutDto dto : brandList) {
            JSONObject jsonObject=new JSONObject();
            jsonObject.put("brandId",dto.getBrandId());
            jsonObject.put("brandName",dto.getBrandName());
            BigDecimal balance=BigDecimal.ZERO;
            String brandName= dto.getBrandName().toLowerCase(Locale.ROOT);
            if(allResult.containsKey(brandName)){
                balance=allResult.getBigDecimal(brandName);
            }
            jsonObject.put("balance",balance);
            list.add(jsonObject);
        }
        //设置缓存-30s
        redisUtil.set(cacheKey,list,30);
        return list;
    }

    @Override
    public BigDecimal queryPlatBalance(String platType) {
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        //判断是否存在缓存
        String cacheKey="FB:QUERY:Balance:"+platType+":"+player.getPlayerId();
        if(redisUtil.hasKey(cacheKey)){
            Object obj=redisUtil.get(cacheKey);
            BigDecimal balance=obj==null?BigDecimal.ZERO:new BigDecimal(obj.toString());
            return balance;
        }
        String url=fullgameBaseUrl+"/queryBalance?platType="+platType.toLowerCase(Locale.ROOT);
        HttpHeaders headers = new HttpHeaders();
        headers.set(StaticConstant.X_ACCESS_TOKEN,player.getToken());
        HttpEntity request = new HttpEntity(headers);
        //发送请求
        ResponseEntity<JSONObject> entity=restTemplate.exchange(url, HttpMethod.GET,request,JSONObject.class);
        if(entity==null){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1067);
        }
        JSONObject result=entity.getBody();
        if(!result.containsKey("success")||!result.getBoolean("success")){
            log.error(result.getString("message"));
            throw new ServiceBaseException(ServiceErrorCode.ERROR1067);
        }
        BigDecimal balance=result.getBigDecimal("result");
        //设置缓存-30s
        redisUtil.set(cacheKey,balance,30);
        return balance;
    }

    @Override
    public BigDecimal transferInToPlat(TransferInDto dto) {
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        QueryPlayerPageListOutDto baseInfo=player.getPlayerInfo();
        Boolean isLock=false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:TRANSFER_IN:" + baseInfo.getId();
        String taskExecuteCacheVal = "Locking...";
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1069);
            }
            //判断转入余额是否大于等于1
            if(dto.getTransferAmount().compareTo(BigDecimal.ONE)==-1){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1068);
            }
            //判断余额是否充足
            if(baseInfo.getAllMoney().compareTo(dto.getTransferAmount())==-1){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1002);
            }
            //判断类型是否正确
            String platType=null;
            switch (dto.getBrandId()){
                case 3:
                    platType="pp";
                    break;
                default:
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1066);
            }
            //调用接口
            String url=fullgameBaseUrl+"/transferInToPlatfrom";
            JSONObject reqDto=new JSONObject();
            reqDto.put("amount",dto.getTransferAmount());
            reqDto.put("platType",platType);
            reqDto.put("gameBrand",dto.getBrandId());
            //设置头部信息
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set(StaticConstant.X_ACCESS_TOKEN,player.getToken());
            //body
            HttpEntity<String> request = new HttpEntity<>(reqDto.toJSONString(), headers);
            //发送请求
            ResponseEntity<JSONObject> entity=restTemplate.postForEntity(url,request,JSONObject.class);
            if(entity==null){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1067);
            }
            JSONObject result=entity.getBody();
            if(!result.containsKey("success")||!result.getBoolean("success")){
                log.error(result.getString("message"));
                throw new ServiceBaseException(ServiceErrorCode.ERROR1067);
            }
        }catch (Exception e){
            log.error(e.getMessage(),e);
            throw new  ServiceBaseException(ServiceErrorCode.ERROR1067);
        }finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
        return baseInfo.getAllMoney().subtract(dto.getTransferAmount());
    }

    @Override
    public BigDecimal transferOutToPlat(TransferInDto dto) {
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        QueryPlayerPageListOutDto baseInfo=player.getPlayerInfo();
        Boolean isLock=false;
        // 缓存锁
        String taskExecuteCacheKey = "FB:PROCESS:TRANSFER_OUT:" + player.getPlayerId();
        String taskExecuteCacheVal = "Locking...";
        try {
            // redis加锁-5分钟
            isLock = redisUtil.tryLock(taskExecuteCacheKey, taskExecuteCacheVal, 60 * 5);
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1069);
            }
            //判断转出余额是否大于等于1
            if(dto.getTransferAmount().compareTo(BigDecimal.ONE)==-1){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1068);
            }
            //判断类型是否正确
            String platType=null;
            switch (dto.getBrandId()){
                case 3:
                    platType="pp";
                    break;
                default:
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1066);
            }
            //调用接口
            String url=fullgameBaseUrl+"/transferOutToPlatfrom";
            JSONObject reqDto=new JSONObject();
            reqDto.put("amount",dto.getTransferAmount());
            reqDto.put("platType",platType);
            reqDto.put("gameBrand",dto.getBrandId());
            //设置头部信息
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set(StaticConstant.X_ACCESS_TOKEN,player.getToken());
            //body
            HttpEntity<String> request = new HttpEntity<>(reqDto.toJSONString(), headers);
            //发送请求
            ResponseEntity<JSONObject> entity=restTemplate.postForEntity(url,request,JSONObject.class);
            if(entity==null){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1067);
            }
            JSONObject result=entity.getBody();
            if(!result.containsKey("success")||!result.getBoolean("success")){
                log.error(result.getString("message"));
                throw new ServiceBaseException(ServiceErrorCode.ERROR1067);
            }

        }catch (Exception e){
            log.error(e.getMessage(),e);
            throw new  ServiceBaseException(ServiceErrorCode.ERROR1067);
        }finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(taskExecuteCacheKey, taskExecuteCacheVal);
            }
        }
        return baseInfo.getAllMoney().add(dto.getTransferAmount());
    }
}
