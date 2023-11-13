package com.game.business.dayDeposit;

import com.YLZ.game.constants.WelfareConstants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import com.game.business.dayDeposit.dto.DayDepositInDto;
import com.game.business.dayDeposit.dto.DayDepositOutDto;
import com.game.business.getActivities.GetActivitiesService;
import com.game.utils.StringUtils;
import org.jeecg.modules.system.entity.brazil.BrazilGameCarouseInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerAttachBankInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author lw 2023-11-13
 * 每日充值奖励
 */
@Service
public class DayDepositServiceImpl implements DayDepositService {

    @Resource
    private GetActivitiesService getActivitiesService;

    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Override
    public List<DayDepositOutDto> dayDepositQuery(Long agentId) {
        List<DayDepositOutDto> bindRewardsOutDtoList = new ArrayList<>();
        BrazilGameCarouseInfo brazilGameCarouseInfo = getActivitiesService.getSignInReward(WelfareConstants.WELFARE_TYPE_CHECK_IN_DAYDEPOSIT, agentId);
        if (brazilGameCarouseInfo != null && StringUtils.isNotBlank(brazilGameCarouseInfo.getParams())) {
            JSONArray jsonArray = JSONArray.parseArray(brazilGameCarouseInfo.getParams());
            for (Object object : jsonArray) {
                if (object == null) {
                    continue;
                }
                DayDepositOutDto dayDepositOutDto = new DayDepositOutDto();
                Map<String, Object> map = JSON.parseObject(JSON.toJSONString(object), new TypeReference<Map<String, Object>>() {
                });
                dayDepositOutDto.setDepositAmountLimit(new BigDecimal(Integer.parseInt(map.get("depositAmountLimit").toString())));
                dayDepositOutDto.setRewardAmount(new BigDecimal(Integer.parseInt(map.get("rewardAmount").toString())));
                bindRewardsOutDtoList.add(dayDepositOutDto);

            }
        }
        return bindRewardsOutDtoList;
    }

    @Override
    public void dayDepositCollection(DayDepositInDto dayDepositInDto) {

    }
}
