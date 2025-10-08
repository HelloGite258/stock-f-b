package com.game.brazil.gglgame.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.YLZ.game.constants.BaseConstants;
import com.YLZ.game.constants.CacheConstant;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.game.brazil.gglgame.dto.GglGameItemDto;
import com.game.brazil.gglgame.dto.GglGamePlayOutDto;
import com.game.brazil.gglgame.dto.HomeGameItemDto;
import com.game.brazil.gglgame.dto.HomeGamePrizeItemDto;
import com.game.brazil.gglgame.service.GglGameService;
import com.game.business.wallet.BrazilPlayerWalletInfoService;
import com.game.config.ThreadLocalUserData;
import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.err.ServiceException;
import com.game.utils.RedisUtil;
import com.game.utils.login.dto.PlayerRedisEntity;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.modules.brazil.base.utils.TimeUtils;
import org.jeecg.modules.system.entity.brazil.BrazilCoinChangeLog;
import org.jeecg.modules.system.entity.brazil.BrazilPlayerWalletInfo;
import org.jeecg.modules.system.entity.brazil.BrazilVerificationOfWithdrawalConsumeLog;
import org.jeecg.modules.system.entity.brazil.GameBrandEntity;
import org.jeecg.modules.system.entity.brazil.gglGame.GglGameFreeLog;
import org.jeecg.modules.system.entity.brazil.gglGame.GglGameItem;
import org.jeecg.modules.system.entity.brazil.gglGame.GglGameLog;
import org.jeecg.modules.system.entity.brazil.gglGame.GglGamePrizeItemConfig;
import org.jeecg.modules.system.mapper.brazil.*;
import org.jeecg.modules.system.mapper.brazil.area.entity.AgentVipConfig;
import org.jeecg.modules.system.mapper.brazil.gglGame.GglGameFreeLogMapper;
import org.jeecg.modules.system.mapper.brazil.gglGame.GglGameItemMapper;
import org.jeecg.modules.system.mapper.brazil.gglGame.GglGameLogMapper;
import org.jeecg.modules.system.mapper.brazil.gglGame.GglGamePrizeItemConfigMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;

@Service
@Slf4j
public class GglGameServiceImpl implements GglGameService {

    @Resource
    RedisUtil redisUtil;
    @Resource
    BrazilPlayerWalletInfoService brazilPlayerWalletInfoService;
    @Resource
    BrazilPlayerWalletInfoMapper brazilPlayerWalletInfoMapper;


    @Resource
    private BrazilVerificationOfWithdrawalConsumeLogMapper brazilVerificationOfWithdrawalConsumeLogMapper;
    @Resource
    BrazilCoinChangeLogMapper brazilCoinChangeLogMapper;

    @Resource
    GglGameFreeLogMapper gglGameFreeLogMapper;
    @Resource
    GglGamePrizeItemConfigMapper gglGamePrizeItemConfigMapper;
    @Resource
    GglGameLogMapper gglGameLogMapper;
    @Resource
    GglGameItemMapper gglGameItemMapper;

    @Resource
    private BrazilAgentVipConfigMapper brazilAgentVipConfigMapper;

    @Resource
    BrazilPlayerInfoMapper brazilPlayerInfoMapper;

    @Resource
    private GameBrandMapper gameBrandEntityMapper;

