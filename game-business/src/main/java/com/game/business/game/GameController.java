//package com.game.business.game;
//
//import com.baomidou.mybatisplus.core.metadata.IPage;
//import com.game.business.base.job.GamePrizeJob;
//import com.game.business.game.brand.GameBrandService;
//import com.game.business.game.dto.*;
//import com.game.common.annotation.token.PassToken;
//import com.game.config.ThreadLocalUserData;
//import com.game.utils.RedisUtil;
//import com.game.utils.StringUtils;
//import com.game.utils.formatting.ProResult;
//import io.swagger.annotations.Api;
//import io.swagger.annotations.ApiOperation;
//import io.swagger.annotations.ApiParam;
//import org.jeecg.modules.system.dto.GameRtpGameInfoOutDto;
//import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
//import org.springframework.web.bind.annotation.*;
//
//import javax.annotation.Resource;
//import javax.servlet.http.HttpServletRequest;
//import java.util.ArrayList;
//import java.util.Arrays;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("game")
//@Api(tags = "游戏相关")
//public class GameController {
//
//    @Resource
//    GameService gameService;
//
//    @Resource
//    GameListService gameListService;
//    @Resource
//    GameBrandService gameBrandService;
//
//    @PassToken
//    @ApiOperation(value = "获取游戏第一级 游戏分类", notes = "获取游戏第二级 游戏分类")
//    @GetMapping("getGameCategoryList")
//    public ProResult<List<GameCategoryOutDto>> getGameCategoryList() {
//        return ProResult.success(gameService.getGameCategoryList());
//    }
//
//    @PassToken
//    @ApiOperation(value = "获取首页排版风格-分类包含热门品牌", notes = "获取首页排版风格 分类包含热门品牌")
//    @GetMapping("getHomeGameCatetroyAndBrand")
//    public ProResult<List<GameCategoryOutDto>> getHomeGameCatetroyAndBrand() {
//        return ProResult.success(gameService.getHomeGameCatetroyAndBrand());
//    }
//
//    @PassToken
//    @ApiOperation(value = "获取游戏第二级 游戏品牌", notes = "获取游戏第二级 游戏品牌")
//    @GetMapping("getBrandList")
//    public ProResult<List<GameBrandOutDto>> getBrandList(@ApiParam("游戏分类id") Integer categoryId) {
//        List<GameBrandOutDto> list = gameBrandService.getBrandList(ThreadLocalUserData.getAgent().getId());
//        if(categoryId==null){
//            return ProResult.success(list);
//        }
//        List<GameBrandOutDto> outDtos = new ArrayList<>();
//        for (GameBrandOutDto gameBrandOutDto : list) {
//            String category = gameBrandOutDto.getGameCategory().replaceAll(" ", "");
//            if (StringUtils.isNotBlank(category)) {
//                String[] categorys = category.split(",");
//                List<String> cs = Arrays.asList(categorys);
//                if (cs.contains(categoryId.toString())) {
//                    outDtos.add(gameBrandOutDto);
//                }
//            }
//        }
//        return ProResult.success(outDtos);
//    }
//
//    @PassToken
//    @ApiOperation(value = "获取游戏第三级 游戏", notes = "获取游戏第三级 游戏")
//    @GetMapping("getGameList")
//    public ProResult<List<GameOrBrandDtoOut>> getGameList(@ApiParam("游戏分类id") Integer categoryId, @ApiParam("游戏品牌id") Integer brandId) {
//        AgentInfo agentInfo = ThreadLocalUserData.getAgent();
//        String cacheKey = agentInfo.getId() + ":" + categoryId + ":" + brandId;
//        return ProResult.success(gameService.getGameList(agentInfo.getId(), categoryId, brandId, cacheKey));
//    }
//
//    @GetMapping("getGameLink")
//    @ApiOperation(value = "获取游戏跳转链接", notes = "获取游戏跳转链接")
//    public ProResult<String> getGameLink(GetGameLinkInDto dto, HttpServletRequest request) {
//        return ProResult.success(gameService.getGameLink(dto,request));
//    }
//
//    @GetMapping("queryBrandSelectList")
//    @PassToken
//    @ApiOperation(value = "获取游戏品牌下拉列表", notes = "获取游戏品牌下拉列表")
//    public ProResult<List<GameBrandSelectListOutDto>> queryBrandSelectList() {
//        return ProResult.success(gameService.queryBrandSelectList());
//    }
//
//    @PassToken
//    @ApiOperation(value = "获取游戏奖池金额", notes = "获取游戏奖池金额")
//    @GetMapping("getGamePrizePool")
//    public ProResult<QueryGamePrizePoolOutDto> getGamePrizePool() {
//        return ProResult.success(gameService.queryGamePrizePool());
//    }
//
//    @PassToken
//    @ApiOperation(value = "新-获取首页热门游戏分类及其游戏列表", notes = "新-获取首页热门游戏分类及其游戏列表")
//    @GetMapping("queryHomeHotGameList")
//    public ProResult<Map<Integer, List<GameOrBrandDtoOut>>> queryHomeHotGameList() {
//        return ProResult.success(gameService.queryHomeHotGameList());
//    }
//
//    @PassToken
//    @ApiOperation(value = "新-获取首页热门游戏分类及其游戏列表-有序", notes = "新-获取首页热门游戏分类及其游戏列表-有序")
//    @GetMapping("queryHomeHotGameList2")
//    public ProResult<List<GameHomeHotGameOutDto>> queryHomeHotGameList2() {
//        return ProResult.success(gameService.queryHomeHotGameList2());
//    }
//
//    @PassToken
//    @ApiOperation(value = "新-游戏列表搜索、所有游戏列表", notes = "新-游戏列表搜索、所有游戏列表")
//    @GetMapping("searchGameList")
//    public ProResult<IPage<GameOrBrandDtoOut>> searchGameList(QueryAllGameInDto dto) {
//        return ProResult.success(gameListService.queryGameListForAll(dto));
//    }
//
//
//    @PassToken
//    @ApiOperation(value = "RTP-查询配置信息", notes = "RTP-查询配置信息")
//    @GetMapping("queryGameRtpConfig")
//    public ProResult<GameRtpConfigOutDto> queryGameRtpConfig() {
//        return ProResult.success(gameService.queryGameRtpConfig(ThreadLocalUserData.getAgent().getId()));
//    }
//
//    @PassToken
//    @ApiOperation(value = "RTP-游戏列表查询", notes = "RTP-游戏列表查询")
//    @GetMapping("queryRtpGameList")
//    public ProResult<List<GameRtpGameInfoOutDto>> queryRtpGameList() {
//        return ProResult.success(gameService.queryRtpGameList(ThreadLocalUserData.getAgent().getId()));
//    }
//
//
//    @Resource
//    private RedisUtil redisUtil;
//
//    @PassToken
//    @ApiOperation(value = "JACKPOT-设置扣减奖池概率", notes = "JACKPOT-设置扣减奖池概率")
//    @GetMapping("setJackpotRate")
//    public ProResult<?> setJackpotRate(@RequestParam Integer rate) {
//        redisUtil.set(GamePrizeJob.gamePrizePoolKey_debutOdd,rate);
//        return ProResult.success();
//    }
//
//
//}
