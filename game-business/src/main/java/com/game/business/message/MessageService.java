package com.game.business.message;


import org.jeecg.modules.system.mapper.brazil.area.entity.SysMessage;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface MessageService {
    List<SysMessage> currentUserMessage(HttpServletRequest request);
}
