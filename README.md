# HASH 商城用户后端

## 介绍
STOCK 商城用户后端

## 软件架构
* STOCK-B-B 作为后台管理端，需要较多的依赖，故为父级项目 基础实体类 mapper 存在的地方
* STOCK-F-B 为游戏端后端，继承自 GAME-B-B

## 使用方式
* 简单的增删改查操作可以直接调用父级项目
* 新增复杂SQL处理 写一个 mapper 和 mapper.xml 然后使用service调用即可
* 一些共用的工具类（如返回类ProResult）可以依据需要放置到 GAME-B-B
* 共有配置（如redisConfig）将写在 GAME-B-B
* 项目将 GAME-B-B 作为maven版本管理，独立需求视情况而定

