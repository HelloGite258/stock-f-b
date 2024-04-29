package com.game.business;

import com.alibaba.druid.pool.DruidDataSource;
import com.game.business.player.PlayerServiceImpl;
import com.game.common.annotation.token.PassToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

@RestController
@RequestMapping("test")
public class TestController {

    @Resource
    PlayerServiceImpl playerService;
    @Autowired
    private DataSource dataSource;

    @RequestMapping("sendCode")
    @PassToken
    public void sendCode() throws SQLException {
        //String jSonString = JsonUtil.toJSonString(req);
        //获得连接
        Connection connection =   dataSource.getConnection();
        System.out.println(connection);
        DruidDataSource druidDataSource = (DruidDataSource) dataSource;
        System.out.println("druidDataSource 数据源最大连接数：" + druidDataSource.getMaxActive());
        System.out.println("druidDataSource 数据源初始化连接数：" + druidDataSource.getInitialSize());
        long timeBetweenEvictionRunsMillis = druidDataSource.getTimeBetweenEvictionRunsMillis();
        //关闭连接
        connection.close();
    }

}
