package com.hash.utils.createAddress;

import com.alibaba.fastjson.JSONObject;
import com.hash.utils.chainbase.Commons;
import com.hash.utils.common.utils.ByteArray;
import com.hash.utils.common.utils.DecodeUtil;
import com.hash.utils.common.utils.Sha256Hash;
import com.hash.utils.crypto.SignInterface;
import com.hash.utils.crypto.SignUtils;

import java.util.Base64;

/**
 * @author Yu
 * date 2023-03-09 10:41
 * Version 1.0
 * @ClassName Wallet
 * @Description TODO
 */
public class Wallet {

    public static byte[] createAddress(byte[] passPhrase) {
        byte[] privateKey = pass2Key(passPhrase);
        SignInterface ecKey = SignUtils.fromPrivate(privateKey,
                true);
        return ecKey.getAddress();
    }
    public static byte[] pass2Key(byte[] passPhrase) {
        return Sha256Hash.hash(true, passPhrase);
    }

    /**
     * 钱包地址校验
     * @param input
     */
    public static JSONObject validAddress(String input) {
        byte[] address = null;
        boolean result = true;
        String msg;
        try {
            if (input.length() == DecodeUtil.ADDRESS_SIZE) {
                //hex
                address = ByteArray.fromHexString(input);
                msg = "Hex string format";
            } else if (input.length() == 34) {
                //base58check
                address = Commons.decodeFromBase58Check(input);
                msg = "Base58check format";
            } else if (input.length() == 28) {
                //base64
                address = Base64.getDecoder().decode(input);
                msg = "Base64 format";
            } else {
                result = false;
                msg = "Length error";
            }
            if (result) {
                result = DecodeUtil.addressValid(address);
                if (!result) {
                    msg = "Invalid address";
                }
            }
        } catch (Exception e) {
            result = false;
            msg = e.getMessage();
        }

        JSONObject jsonAddress = new JSONObject();
        jsonAddress.put("result", result);
        jsonAddress.put("message", msg);

        return jsonAddress;
    }
}
