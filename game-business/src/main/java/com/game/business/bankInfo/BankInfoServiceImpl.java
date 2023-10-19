package com.game.business.bankInfo;

import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.bankInfo.dto.QueryBankActiveOutDto;
import com.game.config.PlayerRedisEntity;
import com.game.config.ThreadLocalUserData;
import com.game.err.ServiceException;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentInfo;
import org.jeecg.modules.system.dto.QueryDepositBankInfoInDto;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankActiveInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankListInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerAttachBankInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPayBankActiveInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPayBankLimitMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPayBankListInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPlayerAttachBankInfoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class BankInfoServiceImpl implements BankInfoService {

    @Resource
    BrazilPlayerAttachBankInfoMapper playerAttachBankInfoMapper;

    @Resource
    BrazilPayBankActiveInfoMapper brazilPayBankActiveInfoMapper;
    @Resource
    BrazilPayBankLimitMapper brazilPayBankLimitMapper;
    @Resource
    BrazilPayBankListInfoMapper brazilPayBankListInfoMapper;
    @Resource
    private BrazilPlayerAttachBankInfoMapper brazilPlayerAttachBankInfoMapper;

    @Override
    @Cacheable(value = CacheConstant.API_WEB_BANK_ACTIVE_CACHE,key="#agentId",unless = "#result == null or #result.size()==0 " )
    public List<QueryBankActiveOutDto> queryBankActiveList(Long agentId) {
        List<BrazilPayBankActiveInfo> activeInfoList=brazilPayBankActiveInfoMapper.selectList(
                new LambdaQueryWrapper<BrazilPayBankActiveInfo>()
                        .eq(BrazilPayBankActiveInfo::getAgentId,agentId)
        );
        List<QueryBankActiveOutDto> list=new ArrayList<>();
        for (BrazilPayBankActiveInfo bankActiveInfo : activeInfoList) {
            QueryBankActiveOutDto dto=new QueryBankActiveOutDto();
            BeanUtils.copyProperties(bankActiveInfo,dto);
            list.add(dto);
        }
        return list;
    }

    @Override
    public Boolean queryDepositBankAvailable(Long agentId, String bankName) {
        BrazilPayBankActiveInfo bankActiveInfo = brazilPayBankActiveInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPayBankActiveInfo>()
                        .eq(BrazilPayBankActiveInfo::getAgentId, agentId)
                        .eq(BrazilPayBankActiveInfo::getBankName, bankName)
        );
        if(bankActiveInfo==null){
            throw new ServiceException("Bank is unavailable!");
        }
        return bankActiveInfo.getDepositAvailable();
    }

    @Override
    public BrazilPayBankLimitInfo queryBankLimit(Long agentId, Integer limitType) {
        BrazilPayBankLimitInfo limitInfo = brazilPayBankLimitMapper.selectOne(
                new LambdaQueryWrapper<BrazilPayBankLimitInfo>()
                        .eq(BrazilPayBankLimitInfo::getAgentId, agentId)
                        .eq(BrazilPayBankLimitInfo::getLimitType, limitType)
        );
        if (limitInfo == null) {
            throw new ServiceException("Bank limit is unavailable!");
        }
        return limitInfo;
    }

    @Override
    public BrazilPayBankListInfo queryDepositBankInfo(QueryDepositBankInfoInDto dto) {
        return brazilPayBankListInfoMapper.queryDepositBankInfo(dto);
    }

    @Override
    public BrazilPlayerAttachBankInfo queryPlayerAttachBankInfo(Long playerId, String bankCode,String bankName) {
        return brazilPlayerAttachBankInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPlayerAttachBankInfo>()
                        .eq(BrazilPlayerAttachBankInfo::getPlayerId,playerId)
                        .eq(BrazilPlayerAttachBankInfo::getBankCode,bankCode)
                        .eq(BrazilPlayerAttachBankInfo::getBankName,bankName)
        );
    }
}
