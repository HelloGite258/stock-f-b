package com.game.business.game.impl;

import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.YLZ.game.constants.GameConstants;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.nacos.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.base.job.GamePrizeJob;
import com.game.business.game.GameListService;
import com.game.business.game.GameService;
import com.game.business.game.brand.GameBrandService;
import com.game.business.game.dto.*;
import com.game.business.game.mapper.GameCategoryGameMapper;
import com.game.common.constant.StaticConstant;
import com.game.utils.login.dto.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.lottery.LotteryNodeFetchOutDto;
import com.game.utils.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.jeecg.modules.brazil.base.utils.RandomUtils;
import org.jeecg.modules.system.dto.GameRtpGameInfoOutDto;
import org.jeecg.modules.system.entity.brazil.*;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.YLZ.game.constants.GameConstants.GAME_CATEGORY_LOTTERY;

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
    private GameBrandSwitchingMapper gameBrandSwitchingMapper;

    @Resource
    private GameInfoSwitchingMapper gameInfoSwitchingMapper;

    @Resource
    BrazilGamePlayerCollectInfoMapper brazilGamePlayerCollectInfoMapper;
    @Resource
    GameRtpConfigInfoMapper gameRtpConfigInfoMapper;
    @Resource
    private GameRtpInfoMapper gameRtpInfoMapper;

    @Resource
    RedisUtil redisUtil;
    //TODO TEST
    @Value("${game.pgBaseUrl}")
    String pgBaeUrl;
    @Value("${game.ppGameBaseUrl}")
    String ppGameBaseUrl;
    @Value("${game.t1GameBaseUrl}")
    String t1GameBaseUrl;
    @Value("${game.fcGameBaseUrl}")
    String fcGameBaseUrl;
    @Value("${game.tadaGameBaseUrl}")
    String tadaGameBaseUrl;
    @Value("${game.jiliGameBaseUrl}")
    String jiliGameBaseUrl;
    @Value("${game.sboGameBaseUrl}")
    String sboGameBaseUrl;
    @Value("${game.cq9GameBaseUrl}")
    String cq9GameBaseUrl;
    @Value("${game.bpGameBaseUrl}")
    String bpgGameBaseUrl;
    @Value("${game.lotteryGameBaseUrl}")
    String lotteryGameBaseUrl;
    @Value("${game.pg2GameBaseUrl}")
    String pg2BaeUrl;
    @Value("${game.liveGameBaseUrl}")
    String liveGameBaseUrl;
    @Value("${game.wcasinoGameBaseUrl}")
    String wcasinoGameBaseUrl;
    @Value("${game.megaH5GameBaseUrl}")
    String megaH5GameBaseUrl;

    //TODO PROD!!!!!!!
    @Value("${prod-game.pgBaseUrl}")
    String pgProdBaeUrl;
    @Value("${prod-game.ppGameBaseUrl}")
    String ppProdGameBaseUrl;
    @Value("${prod-game.t1GameBaseUrl}")
    String t1ProdGameBaseUrl;
    @Value("${prod-game.fcGameBaseUrl}")
    String fcProdGameBaseUrl;
    @Value("${prod-game.tadaGameBaseUrl}")
    String tadaProdGameBaseUrl;
    @Value("${prod-game.jiliGameBaseUrl}")
    String jiliProdGameBaseUrl;
    @Value("${prod-game.sboGameBaseUrl}")
    String sboProdGameBaseUrl;
    @Value("${prod-game.cq9GameBaseUrl}")
    String cq9ProdGameBaseUrl;
    @Value("${prod-game.bpGameBaseUrl}")
    String bpgProdGameBaseUrl;
    @Value("${prod-game.pg2ProdGameBaseUrl}")
    String pg2ProdGameBaseUrl;
    @Value("${prod-game.liveProdGameBaseUrl}")
    String liveProdGameBaseUrl;
    @Value("${prod-game.wcasinoProdGameBaseUrl}")
    String wcasinoProdGameBaseUrl;
    @Value("${prod-game.megaH5ProGameBaseUrl}")
    String megaH5ProGameBaseUrl;
    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplate") // 表示根据名称来找bean
    private RestTemplate restTemplate;

    @Autowired(required = false) // 这个可以解决idea报错
    @Qualifier("restTemplateOfServe") // 表示根据名称来找bean
    private RestTemplate restTemplateOfServe;

    @Override
    //@Cacheable(value = CacheConstant.API_GAME_CATEGORY_LIST_CACHE, key = "1", unless = "#result == null or #result.size()==0 ")
    public List<GameCategoryOutDto> getGameCategoryList() {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        return gameCategoryGameMapper.getGameCategoryList(agent.getId());
    }

    @Override
    public List<GameCategoryOutDto> getHomeGameCatetroyAndBrand() {
        AgentInfo agent = ThreadLocalUserData.getAgent();
        List<GameCategoryOutDto> dataList = new ArrayList<>();
        List<GameCategoryOutDto> list = gameCategoryGameMapper.getGameCategoryList(agent.getId());
        List<GameBrandOutDto> bradlist = gameBrandService.getBrandList(ThreadLocalUserData.getAgent().getId());
        for (GameCategoryOutDto gameCategoryOutDto : list) {
            List<GameBrandOutDto> cList = new ArrayList<>();
            for (GameBrandOutDto gameBrandOutDto : bradlist) {
                if (!gameBrandOutDto.getIsHot()) {
                    continue;
                }
                String category = gameBrandOutDto.getGameCategory().replaceAll(" ", "");
                if (com.game.utils.StringUtils.isNotBlank(category)) {
                    String[] categorys = category.split(",");
                    List<String> cs = Arrays.asList(categorys);
                    if (cs.contains(gameCategoryOutDto.getId().toString())) {
                        cList.add(gameBrandOutDto);
                    }
                }
            }
            if (cList.size() > 0) {
                gameCategoryOutDto.setHotBrandList(cList);
                dataList.add(gameCategoryOutDto);
            }
        }
        return dataList;
    }

    @Override
    public List<GameOrBrandDtoOut> getGameList(Long agentId, Integer categoryId, Integer brandId, String cacheKey) {
        List<GameOrBrandDtoOut> list = new ArrayList<>();
        if (categoryId == 0 && brandId == 0) {
            list = getHotGameList(agentId);
        } else {
            List<GameInfoEntity> gameList = gameListService.gameList(agentId, brandId);
            List<AgentGameEntity> agentGameList = gameListService.agentGameList(agentId);
            for (GameInfoEntity gameInfoEntity : gameList) {
                if (gameInfoEntity.getGameCategory().equals(categoryId)) {
                    GameOrBrandDtoOut out = new GameOrBrandDtoOut(gameInfoEntity);
                    Boolean isClose = false;
                    for (AgentGameEntity agentGameEntity : agentGameList) {
                        if (agentGameEntity.getGameRealId().equals(gameInfoEntity.getId())) {
                            out.setGameOrder(agentGameEntity.getGameOrder());
                            out.setIsHot(agentGameEntity.getIsHot());
                            isClose = agentGameEntity.getGameStatus();
                        }
                    }
                    if (!isClose) {
                        if (out.getIsHot() == null) {
                            out.setIsHot(false);
                        }
                        list.add(out);
                    }
                }
            }
        }
        if (GameConstants.GAME_CATEGORY_LOTTERY.equals(categoryId) && GameConstants.GAME_TYPE_LOTTERY.equals(brandId)) {
            list = processLottery(list);
        }
        //排序
        //list.sort(Comparator.comparing(GameOrBrandDtoOut::getGameOrder));
        list.sort(Comparator.comparing(GameOrBrandDtoOut::getGameOrder));
        list.sort(Comparator.comparing(GameOrBrandDtoOut::getIsHot).reversed());
        return list;
    }

    /**
     * 处理为彩票的游戏节点
     *
     * @param gameNodeConfigList 所有游戏节点
     * @return 处理后的游戏节点
     */
    public List<GameOrBrandDtoOut> processLottery(List<GameOrBrandDtoOut> gameNodeConfigList) {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();
        String nowStr = now.format(dateTimeFormatter);
        Map<String, LotteryNodeFetchOutDto> lotteryNodeFetchOutDtoMap = null;
        for (GameOrBrandDtoOut gameNodeConfig : gameNodeConfigList) {
            if (gameNodeConfig.getType() == 2 && gameNodeConfig.getGameCategory() != null && gameNodeConfig.getGameCategory().equals(GAME_CATEGORY_LOTTERY)) {
                if (lotteryNodeFetchOutDtoMap == null) {
                    try {
                        lotteryNodeFetchOutDtoMap = getTblLotteryList();
                    } catch (Exception e) {
                        log.error(e.getMessage(), e);
                    }
                }
                if (lotteryNodeFetchOutDtoMap != null && lotteryNodeFetchOutDtoMap.containsKey(gameNodeConfig.getGameId())) {
                    lotteryNodeFetchOutDtoMap.get(gameNodeConfig.getGameId()).setServerNowTime(nowStr);
                    LotteryNodeFetchOutDto lotteryNodeFetchOutDto = lotteryNodeFetchOutDtoMap.get(gameNodeConfig.getGameId());
                    gameNodeConfig.setLotteryNodeFetchOutDto(lotteryNodeFetchOutDto);
                    if (lotteryNodeFetchOutDto.getLotteryStopTime() != null) {
                        try {
                            LocalDateTime stop = LocalDateTime.parse(lotteryNodeFetchOutDto.getLotteryStopTime(), dateTimeFormatter);
                            long seconds = Duration.between(now, stop).getSeconds();
                            if (seconds > 0) {
                                gameNodeConfig.setGameOrder(seconds - (60 * 60 * 24 * 365));
                            }
                        } catch (Exception ignored) {

                        }
                    }
                }
            }
        }
        return gameNodeConfigList;
    }

    public Map<String, LotteryNodeFetchOutDto> getTblLotteryList() {
        String url = lotteryGameBaseUrl + "/common/lottery/getLotteryList";
        ResponseEntity<JSONObject> rsp = restTemplateOfServe.getForEntity(url, JSONObject.class);
        JSONObject body = rsp.getBody();
        List<LotteryNodeFetchOutDto> lotteryGameList = body.getJSONArray("result").toJavaList(LotteryNodeFetchOutDto.class);
        return new HashMap<String, LotteryNodeFetchOutDto>() {{
            lotteryGameList.forEach(x -> put(x.getGameId(), x));
        }};
    }

    @Override
    public List<GameOrBrandDtoOut> getHotGameList(Long agentId) {
        String cacheKey = CacheConstant.API_GAME_AGENT_HOT_LIST_CACHE + agentId;
        List<GameOrBrandDtoOut> list = new ArrayList<>();
        List<GameInfoEntity> gamelist = new ArrayList<>();
        if (redisUtil.hasKey(cacheKey)) {
            Object obj = redisUtil.get(cacheKey);
            if (obj != null) {
                gamelist = JSONArray.parseArray(obj.toString(), GameInfoEntity.class);
            }
        } else {
            gamelist = agentGameMapper.queryAgentHotGameList(agentId);
            if (gamelist != null && !gamelist.isEmpty()) {
                redisUtil.set(cacheKey, JSONObject.toJSONString(gamelist));
            }
        }
        assert gamelist != null;
        for (GameInfoEntity gameInfoEntity : gamelist) {
            GameOrBrandDtoOut data = new GameOrBrandDtoOut(gameInfoEntity);
            data.setIsHot(true);
            list.add(data);
        }
        return list;
    }