    @Override
    @Cacheable(value = CacheConstant.GGL_HOME_GAME_LIST,key = "0",unless = "#result == null or #result.size()==0 ")
    public List<HomeGameItemDto> queryHomeGameList() {
        List<GglGameItem> gameList=gglGameItemMapper.selectList(
                new LambdaQueryWrapper<GglGameItem>()
                        .orderByAsc(GglGameItem::getId)
        );
        List<HomeGameItemDto> list=new ArrayList<>();
        for (GglGameItem gglGameItem : gameList) {
            HomeGameItemDto itemDto=new HomeGameItemDto();
            BeanUtils.copyProperties(gglGameItem,itemDto);
            itemDto.setGameId(gglGameItem.getId());
            List<GglGamePrizeItemConfig> configs=gglGamePrizeItemConfigMapper.selectList(
                    new LambdaQueryWrapper<GglGamePrizeItemConfig>()
                            .eq(GglGamePrizeItemConfig::getGameId,itemDto.getGameId())
                            .orderByDesc(GglGamePrizeItemConfig::getReward)
            );
            List<HomeGamePrizeItemDto> rewardList=new ArrayList<>();
            for (GglGamePrizeItemConfig config : configs) {
                HomeGamePrizeItemDto dto=new HomeGamePrizeItemDto();
                dto.setImg(config.getImg());
                dto.setReward(config.getReward());
                dto.setName(config.getName());
                rewardList.add(dto);
            }
            itemDto.setRewardList(rewardList);
            list.add(itemDto);
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GglGamePlayOutDto playGglGmae(Integer gameId, HttpServletRequest request) {
        PlayerRedisEntity playerRedisEntity=ThreadLocalUserData.getUser();
        if (playerRedisEntity.getPlayerInfo().getGameStatus()) {
            throw new ServiceBaseException(ServiceErrorCode.ERROR1106);
        }
        // 缓存锁
        String cacheKey = "FB:PROCESS:GGL_GAME_BET:" + playerRedisEntity.getPlayerId();
        String cacheVal = "Locking...";
        Boolean isLock=false;
        try {
            // redis加锁-1分钟
            isLock = redisUtil.tryLock(cacheKey, cacheVal, 60 );
            if (!isLock) {
                throw new ServiceBaseException(ServiceErrorCode.ERROR1060);
            }
            BrazilPlayerWalletInfo walletInfo = brazilPlayerWalletInfoService.getPlayerWalletInfoForUpdate(playerRedisEntity.getPlayerId());
            if(walletInfo==null){
                throw new ServiceBaseException(ServiceErrorCode.ERROR1002);
            }
            //获取奖项参数
            GglGameItem gglGameItem=gglGameItemMapper.selectById(gameId);
            if(gglGameItem==null){
                throw new ServiceBaseException("Game is not exists!");
            }
            //获取奖项配置
            List<GglGamePrizeItemConfig> pools=gglGamePrizeItemConfigMapper.selectList(
                    new LambdaQueryWrapper<GglGamePrizeItemConfig>()
                            .eq(GglGamePrizeItemConfig::getAgentId,0)
                            .eq(GglGamePrizeItemConfig::getGameId,gameId)
            );
            if(pools==null||pools.size()==0){
                throw new ServiceBaseException("Game items is empty!");
            }
            BigDecimal playerRtp=playerRedisEntity.getPlayerInfo().getRtp();
            //存在拉黑 - 则设置rtp 为1
            if(playerRedisEntity.getPlayerInfo().getRtpLevel()!=null && playerRedisEntity.getPlayerInfo().getRtpLevel()>0){
                playerRtp=BigDecimal.ONE;
            }
            //查询全局roi 盈利率
            GglGameLog param=new GglGameLog();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            param.setStartDate(LocalDate.now().minusDays(1).format(formatter)); // 昨天
            param.setEndDate(LocalDate.now().format(formatter));               // 今天
            param.setIsTest(false);
            param.setGameId(gameId);
            BigDecimal roi = gglGameLogMapper.queryRtp(param); // 获取当前 总盘近两日盈利率
            roi=roi==null?BigDecimal.ZERO:roi;

            //获取设置的 全局rtp
            BigDecimal configRate = gglGameItem.getRtpRate() == null ? BigDecimal.valueOf(80) : gglGameItem.getRtpRate();
            Boolean lose=roi.compareTo(configRate)==-1;
            //防止连中
            String losekey = "PLAYER_WIN_COOLDOWN:" + playerRedisEntity.getPlayerId();
            Object obj = redisUtil.get(losekey);
            Integer lastWin = (obj instanceof Integer) ? (Integer) obj : (obj != null ? Integer.valueOf(obj.toString()) : -1);
            Boolean mustLose=false;
            if(lastWin>0){
                mustLose=true;
            }
            //执行中奖逻辑
            Map<String, Object> card = generateScratchCard(pools, playerRtp,playerRedisEntity.getPlayerInfo().getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST),lose,mustLose);
            if(lose&&!playerRedisEntity.getPlayerInfo().getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST)){
                if (Boolean.TRUE.equals(card.get("win"))){
                    redisUtil.set(losekey,RandomUtil.randomInt(1,10),3600);
                }
            }else if(playerRedisEntity.getPlayerInfo().getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST)){
                if (Boolean.TRUE.equals(card.get("win"))){
                    redisUtil.set(losekey,RandomUtil.randomInt(1,5),3600);
                }
            }
            if(mustLose){
                redisUtil.set(losekey,lastWin-1,3600);
            }
            //生成交易单号
            String txid="G"+ TimeUtils.getNextSerialNumber()+ RandomUtil.randomLong(1000000,9999999);
            //判断是否存在freeGame游戏
            GglGameFreeLog freeLog =  gglGameFreeLogMapper.queryFreeGameLog(playerRedisEntity.getPlayerId(),gameId);
            BigDecimal betAmount;
            Long bettime=System.currentTimeMillis();
            if(freeLog!=null){
                freeLog.setIsUse(true);
                freeLog.setUseAt(System.currentTimeMillis());
                betAmount=BigDecimal.ZERO;
            }else{//不存在免费游戏-则扣除对应的投注金额
                //获取游戏对应的数据--根据gameId查找--暂时测试数据写死为1
                betAmount=gglGameItem.getBetAmount();
                BigDecimal beforeAmount=walletInfo.getMoney();
                BigDecimal afterAmount= beforeAmount.subtract(betAmount);
                if(afterAmount.compareTo(BigDecimal.ZERO)==-1){
                    throw new ServiceBaseException(ServiceErrorCode.ERROR1002);
                }
                walletInfo.setMoney(afterAmount);
                //生成投注金币日志
                BrazilCoinChangeLog coinChangeLogDto = new BrazilCoinChangeLog();
                coinChangeLogDto.setGameId(gameId.toString());
                coinChangeLogDto.setThirdRate(BigDecimal.ZERO);
                coinChangeLogDto.setGameTransactionPkId(txid);
                coinChangeLogDto.setOperateTime(new Date());
                coinChangeLogDto.setOperateDate(coinChangeLogDto.getOperateTime());
                coinChangeLogDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_BET);
                coinChangeLogDto.setBalanceBefore(beforeAmount);
                coinChangeLogDto.setBalanceAfter(afterAmount);
                coinChangeLogDto.setOperateAmount(betAmount);
                coinChangeLogDto.setAgentId(playerRedisEntity.getAgentId());
                coinChangeLogDto.setPlayerId(playerRedisEntity.getPlayerId());
                coinChangeLogDto.setOperateSource(txid);
                coinChangeLogDto.setGamePayoffCommission(BigDecimal.ZERO);
                coinChangeLogDto.setIsTest(playerRedisEntity.getPlayerInfo().getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST));
                coinChangeLogDto.setGameType(999);
                coinChangeLogDto.setOperator("刮刮乐投注");
                brazilCoinChangeLogMapper.insert(coinChangeLogDto);
                processCoinLog(coinChangeLogDto,walletInfo);
            }
            //生成游戏记录
            GglGameLog gameLog=new GglGameLog();
            gameLog.setAgentId(playerRedisEntity.getAgentId());
            gameLog.setPlayerId(playerRedisEntity.getPlayerId());
            gameLog.setGameId(gameId);
            gameLog.setIsFree(freeLog!=null);
            gameLog.setTxid(txid);
            gameLog.setBetAmount(betAmount);
            gameLog.setIsWin(false);
            gameLog.setPayoffAmount(BigDecimal.ZERO);
            gameLog.setWinloseAmount(betAmount.negate());
            gameLog.setResult(card.get("prizeGrid").toString());
            gameLog.setGameTime(new Date());
            gameLog.setGameDate(new Date());
            gameLog.setIsTest(playerRedisEntity.getPlayerInfo().getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST));
            //结果为赢
            BigDecimal payoff=BigDecimal.ZERO;
            if (Boolean.TRUE.equals(card.get("win"))) {
                payoff=new BigDecimal(card.get("winAmount").toString());
                //游戏日志
                gameLog.setIsWin(true);
                gameLog.setPayoffAmount(payoff);
                gameLog.setWinloseAmount(gameLog.getPayoffAmount().subtract(gameLog.getBetAmount()));
                //操作玩家钱包
                BigDecimal beforeAmount=walletInfo.getMoney();
                BigDecimal afterAmount= beforeAmount.add(payoff);
                walletInfo.setMoney(afterAmount);
                //生成派彩金币日志
                BrazilCoinChangeLog coinChangeLogDto = new BrazilCoinChangeLog();
                coinChangeLogDto.setGameId(gameId.toString());
                coinChangeLogDto.setThirdRate(BigDecimal.ZERO);
                coinChangeLogDto.setGameTransactionPkId("P:"+txid);
                coinChangeLogDto.setOperateTime(new Date());
                coinChangeLogDto.setOperateDate(coinChangeLogDto.getOperateTime());
                coinChangeLogDto.setOperateType(BaseConstants.WALLET_LOG_OPERATE_PAYOFF);
                coinChangeLogDto.setBalanceBefore(beforeAmount);
                coinChangeLogDto.setBalanceAfter(afterAmount);
                coinChangeLogDto.setOperateAmount(payoff);
                coinChangeLogDto.setAgentId(playerRedisEntity.getAgentId());
                coinChangeLogDto.setPlayerId(playerRedisEntity.getPlayerId());
                coinChangeLogDto.setOperateSource("P:"+txid);
                coinChangeLogDto.setGamePayoffCommission(BigDecimal.ZERO);
                coinChangeLogDto.setIsTest(playerRedisEntity.getPlayerInfo().getPlayerRole().equals(BaseConstants.PLAYER_ROLE_TEST));
                coinChangeLogDto.setGameType(999);
                coinChangeLogDto.setOperator("刮刮乐派彩");
                brazilCoinChangeLogMapper.insert(coinChangeLogDto);
                processCoinLog(coinChangeLogDto,walletInfo);
            }
            //插入游戏日志
            gglGameLogMapper.insert(gameLog);
            //更新玩家钱包
            brazilPlayerWalletInfoService.updateById(walletInfo);
            GglGamePlayOutDto outDto=new GglGamePlayOutDto();
            outDto.setBalance(walletInfo.getMoney());
            outDto.setIsWin(Boolean.TRUE.equals(card.get("win")));
            outDto.setWinAmount(payoff);
            outDto.setFreeNum(0);

            List<GglGameItemDto> resultImg=new ArrayList<>();
            List<Long> prizeGrid = (List<Long>) card.get("prizeGrid");
            log.info(prizeGrid.toString());
            for (Long aLong : prizeGrid) {
                for (GglGamePrizeItemConfig pool : pools) {
                    if(pool.getId().equals(aLong)){
                        GglGameItemDto itemDto=new GglGameItemDto();
                        itemDto.setImg(pool.getImg());
                        itemDto.setVal(pool.getReward());
                        itemDto.setRewardType(pool.getRewardType());
                        resultImg.add(itemDto);
                        break;
                    }
                }
            }
            outDto.setResultImg(resultImg);
            outDto.setWinReuslt((List<Integer>) card.get("winResult"));
            return outDto;

        } catch (ServiceBaseException e) {
            log.error(e.getMessage(), e);
            throw new ServiceException(e.getMessage());
        }  catch (Exception e) {
            log.error(e.getMessage(), e);
            throw new ServiceException(e.getMessage());
        } finally {
            //解锁
            if (isLock) {
                redisUtil.unlock(cacheKey, cacheVal);
            }
        }
    }


    private void processCoinLog(BrazilCoinChangeLog data,BrazilPlayerWalletInfo walletInfo){
        try {
            //成长值,总打码量
            gradeStatisticsInfo(data);
            //打码任务
            amountOfCodingStatisticsInfo(data,walletInfo);
        }catch (Exception e){
            log.error("刮刮乐游戏-处理金币日志失败：{}",data);
        }
    }

    /**
     * VIP成长值处理,总打码量
     */
    private void gradeStatisticsInfo(BrazilCoinChangeLog data) {
        if (data.getOperateAmount().compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        LambdaQueryWrapper<AgentVipConfig> wrapper = new LambdaQueryWrapper();
        wrapper.eq(AgentVipConfig::getAgentId, data.getAgentId());
        AgentVipConfig brazilAgentVipConfig = brazilAgentVipConfigMapper.selectOne(wrapper);
        if (BaseConstants.WALLET_LOG_OPERATE_BET.equals(data.getOperateType())) {
            if (brazilAgentVipConfig != null && brazilAgentVipConfig.getUpgrade().equals(2)) {
                //投注
                brazilPlayerInfoMapper.updatePlayerAddMosaic(data.getPlayerId(), data.getOperateAmount());
            } else {
                //投注
                brazilPlayerInfoMapper.updatePlayerVipAddMosaic(data.getPlayerId(), data.getOperateAmount());
            }
        } else if (BaseConstants.WALLET_LOG_OPERATE_BET_CANCEL.equals(data.getOperateType())) {
            if (brazilAgentVipConfig != null && brazilAgentVipConfig.getUpgrade().equals(2)) {
                //投注取消
                brazilPlayerInfoMapper.updatePlayerAddMosaic(data.getPlayerId(), data.getOperateAmount().negate());
            } else {
                //投注取消
                brazilPlayerInfoMapper.updatePlayerVipAddMosaic(data.getPlayerId(), data.getOperateAmount().negate());
            }
        } else if (BaseConstants.WALLET_LOG_OPERATE_PAYOFF.equals(data.getOperateType())) {
            //派彩 增加派彩统计值
            brazilPlayerInfoMapper.updatePlayerPayoffValue(data.getPlayerId(), data.getOperateAmount());
        } else if (BaseConstants.WALLET_LOG_OPERATE_PAYOFF_CANCEL.equals(data.getOperateType())) {
            //派彩 增加派彩统计值
            brazilPlayerInfoMapper.updatePlayerPayoffValue(data.getPlayerId(), data.getOperateAmount().negate());
        }
    }

    /**
     * 打码任务处理
     */
    private void amountOfCodingStatisticsInfo(BrazilCoinChangeLog data,BrazilPlayerWalletInfo walletInfo) {
        if(walletInfo.getWithdrawLimitAmount()==null){
            walletInfo.setWithdrawLimitAmount(BigDecimal.ZERO);
        }
        if (data.getOperateAmount().compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        BigDecimal opAmount = data.getOperateAmount();
        //投注
        if (BaseConstants.WALLET_LOG_OPERATE_BET.equals(data.getOperateType())) {
            //减少
            //brazilPlayerWalletInfoMapper.updatePlayerWithdrawLimitValue(data.getPlayerId(), opAmount.negate());
            walletInfo.setWithdrawLimitAmount(walletInfo.getWithdrawLimitAmount().add( opAmount.negate()));
            //保存消耗日志
            BrazilVerificationOfWithdrawalConsumeLog consumeLog = new BrazilVerificationOfWithdrawalConsumeLog();
            consumeLog.setAgentId(data.getAgentId());
            consumeLog.setPlayerId(data.getPlayerId());
            consumeLog.setOperateType(1);
            consumeLog.setOperateAmount(opAmount.negate());
            consumeLog.setOperateTime(data.getOperateTime());
            consumeLog.setOpAccount("Player bet");
            brazilVerificationOfWithdrawalConsumeLogMapper.insert(consumeLog);
        } else if (BaseConstants.WALLET_LOG_OPERATE_BET_CANCEL.equals(data.getOperateType())) {
            //取消投注
            //增加
            //brazilPlayerWalletInfoMapper.updatePlayerWithdrawLimitValue(data.getPlayerId(), opAmount);
            walletInfo.setWithdrawLimitAmount(walletInfo.getWithdrawLimitAmount().add( opAmount));
            //保存消耗日志
            BrazilVerificationOfWithdrawalConsumeLog consumeLog = new BrazilVerificationOfWithdrawalConsumeLog();
            consumeLog.setAgentId(data.getAgentId());
            consumeLog.setPlayerId(data.getPlayerId());
            consumeLog.setOperateType(1);
            consumeLog.setOperateAmount(opAmount);
            consumeLog.setOperateTime(data.getOperateTime());
            consumeLog.setOpAccount("Player bet cancel");
            brazilVerificationOfWithdrawalConsumeLogMapper.insert(consumeLog);
        }
        if(walletInfo.getWithdrawLimitAmount().compareTo(BigDecimal.ZERO)==-1){
            walletInfo.setWithdrawLimitAmount(BigDecimal.ZERO);
        }
    }

    // 测试用 main 方法
    /*public static void main(String[] args) {
        List<GglGamePrizeItemConfig> pool = Arrays.asList(
                new GglGamePrizeItemConfig(0l,1,0l,"", new BigDecimal(1), new BigDecimal(60),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(1l,1,0l,"", new BigDecimal(2), new BigDecimal(30),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(2l,1,0l,"", new BigDecimal(5), new BigDecimal(5),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(3l,1,0l,"", new BigDecimal(10), new BigDecimal(4),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(4l,1,0l,"", new BigDecimal(15), new BigDecimal(3),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(5l,1,0l,"", new BigDecimal(20), new BigDecimal(2),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(6l,1,0l,"", new BigDecimal(30), new BigDecimal(1),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(7l,1,0l,"", new BigDecimal(50), new BigDecimal(0.5),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(8l,1,0l,"", new BigDecimal(100), new BigDecimal(0.3),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(9l,1,0l,"", new BigDecimal(188), new BigDecimal(0.1),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(10l,1,0l,"", new BigDecimal(200), new BigDecimal(0.001),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(11l,1,0l,"", new BigDecimal(300), new BigDecimal(0.0001),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(12l,1,0l,"", new BigDecimal(500), new BigDecimal(0.00001),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(13l,1,0l,"", new BigDecimal(800), new BigDecimal(0.00001),new BigDecimal(5),1),
                new GglGamePrizeItemConfig(14l,1,0l,"", new BigDecimal(1000), new BigDecimal(0.00001),new BigDecimal(5),1)
        );

        Integer winNum = 0;
        Map<Long, Integer> winItems = new HashMap<>();

        BigDecimal bet = BigDecimal.ZERO;    // 总投注金额
        BigDecimal payoff = BigDecimal.ZERO; // 总派彩金额

        int testCount = 100000;
        for (int i = 0; i < testCount; i++) {
            bet = bet.add(BigDecimal.ONE); // 每局投注1元

            Map<String, Object> card = generateScratchCard(pool, 9,false); // RTP=5%
            if (Boolean.TRUE.equals(card.get("win"))) {
                winNum++;
                Long winId = ((Number) card.get("winningId")).longValue();

                // 查找中奖金额
                BigDecimal reward = pool.stream()
                        .filter(p -> Objects.equals(p.getId(), winId))
                        .map(GglGamePrizeItemConfig::getReward)
                        .findFirst()
                        .orElse(BigDecimal.ZERO);

                payoff = payoff.add(reward);

                // 统计次数
                winItems.merge(winId, 1, Integer::sum);
            }
        }

        BigDecimal winlose = payoff.subtract(bet); // 输赢金额 = 派彩 - 投注

        log.info("🎯 总投注金额：{}", bet);
        log.info("💰 总派彩金额：{}", payoff);
        log.info("📉 输赢金额（正数为平台亏）：{}", winlose);
        log.info("🏆 中奖次数：{}", winNum);
        log.info("🎁 中奖集合明细：{}", winItems);
    }
*/

    public static Map<String, Object> generateScratchCard(List<GglGamePrizeItemConfig>items,BigDecimal rtp,Boolean isTest,Boolean lose,Boolean mustLose) {
        //测试玩家修改rtp统一为8
        if(isTest){
            rtp= RandomUtil.randomBigDecimal(new BigDecimal(3), new BigDecimal(10));
        }else{
            if (lose || rtp.compareTo(BigDecimal.ZERO)<1) {
                rtp = RandomUtil.randomBigDecimal(BigDecimal.ZERO, new BigDecimal(5)); // 0%~30%
            }
        }
        //必输状态标识
        if(!isTest&&mustLose){
            rtp=BigDecimal.ZERO;
        }


        BigDecimal rtpPoint=rtp.multiply(new BigDecimal(1000));
        BigDecimal random=RandomUtil.randomBigDecimal(BigDecimal.ZERO,new BigDecimal(10000));

        boolean isWin = random.compareTo(rtpPoint)<1;
        List<Long> result = new ArrayList<>();
        Long winningId = null;
        BigDecimal winAmount=BigDecimal.ZERO;
        if (isWin) {
            winningId = pickPrizeByWeight(items,isTest,!isTest&&lose);
            winAmount = getRewardById(items, winningId);

            int count = 3 ; // 3次
            for (int i = 0; i < count; i++) {
                result.add(winningId);
            }
            while (result.size() < 9) {
                Long otherId;
                do {
                    otherId = items.get(new Random().nextInt(items.size())).getId();
                } while (otherId == winningId || Collections.frequency(result, otherId) >= 2);
                result.add(otherId);
            }
        } else {
            while (result.size() < 9) {
                Long randomId = items.get(new Random().nextInt(items.size())).getId();
                long count = result.stream().filter(i -> i == randomId).count();
                if (count < 2) {
                    result.add(randomId);
                }
            }
            // 防止误中
            Map<Long, Long> freq = result.stream().collect(Collectors.groupingBy(e -> e, Collectors.counting()));
            boolean accidentalWin = freq.values().stream().anyMatch(v -> v >= 3);
            if (accidentalWin) return generateScratchCard(items,rtp,isTest,lose,mustLose);
        }
        Collections.shuffle(result);
        //中奖下标
        List<Integer> winResult=new ArrayList<>();
        if(isWin){
            for (int i=0;i<result.size();i++) {
                if(winningId.equals(result.get(i))){
                    winResult.add(i);
                }
            }
        }
        Map<String, Object> res = new HashMap<>();
        res.put("success", true);
        res.put("prizeGrid", result);
        res.put("winResult", winResult);
        res.put("win", isWin);
        res.put("winningId", isWin ? winningId : null);
        res.put("winAmount", isWin ? winAmount : BigDecimal.ZERO);
        return res;
    }

    private static Long pickPrizeByWeight(List<GglGamePrizeItemConfig> items, Boolean isTest, Boolean onlyTop5) {
        if (items == null || items.isEmpty()) {
            return null; // ✅ 非空判断
        }

        // 如果需要限制只在前 5 个奖品里抽
        List<GglGamePrizeItemConfig> candidateItems = onlyTop5
                ? items.subList(0, Math.min(5, items.size()))
                : items;

        // 计算总权重
        BigDecimal totalWeight;
        if (isTest) {
            totalWeight = candidateItems.stream()
                    .map(GglGamePrizeItemConfig::getTestWeight)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        } else {
            totalWeight = candidateItems.stream()
                    .map(GglGamePrizeItemConfig::getWeight)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        if (totalWeight.compareTo(BigDecimal.ZERO) == 0) {
            return candidateItems.get(0).getId(); // ✅ 防止除零问题
        }

        // 生成随机数
        BigDecimal rand = BigDecimal.valueOf(Math.random()).multiply(totalWeight);
        BigDecimal current = BigDecimal.ZERO;

        for (GglGamePrizeItemConfig p : candidateItems) {
            current = current.add(isTest ? p.getTestWeight() : p.getWeight());
            if (rand.compareTo(current) < 1) {
                return p.getId();
            }
        }

        // 理论上不会到这里，保险返回最后一个
        return candidateItems.get(candidateItems.size() - 1).getId();
    }
    private static BigDecimal getRewardById(List<GglGamePrizeItemConfig> list, Long id) {
        return list.stream()
                .filter(p -> Objects.equals(p.getId(), id))
                .map(GglGamePrizeItemConfig::getReward)
                .findFirst()
                .orElse(BigDecimal.ZERO);
    }
}
