package com.game.brazil.web;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.config.SystemConfigService;
import com.game.brazil.game.dto.*;
import com.game.brazil.user.dto.*;
import com.game.business.game.mapper.GameAgentGameMapper;
import com.game.business.webConfig.WebConfigService;
import com.game.business.webConfig.dto.out.WebConfigOutDto;
import com.game.config.ThreadLocalUserData;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.system.entity.brazil.BrazilCoinConfig;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;
import org.jeecg.modules.system.entity.brazil.GameBrandEntity;
import org.jeecg.modules.system.entity.brazil.GameCategoryEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilCoinConfigMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPayBankLimitMapper;
import org.jeecg.modules.system.mapper.brazil.GameBrandMapper;
import org.jeecg.modules.system.mapper.brazil.GameCategoryMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.Announcement;
import org.jeecg.modules.system.mapper.brazil.area.entity.CustomerServiceConfiguration;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAnnouncementConfigMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilCustomerServiceConfigurationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

@Service
@Slf4j
public class BaseWebConfigServiceImpl implements BaseWebConfigService {

    @Resource
    private GameBrandMapper gameBrandMapper;
    @Resource
    private GameCategoryMapper gameCategoryMapper;
    @Resource
    GameAgentGameMapper gameAgentGameMapper;

    @Resource
    private BrazilAnnouncementConfigMapper brazilAnnouncementConfigMapper;

    @Resource
    private BrazilPayBankLimitMapper brazilPayBankLimitMapper;

    @Resource
    private BrazilCoinConfigMapper brazilCoinConfigMapper;

    @Resource
    private SystemConfigService systemConfigService;

    @Resource
    private BrazilCustomerServiceConfigurationMapper brazilCustomerServiceConfigurationMapper;

    @Resource
    private WebConfigService webConfigService;

    @Override
    public List<VipBottom> getVipBottom() {
        return Collections.emptyList();
    }

    @Override
    public Map<String, CustomerServiceConfiguration> queryCsList() {
        //先查主站的-主站存在 用主站的
        Long defaultAgentId = ThreadLocalUserData.getAgent().getDefaultAgentId();
        Long siteId = ThreadLocalUserData.getAgent().getSiteId();
        Map<String, CustomerServiceConfiguration> defaultMap = new HashMap<>();
        List<CustomerServiceConfiguration> defalutList = brazilCustomerServiceConfigurationMapper.selectList(
                new LambdaQueryWrapper<CustomerServiceConfiguration>()
                        .eq(CustomerServiceConfiguration::getAgentId, defaultAgentId)
                        .eq(CustomerServiceConfiguration::getSiteId, siteId)
                        .isNull(CustomerServiceConfiguration::getWorkerId)
        );
        for (CustomerServiceConfiguration customerServiceConfiguration : defalutList) {
            defaultMap.put(customerServiceConfiguration.getCustomerType(), customerServiceConfiguration);
        }

        Long workerId = ThreadLocalUserData.getHWorkerId();
        Long agentId = ThreadLocalUserData.getHAgentId() != null ? ThreadLocalUserData.getHAgentId() : ThreadLocalUserData.getAgent().getDefaultAgentId();
        try {
            PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
            workerId = playerRedisEntity.getPlayerInfo().getWorkerId();
            agentId = playerRedisEntity.getPlayerInfo().getAgentId();
        } catch (Exception e) {
            //未登录获取不到
        }
        LambdaQueryWrapper<CustomerServiceConfiguration> lambdaQueryWrapper = new LambdaQueryWrapper();
        lambdaQueryWrapper.eq(CustomerServiceConfiguration::getAgentId, agentId);
        lambdaQueryWrapper.eq(CustomerServiceConfiguration::getSiteId, siteId);
        if (workerId != null) {
            lambdaQueryWrapper.eq(CustomerServiceConfiguration::getWorkerId, workerId);
        } else {
            lambdaQueryWrapper.isNull(CustomerServiceConfiguration::getWorkerId);
        }
        lambdaQueryWrapper.orderByDesc(CustomerServiceConfiguration::getId);
        //客服链接获取
        List<CustomerServiceConfiguration> configurationList = brazilCustomerServiceConfigurationMapper.selectList(
                lambdaQueryWrapper
        );
        Map<String, CustomerServiceConfiguration> dataMap = new HashMap<>();
        for (CustomerServiceConfiguration customerServiceConfiguration : configurationList) {
            dataMap.put(customerServiceConfiguration.getCustomerType(), customerServiceConfiguration);
        }
        Map<String, CustomerServiceConfiguration> returnMap = new HashMap<>();
        List<String> keys = new ArrayList<>(Arrays.asList("Telegram", "Instagram", "WhatsApp", "Facebook", "LiveChat"));
        for (String key : keys) {
            CustomerServiceConfiguration data = defaultMap.containsKey(key) ? defaultMap.get(key) : dataMap.get(key);
            returnMap.put(key, data);
        }

        return returnMap;
    }

