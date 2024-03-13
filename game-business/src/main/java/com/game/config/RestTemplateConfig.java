package com.game.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
* 优雅的http请求方式RestTemplate
* @Return:
*/
@Configuration
public class RestTemplateConfig {

    /***
     * 通过ip找接口
     * @param factory
     * @return
     */
    @Bean
    public RestTemplate restTemplate(ClientHttpRequestFactory factory) {
        return new RestTemplate(factory);
    }

    /**
     * 通过服务名找到接口
     *  todo 使用方式
     *  @Autowired(required = false) // 这个可以解决idea报错
     *  @Qualifier("restTemplateOfServe") // 表示根据名称来找bean
     *  private RestTemplate restTemplateOfServe
     *
     * @param factory
     * @return
     */
    @Bean
    @LoadBalanced
    @Primary
    public RestTemplate restTemplateOfServe(ClientHttpRequestFactory factory){
        return new RestTemplate(factory);
    }



    @Bean
    public ClientHttpRequestFactory simpleClientHttpRequestFactory() {
        HttpComponentsClientHttpRequestFactory factory = new HttpComponentsClientHttpRequestFactory();
        factory.setReadTimeout(30000);//ms
        factory.setConnectTimeout(30000);//ms
        return factory;
    }
}
