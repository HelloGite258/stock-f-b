package com.game.business.bankInfo;

import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.business.bankInfo.dto.ChannelInfoOutDto;
import com.game.business.bankInfo.dto.QueryBankActiveOutDto;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import org.jeecg.modules.system.dto.QueryDepositBankInfoInDto;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankActiveInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankLimitInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPayBankListInfo;
import org.jeecg.modules.system.entity.brazil.BrazilPayChannelInfo;
import org.jeecg.modules.system.mapper.brazil.BrazilPayBankActiveInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPayBankLimitMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPayBankListInfoMapper;
import org.jeecg.modules.system.mapper.brazil.BrazilPayChannelInfoMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class BankInfoServiceImpl implements BankInfoService {

    @Resource
    BrazilPayChannelInfoMapper brazilPayChannelInfoMapper;
    @Resource
    BrazilPayBankActiveInfoMapper brazilPayBankActiveInfoMapper;
    @Resource
    BrazilPayBankLimitMapper brazilPayBankLimitMapper;
    @Resource
    BrazilPayBankListInfoMapper brazilPayBankListInfoMapper;

    @Override
    public List<ChannelInfoOutDto> getChannelType(Integer type, Long agentId) {
        LambdaQueryWrapper<BrazilPayChannelInfo> queryWrapper=new LambdaQueryWrapper<BrazilPayChannelInfo>();
        queryWrapper.eq(BrazilPayChannelInfo::getAgentId, agentId);
        queryWrapper.orderByAsc(BrazilPayChannelInfo::getChannelSort);
        if(type==2){
            queryWrapper.eq(BrazilPayChannelInfo::getWithdrawAvailable,true);
        }else{
            queryWrapper.eq(BrazilPayChannelInfo::getDepositAvailable,true);
        }
        List<BrazilPayChannelInfo> list=brazilPayChannelInfoMapper.selectList(queryWrapper);
        List<ChannelInfoOutDto> outDtos=new ArrayList<>();

        for (BrazilPayChannelInfo info : list) {
            ChannelInfoOutDto dto=new ChannelInfoOutDto();
            BeanUtils.copyProperties(info,dto);
            outDtos.add(dto);
        }
        return outDtos;
    }

    @Override
    @Cacheable(value = CacheConstant.API_WEB_BANK_ACTIVE_CACHE, key = "#agentId + ':' + #channelType", unless = "#result == null or #result.size()==0 ")
    public List<QueryBankActiveOutDto> queryBankActiveList(Long agentId, String channelType) {
        List<BrazilPayBankActiveInfo> activeInfoList = brazilPayBankActiveInfoMapper.selectList(
                new LambdaQueryWrapper<BrazilPayBankActiveInfo>()
                        .eq(BrazilPayBankActiveInfo::getAgentId, agentId)
                        .eq(BrazilPayBankActiveInfo::getChannelType, channelType)
        );
        List<QueryBankActiveOutDto> list = new ArrayList<>();
        for (BrazilPayBankActiveInfo bankActiveInfo : activeInfoList) {
            QueryBankActiveOutDto dto = new QueryBankActiveOutDto();
            BeanUtils.copyProperties(bankActiveInfo, dto);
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
        if (bankActiveInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1037);
        }
        return bankActiveInfo.getDepositAvailable();
    }

    @Override
    public Boolean queryWithdrawAvailable(Long agentId, String bankName) {
        BrazilPayBankActiveInfo bankActiveInfo = brazilPayBankActiveInfoMapper.selectOne(
                new LambdaQueryWrapper<BrazilPayBankActiveInfo>()
                        .eq(BrazilPayBankActiveInfo::getAgentId, agentId)
                        .eq(BrazilPayBankActiveInfo::getBankName, bankName)
        );
        if (bankActiveInfo == null) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1037);
        }
        return bankActiveInfo.getWithdrawAvailable();
    }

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

    @Override
    public BrazilPayBankListInfo queryDepositBankInfo(QueryDepositBankInfoInDto dto) {
        return brazilPayBankListInfoMapper.queryDepositBankInfo(dto);
    }

}