    @Override
    public GameBaseSetOutDto getGameBaseSet() {
        Long siteId = ThreadLocalUserData.getAgent().getSiteId();
        GameBaseSetOutDto gameBaseSetOutDto = new GameBaseSetOutDto();
//        List<BannerChartConfig> bannerChartConfigs = brazilBannerChartConfigMapper.selectList(new LambdaQueryWrapper<BannerChartConfig>()
//                .eq(BannerChartConfig::getAgentId, siteId)
//                .orderByAsc(BannerChartConfig::getActivitySort));
//        bannerChartConfigs.forEach(config -> {
//            GiftOutDto giftOutDto = new GiftOutDto();
//            giftOutDto.setId(config.getId());
//            giftOutDto.setImage(config.getActivityImg());
//            giftOutDto.setUrl(config.getActivityType());
//            giftOutDto.setTitle(config.getActivityName());
//            giftOutDto.setWeigh(config.getActivitySort());
//            gameBaseSetOutDto.getScroll().add(giftOutDto);
//
//        });
//        List<Announcement> announcementList = brazilAnnouncementConfigMapper.selectList(new LambdaQueryWrapper<Announcement>()
//                .eq(Announcement::getAgentId, siteId)
//                .isNotNull(Announcement::getActivityImg)
//                .eq(Announcement::getAnnouncementState, true)
//                .orderByAsc(Announcement::getActivitySort));
//        announcementList.forEach(announcement -> {
//            GiftOutDto giftOutDto = new GiftOutDto();
//            giftOutDto.setId(announcement.getId());
//            giftOutDto.setImage(announcement.getActivityImg());
//            giftOutDto.setUrl(announcement.getActivityType());
//            giftOutDto.setTitle(announcement.getActivityName());
//            giftOutDto.setWeigh(announcement.getActivitySort());
//            gameBaseSetOutDto.getImage_pop().add(giftOutDto);
//        });

        //webconfig 获取网站配置
        Map<String, WebConfigOutDto> map = webConfigService.webConfigList(siteId);

        gameBaseSetOutDto.getImage_other().setBoxButton("temp/menu1.642e743c87a6dceae024c8674c098c194224e754de6a5d51.gif");
        gameBaseSetOutDto.getImage_other().setLogo(map.containsKey("WEB_LOGO") ? map.get("WEB_LOGO").getValue() : "");
        gameBaseSetOutDto.getImage_other().setKefu("temp/instagram.5c91f943c28fcd5c37cfdd182f1cabbe9daa4fcf57019.gif");
        gameBaseSetOutDto.getImage_other().setTgKefu("temp/telegram.1311b4b148342ffeb72004c1a3a2ad0bf197bed1aae342.gif");
        //gameBaseSetOutDto.getBase().setJackpot(map.containsKey("JACKPOT")?map.get("JACKPOT").getValue():"");


/*        Announcement announcement = brazilAnnouncementConfigMapper.selectOne(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getAgentId, ThreadLocalUserData.getAgent().getId())
                .isNotNull(Announcement::getAnnouncementContent)
                .eq(Announcement::getAnnouncementState, true)
                .orderByAsc(Announcement::getActivitySort)
                .last(" limit 1"));*/

        BrazilPayBankLimitInfo limitInfo = brazilPayBankLimitMapper.selectOne(
                new LambdaQueryWrapper<BrazilPayBankLimitInfo>()
                        .eq(BrazilPayBankLimitInfo::getAgentId, siteId)
                        .eq(BrazilPayBankLimitInfo::getLimitType, 1));

        if (limitInfo != null) {
            gameBaseSetOutDto.getBase().setMax_add(limitInfo.getDepositMax());
            gameBaseSetOutDto.getBase().setMin_add(limitInfo.getDepositMin());
            gameBaseSetOutDto.getBase().setMax_take(limitInfo.getWithdrawMax());
            gameBaseSetOutDto.getBase().setMin_take(limitInfo.getWithdrawMin());
        }
        List<BrazilCoinConfig> list = brazilCoinConfigMapper.selectList(new LambdaQueryWrapper<BrazilCoinConfig>()
                .select(BrazilCoinConfig::getAmount, BrazilCoinConfig::getReward)
                .eq(BrazilCoinConfig::getAgentId, siteId)
                .eq(BrazilCoinConfig::getOpenStatus, true)
                .orderByAsc(BrazilCoinConfig::getAmount));
        StringBuilder addList = new StringBuilder("[");
        StringBuilder addRewardList = new StringBuilder("[");
        StringBuilder addRewardFirstDepositList = new StringBuilder("[");
        JSONObject config = systemConfigService.getSystemConfig(siteId);
        BigDecimal firstDepositRate;
        if (list != null && !list.isEmpty()) {
            //获取首充奖励配置
            //获取参数配置
            JSONObject depositConfig = config.getJSONObject("depositConfig");
            //最小充值金额
            BigDecimal minDeposit = depositConfig.getBigDecimal("first_deposit_reward_limit");
            //赠送百分比
            BigDecimal firstDepositRewardPercent = depositConfig.getBigDecimal("first_deposit_reward_percent");
            firstDepositRate = firstDepositRewardPercent;
            //最大奖励上限
            BigDecimal maxSafeAmount = depositConfig.getBigDecimal("new_user_max_safe_amount");
            for (BrazilCoinConfig brazilCoinConfig : list) {
                addList.append(brazilCoinConfig.getAmount()).append(",");
                addRewardList.append(brazilCoinConfig.getReward()).append(",");
                BigDecimal reward = BigDecimal.ZERO;
                if (brazilCoinConfig.getAmount().compareTo(minDeposit) > -1) {
                    reward = brazilCoinConfig.getAmount().multiply(
                            firstDepositRewardPercent.divide(BigDecimal.valueOf(100), 4, BigDecimal.ROUND_HALF_DOWN));
                    //判断奖励金额是否大于 最大赠送金额
                    if (reward.compareTo(maxSafeAmount) == 1) {
                        reward = maxSafeAmount;
                    }
                }
                addRewardFirstDepositList.append(reward).append(",");
            }
            addList = new StringBuilder(addList.substring(0, addList.length() - 1));
            addRewardList = new StringBuilder(addRewardList.substring(0, addRewardList.length() - 1));
            addRewardFirstDepositList = new StringBuilder(addRewardFirstDepositList.substring(0, addRewardFirstDepositList.length() - 1));

        } else {
            firstDepositRate = BigDecimal.ZERO;
        }
        addList.append("]");
        addRewardList.append("]");
        addRewardFirstDepositList.append("]");
        gameBaseSetOutDto.getBase().setAdd_list(addList.toString());
        gameBaseSetOutDto.getBase().setAdd_reward_list(addRewardList.toString());
        gameBaseSetOutDto.getBase().setAdd_reward_firstDepoist_list(addRewardFirstDepositList.toString());
        gameBaseSetOutDto.getBase().setCoin_logo("PIX");
        gameBaseSetOutDto.getBase().setPoints_luck("0");

        //gameBaseSetOutDto.getBase().setScroll_text(map.containsKey("WEB_NOTICE")?map.get("WEB_NOTICE").getValue().toString():"");
        //客服链接获取
        Map<String, CustomerServiceConfiguration> configurationList = this.queryCsList();
        for (String key : configurationList.keySet()) {
            if (key.equals("Telegram") && configurationList.get(key) != null) {
                gameBaseSetOutDto.getBase().setTelegram_server(configurationList.get(key).getAttrValue());
            } else if (key.equals("Instagram") && configurationList.get(key) != null) {
                gameBaseSetOutDto.getBase().setIns_server(configurationList.get(key).getAttrValue());
            } else if (key.equals("WhatsApp") && configurationList.get(key) != null) {
                gameBaseSetOutDto.getBase().setWhatsapp_server(configurationList.get(key).getAttrValue());
            } else if (key.equals("Facebook") && configurationList.get(key) != null) {
                gameBaseSetOutDto.getBase().setFb_server(configurationList.get(key).getAttrValue());
            } else if (key.equals("LiveChat") && configurationList.get(key) != null) {
                gameBaseSetOutDto.getBase().setLivechat_server(configurationList.get(key).getAttrValue());
            }
        }

        JSONObject baseConfig = config.getJSONObject("baseConfig");
        //首页tg群组链接
        gameBaseSetOutDto.getBase().setSupport_link(baseConfig.getString("telegram_group_link"));
        log.info(ThreadLocalUserData.getHAgentId().toString());
        gameBaseSetOutDto.getBase().setCurrency(ThreadLocalUserData.getAgent().getCurrencyCode());
        //底部导航栏按钮
//        List<WebNavigationButtonInfoOutDto> button_home=webConfigService.queryWebNavigationButtonInfo();
//        if(firstDepositRate.compareTo(BigDecimal.ZERO)==1){
//            button_home.forEach(item->{
//                if(item.getBtnLink().equals("go_deposit")&& StringUtils.isBlank(item.getTip())){
//                    item.setTip("+"+firstDepositRate.toString()+"%");
//                }
//            });
//        }
//        gameBaseSetOutDto.setButton_home(button_home);
        //网站分类
//        List<HomeCategoryDto> category_home=gameCategoryGameMapper.getGameCategoryListNew();
//        gameBaseSetOutDto.setCategory_home(category_home);

        return gameBaseSetOutDto;
    }

