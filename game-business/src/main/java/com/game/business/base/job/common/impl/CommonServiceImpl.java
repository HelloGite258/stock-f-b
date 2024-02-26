package com.game.business.base.job.common.impl;

import com.alibaba.fastjson.JSONObject;
import com.game.business.base.job.common.CommonService;
import com.game.business.transaction.dto.QueryDwDetailInfoOutDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;

/**
 * @author Yu
 * date 2023-12-14 10:37
 * Version 1.0
 * @ClassName CommonServiceImpl
 * @Description TODO
 */
@Service
@Slf4j
public class CommonServiceImpl implements CommonService {
    @Resource
    private RestTemplate restTemplate;
    @Override
    @Async
    public void pushOrder(QueryDwDetailInfoOutDto dto) {
        //String url="http://172.22.0.8:8000/gameoc/transaction/api/pushOrder";
        String url="http://127.0.0.1:8090/gameoc/transaction/api/pushOrder";
        try {
            HttpHeaders headers = new HttpHeaders();
            HttpEntity<QueryDwDetailInfoOutDto> httpEntity = new HttpEntity<QueryDwDetailInfoOutDto>(dto, headers);
            restTemplate.exchange(url, HttpMethod.POST, httpEntity, JSONObject.class);
        }catch (Exception e){
            log.error(e.getMessage(),e);
        }
    }
}
