package com.game;

import org.apache.commons.lang3.StringUtils;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.env.Environment;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.TimeZone;

/**
 * 启动springboot项目
 */
@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {"com.game.*"})
@MapperScan(
        basePackages = {"com.game.business.*.mapper",
                "org.jeecg.modules.system.mapper.brazil.area.mapper",
                "org.jeecg.modules.system.mapper.brazil.currency.mapper",
                "org.jeecg.modules.system.brazil.referral.mapper",
                "org.jeecg.modules.system.mapper.brazil",
        }
)
@EnableWebMvc
public class HashFbApiApplication {

    private final static Logger log = LoggerFactory.getLogger(HashFbApiApplication.class);

    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext configurableApplicationContext = SpringApplication.run(HashFbApiApplication.class, args);
        log.info("设置了全局spring容器:SpringUtil");
        //SpringUtil.runTimeSetConfigurableApplicationContext(configurableApplicationContext);
        Environment env = configurableApplicationContext.getEnvironment();
        String timezone = env.getProperty("server.timezone");
        if (StringUtils.isEmpty(timezone)) {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
        } else {
            TimeZone.setDefault(TimeZone.getTimeZone(env.getProperty("server.timezone")));
        }
        String ip = InetAddress.getLocalHost().getHostAddress();
        String port = env.getProperty("server.port");

		/*ExamSaveAnswerThread mThread=new ExamSaveAnswerThread();
		Thread mThread1=new Thread(mThread,"消费线程");
		mThread1.start();*/

        log.info("\n----------------------------------------------------------\n\t" +
                "Application GAME-F-B Service is running! Access URLs:\n\t" +
                "Local: \t\thttp://localhost:" + port + "/\n\t" +
                "External: \thttp://" + ip + ":" + port + "/\n\t" +
				"swagger-ui: \thttp://" + ip + ":" + port  + "/doc.html\n\t" +
                "Timezone: \t" + timezone + "/\n\t" +
//				"Doc: \t\thttp://" + ip + ":" + port + path + "/doc.html\n" +
                "----------------------------------------------------------");
    }
}