    @Override
    public HomeGameViewBaseDto gameView(Long siteId) {
        HomeGameViewBaseDto data = new HomeGameViewBaseDto();
        siteId = siteId == null ? ThreadLocalUserData.getAgent().getSiteId() : siteId;
        //webconfig 获取网站配置
        Map<String, WebConfigOutDto> map = webConfigService.webConfigList(siteId);
        //游戏布局排版
        Integer view = map.containsKey("WEB_HOME_LAYOUT") ? Integer.valueOf(map.get("WEB_HOME_LAYOUT").getValue()) : 0;
        data.setType(view);
        if (view == 1 || view == 5) {
            data.setGameList(getHomeGameView1());
        } else if (view == 2 || view == 3 || view == 4) {
            getHomeGameView234(data, siteId);
        }
        return data;
    }

    @Override
    public HomeGameViewBaseDto2 gameView2() {
        HomeGameViewBaseDto2 data = new HomeGameViewBaseDto2();
        Long siteId = ThreadLocalUserData.getAgent().getSiteId();
        List<GameCategoryEntity> dataList = gameCategoryMapper.getAgentGameCategory2(siteId);
        List<GameBrandEntity> gameBrandEntities2 = gameBrandMapper.getCategoryBrand(siteId, null);
        if (gameBrandEntities2 != null && !gameBrandEntities2.isEmpty()) {
            //热门品牌
            List<HomeGameViewBrandDto> list3 = new ArrayList<>();
            gameBrandEntities2.forEach(gameBrandEntity -> {
                HomeGameViewBrandDto homeGameViewBrandDto = new HomeGameViewBrandDto();
                homeGameViewBrandDto.setBrandId(gameBrandEntity.getBrandType());
                homeGameViewBrandDto.setBrandName(gameBrandEntity.getBrandName());
                homeGameViewBrandDto.setBrandImg(gameBrandEntity.getBrandImg());
                homeGameViewBrandDto.setBrandIcon(gameBrandEntity.getBrandIcon());
                homeGameViewBrandDto.setIsMaintain(gameBrandEntity.getIsMaintain());
                if (gameBrandEntity.getIsHot() != null && gameBrandEntity.getIsHot()) {
                    list3.add(homeGameViewBrandDto);
                }
            });
            data.setList3(list3);
        }
        if (dataList != null && !dataList.isEmpty()) {
            //首页热门
            List<HomeGameViewCategoryBaseDto2> list = new ArrayList<>();
            //全部游戏
            List<HomeGameViewCategoryBaseDto2> list2 = new ArrayList<>();
            dataList.forEach(gameCategory -> {
                //首页热门分类
                HomeGameViewCategoryBaseDto2 homeGameViewCategoryBaseDto = new HomeGameViewCategoryBaseDto2()
                        .setCategoryId(gameCategory.getId())
                        .setName(gameCategory.getCategoryName())
                        .setIcon(gameCategory.getCategoryImg());
                //全部分类
                HomeGameViewCategoryBaseDto2 homeGameViewCategoryBaseDto2 = new HomeGameViewCategoryBaseDto2()
                        .setCategoryId(gameCategory.getId())
                        .setName(gameCategory.getCategoryName())
                        .setIcon(gameCategory.getCategoryImg());

                List<GameBrandEntity> gameBrandEntities = gameBrandMapper.getCategoryBrand(siteId, gameCategory.getId());
                if (gameBrandEntities != null && !gameBrandEntities.isEmpty()) {
                    //首页热门品牌
                    List<HomeGameViewBrandDto> brandList = new ArrayList<>();
                    //全部品牌
                    List<HomeGameViewBrandDto> brandList2 = new ArrayList<>();
                    gameBrandEntities.forEach(gameBrandEntity -> {
                        HomeGameViewBrandDto homeGameViewBrandDto = new HomeGameViewBrandDto();
                        homeGameViewBrandDto.setBrandId(gameBrandEntity.getBrandType());
                        homeGameViewBrandDto.setBrandName(gameBrandEntity.getBrandName());
                        homeGameViewBrandDto.setBrandImg(gameBrandEntity.getBrandImg());
                        homeGameViewBrandDto.setBrandIcon(gameBrandEntity.getBrandIcon());
                        homeGameViewBrandDto.setIsMaintain(gameBrandEntity.getIsMaintain());
                        homeGameViewBrandDto.setCategoryId(gameCategory.getId());
                        brandList2.add(homeGameViewBrandDto);
                        if (gameBrandEntity.getIsHot() != null && gameBrandEntity.getIsHot()) {
                            brandList.add(homeGameViewBrandDto);
                        }
                    });
                    if (!brandList.isEmpty()) {
                        homeGameViewCategoryBaseDto.setBrandList(brandList);
                    }
                    homeGameViewCategoryBaseDto2.setBrandList(brandList2);
                }
                list.add(homeGameViewCategoryBaseDto);
                list2.add(homeGameViewCategoryBaseDto2);
            });
            data.setList(list);
            data.setList2(list2);
        }
        return data;
    }

