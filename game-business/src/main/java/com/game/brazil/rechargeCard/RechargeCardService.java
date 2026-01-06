package com.game.brazil.rechargeCard;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.brazil.rechargeCard.dto.ExchangeOrderOutDto;
import com.game.brazil.rechargeCard.dto.SubmitCardInfoDto;
import org.jeecg.modules.system.entity.chargring.ExchangeCardInfo;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

public interface RechargeCardService {

    void submitCardInfo(List<SubmitCardInfoDto> dtoList, HttpServletRequest request);

    IPage<ExchangeOrderOutDto> queryPageList(Page<ExchangeCardInfo> page);

}
