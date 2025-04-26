package com.game.brazil.web;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.game.dto.GiftOutDto;
import com.game.brazil.user.dto.*;
import com.game.config.ThreadLocalUserData;
import com.game.utils.StringUtils;
import org.jeecg.modules.system.entity.brazil.BrazilCoinConfig;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;
import org.jeecg.modules.system.entity.brazil.GameBrandEntity;
import org.jeecg.modules.system.mapper.brazil.BrazilCoinConfigMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPayBankLimitMapper;
import org.jeecg.modules.system.mapper.brazil.GameBrandMapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.Announcement;
import org.jeecg.modules.system.mapper.brazil.area.entity.BannerChartConfig;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAnnouncementConfigMapper;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilBannerChartConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class BaseWebConfigServiceImpl implements BaseWebConfigService {

    @Resource
    private BrazilBannerChartConfigMapper brazilBannerChartConfigMapper;

    @Resource
    private GameBrandMapper gameBrandMapper;

    @Resource
    private BrazilAnnouncementConfigMapper brazilAnnouncementConfigMapper;

    @Resource
    private BrazilPayBankLimitMapper brazilPayBankLimitMapper;

    @Resource
    private BrazilCoinConfigMapper brazilCoinConfigMapper;


    @Override
    public List<VipBottom> getVipBottom() {
        return Collections.emptyList();
    }

    @Override
    public GameBaseSetOutDto getGameBaseSet() {
        Long agentId = ThreadLocalUserData.getAgent().getId();
        GameBaseSetOutDto gameBaseSetOutDto = new GameBaseSetOutDto();
        List<BannerChartConfig> bannerChartConfigs = brazilBannerChartConfigMapper.selectList(new LambdaQueryWrapper<BannerChartConfig>()
                .eq(BannerChartConfig::getAgentId, agentId)
                .orderByAsc(BannerChartConfig::getActivitySort));
        bannerChartConfigs.forEach(config -> {
            GiftOutDto giftOutDto = new GiftOutDto();
            giftOutDto.setId(config.getId());
            giftOutDto.setImage(config.getActivityImg());
            giftOutDto.setUrl(config.getActivityType());
            giftOutDto.setTitle(config.getActivityName());
            giftOutDto.setWeigh(config.getActivitySort());
            gameBaseSetOutDto.getScroll().add(giftOutDto);

        });
        List<Announcement> announcementList = brazilAnnouncementConfigMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getAgentId, agentId)
                .isNotNull(Announcement::getActivityImg)
                .eq(Announcement::getAnnouncementState, true)
                .orderByAsc(Announcement::getActivitySort));
        announcementList.forEach(announcement -> {
            GiftOutDto giftOutDto = new GiftOutDto();
            giftOutDto.setId(announcement.getId());
            giftOutDto.setImage(announcement.getActivityImg());
            giftOutDto.setUrl(announcement.getActivityType());
            giftOutDto.setTitle(announcement.getActivityName());
            giftOutDto.setWeigh(announcement.getActivitySort());
            gameBaseSetOutDto.getImage_pop().add(giftOutDto);
        });

        gameBaseSetOutDto.getImage_other().setBoxButton("temp/menu1.642e743c87a6dceae024c8674c098c194224e754de6a5d51.gif");
        gameBaseSetOutDto.getImage_other().setLogo("temp/logo2.91fe44479af4138f554a489761c6250077e88b9d856e9a79.png");
        gameBaseSetOutDto.getImage_other().setKefu("temp/instagram.5c91f943c28fcd5c37cfdd182f1cabbe9daa4fcf57019.gif");
        gameBaseSetOutDto.getImage_other().setTgKefu("temp/telegram.1311b4b148342ffeb72004c1a3a2ad0bf197bed1aae342.gif");

        List<GameBrandEntity> gameBrandEntities = gameBrandMapper.selectList(new LambdaQueryWrapper<GameBrandEntity>()
                .eq(GameBrandEntity::getAgentId, agentId)
                .eq(GameBrandEntity::getAvailable, true));
        gameBrandEntities.forEach(gameBrandEntity -> {
            GiftOutDto giftOutDto = new GiftOutDto();
            giftOutDto.setId(gameBrandEntity.getId().longValue());
            giftOutDto.setImage(gameBrandEntity.getBrandIcon());
            giftOutDto.setWeigh(gameBrandEntity.getBrandOrder());
            gameBaseSetOutDto.getImage_home().add(giftOutDto);
        });

        Announcement announcement = brazilAnnouncementConfigMapper.selectOne(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getAgentId, ThreadLocalUserData.getAgent().getId())
                .isNotNull(Announcement::getAnnouncementContent)
                .eq(Announcement::getAnnouncementState, true)
                .orderByAsc(Announcement::getActivitySort)
                .last(" limit 1"));

        BrazilPayBankLimitInfo limitInfo = brazilPayBankLimitMapper.selectOne(
                new LambdaQueryWrapper<BrazilPayBankLimitInfo>()
                        .eq(BrazilPayBankLimitInfo::getAgentId, agentId)
                        .eq(BrazilPayBankLimitInfo::getLimitType, 1));

        if (limitInfo != null) {
            gameBaseSetOutDto.getBase().setMax_add(limitInfo.getDepositMax());
            gameBaseSetOutDto.getBase().setMin_add(limitInfo.getDepositMin());
            gameBaseSetOutDto.getBase().setMax_take(limitInfo.getWithdrawMax());
            gameBaseSetOutDto.getBase().setMin_take(limitInfo.getWithdrawMin());
        }
        List<BrazilCoinConfig> list = brazilCoinConfigMapper.selectList(new LambdaQueryWrapper<BrazilCoinConfig>()
                .select(BrazilCoinConfig::getAmount)
                .eq(BrazilCoinConfig::getAgentId, agentId)
                .eq(BrazilCoinConfig::getOpenStatus, true)
                .orderByAsc(BrazilCoinConfig::getAmount));
        StringBuilder addList = new StringBuilder("[");
        if (list != null && !list.isEmpty()) {
            for (BrazilCoinConfig brazilCoinConfig : list) {
                addList.append(brazilCoinConfig.getAmount()).append(",");
            }
            addList = new StringBuilder(addList.substring(0, addList.length() - 1));
        }
        addList.append("]");
        gameBaseSetOutDto.getBase().setAdd_list(addList.toString());
        gameBaseSetOutDto.getBase().setCoin_logo("PIX");
        gameBaseSetOutDto.getBase().setIns_server("https://t.me/NatalieYoung_4t");
        gameBaseSetOutDto.getBase().setPoints_luck("0");
        gameBaseSetOutDto.getBase().setScroll_text(announcement != null && StringUtils.isNotBlank(announcement.getAnnouncementContent()) ? announcement.getAnnouncementContent() : "");
        gameBaseSetOutDto.getBase().setTelegram_server("https://t.me/NatalieYoung_4t");
        //首页客服链接
        gameBaseSetOutDto.getBase().setSupport_link("https://t.me/Pg_Pg_P");
        return gameBaseSetOutDto;
    }

    @Override
    public List<NoticeDto> postGameBaseSet() {
        List<NoticeDto> noticeDtoList = new ArrayList<>();
        List<Announcement> list = brazilAnnouncementConfigMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .eq(Announcement::getAgentId, ThreadLocalUserData.getAgent().getId())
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
