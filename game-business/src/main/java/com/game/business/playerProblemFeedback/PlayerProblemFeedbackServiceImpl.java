package com.game.business.playerProblemFeedback;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.game.business.playerProblemFeedback.dto.in.PlayerProblemFeedbackInOut;
import com.game.business.playerProblemFeedback.dto.out.PlayerProblemFeedbackDtoOut;
import com.game.business.playerProblemFeedback.mapper.PlayerProblemFeedbackMapper;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.TimeQueryUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

/**
 * @author 13676
 * @date 2023/12/21
 */
@Service
public class PlayerProblemFeedbackServiceImpl implements PlayerProblemFeedbackService {

    @Resource
    private PlayerProblemFeedbackMapper playerProblemFeedbackMapper;



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void playerProblemSubmit(PlayerProblemFeedbackInOut playerProblemFeedbackInOut) {
        Long submissionQuantity = 3L;
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        Long playerProblemCount = playerProblemFeedbackMapper.playerProblemCount(playerRedisEntity.getPlayerId(), playerRedisEntity.getAgentId(), TimeQueryUtil.timeQuery(null));
        if (playerProblemCount >= submissionQuantity) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1096);
        }
        playerProblemFeedbackMapper.playerProblemSubmit(playerProblemFeedbackInOut,
                playerRedisEntity.getPlayerId(),
                playerRedisEntity.getCustId(),
                playerRedisEntity.getAgentId(),
                playerRedisEntity.getAgentAccount());
    }

    @Override
    public IPage<PlayerProblemFeedbackDtoOut> playerProblemTabulation(Integer pageNo, Integer pageSize, Integer searchDay) {
        PlayerRedisEntity playerRedisEntity = ThreadLocalUserData.getUser();
        Page<PlayerProblemFeedbackDtoOut> page = new Page<>(pageNo, pageSize);
        return playerProblemFeedbackMapper.playerProblemTabulation(page, playerRedisEntity.getPlayerId(), playerRedisEntity.getAgentId(), TimeQueryUtil.timeQuery(searchDay));
    }


}
