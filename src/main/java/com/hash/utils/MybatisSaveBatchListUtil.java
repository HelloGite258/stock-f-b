package com.hash.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author Yu
 * @version 1.0
 * @since 2023-02-27 18:55
 */
@Slf4j
public class MybatisSaveBatchListUtil {

    public static void main(String[] args) {
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("ces1", "s1");
        jsonObject.put("ces2", "s2");
        jsonObject.put("ces3", "s3");
        jsonObject.put("ces4", "s4");
        JSONObject jsonObject2 = new JSONObject();
        jsonObject2.put("ces1", "ttt1");
        jsonObject2.put("ces2", "ttt2");
        jsonObject2.put("ces3", "ttt3");
        jsonObject2.put("ces4", "ttt4");

        List<JSONObject> paramList = new ArrayList<>();
        paramList.add(jsonObject);
        paramList.add(jsonObject2);
        Map<String, Object> col = getParamStr(paramList);
        log.info("");
    }

    public static JSONObject getParamStr(List<JSONObject> paramList) {
        JSONObject obj = paramList.get(0);
        List<String> colList = new ArrayList<>();
        String colStr = "";
        for (String col : obj.keySet()) {
            colList.add(col);
            colStr = String.format("%s `%s`", colStr, col);
        }
        colStr = colStr.trim().replaceAll(" ", ",");
        colStr = String.format("( %s )", colStr);
        //
        List<String> paramStrList = new ArrayList<>();
        for (JSONObject jsonObject : paramList) {
            String paramStr = "";
            for (String col : colList) {
                String param = jsonObject.getString(col);
                if (!StringUtils.isBlank(param)) {
                    param = String.format("'%s'", param);
                }
                paramStr = String.format("%s,%s", paramStr, param);
            }
            paramStr = String.format("(%s)", paramStr.substring(1, paramStr.length()));
            paramStrList.add(paramStr);
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("col", colStr);
        jsonObject.put("param", paramStrList);
        return jsonObject;
    }

}
