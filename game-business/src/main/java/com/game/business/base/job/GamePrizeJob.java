package com.game.business.base.job;

import com.game.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.utils.RandomUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * @author Yu
 * date 2023-11-27 18:26
 * Version 1.0
 * @ClassName GamePrizeJob
 * @Description TODO
 */
@Component
@Slf4j
public class GamePrizeJob{

    @Resource
    private RedisUtil redisUtil;

    public static String gamePrizePoolKey="GAME:FB:PRIZE_POOL";

    @Scheduled(cron = "0/5 * * * * *")
    public void executeErrorTransferInOrder()  {
        String key="GAME:FB:PRIZE_POOL";
        BigDecimal randomNum= new BigDecimal(RandomUtils.getRandomNum(10000,100000));
        Integer addOrdebut=RandomUtils.getRandomNum(1,10);
        Object obj=redisUtil.get(gamePrizePoolKey);
        BigDecimal gamePrizePoolAmount=obj==null?new BigDecimal(RandomUtils.getRandomNum(1000000,10000000)):new BigDecimal(obj.toString());
        if(addOrdebut<=3||gamePrizePoolAmount.compareTo(new BigDecimal("10000000"))==1){
            gamePrizePoolAmount=gamePrizePoolAmount.subtract(randomNum);
        }else{
            gamePrizePoolAmount=gamePrizePoolAmount.add(randomNum);
        }
        redisUtil.set(gamePrizePoolKey,gamePrizePoolAmount);
    }
}
