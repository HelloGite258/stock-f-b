package com.game.business.game.impl;

import com.YLZ.game.constants.CacheConstant;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.game.business.game.GameListService;
import com.game.business.game.GameService;
import com.game.business.game.brand.GameBrandService;
import com.game.business.game.dto.*;
import com.game.business.game.mapper.GameCategoryGameMapper;
import com.game.common.constant.StaticConstant;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.jeecg.modules.system.entity.brazil.AgentGameEntity;
import org.jeecg.modules.system.entity.brazil.GameInfoEntity;
import org.jeecg.modules.system.mapper.brazil.AgentGameMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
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
    private GameListService gameListService;

    @Resource
    GameBrandService gameBrandService;
    @Resource
    AgentGameMapper agentGameMapper;
    @Resource
    RedisUtil redisUtil;

    @Value("${game.pgBaseUrl}")
    String pgBaeUrl;
    @Value("${game.ppGameBaseUrl}")
    String ppGameBaseUrl;
    @Value("${game.t1GameBaseUrl}")
    String t1GameBaseUrl;
    @Value("${game.fcGameBaseUrl}")
    String fcGameBaseUrl;

/*    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplateOfServe") // 表示根据名称来找bean
    private RestTemplate restTemplateOfServe;*/

    @Override
    @Cacheable(value = CacheConstant.API_GAME_CATEGORY_LIST_CACHE, key = "1", unless = "#result == null or #result.size()==0 ")
    public List<GameCategoryOutDto> getGameCategoryList() {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameCategoryGameMapper.getGameCategoryList(agent.getId());
    }

    @Override
    public List<GameOrBrandDtoOut> getGameList(Long agentId, Integer categoryId, Integer brandId, String cacheKey) {
        List<GameOrBrandDtoOut> list = new ArrayList<>();
        if(categoryId==0&&brandId==0){
            list=getHotGameList(agentId);
        }else{
            List<GameInfoEntity> gameList = gameListService.gameList(brandId);
            List<AgentGameEntity> agentGameList = gameListService.agentGameList(agentId);
            for (GameInfoEntity gameInfoEntity : gameList) {
                if (gameInfoEntity.getGameCategory().equals(categoryId)) {
                    GameOrBrandDtoOut out = new GameOrBrandDtoOut(gameInfoEntity);
                    Boolean isClose = false;
                    for (AgentGameEntity agentGameEntity : agentGameList) {
                        if (agentGameEntity.getGameRealId().equals(gameInfoEntity.getId())) {
                            out.setGameOrder(agentGameEntity.getGameOrder());
                            isClose = agentGameEntity.getGameStatus();
                        }
                    }
                    if (!isClose) {
                        list.add(out);
                    }
                }
            }
        }
        //排序
        list.sort(Comparator.comparing(GameOrBrandDtoOut::getGameOrder));
        return list;
    }

    @Override
    public List<GameOrBrandDtoOut> getHotGameList(Long agentId) {
        String cacheKey=CacheConstant.API_COIN_OP_TYPE_SELECT_LIST_CACHE+agentId;
        List<GameOrBrandDtoOut> list=new ArrayList<>();
        List<GameInfoEntity> gamelist=new ArrayList<>();
        if(redisUtil.hasKey(cacheKey)){
            Object obj=redisUtil.get(cacheKey);
            if(obj!=null){
                gamelist= JSONArray.parseArray(obj.toString(),GameInfoEntity.class);
            }
        }else{
            gamelist=agentGameMapper.queryAgentHotGameList(agentId);
            if(gamelist!=null&&gamelist.size()>0){
                redisUtil.set(cacheKey, JSONObject.toJSONString(gamelist));
            }
        }
        for (GameInfoEntity gameInfoEntity : gamelist) {
            GameOrBrandDtoOut data=new GameOrBrandDtoOut(gameInfoEntity);
            list.add(data);
        }
        return list;
    }

    @Override
    public String getGameLink(GetGameLinkInDto dto, HttpServletRequest servletRequest) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        String url;
        try {
            switch (dto.getGameBrand()) {
                case 1:
                    url=String.format("https://lottery.lmybet777.com/thirdLogin?memberUsername=%s&userToken=%s&redirectGameId=%s&lang=id-id&redirectUrl=%s",player.getVCustId(),player.getToken(),dto.getGameId(),dto.getReturnUrl());
                    break;
                case 2://获取pg游戏链接
                    String pgUrl = pgBaeUrl + "/url/getPgUrl";
                    url = getPgGameUrl(pgUrl, player, dto);
                    break;
                case 3:
                    String ppUrl = ppGameBaseUrl + "/getPpUrl";
                    url = getPpGameUrl(ppUrl, player, dto);
                    break;
                case 4:
                    String t1Url = t1GameBaseUrl + "/gameLogin";
                    url = getT1GameUrl(t1Url, player, dto);
                    break;
                case 5:
                    String fcUrl = fcGameBaseUrl + "/gameLogin";
                    url = getFcGameUrl(fcUrl, player, dto);
                    break;
                default:
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1051);
            }
            return url;
        }catch (Exception e){
            log.error(e.getMessage(),e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1073);
        }
    }

    private String getPgGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        GetPgGameLinkReqDto reqDto = new GetPgGameLinkReqDto();
        reqDto.setPlayerId(player.getPlayerId());
        reqDto.setAid(player.getAgentId());
        reqDto.setGameCode(dto.getGameCode());
        reqDto.setLanguage(dto.getLanguage());
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .post(body)
                .build();
        OkHttpClient client = builder.build();
        JSONObject result;
        try (Response response = client.newCall(request).execute()) {
            String str = Objects.requireNonNull(response.body()).string();
            result = JSONObject.parseObject(str);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR500);
        }
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        return result.getJSONObject("result").getString("pgUrl");
    }

    private String getPpGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        JSONObject reqDto=new JSONObject();
        reqDto.put("languageCode",dto.getLanguage());
        reqDto.put("gameId",dto.getGameId());
        reqDto.put("gameBrand",dto.getGameBrand());
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .post(body)
                .build();
        OkHttpClient client = builder.build();
        JSONObject result;
        try (Response response = client.newCall(request).execute()) {
            String str = Objects.requireNonNull(response.body()).string();
            result = JSONObject.parseObject(str);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR500);
        }
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        return result.getString("result");
    }


    private String getT1GameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        JSONObject reqDto=new JSONObject();
        reqDto.put("gameCode",dto.getGameCode());
        reqDto.put("language",dto.getLanguage());
        reqDto.put("homeLink",dto.getReturnUrl());
        reqDto.put("trial",dto.getTrial());
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .post(body)
                .build();
        OkHttpClient client = builder.build();
        JSONObject result;
        try (Response response = client.newCall(request).execute()) {
            String str = Objects.requireNonNull(response.body()).string();
            result = JSONObject.parseObject(str);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR500);
        }
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        return result.getString("result");
    }
    private String getFcGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        JSONObject reqDto=new JSONObject();
        reqDto.put("gameCode",dto.getGameCode());
        reqDto.put("language",dto.getLanguage());
        reqDto.put("returnUrl",dto.getReturnUrl());
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .post(body)
                .build();
        OkHttpClient client = builder.build();
        JSONObject result;
        try (Response response = client.newCall(request).execute()) {
            String str = Objects.requireNonNull(response.body()).string();
            log.info(str);
            result = JSONObject.parseObject(str);
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR500);
        }
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        return result.getString("result");
    }


    @Override
    public List<GameBrandSelectListOutDto> queryBrandSelectList() {
        List<GameBrandOutDto> brand = gameBrandService.getBrandList();
        List<GameBrandSelectListOutDto> outDtos = new ArrayList<>();
        for (GameBrandOutDto gameBrandOutDto : brand) {
            GameBrandSelectListOutDto dto = new GameBrandSelectListOutDto();
            dto.setBrandId(gameBrandOutDto.getId());
            dto.setBrandName(gameBrandOutDto.getName());
            outDtos.add(dto);
        }
        return outDtos;
    }
}
