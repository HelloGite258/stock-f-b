package com.game.brazil.game;

import com.alibaba.fastjson.JSONArray;
import com.game.brazil.game.dto.*;
import com.game.brazil.take.dto.OrderHistoryInDto;
import com.game.brazil.take.dto.OrderHistoryOutDto;
import org.jeecg.modules.system.entity.brazil.BrazilInviteChestInfo;

import javax.servlet.http.HttpServletRequest;
import java.net.UnknownHostException;
import java.util.List;

public interface UserGameService {
    List<GameInfoDto> getGameSlotList(String category);

    /**
     * 根据品牌 查询热门游戏列表
     *
     * @param brandId    品牌Id
     * @param categoryId 分类Id
     * @return 游戏列表
     */
    List<GameInfoDto> getGameSlotList(Integer brandId, Integer categoryId);

    /**
     * 根据品牌名称 分类Id 查询热门游戏列表
     *
     * @param playType 品牌名称
     * @param category 分类Id
     * @return 游戏列表
     */
    List<GameInfoDto> getGameTypeList(String playType, String category);

    /**
     * 根据品牌分类获取游戏列表
     *
     * @param brandId    品牌Id
     * @param categoryId 分类Id
     * @return 游戏列表
     */
    List<GameInfoDto> getGameTypeList(Integer brandId, Integer categoryId);

    /**
     * 获取游戏品牌
     *
     * @param category
     * @return
     */
    List<String> getGameBrandList(Integer category);

    List<GiftOutDto> getGift();

    String gameUrl(GameInfoDto gameInfoDto) throws UnknownHostException;

    String gameUrl2(GameInfoDto gameInfoDto) throws UnknownHostException;

    /**
     * 获取宝箱奖励 详情
     *
     * @return
     */
    UserInviteConfigDto getInvite();

    /**
     * 领取单个宝箱奖励
     *
     * @param inviteNum
     * @param request
     */
    void getInvite(Integer inviteNum, HttpServletRequest request);

    /**
     * 获取宝箱活动配置奖励参数
     *
     * @return
     */
    BrazilInviteChestInfo getInviteChest();

    /**
     * 获取活动参数
     *
     * @param id
     * @return
     */
    JSONArray getGiftParams(Integer id);

    OrderHistoryOutDto getWithdrawalOrder();

    void getWithdrawalOrder(OrderHistoryInDto orderHistoryInDto);

    /**
     * 获取累充活动配置
     *
     * @return
     */
    List<TotalDepositParamDto> getGiftParamsType22();

    /**
     * 领取累充活动奖励
     *
     * @return
     */
    void clickTotalDepositReward(Integer index);


}
