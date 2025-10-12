package com.game.brazil.game;

import com.alibaba.fastjson.JSONArray;
import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.game.dto.GiftOutDto;
import com.game.brazil.game.dto.TotalDepositParamDto;
import com.game.brazil.game.dto.UserInviteConfigDto;
import com.game.brazil.take.dto.OrderHistoryInDto;
import com.game.brazil.take.dto.OrderHistoryOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilInviteChestInfo;

import javax.servlet.http.HttpServletRequest;
import java.net.UnknownHostException;
import java.util.List;

public interface UserGameService {
    List<GameInfoDto> getGameSlotList(String category);

    List<GameInfoDto> getGameTypeList(String playType,String category);

    /**
     * 获取游戏品牌
     * @param category
     * @return
     */
    List<String> getGameBrandList(Integer category);

    List<GiftOutDto> getGift();

    String gameUrl(GameInfoDto gameInfoDto) throws UnknownHostException;

    /**
     * 获取宝箱奖励 详情
     * @return
     */
    UserInviteConfigDto getInvite();

    /**
     * 领取单个宝箱奖励
     * @param inviteNum
     * @param request
     */
    void getInvite(Integer inviteNum, HttpServletRequest request);

    /**
     * 获取宝箱活动配置奖励参数
     * @return
     */
    BrazilInviteChestInfo getInviteChest();

    /**
     * 获取活动参数
     * @param id
     * @return
     */
    JSONArray getGiftParams(Integer id);

    OrderHistoryOutDto getWithdrawalOrder();

    void getWithdrawalOrder(OrderHistoryInDto orderHistoryInDto);

    /**
     * 获取累充活动配置
     * @return
     */
    List<TotalDepositParamDto> getGiftParamsType22();
    /**
     * 领取累充活动奖励
     * @return
     */
    void clickTotalDepositReward(Integer index);
}
