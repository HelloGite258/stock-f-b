package com.game.business.service.impl;

import com.game.business.player.hashChainWallet.HashChainWalletInfoEntity;
import com.game.business.player.hashChainWallet.HashChainWalletInfoService;
import com.game.common.CommonConstant;
import com.game.err.ServiceException;
import com.game.business.dto.in.CreatHashAccountAddressToPlayerInDto;
import com.game.business.service.HashApiService;
import com.game.utils.DesUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.tron.trident.core.ApiWrapper;
import org.tron.trident.core.key.KeyPair;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;


@Service
@Slf4j
public class HashApiServiceImpl implements HashApiService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private HashChainWalletInfoService hashChainWalletInfoService;

    final String ownerAccountAddress="TJfG7AqDZYFmkzak4LjGod1nvhfRveHEfH";

    @Value("${fb.save-path}")
    String savePath;

    public static void main(String[] args) throws IOException {
        //Base58Check转字节
        //byte[] address= Commons.decodeFromBase58Check("TEfRHwmf617RkSeuBE45AG5EqpnpFSauRe");
        //hex转字节
        //byte[] address= ByteArray.fromHexString("41BF97A54F4B829C4E9253B26024B1829E1A3B1120");
        //String hexString = StringUtil.encode58Check(address);
        /*KeyPair keyPair=ApiWrapper.generateAddress();
        String address=keyPair.toBase58CheckAddress();
        String publicKey= keyPair.toPublicKey();
        ByteString pk=ApiWrapper.parseHex(publicKey);
        String pkHexStr= EncryptUtils.encode(publicKey);
        String str=EncryptUtils.decode(pkHexStr);*/
    }


    @Override
    @Transactional
    public String createHashAccountAddressToPlayer(CreatHashAccountAddressToPlayerInDto dto) throws Exception {
        if(dto.getPlayerId()==null || StringUtils.isBlank(dto.getPassword())){
            //参数非法
            throw new ServiceException("Illegal parameter!");
        }
        //生成玩家的hash钱包地址
        KeyPair keyPair=ApiWrapper.generateAddress();
        String address=keyPair.toBase58CheckAddress();
        String privateKey= DesUtils.encrypt(keyPair.toPrivateKey(),dto.getPassword());
        String publicKey= DesUtils.encrypt(keyPair.toPublicKey(),dto.getPassword());
        FileWriter fileWritter=null;
        //保存私钥信息到文件
        try {
            File rootFile=new File(savePath);
            if(!rootFile.exists()){
                rootFile.mkdirs();
            }
            String filePath=String.format("%s%s.key",rootFile+File.separator,address);
            File privateFile=new File(filePath);
            if(!privateFile.exists()){
                privateFile.createNewFile();
            }
            fileWritter = new FileWriter(privateFile,false);
            fileWritter.append(privateKey);
            fileWritter.flush();
        }catch (Exception e){
            log.error(e.getMessage());
            throw new ServiceException("Save private-key file Error!");
        }finally {
            if(fileWritter!=null){
                fileWritter.close();
            }
        }
        //保存对应的实体类信息
        HashChainWalletInfoEntity chainWalletInfo=new HashChainWalletInfoEntity();
        chainWalletInfo.setPlayerId(dto.getPlayerId());
        chainWalletInfo.setWalletAddress(address);
        chainWalletInfo.setPublicKey(publicKey);
        chainWalletInfo.setPrivateKey(privateKey);
        chainWalletInfo.setWalletStatus(CommonConstant.ACTIVE_STATUS_0);
        hashChainWalletInfoService.save(chainWalletInfo);

        return address;
    }



}
