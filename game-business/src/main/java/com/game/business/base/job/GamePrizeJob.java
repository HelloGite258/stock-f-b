package com.game.business.base.job;

import com.game.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.utils.RandomUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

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


    //随机扣除奖金池概率key
    public static String gamePrizePoolKey_debutOdd="GAME:FB:PRIZE_POOL_debutOdd";

    @Scheduled(cron = "0/5 * * * * *")
    public void executeErrorTransferInOrder()  {
        Map<String,Integer> cMap=new HashMap<String,Integer>(){
            {
                put("BRL",1);
                put("IDR",100);
                put("VND",100);
            }
        };
        for (String key:cMap.keySet()){
            Integer odds=cMap.get(key);

            BigDecimal randomNum= new BigDecimal(RandomUtils.getRandomNum(10000*odds,100000*odds));
            Object obj=redisUtil.get(gamePrizePoolKey+":"+key);
            BigDecimal gamePrizePoolAmount=obj==null?new BigDecimal(RandomUtils.getRandomNum(1000000*odds,10000000*odds)):new BigDecimal(obj.toString());
            //判断增减
            Integer addOrdebut=RandomUtils.getRandomNum(1,10);
            Object debutObj=redisUtil.get(gamePrizePoolKey_debutOdd);
            Integer debutVal=debutObj==null?5:Integer.valueOf(debutObj.toString());
            if((addOrdebut<=debutVal)&&randomNum.compareTo(gamePrizePoolAmount)==-1){
                gamePrizePoolAmount=gamePrizePoolAmount.subtract(randomNum.multiply(new BigDecimal(3)));
                if(gamePrizePoolAmount.compareTo(BigDecimal.ZERO)<1){
                    gamePrizePoolAmount=BigDecimal.ZERO;
                }
            }else{
                gamePrizePoolAmount=gamePrizePoolAmount.add(randomNum);
            }
            redisUtil.set(gamePrizePoolKey+":"+key,gamePrizePoolAmount);
        }
    }
}
