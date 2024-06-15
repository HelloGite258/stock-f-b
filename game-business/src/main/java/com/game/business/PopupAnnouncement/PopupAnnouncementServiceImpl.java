package com.game.business.PopupAnnouncement;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.jeecg.modules.system.mapper.brazil.area.entity.Announcement;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilAnnouncementConfigMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author lw
 * @version 1.0
 * @since 2023-10-22
 */
@Service
public class PopupAnnouncementServiceImpl implements PopupAnnouncementService{

    @Resource
    private BrazilAnnouncementConfigMapper brazilAnnouncementConfigMapper;

    @Override
    public List<Announcement> popupAnnouncementConfig(Long agentId) {
        return brazilAnnouncementConfigMapper.selectList(new LambdaQueryWrapper<Announcement>()
                .select(Announcement::getActivityImg,
                        Announcement::getActivityName,
                        Announcement::getActivitySort,
                        Announcement::getActivityType,
                        Announcement::getAnnouncementContent,
                        Announcement::getAttrType)
                .eq(Announcement::getAgentId,agentId)
                .orderByAsc(Announcement::getActivitySort)
        );
    }
}
