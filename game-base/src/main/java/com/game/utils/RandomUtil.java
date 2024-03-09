package com.game.utils;

import com.game.probabilityRandom.ProbabilityRandomOutDto;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;

public class RandomUtil {
    public static ProbabilityRandomOutDto lottery(List<ProbabilityRandomOutDto> prizeList) {
        if (prizeList != null && prizeList.size() > 0) {
            Random random = new Random();
            Double randomNum = random.nextDouble() * 100;
            BigDecimal randomBigDecimal = new BigDecimal(randomNum);
            for (ProbabilityRandomOutDto prize : prizeList) {
                if (prize.getProbabilityOfWinning().compareTo(randomBigDecimal) > -1) {
                    return prize;
                }
            }
        }
        throw new RuntimeException("Program exception. The generated random number is not within any prize range.");
    }
}
