package com.game.business.message;

import com.game.business.referral.ChangePlayerInfoService;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerInfo;
import org.jeecg.modules.system.mapper.brazil.area.constants.BrazilConstants;
import org.jeecg.modules.system.mapper.brazil.area.entity.SysMessage;
import org.jeecg.modules.system.mapper.brazil.area.mapper.BrazilMessageMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {

    @Resource
    private BrazilMessageMapper brazilMessageMapper;

    @Resource
    private ChangePlayerInfoService changePlayerInfoService;

    @Override
    public List<SysMessage> currentUserMessage(HttpServletRequest request) {
        BrazilPlayerInfo brazilPlayerInfo = changePlayerInfoService.playerInfoByInfo(request);
        List<SysMessage> sysMessageList = brazilMessageMapper.currentUserMessageList(brazilPlayerInfo.getId(), BrazilConstants.ES_SEND_STATUS);
        return sysMessageList;
    }
}
