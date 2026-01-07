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
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.TimeZone;

/**
 * 启动springboot项目
 */
@SpringBootApplication
@EnableScheduling
@ComponentScan(basePackages = {"com.game.*"})
@MapperScan(
        basePackages = {
                "com.game.brazil.*.mapper",
                "org.jeecg.modules.system.mapper.brazil.area.mapper",
                "org.jeecg.modules.system.mapper.brazil.currency.mapper",
                "org.jeecg.modules.system.brazil.referral.mapper",
                "org.jeecg.modules.system.mapper.chargring",
                "com.game.brazil.user.info.mapper",
                "org.jeecg.modules.system.mapper.brazil",
                "org.jeecg.modules.system.mapper.chargring",
        }
)
@EnableWebMvc
@EnableAsync
public class HashFbApiApplication {

    private final static Logger logger = LoggerFactory.getLogger(HashFbApiApplication.class);

    public static void main(String[] args) throws UnknownHostException {
        ConfigurableApplicationContext configurableApplicationContext = SpringApplication.run(HashFbApiApplication.class, args);
        logger.info("设置了全局spring容器:SpringUtil");
        //SpringUtil.runTimeSetConfigurableApplicationContext(configurableApplicationContext);
        Environment env = configurableApplicationContext.getEnvironment();
        String timezone = env.getProperty("server.timezone");
        String port = env.getProperty("server.port");
        if (StringUtils.isEmpty(timezone)) {
            TimeZone.setDefault(TimeZone.getTimeZone("America/Sao_Paulo"));
        } else {
            TimeZone.setDefault(TimeZone.getTimeZone(env.getProperty("server.timezone")));
        }
        String ip = InetAddress.getLocalHost().getHostAddress();
        String redis = env.getProperty("spring.redis.host") + ":" + env.getProperty("spring.redis.port") + "->" + env.getProperty("spring.redis.database");
		/*ExamSaveAnswerThread mThread=new ExamSaveAnswerThread();
		Thread mThread1=new Thread(mThread,"消费线程");
		mThread1.start();*/
        logger.info("\n--------------------------------------------------------------------------" +
                "\nApplication Spring-Boot is running. Access URLs:" +
                "\n\tLocal: \t\t\thttp://localhost:" + port + "/" +
                "\n\tExternal: \t\thttp://" + ip + ":" + port + "/" +
                "\n环境变量=>" +
                "\n\ttimezone:\t\t" + timezone +
                "\n\tlocal time now:\t\t" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) +
                "\n\tdate time now:\t\t" + new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) +
                "\n\tredis:\t\t\t" + redis +
                "\n--------------------------------------------------------------------------");
    }
}