    @Override
    public HomeGameViewBaseDto gameViewByOffice(Long siteId) {
        return gameView(siteId);
    }

    public List<HomeGameViewDto> getHomeGameView1() {
        List<HomeGameViewDto> list = new ArrayList<>();
        List<GameBrandEntity> gameBrandEntities = gameBrandMapper.selectList(new LambdaQueryWrapper<GameBrandEntity>()
                .eq(GameBrandEntity::getAvailable, true)
                .eq(GameBrandEntity::getIsHot, true)
                .orderByAsc(GameBrandEntity::getBrandOrder)
        );
        for (GameBrandEntity gameBrandEntity : gameBrandEntities) {
            HomeGameViewDto dto = new HomeGameViewDto();
            dto.setName(gameBrandEntity.getBrandName());
            dto.setIcon(gameBrandEntity.getBrandIcon());
            dto.setGameList(gameAgentGameMapper.getBrBrandTypeList(gameBrandEntity.getBrandName(), 2));
            dto.setAll(dto.getGameList().size());
            list.add(dto);
        }
        return list;
    }

    public List<GiftOutDto> getHomeGameView2() {
        List<GiftOutDto> list = new ArrayList<>();
        //布局2-品牌图片
        List<GameBrandEntity> gameBrandEntities = gameBrandMapper.selectList(new LambdaQueryWrapper<GameBrandEntity>()
                .eq(GameBrandEntity::getAvailable, true)
                .orderByDesc(GameBrandEntity::getBrandOrder)
        );
        gameBrandEntities.forEach(gameBrandEntity -> {
            if (gameBrandEntity.getIsHot() != null && gameBrandEntity.getIsHot()) {
                GiftOutDto giftOutDto = new GiftOutDto();
                giftOutDto.setId(gameBrandEntity.getId().longValue());
                giftOutDto.setImage(gameBrandEntity.getBrandIcon());
                giftOutDto.setWeigh(gameBrandEntity.getBrandOrder());
                list.add(giftOutDto);
            }
        });
        return list;
    }

