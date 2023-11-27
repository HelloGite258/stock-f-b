package com.game.business.base.job;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.utils.RandomUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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

    public static BigDecimal gamePrizePoolAmount=new BigDecimal(1000000);

    @Scheduled(cron = "0/5 * * * * *")
    public void executeErrorTransferInOrder()  {
        BigDecimal randomNum= new BigDecimal(RandomUtils.getRandomNum(10000,100000));
        Integer addOrdebut=RandomUtils.getRandomNum(1,10);
        if(addOrdebut<=3||gamePrizePoolAmount.compareTo(new BigDecimal("10000000"))==1){
            gamePrizePoolAmount=gamePrizePoolAmount.subtract(randomNum);
        }else{
            gamePrizePoolAmount=gamePrizePoolAmount.add(randomNum);
        }
    }
}
