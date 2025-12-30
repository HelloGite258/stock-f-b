package com.game.brazil.channel;

import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPayBankLimitMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class BankInfoServiceImpl implements BankInfoService {

    @Resource
    private BrazilPayBankLimitMapper brazilPayBankLimitMapper;

    @Override
    @Cacheable(value = CacheConstant.BRAZIL_BANK_LIMIT_CACHE, key = "#agentId + ':' + #limitType", unless = "#result == null")
    public BrazilPayBankLimitInfo queryBankLimit(Long agentId, Integer limitType) {
        BrazilPayBankLimitInfo limitInfo = brazilPayBankLimitMapper.selectOne(
                new LambdaQueryWrapper<BrazilPayBankLimitInfo>()
                        .eq(BrazilPayBankLimitInfo::getAgentId, agentId)
                        .eq(BrazilPayBankLimitInfo::getLimitType, limitType)
        );
        if (limitInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1036);
        }
        return limitInfo;
    }
}