/*    @Override
    public List<GameOrBrandDtoOut> searchGameList(String gameName) {
        if(StringUtils.isBlank(gameName)){
            return new ArrayList<>();
        }
        Long agentId=ThreadLocalUserData.getAgent().getId();
        List<GameOrBrandDtoOut> list=gameListService.queryGameListForAll(agentId);
        List<GameOrBrandDtoOut> outs=new ArrayList<>();
        gameName=gameName.replaceAll(" ","").toLowerCase(Locale.ROOT);
        for (GameOrBrandDtoOut game : list) {
            String name=game.getName().replaceAll(" ","").toLowerCase(Locale.ROOT);
            if(name.indexOf(gameName)!=-1){
                outs.add(game);
            }
        }
        return outs;
    }*/

    @Override
    public String getGameLink(GetGameLinkInDto dto, HttpServletRequest request) {
        PlayerRedisEntity player = ThreadLocalUserData.getUser();
        BrazilPlayerInfo outDto = player.getPlayerInfo();
        //禁止游戏状态
        if(outDto.getGameStatus()!=null&&outDto.getGameStatus()){
            throw new ServiceBaseException(ServiceErrorCode.ERROR1106);
        }
//        if (outDto.getDepositNum() == null || outDto.getDepositNum() <= 0) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1077);
//        }
//        if (outDto.getTotalin() == null || outDto.getTotalin().compareTo(BigDecimal.ZERO) < 1) {
//            throw new ServiceBaseException(ServiceErrorCode.ERROR1077);
//        }
        Boolean isTest = outDto.getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST);
        String url;
        try {
            switch (dto.getGameBrand()) {
                case 1:
                    url = String.format("https://4d.slotvip365.com/#/index?memberUsername=%s&userToken=%s&redirectGameId=%s&redirectGameCode=%s&redirectPeriode=%s&lang=id-id&redirectUrl=%s"
                            , player.getVCustId(), player.getToken(), dto.getGameId(), dto.getGameCode(), dto.getGamePeriode(), dto.getReturnUrl());
                    break;
                //获取pg游戏链接
                case 2:
                    GameInfoSwitchingEntity gameInfoSwitchingEntity = this.queryGameSwitchingInfo(ThreadLocalUserData.getAgent().getId(), dto.getGameId(), dto.getGameBrand());
                    if (gameInfoSwitchingEntity != null) {
                        String pg2Url = (isTest ? pg2BaeUrl : pg2ProdGameBaseUrl) + "/getPgLaunchUrl";
                        url = getPg2GameUrl(pg2Url, player, dto, gameInfoSwitchingEntity);
                    } else {
                        String pgUrl = (isTest ? pgBaeUrl : pgProdBaeUrl) + "/url/getNewPgUrl";
                        url = getPgGameUrl(pgUrl, player, dto, request);
                    }
                    break;
                case 3:
                    GameInfoSwitchingEntity gameInfoSwitchingPp = this.queryGameSwitchingInfo(ThreadLocalUserData.getAgent().getId(), dto.getGameId(), dto.getGameBrand());
                    if (gameInfoSwitchingPp != null) {
                        String pg2Url = (isTest ? pg2BaeUrl : pg2ProdGameBaseUrl) + "/getPgLaunchUrl";
                        url = getPg2GameUrl(pg2Url, player, dto, gameInfoSwitchingPp);
                    } else {
                        String ppUrl = (isTest ? ppGameBaseUrl : ppProdGameBaseUrl) + "/getPpUrl";
                        url = getPpGameUrl(ppUrl, player, dto, request);
                    }
                    break;
                case 4:
                    String t1Url = (isTest ? t1GameBaseUrl : t1ProdGameBaseUrl) + "/gameLogin";
                    url = getT1GameUrl(t1Url, player, dto, request);
                    break;
                case 5:
                    String fcUrl = (isTest ? fcGameBaseUrl : fcProdGameBaseUrl) + "/gameLogin";
                    url = getFcGameUrl(fcUrl, player, dto, request);
                    break;
                case 6:
                    String tadaUrl = (isTest ? tadaGameBaseUrl : tadaProdGameBaseUrl) + "/gameLogin";
                    url = getTadaGameUrl(tadaUrl, player, dto, request);
                    break;
                case 7:
                    String jiliUrl = (isTest ? jiliGameBaseUrl : jiliProdGameBaseUrl) + "/gameLogin";
                    url = getTadaGameUrl(jiliUrl, player, dto, request);
                    break;
                case 8:
                    String sboUrl = (isTest ? sboGameBaseUrl : sboProdGameBaseUrl) + "/api/sbo/getSboGameUrl";
                    url = getSboGameUrl(sboUrl, player, dto, request);
                    break;
                case 9:
                    String cq9Url = (isTest ? cq9GameBaseUrl : cq9ProdGameBaseUrl) + "/getGameLink";
                    url = getcq9GameUrl(cq9Url, player, dto, request);
                    break;
                case 10:
                    String bpgUrl = (isTest ? bpgGameBaseUrl : bpgProdGameBaseUrl) + "/getGameUrl";
                    url = getBpGameUrl(bpgUrl, player, dto, request);
                    break;
                case 12:
                    String liveUrl = (isTest ? liveGameBaseUrl : liveProdGameBaseUrl) + "/getGameLogin";
                    url = getLiveGameUrl(liveUrl, player, dto);
                    break;
                case 13:
                    String wcasinoUrl = (isTest ? wcasinoGameBaseUrl : wcasinoProdGameBaseUrl) + "/gameLogin";
                    url = getWcasinoGameUrl(wcasinoUrl, player, dto);
                    break;
                case 14:
                    String megaH5Url = (isTest ? megaH5GameBaseUrl : megaH5ProGameBaseUrl) + "/getLogin";
                    url = getMegaH5GameUrl(megaH5Url, player, dto);
                    break;
                default:
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1051);
            }
            return url;
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceBaseException(ServiceErrorCode.ERROR1073);
        }
    }


    private String getPgGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto, HttpServletRequest httpServletRequest) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        GetPgGameLinkReqDto reqDto = new GetPgGameLinkReqDto();
        reqDto.setPlayerId(player.getPlayerId());
        reqDto.setAid(player.getAgentId());
        reqDto.setGameCode(dto.getGameId());
        reqDto.setLanguage(dto.getLanguage());
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .addHeader("Origin", httpServletRequest.getHeader("Origin"))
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

    private String getPpGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto, HttpServletRequest httpServletRequest) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        JSONObject reqDto = new JSONObject();
        reqDto.put("languageCode", dto.getLanguage());
        reqDto.put("gameId", dto.getGameId());
        reqDto.put("homeLink", dto.getReturnUrl());
        reqDto.put("gameBrand", dto.getGameBrand());
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .addHeader("Origin", httpServletRequest.getHeader("Origin"))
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


    private String getT1GameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto, HttpServletRequest httpServletRequest) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        JSONObject reqDto = new JSONObject();
        reqDto.put("gameCode", dto.getGameCode());
        reqDto.put("language", dto.getLanguage());
        reqDto.put("homeLink", dto.getReturnUrl());
        reqDto.put("trial", dto.getTrial());
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .addHeader("Origin", httpServletRequest.getHeader("Origin"))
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

    private String getFcGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto, HttpServletRequest httpServletRequest) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        JSONObject reqDto = new JSONObject();
        reqDto.put("gameCode", dto.getGameCode());
        reqDto.put("language", dto.getLanguage());
        reqDto.put("returnUrl", dto.getReturnUrl());
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .addHeader("Origin", httpServletRequest.getHeader("Origin"))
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

    private String getTadaGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto, HttpServletRequest httpServletRequest) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        JSONObject reqDto = new JSONObject();
        reqDto.put("gameCode", dto.getGameCode());
        reqDto.put("language", dto.getLanguage());
        reqDto.put("returnUrl", dto.getReturnUrl());
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .addHeader("Origin", httpServletRequest.getHeader("Origin"))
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

    private String getSboGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto, HttpServletRequest httpServletRequest) {
        OkHttpClient.Builder builder =
                new OkHttpClient.Builder()
                        .callTimeout(300, TimeUnit.SECONDS);
        JSONObject reqDto = new JSONObject();
        reqDto.put("portfolio", dto.getGameCode());
        reqDto.put("gameId", dto.getGameId());
        reqDto.put("lang", dto.getLanguage());
        reqDto.put("device", dto.getIngress().equals("1") ? "d" : "m");
        RequestBody body = RequestBody.create(MediaType.parse("application/json; charset=utf-8"), JSONObject.toJSONString(reqDto));
        Request request = new Request.Builder()
                .url(reqUrl)
                .addHeader(StaticConstant.X_ACCESS_TOKEN, player.getToken())
                .addHeader("Origin", httpServletRequest.getHeader("Origin"))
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


    private String getcq9GameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto, HttpServletRequest httpServletRequest) {
        JSONObject reqDto = new JSONObject();
        reqDto.put("gameHall", "cq9");
        reqDto.put("gameCode", dto.getGameCode());
        reqDto.put("gamePlat", StringUtils.isNotBlank(dto.getIngress()) && dto.getIngress().equals("1") ? "web" : "mobile");
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(reqDto, httpHeaders);

        ResponseEntity<JSONObject> response = restTemplate.postForEntity(reqUrl, entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        return result.getString("result");
    }

    private String getLiveGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto) {
        JSONObject reqDto = new JSONObject();
        reqDto.put("lang", dto.getLanguage());
        reqDto.put("gameCode", dto.getGameId());
        reqDto.put("playerId", player.getPlayerId());
        reqDto.put("ip", ThreadLocalUserData.getUserIp());
        reqDto.put("currency", player.getCurrency());
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(reqDto, httpHeaders);
        ResponseEntity<JSONObject> response = restTemplate.postForEntity(reqUrl, entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        return result.getString("result");
    }

    private String getWcasinoGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto) {
        JSONObject reqDto = new JSONObject();
        reqDto.put("device", dto.getIngress());
        reqDto.put("returnUrl", dto.getReturnUrl());
        reqDto.put("gameCode", dto.getGameCode());

        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(reqDto, httpHeaders);
        ResponseEntity<JSONObject> response = restTemplate.postForEntity(reqUrl, entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        return result.getString("result");
    }

    private String getMegaH5GameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto) {
        JSONObject reqDto = new JSONObject();
        reqDto.put("gameName", dto.getGameCode());
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(reqDto, httpHeaders);
        ResponseEntity<JSONObject> response = restTemplateOfServe.postForEntity(reqUrl, entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        return result.getString("result");
    }

    private String getBpGameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto, HttpServletRequest httpServletRequest) {

        JSONObject reqDto = new JSONObject();
        reqDto.put("lang", dto.getLanguage());
        reqDto.put("gameCode", dto.getGameCode());
        reqDto.put("playerId", player.getPlayerId());
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(reqDto, httpHeaders);

        ResponseEntity<JSONObject> response = restTemplate.postForEntity(reqUrl, entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            log.error(result.toJSONString());
            throw new ServiceException(result.getString("message"));
        }
        return result.getString("result");
    }

    private String getPg2GameUrl(String reqUrl, PlayerRedisEntity player, GetGameLinkInDto dto, GameInfoSwitchingEntity gameInfoSwitchingEntity) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("userId", player.getPlayerId());
        jsonObject.put("userName", player.getCustId());
        jsonObject.put("currency", player.getCurrency());
        jsonObject.put("language", dto.getLanguage());
        jsonObject.put("gameCode", gameInfoSwitchingEntity.getPId());
        HttpHeaders headers = new HttpHeaders();
        headers.add(StaticConstant.X_ACCESS_TOKEN, player.getToken());
        //添加
        HttpEntity entity = new HttpEntity(jsonObject, headers);
        ResponseEntity<JSONObject> response = restTemplate.postForEntity(reqUrl, entity, JSONObject.class);
        JSONObject result = response.getBody();
        if (!result.getBoolean("success")) {
            throw new ServiceException(result.getString("message"));
        }
        log.info("result{}", result);
        return result.getJSONObject("result").getString("pgUrl");
    }

    @Override
    public List<GameBrandSelectListOutDto> queryBrandSelectList() {
        List<GameBrandOutDto> brand = gameBrandService.getBrandList(ThreadLocalUserData.getAgent().getId());
        List<GameBrandSelectListOutDto> outDtos = new ArrayList<>();
        for (GameBrandOutDto gameBrandOutDto : brand) {
            GameBrandSelectListOutDto dto = new GameBrandSelectListOutDto();
            dto.setBrandId(gameBrandOutDto.getId());
            dto.setBrandName(gameBrandOutDto.getName());
            dto.setImage(gameBrandOutDto.getImage());
            dto.setIcon(gameBrandOutDto.getIcon());
            outDtos.add(dto);
        }
        return outDtos;
    }

    @Override
    public QueryGamePrizePoolOutDto queryGamePrizePool() {
        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
        String currency = agentInfo.getCurrencyCode();
        QueryGamePrizePoolOutDto dto = new QueryGamePrizePoolOutDto();
        //返回类型

        Object obj = redisUtil.get(GamePrizeJob.gamePrizePoolKey + ":" + currency);
        BigDecimal gamePrizePoolAmount = obj == null ? BigDecimal.ZERO : new BigDecimal(obj.toString());
        BigDecimal poolAmount = gamePrizePoolAmount;
        //设置热门游戏图标
        List<GameOrBrandDtoOut> gameList = this.getGameList(agentInfo.getId(), 0, 0, null);
        List<String> list = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            list.add(gameList.get(i).getImage());
        }
        dto.setGameImgs(list);
        dto.setPrizePool(poolAmount);
        return dto;
    }

    @Override
    public Map<Integer, List<GameOrBrandDtoOut>> queryHomeHotGameList() {
        //获取品牌列表
        List<GameBrandOutDto> brand = gameBrandService.getBrandList(ThreadLocalUserData.getAgent().getId());
        Map<Integer, List<GameOrBrandDtoOut>> map = new LinkedHashMap<>();
        Long agentId = ThreadLocalUserData.getAgent().getId();
        if (brand != null && brand.size() > 0) {
            //添加热门游戏
            map.put(0, getHotGameList(agentId));
            //代理游戏列表
            List<AgentGameEntity> agentGameList = gameListService.agentGameList(agentId);
            for (GameBrandOutDto gameBrandOutDto : brand) {
                //只获取热门的分类
                Integer brandId = gameBrandOutDto.getId();
                if (gameBrandOutDto.getIsHot()) {
                    List<GameInfoEntity> gameList = gameListService.gameList(agentId, brandId);
                    List<GameOrBrandDtoOut> dtos = new ArrayList<>();
                    for (GameInfoEntity gameInfoEntity : gameList) {
                        for (AgentGameEntity agentGameEntity : agentGameList) {
                            if (agentGameEntity.getGameRealId().equals(gameInfoEntity.getId()) && agentGameEntity.getIsHot()) {
                                GameOrBrandDtoOut dto = new GameOrBrandDtoOut(gameInfoEntity);
                                dto.setIsHot(agentGameEntity.getIsHot());
                                dtos.add(dto);
                            }

                        }
                    }
                    map.put(brandId, dtos);
                }
            }
        }
        return map;
    }

    @Override
    public List<GameHomeHotGameOutDto> queryHomeHotGameList2() {
        //获取品牌列表
        List<GameBrandOutDto> brand = gameBrandService.getBrandList(ThreadLocalUserData.getAgent().getId());
        Long agentId = ThreadLocalUserData.getAgent().getId();
        List<GameHomeHotGameOutDto> outList = new ArrayList<>();
        if (brand != null && brand.size() > 0) {
            //添加热门游戏
            GameHomeHotGameOutDto outDto = new GameHomeHotGameOutDto();
            outDto.setGameBrand(0);
            outDto.setSort(0);
            outDto.setDtos(getHotGameList(agentId));
            outList.add(outDto);
            //代理游戏列表
            List<AgentGameEntity> agentGameList = gameListService.agentGameList(agentId);
            for (GameBrandOutDto gameBrandOutDto : brand) {
                //只获取热门的分类
                Integer brandId = gameBrandOutDto.getId();
                if (gameBrandOutDto.getIsHot()) {
                    List<GameInfoEntity> gameList = gameListService.gameList(agentId, brandId);
                    List<GameOrBrandDtoOut> dtos = new ArrayList<>();
                    for (GameInfoEntity gameInfoEntity : gameList) {
                        for (AgentGameEntity agentGameEntity : agentGameList) {
                            if (agentGameEntity.getGameRealId().equals(gameInfoEntity.getId()) && agentGameEntity.getIsHot()) {
                                GameOrBrandDtoOut dto = new GameOrBrandDtoOut(gameInfoEntity);
                                dto.setIsHot(agentGameEntity.getIsHot());
                                dtos.add(dto);
                            }

                        }
                    }
                    GameHomeHotGameOutDto outDto1 = new GameHomeHotGameOutDto();
                    outDto1.setGameBrand(brandId);
                    outDto1.setSort(gameBrandOutDto.getBrandOrder());
                    outDto1.setDtos(dtos);
                    outDto1.setBrandImg(gameBrandOutDto.getImage());
                    outList.add(outDto1);
                }
            }
        }
        outList.sort(Comparator.comparing(GameHomeHotGameOutDto::getSort));
        return outList;
    }

    @Override
    public GameRtpConfigOutDto queryGameRtpConfig(Long agentId) {
        if (agentId == null) {
            return null;
        }
        GameRtpConfigInfo configInfo = gameRtpConfigInfoMapper.selectOne(
                new LambdaQueryWrapper<GameRtpConfigInfo>()
                        .eq(GameRtpConfigInfo::getAgentId, agentId)
        );
        if (configInfo == null) {
            return null;
        }
        GameRtpConfigOutDto outDto = new GameRtpConfigOutDto();
        BeanUtils.copyProperties(configInfo, outDto);
        if (StringUtils.isNotBlank(configInfo.getGameBrandImgs())) {
            List<String> list = Arrays.asList(configInfo.getGameBrandImgs().split(","));
/*            for (int i = 0; i < list.size(); i++) {
                String item=list.get(i);
                if(item.indexOf("images/")==-1){
                    item="images/"+item;
                }
                list.set(i,item);
            }*/
            outDto.setGameBrandImgs(list);
        }
        return outDto;
    }

    @Override
    public List<GameRtpGameInfoOutDto> queryRtpGameList(Long agentId) {
        if (agentId == null) {
            return null;
        }

        String cacheKey = CacheConstant.API_GAME_AGENT_LIST_RTP_CACHE + agentId;
        Object obj = redisUtil.get(cacheKey);
        List<GameRtpGameInfoOutDto> list;
        if (obj != null) {
            list = JSONArray.parseArray(obj.toString(), GameRtpGameInfoOutDto.class);
        } else {
            list = gameRtpInfoMapper.queryList(agentId);
            list.forEach(item -> {
                item.setWinloseRate(RandomUtils.makeRandom(Float.parseFloat("10"), Float.parseFloat("100"), 3).toString());
            });
            redisUtil.set(cacheKey, JSONObject.toJSONString(list), 60);
        }
       /* list.forEach(item->{
            item.setWinloseRate(RandomUtils.makeRandom( Float.parseFloat("10"),Float.parseFloat("100"),3).toString());
        });*/
        return list;
    }

    private GameInfoSwitchingEntity queryGameSwitchingInfo(Long agentId, String gameId, Integer gameBrand) {

        //品牌KEK
        String brandKey = CacheConstant.BRAZIL_GAME_CONVERSION_BRAND_CONFIGURATION + agentId;
        Object obj = redisUtil.get(brandKey);
        List<GameBrandSwitchingEntity> gameBrandSwitchingEntityList;
        if (obj != null) {
            gameBrandSwitchingEntityList = JSONArray.parseArray(obj.toString(), GameBrandSwitchingEntity.class);
        } else {
            gameBrandSwitchingEntityList = gameBrandSwitchingMapper.queryList(agentId);
            redisUtil.set(brandKey, JSONObject.toJSONString(gameBrandSwitchingEntityList));
        }

        if (CollectionUtils.isEmpty(gameBrandSwitchingEntityList)) {
            return null;
        }

        GameBrandSwitchingEntity gameBrandSwitchingEntity = null;
        for (GameBrandSwitchingEntity item : gameBrandSwitchingEntityList) {
            if (item.getRealBrandId().equals(gameBrand) && item.getAvailable()) {
                gameBrandSwitchingEntity = item;
            }
        }
        if (ObjectUtils.isEmpty(gameBrandSwitchingEntity)) {
            return null;
        }

        //游戏KEK
        String cacheKey = CacheConstant.BRAZIL_GAME_CONVERSION_CONFIGURATION + agentId + ":" + gameBrandSwitchingEntity.getBrandId();
        Object objs = redisUtil.get(cacheKey);
        List<GameInfoSwitchingEntity> gameInfoSwitchingEntityList;

        if (objs != null) {
            gameInfoSwitchingEntityList = JSONArray.parseArray(objs.toString(), GameInfoSwitchingEntity.class);
        } else {
            gameInfoSwitchingEntityList = gameInfoSwitchingMapper.queryList(agentId, gameBrandSwitchingEntity.getBrandId());
            redisUtil.set(cacheKey, JSONObject.toJSONString(gameInfoSwitchingEntityList));
        }

        GameInfoSwitchingEntity gameInfoSwitchingEntity = null;
        for (GameInfoSwitchingEntity item : gameInfoSwitchingEntityList) {
            if (item.getGameBrand().equals(gameBrandSwitchingEntity.getBrandId()) && item.getRealGameId().equals(gameId) && item.getAvailable() && !item.getIsMaintain()) {
                gameInfoSwitchingEntity = item;
            }
        }
        return gameInfoSwitchingEntity;
    }

}