    public void getHomeGameView234(HomeGameViewBaseDto data, Long siteId) {
        List<HomeGameView3Dto> list = new ArrayList<>();
        List<HomeGameViewCategoryDto> categorys = new ArrayList<>();

        List<GameCategoryEntity> dataList = gameCategoryMapper.getAgentGameCategorys(siteId);
        List<Integer> categoryList = new ArrayList<>(Arrays.asList(2, 3, 4, 5, 6));
        dataList.forEach(item -> {
            if (categoryList.contains(item.getId())) {
                HomeGameView3Dto dto = new HomeGameView3Dto(item);
                list.add(dto);
            }


            HomeGameViewCategoryDto categoryDto = new HomeGameViewCategoryDto(item);
            if (categorys.size() > 0) {
                categoryDto.setId("category-" + (categorys.size() - 1));
            } else {
                categoryDto.setId("popular");
            }
            categorys.add(categoryDto);
        });
        data.setGameList(list);
        data.setCategorys(categorys);
    }

    @Override
    public List<NoticeDto> postGameBaseSet() {
        List<NoticeDto> noticeDtoList = new ArrayList<>();
        List<Announcement> list = brazilAnnouncementConfigMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getAgentId, ThreadLocalUserData.getAgent().getSiteId())
                .isNotNull(Announcement::getAnnouncementContent)
                .eq(Announcement::getAnnouncementState, true)
                .orderByAsc(Announcement::getActivitySort)
        );
        list.forEach(announcement -> {
            NoticeDto noticeDto = new NoticeDto();
            noticeDto.setId(announcement.getId());
            noticeDto.setText_value(announcement.getAnnouncementContent());
            noticeDto.setWeigh(announcement.getActivitySort());
            noticeDtoList.add(noticeDto);
        });
        return noticeDtoList;
    }
}
