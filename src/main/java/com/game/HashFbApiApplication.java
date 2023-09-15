package com.game;

import org.jeecg.modules.brazil.area.service.impl.BrazilAgentInfoServiceImpl;
import org.jeecg.modules.brazil.area.service.impl.BrazilMessageTemplateServiceImpl;
import org.jeecg.modules.brazil.area.service.impl.BrazilWebsiteInformationConfigurationServiceImpl;
import org.jeecg.modules.brazil.pay.service.impl.BrazilPayBankGroupInfoServiceServiceImpl;
import org.jeecg.modules.brazil.player.service.impl.BrazilPlayerInfoServiceImpl;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 启动springboot项目
 */
@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {"com.game.*"})
@ComponentScan(
        basePackages = {
                "org.jeecg.modules.brazil.*.service",
                "org.jeecg.modules.brazil.log.coinlog.service",
                "org.jeecg.common.api"},
        excludeFilters = {@ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, value =
                {
                        BrazilAgentInfoServiceImpl.class,
                        BrazilWebsiteInformationConfigurationServiceImpl.class,
                        BrazilPlayerInfoServiceImpl.class,
                        BrazilPayBankGroupInfoServiceServiceImpl.class,
                        BrazilMessageTemplateServiceImpl.class
                }
        )}
)
@MapperScan(
        basePackages = {"com.game.business.*.mapper",
                "org.jeecg.modules.system.brazil.area.mapper",
                "org.jeecg.modules.system.mapper.brazil",
                "org.jeecg.modules.brazil.agentDomainName.mapper"
        }
)
public class HashFbApiApplication {

    private final static Logger log = LoggerFactory.getLogger(HashFbApiApplication.class);

    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext configurableApplicationContext = SpringApplication.run(HashFbApiApplication.class, args);
        log.info("设置了全局spring容器:SpringUtil");
        //SpringUtil.runTimeSetConfigurableApplicationContext(configurableApplicationContext);
        Environment env = configurableApplicationContext.getEnvironment();
        String ip = InetAddress.getLocalHost().getHostAddress();
        String port = env.getProperty("server.port");

		/*ExamSaveAnswerThread mThread=new ExamSaveAnswerThread();
		Thread mThread1=new Thread(mThread,"消费线程");
		mThread1.start();*/

        log.info("\n----------------------------------------------------------\n\t" +
                "Application GAME-F-B Service is running! Access URLs:\n\t" +
                "Local: \t\thttp://localhost:" + port + "/\n\t" +
                "External: \thttp://" + ip + ":" + port + "/\n\t" +
//				"swagger-ui: \thttp://" + ip + ":" + port + path + "/swagger-ui.html\n\t" +
//				"Doc: \t\thttp://" + ip + ":" + port + path + "/doc.html\n" +
                "----------------------------------------------------------");
    }
}
