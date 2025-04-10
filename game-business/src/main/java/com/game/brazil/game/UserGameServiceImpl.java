package com.game.brazil.game;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.game.dto.GameInfoDto;
import com.game.brazil.game.dto.GiftOutDto;
import com.game.business.game.GameListService;
import com.game.business.game.brand.GameBrandService;
import com.game.business.game.dto.GameBrandOutDto;
import com.game.config.ThreadLocalUserData;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoEntity;
import org.jeecg.modules.system.mapper.brazil.area.entity.BannerChartConfig;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilBannerChartConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;

@Service
public class UserGameServiceImpl implements UserGameService {

    @Resource
    private GameListService gameListService;

    @Resource
    private GameBrandService gameBrandService;

    @Resource
    private BrazilBannerChartConfigMapper brazilBannerChartConfigMapper;

    @Override
    public List<GameInfoDto> getGameSlotList() {
        List<GameInfoDto> map = new ArrayList<>();
        //获取品牌列表
        List<GameBrandOutDto> brand = gameBrandService.getBrandList(ThreadLocalUserData.getAgent().getId());
        Long agentId = ThreadLocalUserData.getAgent().getId();
        if (brand != null && brand.size() > 0) {
            //代理游戏列表
            List<AgentGameEntity> agentGameList = gameListService.agentGameList(agentId);
            for (GameBrandOutDto gameBrandOutDto : brand) {
                //只获取热门的分类
                Integer brandId = gameBrandOutDto.getId();
                if (gameBrandOutDto.getIsHot()) {
                    List<GameInfoEntity> gameList = gameListService.gameList(agentId, brandId);
                    for (GameInfoEntity gameInfoEntity : gameList) {
                        for (AgentGameEntity agentGameEntity : agentGameList) {
                            if (agentGameEntity.getGameRealId().equals(gameInfoEntity.getId()) && agentGameEntity.getGameStatus() && agentGameEntity.getIsHot()) {
                                GameInfoDto dto = new GameInfoDto();
                                dto.setId(gameInfoEntity.getId());
                                dto.setImage(gameInfoEntity.getGameImg());
                                dto.setGame_type(gameInfoEntity.getGameCategory());
                                dto.setGame_code(gameInfoEntity.getGameId());
                                dto.setGame_code2(gameInfoEntity.getGameCode());
                                dto.setWeigh(agentGameEntity.getHotOrder());
                                map.add(dto);
                            }
                        }
                    }
                }
            }
        }
        return map;
    }

    @Override
    public List<GameInfoDto> getGameTypeList(String playType) {
        if (playType.equals("Slots")) {
            return getGameSlotList();
        } else {
            List<GameInfoDto> map = new ArrayList<>();
            //获取品牌列表
            List<GameBrandOutDto> brand = gameBrandService.getBrandList(ThreadLocalUserData.getAgent().getId());
            Long agentId = ThreadLocalUserData.getAgent().getId();
            if (brand != null && brand.size() > 0) {
                for (GameBrandOutDto gameBrandOutDto : brand) {
                    //品牌id
                    Integer brandId = gameBrandOutDto.getId();
                    if (gameBrandOutDto.getName().equals(playType)) {
                        //代理游戏列表
                        List<AgentGameEntity> agentGameList = gameListService.agentGameList(agentId);
                        //游戏列表
                        List<GameInfoEntity> gameList = gameListService.gameList(agentId, brandId);
                        for (GameInfoEntity gameInfoEntity : gameList) {
                            for (AgentGameEntity agentGameEntity : agentGameList) {
                                if (agentGameEntity.getGameRealId().equals(gameInfoEntity.getId()) && agentGameEntity.getGameStatus()) {
                                    GameInfoDto dto = new GameInfoDto();
                                    dto.setId(gameInfoEntity.getId());
                                    dto.setImage(gameInfoEntity.getGameImg());
                                    dto.setGame_type(gameInfoEntity.getGameCategory());
                                    dto.setGame_code(gameInfoEntity.getGameId());
                                    dto.setGame_code2(gameInfoEntity.getGameCode());
                                    dto.setWeigh(agentGameEntity.getHotOrder());
                                    map.add(dto);
                                }
                            }
                        }
                    }
                }
            }
            return map;
        }
    }

    @Override
    public List<GiftOutDto> getGift() {
        List<GiftOutDto> list = new ArrayList<>();
        GiftOutDto gift = new GiftOutDto();
        BannerChartConfig bannerChartConfigs = brazilBannerChartConfigMapper.selectOne(new LambdaQueryWrapper<BannerChartConfig>()
                .eq(BannerChartConfig::getAgentId, ThreadLocalUserData.getAgent().getId())
                .eq(BannerChartConfig::getActivityName, "Eventos"));
        gift.setId(bannerChartConfigs.getId());
        gift.setImage(bannerChartConfigs.getActivityImg());
        gift.setTitle(bannerChartConfigs.getActivityName());
        gift.setUrl(bannerChartConfigs.getActivityType());
        gift.setWeigh(bannerChartConfigs.getActivitySort());
        list.add(gift);
        return list;
    }
}
