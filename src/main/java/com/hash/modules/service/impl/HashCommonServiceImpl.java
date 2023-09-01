package com.hash.modules.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hash.business.game.hashGameInfo.HashGameInfoEntity;
import com.hash.business.game.hashGameLottery.HashGameLotteryEntity;
import com.hash.business.game.hashGameLottery.HashGameLotteryService;
import com.hash.business.player.hashChainWallet.HashChainWalletInfoEntity;
import com.hash.business.player.hashChainWallet.HashChainWalletInfoService;
import com.hash.business.player.hashPlayer.HashPlayerEntity;
import com.hash.business.player.hashPlayer.HashPlayerService;
import com.hash.business.player.hashPlayer.dto.QueryPlayerBaseInfoOutDto;
import com.hash.business.player.hashPlayerDepositLog.HashPlayerDepositLogEntity;
import com.hash.business.player.hashPlayerDepositLog.HashPlayerDepositLogService;
import com.hash.business.player.hashPlayerHashWallet.HashPlayerHashWalletEntity;
import com.hash.business.player.hashPlayerHashWallet.HashPlayerHashWalletService;
import com.hash.business.player.hashPlayerLotteryGameLog.HashPlayerLotteryGameLogEntity;
import com.hash.business.player.hashPlayerLotteryGameLog.HashPlayerLotteryGameLogService;
import com.hash.business.player.hashPlayerReferral.HashPlayerReferralEntity;
import com.hash.business.player.hashPlayerReferral.HashPlayerReferralService;
import com.hash.business.player.hashPlayerWallet.HashPlayerWalletEntity;
import com.hash.business.player.hashPlayerWallet.HashPlayerWalletService;
import com.hash.business.player.hashPlayerWalletLog.HashPlayerWalletLogEntity;
import com.hash.business.player.hashPlayerWalletLog.HashPlayerWalletLogService;
import com.hash.business.player.hashPlayerWithdrawLog.HashPlayerWithdrawLogEntity;
import com.hash.business.player.hashPlayerWithdrawLog.HashPlayerWithdrawLogService;
import com.hash.business.referral.hashReferralConfig.HashReferralConfigEntity;
import com.hash.business.referral.hashReferralConfig.HashReferralConfigService;
import com.hash.business.referral.hashReferralLog.HashReferralLogEntity;
import com.hash.business.referral.hashReferralLog.HashReferralLogService;
import com.hash.business.referral.hashReferralLog.dto.BuildReferralLogInDto;
import com.hash.business.system.customerCustomerServiceConfiguration.CustomerServiceConfigurationEntity;
import com.hash.business.system.customerCustomerServiceConfiguration.CustomerServiceConfigurationService;
import com.hash.common.CommonConstant;
import com.hash.common.constant.LotteryGameConstant;
import com.hash.common.constant.StaticConstant;
import com.hash.err.ServiceException;
import com.hash.modules.dto.in.*;
import com.hash.modules.dto.out.*;
import com.hash.modules.mapper.HashCommonMapper;
import com.hash.modules.mapper.HashGameInfoFrontMapper;
import com.hash.modules.service.HashApiService;
import com.hash.modules.service.HashCommonService;
import com.hash.util.hash.Response;
import com.hash.util.hash.Tron;
import com.hash.util.hash.Trx10Transaction;
import com.hash.util.redis.RedisUtil;
import com.hash.utils.*;
import com.hash.utils.createAddress.Wallet;
import com.hash.utils.lottery.LotteryGameUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.thymeleaf.util.MapUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class HashCommonServiceImpl implements HashCommonService {

    @Resource
    private RedisUtil redisUtil;

    @Resource
    private HashPlayerService hashPlayerService;

    @Resource
    private HashPlayerWalletService hashPlayerWalletService;

    @Resource
    private HashPlayerHashWalletService hashPlayerHashWalletService;

    @Resource
    private HashPlayerWalletLogService hashPlayerWalletLogService;

    @Resource
    private HashPlayerLotteryGameLogService hashPlayerLotteryGameLogService;

    @Resource
    private HashChainWalletInfoService hashChainWalletInfoService;

    @Resource
    private HashApiService hashApiService;

    @Resource
    private HashGameLotteryService hashGameLotteryService;

    @Resource
    private HashPlayerDepositLogService hashPlayerDepositLogService;

    @Resource
    private HashPlayerWithdrawLogService hashPlayerWithdrawLogService;

    @Resource
    private HashCommonMapper hashCommonMapper;

    @Resource
    private HashGameInfoFrontMapper hashGameInfoFrontMapper;

    @Resource
    private HashReferralLogService hashReferralLogService;

    @Resource
    private HashPlayerReferralService hashPlayerReferralService;

    @Resource
    private HashReferralConfigService hashReferralConfigService;

    @Resource
    private CustomerServiceConfigurationService customerServiceConfigurationService;

    @Resource
    private Tron tron;

    //投注缓存的key
    private final String HASH_LOTTERY_BET_CACHE = "HASH:LOTTERY:BET:";
    //投注缓存有效时间
    private final Long HASH_LOTTERY_BET_CACHE_EXPIRE = 300l;

    final String GAME_NAME = "LOTTERY";


    @Override
    @Transactional
    public void createPlayer(CreatePlayerInDto dto) throws Exception {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new ServiceException("The two entered passwords do not match!");
        }
        //校验账户是否存在
        if (hashPlayerService.vaildAccountId(dto.getAccount())) {
            throw new ServiceException("Account id is existed!");
        }
        //校验绑定hash地址是否合法
        String hashAddress = dto.getWalletAddress().replaceAll(" ", "");
        JSONObject vaildAddress = Wallet.validAddress(hashAddress);
        Boolean isVaild = vaildAddress.getBoolean("result");
        if (!isVaild) {
            throw new ServiceException("WalletAddress is error: " + vaildAddress.getString("message"));
        }
        //判断地址是否已被绑定
        Boolean isBind = hashPlayerHashWalletService.count(
                new LambdaQueryWrapper<HashPlayerHashWalletEntity>()
                        .eq(HashPlayerHashWalletEntity::getHashWalletAddress, hashAddress)
        ) > 0 ? true : false;
        if (isBind) {
            //钱包地址已被使用
            throw new ServiceException("Hash address already in use!");
        }

        //校验推广码-不为空的情况下
        Integer referralPlayerId = null;
        if (StringUtils.isNotBlank(dto.getReferralCode())) {
            HashPlayerEntity referralPlayer = hashPlayerService.getOne(
                    new LambdaQueryWrapper<HashPlayerEntity>()
                            .eq(HashPlayerEntity::getReferralCode, dto.getReferralCode())
            );
            if (referralPlayer == null) {
                throw new ServiceException("Referral code invalid!");
            }
            referralPlayerId = referralPlayer.getId();
        }
        //生成12为的用户密码盐
        String salt = PasswordUtil.randomGen(8);
        //生成加密的密码字符-hex
        String encryptPwd = PasswordUtil.encrypt(dto.getAccount(), dto.getPassword(), salt);
        //生成玩家信息
        HashPlayerEntity player = new HashPlayerEntity();
        player.setAccount(dto.getAccount());
        player.setEmail(dto.getMailAddress());
        player.setSalt(salt);
        player.setPassword(encryptPwd);
        player.setRegisterTime(LocalDateTime.now());
        player.setDelFlag(CommonConstant.DEL_FLAG_0);
        player.setStatus(CommonConstant.STATUS_NORMAL);
        //生成八位数的推广码
        player.setReferralCode(PasswordUtil.randomGen(8).toUpperCase(Locale.ROOT));
        hashPlayerService.save(player);
        Integer playerId = player.getId();
        //创建转介关联信息
        if (referralPlayerId != null) {
            HashPlayerReferralEntity referral = new HashPlayerReferralEntity();
            referral.setMainPlayerId(referralPlayerId);
            referral.setSubPlayerId(playerId);
            this.hashPlayerReferralService.save(referral);
        }
        //创建玩家钱包
        hashPlayerWalletService.createPlayerWallet(playerId);
        //生成玩家链上钱包
        CreatHashAccountAddressToPlayerInDto addressToPlayerInDto = new CreatHashAccountAddressToPlayerInDto();
        addressToPlayerInDto.setPassword(player.getPassword());
        addressToPlayerInDto.setPlayerId(playerId);
        String hashWalletAddress = hashApiService.createHashAccountAddressToPlayer(addressToPlayerInDto);
        //保存玩家虚拟钱包信息
        HashPlayerHashWalletEntity hashPlayerHashWallet = new HashPlayerHashWalletEntity();
        hashPlayerHashWallet.setPlayId(playerId);
        hashPlayerHashWallet.setHashWalletAddress(hashAddress);
        hashPlayerHashWallet.setChainWalletAddress(hashWalletAddress);
        hashPlayerHashWalletService.save(hashPlayerHashWallet);
    }


    @Override
    @Transactional
    public PlayerLoginOutDto playerLogin(PlayerLoginInDto dto, HttpServletRequest servletRequest) {
        //根据账号获取玩家
        HashPlayerEntity player = hashPlayerService.getPlayerInfoByAccountId(dto.getAccount());
        HashPlayerWalletEntity playerWallet = hashPlayerWalletService.getPlayerWalletForUpdate(player.getId());
        HashPlayerWalletEntity wallet = hashPlayerWalletService.getPlayerWalletForUpdate(player.getId());
        HashPlayerHashWalletEntity hashWallet = hashPlayerHashWalletService.getOne(
                new LambdaQueryWrapper<HashPlayerHashWalletEntity>()
                        .eq(HashPlayerHashWalletEntity::getPlayId, player.getId()));
        if (player == null) {
            //玩家不存在
            throw new ServiceException("Player not exists!");
        }
        //玩家账号状态校验
        PlayerLoginUtils.verifyPlayerStatus(player);
        //根据登录的密码加密后比对密码是否正确
        //生成加密的密码字符-hex
        String encryptPwd = PasswordUtil.encrypt(dto.getAccount(), dto.getPassword(), player.getSalt());
        if (!encryptPwd.equals(player.getPassword())) {
            //密码不正确
            throw new ServiceException("The login password is incorrect!");
        }
        //记录玩家的登录信息
        player.setLastLoginTime(LocalDateTime.now());
        player.setLastLoginIp(IpUtils.getIpAddr(servletRequest));
        this.hashPlayerService.updateById(player);
        //生成玩家token
        String token = PlayerLoginUtils.attachPlayerInfo(player, redisUtil);
        //返回对象
        PlayerLoginOutDto outDto = new PlayerLoginOutDto();
        //判断是否设置了支付密码
        if (!Objects.equals(player.getWithdrawPassword(), "")) {
            outDto.setPwdStatus("1");
        } else {
            outDto.setPwdStatus("0");
        }
        outDto.setRealBalance(playerWallet.getRealBalance());
        outDto.setActivityBalance(playerWallet.getActivityBalance());
        outDto.setToken(token);
        outDto.setAccountId(player.getAccount());
        outDto.setStatus(player.getStatus());
        outDto.setReferralCode(player.getReferralCode());
        outDto.setHashWalletAddress(hashWallet.getHashWalletAddress());
        outDto.setChainWalletAddress(hashWallet.getChainWalletAddress());
        return outDto;
    }

    @Override
    public void playerLoginOut(HttpServletRequest servletRequest) {
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        PlayerLoginUtils.playerLoginOut(player, redisUtil);
    }

    @Override
    @Transactional
    public void modifyPassword(ModifyPasswordInDto dto, HttpServletRequest request) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(request, hashPlayerService, redisUtil);
        //登录密码校验
        String loginPwd = PasswordUtil.encrypt(player.getAccount(), dto.getOldPassword(), player.getSalt());
        if (!loginPwd.equals(player.getPassword())) {
            throw new ServiceException("The login password is incorrect!");
        }
        //两次密码是否输入一致
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new ServiceException("The passwords entered twice do not match!");
        }
        String pwd = PasswordUtil.encrypt(player.getAccount(), dto.getConfirmPassword(), player.getSalt());
        player.setPassword(pwd);
        hashPlayerService.updateById(player);
    }

    @Override
    public QueryPlayerBaseInfoOutDto queryPlayerBaseInfo(HttpServletRequest servletRequest) {
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        QueryPlayerBaseInfoOutDto outDto = hashPlayerService.queryPlayerBaseInfo(player.getId());
        return outDto;
    }

    @Override
    @Transactional
    public void bindWithdrawPassword(BindWithdrawPasswordInDto dto, HttpServletRequest servletRequest) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        //登录密码校验
        String loginPwd = PasswordUtil.encrypt(player.getAccount(), dto.getLoginPassword(), player.getSalt());
        if (!loginPwd.equals(player.getPassword())) {
            throw new ServiceException("The login password is incorrect!");
        }
        //两次密码是否输入一致
        if (!dto.getWithdrawPassword().equals(dto.getConfirmPassword())) {
            throw new ServiceException("The withdrawal passwords entered twice are inconsistent!");
        }
        String withdrawPwd = PasswordUtil.encrypt(player.getAccount(), dto.getWithdrawPassword(), player.getSalt());
        player.setWithdrawPassword(withdrawPwd);
        hashPlayerService.updateById(player);
    }

    @Override
    @Transactional
    public void bindAddress(String address, HttpServletRequest request) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(request, hashPlayerService, redisUtil);
        //校验绑定hash地址是否合法
        JSONObject vaildAddress = Wallet.validAddress(address);
        Boolean isVaild = vaildAddress.getBoolean("result");
        if (!isVaild) {
            throw new ServiceException("WalletAddress is error: " + vaildAddress.getString("message"));
        }
        //判断地址是否已被绑定
        Boolean isBind = hashPlayerHashWalletService.count(
                new LambdaQueryWrapper<HashPlayerHashWalletEntity>()
                        .eq(HashPlayerHashWalletEntity::getHashWalletAddress, address)
        ) > 0 ? true : false;
        if (isBind) {
            //钱包地址已被使用
            throw new ServiceException("Hash address already in use!");
        }
        HashPlayerHashWalletEntity wallet = hashPlayerHashWalletService.getOne(
                new LambdaQueryWrapper<HashPlayerHashWalletEntity>()
                        .eq(HashPlayerHashWalletEntity::getPlayId, player.getId()));
        wallet.setHashWalletAddress(address);
        hashPlayerHashWalletService.updateById(wallet);
    }

    @Override
    @Transactional
    public void changeWithdrawPassword(ChangeWithdrawPasswordInDto dto, HttpServletRequest servletRequest) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        //旧提款密码校验
        String oldPwd = PasswordUtil.encrypt(player.getAccount(), dto.getOldWithdrawPassword(), player.getSalt());
        if (!oldPwd.equals(player.getWithdrawPassword())) {
            throw new ServiceException("The old withdrawal password is incorrect!");
        }
        //两次密码是否输入一致
        if (!dto.getNewWithdrawPassword().equals(dto.getConfirmPassword())) {
            throw new ServiceException("The withdrawal passwords entered twice are inconsistent!");
        }
        String withdrawPwd = PasswordUtil.encrypt(player.getAccount(), dto.getNewWithdrawPassword(), player.getSalt());
        player.setWithdrawPassword(withdrawPwd);
        hashPlayerService.updateById(player);
    }

    @Override
    @Transactional
    public RefreshDepositOutDto refreshDeposit(HttpServletRequest servletRequest) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        //获取玩家充值钱包
        HashChainWalletInfoEntity depositWallet = hashChainWalletInfoService.getDepositWalletAddress(player.getId());
        HashPlayerWalletEntity wallet = hashPlayerWalletService.getPlayerWalletForUpdate(player.getId());
        try {
            //玩家金币日志list
            List<HashPlayerWalletLogEntity> logList = new ArrayList<>();
            //玩家充值日志list
            List<HashPlayerDepositLogEntity> depositLogList = new ArrayList<>();
            //查询充值钱包的转账记录-倒叙
            Response<Trx10Transaction> records = tron.getTransactionsTRC10AndTRX(depositWallet.getWalletAddress(), true, false, 20, true, null);
            List<Trx10Transaction> datas = records.data;
            //循环遍历交易历史
            for (Trx10Transaction data : datas) {
                //根据交易id判断是否处理过-处理过则直接跳出
                String txid = data.txID;
                boolean isProcess = hashPlayerDepositLogService.isProcessByPlayerDeposit(txid);
                if (isProcess) {
                    break;
                }
                Trx10Transaction.RawData.Contract.Parameter.Value depositVal = data.raw_data.contract.get(0).parameter.value;
                String transType = data.raw_data.contract.get(0).type;
                //判断交易类型--TransferContract为trx交易 其他不做处理
                if (!transType.equals("TransferContract")) {
                    continue;
                }
                //充值金额 单位sum
                Long amount = depositVal.amount;
                BigDecimal beforeBalance = wallet.getRealBalance();
                //sum值/1 000 000 = 充值trx金额
                BigDecimal opAmount = new BigDecimal(amount).multiply(new BigDecimal(StaticConstant.HASH_TRX_SUM));
                //小于1的金额不处理
                if (opAmount.compareTo(BigDecimal.ONE) == -1) {
                    continue;
                }
                wallet.setRealBalance(wallet.getRealBalance().add(opAmount));
                //创建玩家金币日志
                HashPlayerWalletLogEntity logEntity = new HashPlayerWalletLogEntity();
                logEntity.setBeforeBalance(beforeBalance);
                logEntity.setAfterBalance(wallet.getRealBalance());
                logEntity.setPlayerId(player.getId());
                logEntity.setWalletType(StaticConstant.WALLET_REAL);
                logEntity.setOperateBalance(opAmount);
                logEntity.setOperateType(StaticConstant.WALLET_LOG_OPERATE_DEPOSIT);
                logEntity.setOperateUser("0");
                logEntity.setTransactionId(txid);
                logList.add(logEntity);
                //创建玩家充值日志
                HashPlayerDepositLogEntity depositLog = new HashPlayerDepositLogEntity();
                depositLog.setPlayId(player.getId());
                depositLog.setCurrency("TRX");
                depositLog.setFromAddress(depositVal.owner_address);
                depositLog.setToAddress(depositVal.to_address);
                depositLog.setTransHash(txid);
                depositLog.setTransAmount(opAmount);
                depositLog.setTransTime(LocalDateTime.now());
                depositLog.setTransFee(new BigDecimal(data.net_fee).multiply(new BigDecimal(StaticConstant.HASH_TRX_SUM)));
                depositLogList.add(depositLog);

            }
            //保存金币日志
            if (logList.size() > 0) {
                //更新钱包
                this.hashPlayerWalletService.updateById(wallet);
                this.hashPlayerWalletLogService.saveBatch(logList);
                this.hashPlayerDepositLogService.saveBatch(depositLogList);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new ServiceException(e.getMessage());
        }
        RefreshDepositOutDto outDto = new RefreshDepositOutDto();
        outDto.setRealAmount(wallet.getRealBalance());
        outDto.setActivityAmount(outDto.getActivityAmount());
        return outDto;
    }

    @Override
    @Transactional
    public void playerWithdraw(PlayerWithdrawInDto dto, HttpServletRequest servletRequest) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        //操作金额校验 必须大于等于限制金额
        BigDecimal opAmount = dto.getAmount();
        BigDecimal withdrawAmountLimit = new BigDecimal("100");
        if (opAmount.compareTo(withdrawAmountLimit) > -1) {
            throw new ServiceException(String.format("Withdrawal amount must be greater than %s !", withdrawAmountLimit));
        }
        //校验提款密码
        if (StringUtils.isBlank(player.getWithdrawPassword())) {
            throw new ServiceException("Please bind the withdrawal password first!");
        }
        //生成加密的密码字符-hex
        String withdrawPwd = PasswordUtil.encrypt(player.getAccount(), dto.getWithdrawPassword(), player.getSalt());
        if (!withdrawPwd.equals(player.getWithdrawPassword())) {
            throw new ServiceException("Withdrawal password is incorrect!");
        }
        //获取玩家钱包信息
        HashPlayerWalletEntity wallet = hashPlayerWalletService.getPlayerWalletForUpdate(player.getId());
        BigDecimal beforeBalance = wallet.getRealBalance();
        wallet.setRealBalance(wallet.getRealBalance().subtract(opAmount));
        //创建玩家金币日志
        HashPlayerWalletLogEntity logEntity = new HashPlayerWalletLogEntity();
        logEntity.setBeforeBalance(beforeBalance);
        logEntity.setAfterBalance(wallet.getRealBalance());
        logEntity.setPlayerId(player.getId());
        logEntity.setWalletType(StaticConstant.WALLET_REAL);
        logEntity.setOperateBalance(opAmount);
        logEntity.setOperateType(StaticConstant.WALLET_LOG_OPERATE_WITHDRAW);
        logEntity.setOperateUser("0");
        hashPlayerWalletLogService.save(logEntity);
        //创建玩家提现日志
        HashPlayerWithdrawLogEntity withdrawLog = new HashPlayerWithdrawLogEntity();
        withdrawLog.setPlayerId(player.getId());
        withdrawLog.setCurrency("TRX");
        withdrawLog.setToAddress(dto.getToAddress());
        withdrawLog.setApplyTime(LocalDateTime.now());
        withdrawLog.setCheckStatus(0);
        withdrawLog.setTransStatus(0);
        withdrawLog.setWithdrawAmount(opAmount);
        hashPlayerWithdrawLogService.save(withdrawLog);
    }

    @Override
    public QueryLotteryGameDetailOutDto queryLotteryGameDetail() {
        HashGameLotteryEntity lottery = hashGameLotteryService.queryNowLotteryGame();
        if (lottery == null) {
            //暂无任何可投注期数
            throw new ServiceException("There are currently no betting periods!");
        }
        QueryLotteryGameDetailOutDto outDto = new QueryLotteryGameDetailOutDto();
        BeanUtils.copyProperties(lottery, outDto);
        //上一期彩票信息
        QueryLotteryGameDetailPreResultOutDto preResultOutDto = queryLotteryPreResultGameDetail();
        outDto.setPreResultOutDto(preResultOutDto);
        return outDto;
    }

    @Override
    public QueryLotteryGameDetailPreResultOutDto queryLotteryPreResultGameDetail() {
        HashGameLotteryEntity lottery = hashGameLotteryService.getOne(
                new LambdaQueryWrapper<HashGameLotteryEntity>()
                        .orderByDesc(HashGameLotteryEntity::getBatchNo)
                        .last(" limit 1,1 ")
        );
        QueryLotteryGameDetailPreResultOutDto dto = new QueryLotteryGameDetailPreResultOutDto();
        if (lottery != null) {
            dto.setBatchNo(lottery.getBatchNo());
            dto.setBlockHash(lottery.getHashTxid());
            dto.setGameStatus(lottery.getGameStatus());
            if (StringUtils.isNotBlank(lottery.getRewardNums())) {//状态为正常结束时 表示上一期正常开奖
                List<String> rewardNums = Arrays.asList(lottery.getRewardNums().replaceAll(" ", "").split(","));
                ;
                List<Integer> res = rewardNums.stream().map(Integer::valueOf).collect(Collectors.toList());
                dto.setRewardNums(res);
            } else {
                List<Integer> res = new ArrayList<Integer>() {{
                    add(0);
                    add(0);
                    add(0);
                }};
                dto.setRewardNums(res);
            }
            if (StringUtils.isNotBlank(lottery.getRewardResult())) {
                JSONObject rewardResult = JSONObject.parseObject(lottery.getRewardResult());
                dto.setRewardResult(LotteryGameUtil.getPreResult(rewardResult));
            } else {
                List<Integer> results = new ArrayList<Integer>() {
                    {
                        add(LotteryGameConstant.BET_TYPE_SUM_SMALL);
                        add(LotteryGameConstant.BET_TYPE_SUM_EVEN);
                        add(LotteryGameConstant.BET_TYPE_DT_TIE);
                        add(0);
                        add(0);
                    }
                };
                dto.setRewardResult(results);
            }
        }
        return dto;
    }


    @Override
    @Transactional
    public PlayerBetOutDto playerBet(PlayerBetInDto dto, HttpServletRequest servletRequest) {
        Date reqDate = new Date();
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        if (dto.getBetItems() == null || dto.getBetItems().size() == 0) {
            throw new ServiceException("Please select a betting item!");
        }
        //获取当前盘口信息
        HashGameLotteryEntity lottery = hashGameLotteryService.queryNowLotteryGame();
        if (lottery == null) {
            //开启新一期游戏中，请稍等
            throw new ServiceException("Opening, please wait!");
        }
        //当前时间
        Long nowtime = reqDate.getTime() / 1000;
        //封盘时间 = 原结束时间-封盘时长  即获取封盘的时间不可投注
        Long closureTime = lottery.getEndTimestamp() - StaticConstant.LOTTERY_CLOSURE_TIME;
        if (nowtime >= closureTime) {
            //封盘中，请等待新一期游戏
            throw new ServiceException("In closing, please wait for the new issue!");
        }
        //获取玩家钱包信息
        HashPlayerWalletEntity playerWallet = hashPlayerWalletService.getPlayerWalletForUpdate(player.getId());
        //获取投注集合
        List<PlayerBetItemInDto> betItems = dto.getBetItems();
        BigDecimal totalBet = BigDecimal.ZERO;
        for (PlayerBetItemInDto betitem : betItems) {
            //判断投注集合的投注项是否合法
            if (!LotteryGameConstant.winOdds.containsKey(betitem.getGameType())) {
                throw new ServiceException("Game type is illegal!");//游戏类型非法
            }
            if (!LotteryGameConstant.winOdds.get(betitem.getGameType()).containsKey(betitem.getBetNum())) {
                throw new ServiceException("Bet num is illegal!");//投注号码非法
            }
            totalBet = totalBet.add(betitem.getBetAmount());
        }
        //投注钱包错误
        if (!(dto.getOpAmountType().equals(StaticConstant.WALLET_REAL) || dto.getOpAmountType().equals(StaticConstant.WALLET_ACTIVITY))) {
            throw new ServiceException("Betting wallet error!");
        }

        //金币日志log list
        List<HashPlayerWalletLogEntity> loglist = new ArrayList<>();
        //钱包操作
        if (totalBet.compareTo(BigDecimal.ZERO) == 1) {
            //投注限额校验
            if (!this.vaildBetAmount(totalBet)) {
                throw new ServiceException("Illegal betting limit!");
            }
            //获取当前余额
            BigDecimal beforeBalance = playerWallet.getBalance(dto.getOpAmountType());
            //判读余额是否足够
            if (totalBet.compareTo(beforeBalance) == 1) {
                throw new ServiceException("Insufficient balance!");
            }
            //扣除余额
            playerWallet.setBalance(dto.getOpAmountType(), beforeBalance.subtract(totalBet));
            //生成对应金币日志
            HashPlayerWalletLogEntity log = buildCoinChangeLog(player.getId()
                    , dto.getOpAmountType()
                    , beforeBalance
                    , totalBet
                    , playerWallet.getBalance(dto.getOpAmountType())
                    , StaticConstant.WALLET_LOG_OPERATE_BET
                    , lottery.getBatchNo());
            loglist.add(log);
        } else {
            throw new ServiceException("The betting amount cannot be less than 1 !");
        }

        if (loglist.size() > 0) {
            //更新玩家钱包
            this.hashPlayerWalletService.updateById(playerWallet);
            //保存金币变化日志
            this.hashPlayerWalletLogService.saveBatch(loglist);
        }
        //保存本次投注游戏记录
        HashPlayerLotteryGameLogEntity lotteryGameLog = new HashPlayerLotteryGameLogEntity();
        lotteryGameLog.setPlayerId(player.getId());
        lotteryGameLog.setBatchNo(lottery.getBatchNo());
        lotteryGameLog.setBetDetail(JSONObject.toJSONString(betItems));
        lotteryGameLog.setBetTime(reqDate.getTime());
        lotteryGameLog.setOpAmount(totalBet);
        lotteryGameLog.setWalletType(dto.getOpAmountType());
        lotteryGameLog.setIsWin(false);
        lotteryGameLog.setWinAmount(BigDecimal.ZERO);
        hashPlayerLotteryGameLogService.save(lotteryGameLog);
        //创建返佣日志--真金情况下才会有
        if (dto.getOpAmountType().equals(StaticConstant.WALLET_REAL)) {
            BuildReferralLogInDto referralLogInDto = new BuildReferralLogInDto();
            referralLogInDto.setSourcePlayerId(player.getId());
            referralLogInDto.setSourceAmount(totalBet);
            referralLogInDto.setGameType(StaticConstant.GAME_TYPE_LOTTERY);
            referralLogInDto.setOperateType(StaticConstant.WALLET_LOG_OPERATE_BET);
            this.hashReferralLogService.buildReferralLog(referralLogInDto);
        }
        //设置返回dto
        PlayerBetOutDto outDto = new PlayerBetOutDto();
        outDto.setRealBalance(playerWallet.getRealBalance());
        outDto.setActivityBalance(playerWallet.getActivityBalance());
        outDto.setTimestamp(reqDate.getTime());
        return outDto;
    }

    @Override
    public IPage<PlayerTrscationRecordsOutDto> queryPlayerTransactionRecords(PlayerTrscationRecordsInDto dto, HttpServletRequest servletRequest) {
//        if (dto.getType() == null) {
//            throw new ServiceException("Search type cannot be null!");
//        }
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        dto.setPlayerId(player.getId());
        if (dto.getPageNo() == null) {
            dto.setPageNo(1);
        }
        if (dto.getPageSize() == null) {
            dto.setPageSize(10);
        }
        Page<PlayerTrscationRecordsOutDto> page = new Page<PlayerTrscationRecordsOutDto>(dto.getPageNo(), dto.getPageSize());
        IPage<PlayerTrscationRecordsOutDto> pageList = hashCommonMapper.queryPlayerTransactionRecords(page, dto);
        return pageList;
    }

    @Override
    public List<QueryGameListOutDto> queryHashGameList(String gameCategory) {
        return hashGameInfoFrontMapper.queryHashGameList(gameCategory);
    }

    @Override
    public QueryLotteryConfigOutDto queryLotteryConfig() {
        //获取彩票游戏的配置
        HashGameInfoEntity gameInfo = hashGameInfoFrontMapper.selectOne(
                new LambdaQueryWrapper<HashGameInfoEntity>()
                        .eq(HashGameInfoEntity::getGameType, "hashLottery")
        );
        QueryLotteryConfigOutDto outDto = new QueryLotteryConfigOutDto();
        if (gameInfo != null) {
            outDto.setMinBet(gameInfo.getMinBet().setScale(0));
            outDto.setMaxBet(gameInfo.getMaxBet().setScale(0));
        } else {
            outDto.setMinBet(new BigDecimal("100").setScale(0));
            outDto.setMaxBet(new BigDecimal("100000").setScale(0));
        }
        return outDto;
    }

    @Override
    public IPage<QueryLotterGameLogOutDto> queryLotteryGameLog(QueryLotterGameLogInDto inDto, HttpServletRequest servletRequest) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        Page<QueryLotterGameLogOutDto> page = new Page<>(inDto.getPageIdx(), inDto.getPageSize());
        //计算出查询的时间
        Long nowtime = System.currentTimeMillis() / 1000;
        Long searchTime = inDto.getSearchDay() * 24 * 3600l;
        Long time = nowtime - searchTime;

        inDto.setPlayerId(player.getId());
        inDto.setSearchTime(time);
        IPage<QueryLotterGameLogOutDto> pageList = this.hashCommonMapper.queryLotteryGameLog(page, inDto);
        List<QueryLotterGameLogOutDto> dataList = pageList.getRecords();
        dataList.forEach(item -> {
            item.setBetTime(DateUtil.timestampToString(Long.valueOf(item.getBetTime()), DateUtil.datetimeFormat.get()));
            item.setWinloseAmount(item.getWinloseAmount().setScale(2, BigDecimal.ROUND_HALF_UP));
            if (StringUtils.isNotBlank(item.getWinResults())) {
                List<String> rewardNums = Arrays.asList(item.getWinResults().replaceAll(" ", "").split(","));
                item.setRewardNums(rewardNums);
            }
        });
        return pageList;
    }

    @Override
    public IPage<QueryHashGameLogOutDto> queryHashGameLog(QueryHashGameLogInDto inDto, HttpServletRequest servletRequest) {//获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        Page<QueryHashGameLogOutDto> page = new Page<>(inDto.getPageIdx(), inDto.getPageSize());
        //计算出查询的时间
        Long nowtime = System.currentTimeMillis() / 1000;
        Long searchTime = inDto.getSearchDay() * 24 * 3600l;
        Long time = nowtime - searchTime;

        inDto.setPlayerId(player.getId());
        inDto.setSearchTime(time);
        IPage<QueryHashGameLogOutDto> pageList = this.hashCommonMapper.queryHashGameLog(page, inDto);
        pageList.getRecords().forEach(item -> {
            item.setWinloseAmount(item.getWinloseAmount().divide(new BigDecimal(StaticConstant.HASH_TRX_SUM)).setScale(2, BigDecimal.ROUND_DOWN));
        });
        return pageList;
    }

    @Override
    public IPage<QueryLotteryHistoryListOutDto> queryLotteryHistory(BasePageInDto dto) {
        Page<QueryLotteryHistoryListOutDto> page = new Page<>(dto.getPageIdx(), dto.getPageSize());
        IPage<QueryLotteryHistoryListOutDto> pageList = this.hashCommonMapper.queryLotteryHistory(page);
        pageList.getRecords().forEach(item -> {
            if (StringUtils.isNotBlank(item.getRewardNums())) {
                List<String> rewardNums = Arrays.asList(item.getRewardNums().replaceAll(" ", "").split(","));
                item.setResultNums(rewardNums);
            }
        });
        return pageList;
    }

    @Override
    public List<QueryReferralConfigOutDto> queryReferralConfigs() {
        List<HashReferralConfigEntity> referralConfigEntities = hashReferralConfigService.list(
                new LambdaQueryWrapper<HashReferralConfigEntity>()
                        .orderByAsc(HashReferralConfigEntity::getLevel)
        );
        List<QueryReferralConfigOutDto> list = new ArrayList<>();
        for (HashReferralConfigEntity referralConfigEntity : referralConfigEntities) {
            QueryReferralConfigOutDto outDto = new QueryReferralConfigOutDto();
            outDto.setLevel(referralConfigEntity.getLevel());
            outDto.setOdds(referralConfigEntity.getOdds().multiply(new BigDecimal("100")).setScale(2, BigDecimal.ROUND_HALF_UP));
            list.add(outDto);
        }
        return list;
    }

    @Override
    @Transactional
    public void receiveReferralAmount(HttpServletRequest servletRequest) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        //获取待领取的分佣奖励
        BigDecimal waitReferralAmount = this.hashCommonMapper.queryWaitReferralAmountForUpdate(player.getId());
        if (waitReferralAmount.compareTo(BigDecimal.ZERO) == 1) {
            //操作玩家钱包
            HashPlayerWalletEntity wallet = hashPlayerWalletService.getPlayerWalletForUpdate(player.getId());
            if (wallet == null) {
                throw new ServiceException("Player wallet is not exist!");
            }
            //操作前金额
            BigDecimal beforeBalance = wallet.getRealBalance();
            //加钱
            wallet.setRealBalance(beforeBalance.add(waitReferralAmount));
            this.hashPlayerWalletService.updateById(wallet);
            //创建金币日志
            HashPlayerWalletLogEntity logEntity = new HashPlayerWalletLogEntity();
            logEntity.setBeforeBalance(beforeBalance);
            logEntity.setAfterBalance(wallet.getRealBalance());
            logEntity.setPlayerId(player.getId());
            logEntity.setWalletType(StaticConstant.WALLET_REAL);
            logEntity.setOperateBalance(waitReferralAmount);
            logEntity.setOperateType(StaticConstant.WALLET_LOG_OPERATE_REFERRAL);
            logEntity.setOperateUser("0");
            logEntity.setTransactionId(null);
            logEntity.setOperateSource("Referral Reward");
            hashPlayerWalletLogService.save(logEntity);
            //批量更新待领取的转介流水记录
            HashReferralLogEntity log = new HashReferralLogEntity();
            log.setReferralStatus(StaticConstant.REFERRAL_STATUS_RECEIVE);
            hashReferralLogService.update(log,
                    new LambdaQueryWrapper<HashReferralLogEntity>()
                            .eq(HashReferralLogEntity::getPlayerId, player.getId())
                            .eq(HashReferralLogEntity::getReferralStatus, StaticConstant.REFERRAL_STATUS_WAIT)
            );
        }
    }

    @Override
    public QueryReferralAmountDetailOutDto queryReferralAmountDetail(HttpServletRequest servletRequest) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        QueryReferralAmountDetailOutDto outDto = this.hashCommonMapper.queryReferralAmountDetail(player.getId());
        return outDto;
    }

    @Override
    public List<QueryReferralDetailOutDto> queryReferralDetail(QueryReferralDetailInDto inDto, HttpServletRequest servletRequest) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(servletRequest, hashPlayerService, redisUtil);
        //计算出查询的时间
        Long nowtime = System.currentTimeMillis();
        Long searchTime = inDto.getSearchDay() * 24 * 3600 * 1000l;
        Long time = nowtime - searchTime;

        inDto.setPlayerId(player.getId());
        inDto.setSearchTime(time);
        List<QueryReferralDetailOutDto> dataList = this.hashCommonMapper.queryReferralDetail(inDto);
        if (CollectionUtils.isEmpty(dataList)) {
            dataList = new ArrayList<>();
        }
        return dataList;
    }

    @Override
    public void conversion(String num, HttpServletRequest request) {
        //获取玩家信息
        HashPlayerEntity player = HashTokenUtils.verifyTokenAndGetPlayerInfo(request, hashPlayerService, redisUtil);
        HashPlayerWalletEntity playerWallet = hashPlayerWalletService.getPlayerWalletForUpdate(player.getId());
        BigDecimal activityBalance = playerWallet.getActivityBalance();
        BigDecimal amount = new BigDecimal(num);
        if (activityBalance.compareTo(amount) < 0) {
            throw new ServiceException("The available amount is insufficient !");
        }
        playerWallet.setActivityBalance(activityBalance.subtract(amount));
        playerWallet.setRealBalance(playerWallet.getRealBalance().add(amount));
        hashPlayerWalletService.updateById(playerWallet);
    }

    @Override
    public List<CustomerServiceConfigurationEntity> getCustomerServiceContactInformation() {
        return customerServiceConfigurationService.list(new LambdaQueryWrapper<CustomerServiceConfigurationEntity>()
                .eq(CustomerServiceConfigurationEntity::getStatus, true));
    }

    public HashPlayerWalletLogEntity buildCoinChangeLog(Integer playerId,
                                                        Integer walletType,
                                                        BigDecimal beforeBalance,
                                                        BigDecimal operateAmount,
                                                        BigDecimal afterBalance,
                                                        Integer operateType,
                                                        String batchno) {
        HashPlayerWalletLogEntity logEntity = new HashPlayerWalletLogEntity();
        logEntity.setPlayerId(playerId);
        logEntity.setWalletType(walletType);
        logEntity.setBeforeBalance(beforeBalance);
        logEntity.setOperateBalance(operateAmount);
        logEntity.setAfterBalance(afterBalance);
        logEntity.setOperateType(operateType);
        logEntity.setOperateUser("0");
        logEntity.setOperateSource(String.format("%s:%s", GAME_NAME, batchno));
        return logEntity;
    }


    private boolean vaildBetAmount(BigDecimal betAmount) {
        //获取投注限额
        QueryLotteryConfigOutDto lotteryConfigOutDto = this.queryLotteryConfig();
        //投注额小于 最小投注
        if (betAmount.compareTo(lotteryConfigOutDto.getMinBet()) == -1) {
            return false;
        }
        //投注额大于 最大投注
        if (betAmount.compareTo(lotteryConfigOutDto.getMaxBet()) == 1) {
            return false;
        }
        return true;
    }

}
