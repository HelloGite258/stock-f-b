package com.game.business.getActivities;

import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilGameCarouseInfoMapper;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 活动信息获取
 *
 * @author lw 2023-11-13
 */
@Service
public class GetActivitiesServiceImpl implements GetActivitiesService {

    @Resource
    private BrazilGameCarouseInfoMapper brazilGameCarouseInfoMapper;


    @Override
    public BrazilGameCarouseInfo getSignInReward(Integer activityType, Long agentId, Integer type) {
        BrazilGameCarouseInfo brazilGameCarouseInfo = brazilGameCarouseInfoMapper.queryInviteNumCarouse(activityType, agentId);
        //判断活动是否存在
        if (brazilGameCarouseInfo == null) {
            if (type == 1) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1076);
            } else {
                return null;
            }
        }
        //判断是否为限时活动并在有效时间内
        if (BrazilConstants.ES_LIMITED_TIME_ACTIVITIES.equals(brazilGameCarouseInfo.getTimeLimitType()) && type == 1) {
            Date date = new Date();
            if (!(brazilGameCarouseInfo.getTimeLimitStartDate() != null && brazilGameCarouseInfo.getTimeLimitEndDate() != null &&
                    date.compareTo(brazilGameCarouseInfo.getTimeLimitStartDate()) > 0 && date.compareTo(brazilGameCarouseInfo.getTimeLimitEndDate()) < 0)) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1081);
            }
        }
        return brazilGameCarouseInfo;
    }
}
