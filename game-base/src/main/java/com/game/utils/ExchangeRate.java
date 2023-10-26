package com.game.utils;

import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import org.jeecg.modules.brazil.exchangeRate.dto.GetExchangeRateDto;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

@Component
public class ExchangeRate {

    private static final String EXCHANGE_RATE_REDIS_KEY = "EXCHANGE_RATE";
    private static final String EXCHANGE_RATE_UPDATE_TIME_REDIS_KEY = "EXCHANGE_RATE_UPDATE_TIME";

    @Resource
    private RedisUtil redisUtil;

    /**
     * 获取货币汇率
     *
     * @param from 来源货币
     * @param to   转换为货币
     * @return 转换汇率
     */
    public GetExchangeRateDto getExchangeRate(String from, String to) {
        Object f = redisUtil.hget(EXCHANGE_RATE_REDIS_KEY, from);
        Object t = redisUtil.hget(EXCHANGE_RATE_REDIS_KEY, to);
        if (f == null || t == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1050);
        }
        BigDecimal fromRate = new BigDecimal(f.toString());
        BigDecimal toRate = new BigDecimal(t.toString());
        BigDecimal rate = toRate.divide(fromRate, 10, RoundingMode.CEILING);
        Object updateTimeObj = redisUtil.get(EXCHANGE_RATE_UPDATE_TIME_REDIS_KEY);
        GetExchangeRateDto out = new GetExchangeRateDto();
        out.setExchangeRate(rate);
        out.setUpdateTime(new Date((Long) updateTimeObj));
        return out;
    }

}
