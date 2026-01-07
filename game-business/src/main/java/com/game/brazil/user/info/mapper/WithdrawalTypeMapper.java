package com.game.brazil.user.info.mapper;

import com.game.brazil.user.dto.WithdrawalTypeOutDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface WithdrawalTypeMapper {

    List<WithdrawalTypeOutDto> selectWithdrawalType();
}
