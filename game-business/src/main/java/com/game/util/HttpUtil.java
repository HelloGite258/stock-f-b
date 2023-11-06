package com.game.util;

import com.alibaba.fastjson2.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 创建HTTP连接请求数据工具
 *
 * @author ZSH
 */
@Component
public class HttpUtil {

    public static final String HTTP_POST = "POST";
    public static final String HTTP_GET = "GET";

    @Value("${config.proxy.ip:}")
    private String proxyIp;

    @Value("${config.proxy.port:}")
    private Integer proxyPort;

    /**
     * POST请求
     *
     * @param apiUrl   url
     * @param paramMap 传递参数
     * @return 返回响应
     */
    public String doPost(String apiUrl, Map<String, Object> paramMap) throws IOException {
        return doGetPost(apiUrl, HTTP_POST, paramMap);
    }

    /**
     * GET请求
     *
     * @param apiUrl url
     * @return 返回响应
     */
    public String doGet(String apiUrl) throws IOException {
        return doGetPost(apiUrl, HTTP_GET, null);
    }

    private String doGetPost(String apiUrl, String type, Map<String, Object> paramMap) throws IOException {
        OutputStreamWriter out;
        InputStream is;
        String result = null;
        // 创建连接
        URL url = new URL(apiUrl);
        HttpURLConnection connection;
        if (proxyIp != null && proxyPort != null) {
            InetSocketAddress addr = new InetSocketAddress(proxyIp, proxyPort);
            // http 代理
            Proxy proxy = new Proxy(Proxy.Type.HTTP, addr);
            connection = (HttpURLConnection) url.openConnection(proxy);
        } else {
            connection = (HttpURLConnection) url.openConnection();
        }
        connection.setDoOutput(true);
        connection.setDoInput(true);
        connection.setUseCaches(false);
        connection.setInstanceFollowRedirects(true);
        // 设置请求方式
        connection.setRequestMethod(type);
        // 设置接收数据的格式
        connection.setRequestProperty("Accept", "application/json");
        // 设置发送数据的格式
        connection.setRequestProperty("Content-Type", "application/json");
        connection.connect();
        if (HTTP_POST.equals(type)) {
            // utf-8编码
            out = new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8);
            out.append(JSONObject.toJSONString(paramMap));
            out.flush();
            out.close();
        }
        // 读取响应
        is = connection.getInputStream();
        // 获取长度
        int length = connection.getContentLength();
        if (length != -1) {
            byte[] data = new byte[length];
            byte[] temp = new byte[512];
            int readLen;
            int destPos = 0;
            while ((readLen = is.read(temp)) > 0) {
                System.arraycopy(temp, 0, data, destPos, readLen);
                destPos += readLen;
            }
            // utf-8编码
            result = new String(data, StandardCharsets.UTF_8);
        }
        assert is != null;
        is.close();
        return result;
    }

}
