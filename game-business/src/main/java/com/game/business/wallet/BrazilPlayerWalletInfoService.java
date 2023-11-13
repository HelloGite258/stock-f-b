package com.game.business.wallet;


import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;

import java.math.BigDecimal;


public interface BrazilPlayerWalletInfoService extends IService<BrazilPlayerWalletInfo> {

    BrazilPlayerWalletInfo getPlayerWalletInfoForUpdate(Long playerId) ;

    OpPlayerBalanceOutDto opPlayerBalance(OpPlayerBalanceInDto dto);

    OpPlayerBalanceOutDto refundBalance(OpPlayerBalanceInDto dto, BigDecimal fee);
}
