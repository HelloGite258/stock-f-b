package com.game.business.game.impl;

import com.YLZ.game.constants.CacheConstant;
import com.alibaba.fastjson.JSONObject;
import com.game.business.game.GameListService;
import com.game.business.game.GameService;
import com.game.business.game.dto.*;
import com.game.business.game.mapper.GameAgentGameMapper;
import com.game.business.game.mapper.GameCategoryGameMapper;
import com.game.common.constant.StaticConstant;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceException;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoEntity;
import org.jeecg.modules.system.mapper.brazil.AgentGameMapper;
import org.jeecg.modules.system.mapper.brazil.GameInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author zsh
 */
@Service
@Slf4j
public class GameServiceImpl implements GameService {

    @Resource
    GameCategoryGameMapper gameCategoryGameMapper;


    @Resource
    GameAgentGameMapper gameAgentGameMapper;

    @Autowired
    private GameListService gameListService;

    @Value("${game.pgBaseUrl}")
    String pgBsaeUrl;

/*    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplateOfServe") // 表示根据名称来找bean
    private RestTemplate restTemplateOfServe;*/

    @Override
    @Cacheable(value = CacheConstant.API_GAME_CATEGORY_LIST_CACHE,key="1",unless = "#result == null or #result.size()==0 " )
    public List<GameCategoryOutDto> getGameCategoryList() {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameCategoryGameMapper.getGameCategoryList(agent.getId());
    }

    @Override
    @Cacheable(value = CacheConstant.API_GAME_BRAND_LIST_CACHE,key="1",unless = "#result == null or #result.size()==0 " )
    public List<GameBrandOutDto> getBrandList() {
        return gameAgentGameMapper.getBrandList();
    }


    @Override
    public List<GameOrBrandDtoOut> getGameList(Long agentId,Integer categoryId, Integer brandId,String cacheKey) {
        List<GameInfoEntity> gameList=gameListService.gameList();
        List<AgentGameEntity> agentGameList=gameListService.agentGameList(agentId);
        List<GameOrBrandDtoOut> list=new ArrayList<>();
        for (GameInfoEntity gameInfoEntity : gameList) {
            if(gameInfoEntity.getGameBrand().equals(brandId)&&gameInfoEntity.getGameCategory().equals(categoryId)){
                GameOrBrandDtoOut out=new GameOrBrandDtoOut(gameInfoEntity);
                Boolean isClose=false;
                for (AgentGameEntity agentGameEntity : agentGameList) {
                    if(agentGameEntity.getGameRealId().equals(gameInfoEntity.getId())){
                        out.setGameOrder(agentGameEntity.getGameOrder());
                        isClose=agentGameEntity.getGameStatus();

                    }
                }
                if(!isClose){
                    list.add(out);
                }
            }
        }
        //排序
        list.sort(Comparator.comparing(GameOrBrandDtoOut::getGameOrder));
        return list;
    }

    @Override
    public String getGameLink(GetGameLinkInDto dto, HttpServletRequest servletRequest) {
        PlayerRedisEntity player=ThreadLocalUserData.getUser();
        String url;
        switch (dto.getGameBrand()){
            case 2://获取pg游戏链接
                String reqUrl=pgBsaeUrl+"/url/getPgUrl";
                OkHttpClient.Builder builder =
                        new OkHttpClient.Builder()
                                .callTimeout(300, TimeUnit.SECONDS);
                GetPgGameLinkReqDto reqDto=new GetPgGameLinkReqDto();
                reqDto.setPlayerId(player.getPlayerId());
                reqDto.setAid(player.getAgentId());
                reqDto.setGameCode(dto.getGameCode());
                reqDto.setLanguage(dto.getLanguage());
                RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"),JSONObject.toJSONString(reqDto));
                Request request = new Request.Builder()
                        .url(reqUrl)
                        .addHeader(StaticConstant.X_ACCESS_TOKEN,servletRequest.getHeader("X-T"))
                        .post(body)
                        .build();
                OkHttpClient client = builder.build();
                JSONObject result;
                try (Response response = client.newCall(request).execute()) {
                    String str = Objects.requireNonNull(response.body()).string();
                    result=JSONObject.parseObject(str);
                } catch(IOException e){
                    log.error(e.getMessage(),e);
                    throw new ServiceException("System error!");
                }
                if(!result.getBoolean("success")){
                    throw new ServiceException(result.getString("message"));
                }
                url=result.getJSONObject("result").getString("pgUrl");
                break;
            case 3:
                url="";
                break;
            default:
                throw new ServiceException("Invaild game!");
        }
        return url;
    }

    @Override
    public List<GameBrandSelectListOutDto> queryBrandSelectList() {
        List<GameBrandOutDto> brand=this.getBrandList();
        List<GameBrandSelectListOutDto> outDtos=new ArrayList<>();
        for (GameBrandOutDto gameBrandOutDto : brand) {
            GameBrandSelectListOutDto dto=new GameBrandSelectListOutDto();
            dto.setBrandId(gameBrandOutDto.getId());
            dto.setBrandName(gameBrandOutDto.getName());
            outDtos.add(dto);
        }
        return outDtos;
    }
}
