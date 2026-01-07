package com.game.brazil.wallet;


import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceInDto;
import org.jeecg.modules.brazil.player.dto.OpPlayerBalanceOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;



public interface BrazilPlayerWalletInfoService extends IService<BrazilPlayerWalletInfo> {

    BrazilPlayerWalletInfo getPlayerWalletInfoForUpdate(Long playerId);

    OpPlayerBalanceOutDto opPlayerWithdrawalMoney(OpPlayerBalanceInDto dto);

    OpPlayerBalanceOutDto opPlayerBalance(OpPlayerBalanceInDto dto);

}
