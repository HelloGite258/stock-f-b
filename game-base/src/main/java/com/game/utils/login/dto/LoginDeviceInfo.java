package com.game.utils.login.dto;


import lombok.Data;

@Data
public class LoginDeviceInfo {

    /**
     * UNI APP 信息
     */
    String appId;

    String appLanguage;

    String appName;

    String appVersion;

    String appVersionCode;

    String uniCompileVersion;

    /**
     * 浏览器名称
     */
    String browserName;
    /**
     * 浏览器版本
     */
    String browserVersion;
    /**
     * 设备品牌
     */
    String deviceBrand;
    /**
     * 设备Id
     */
    String deviceId;
    /**
     * 设备型号
     */
    String deviceModel;
    /**
     * 设备方向
     */
    String deviceOrientation;
    /**
     * 设备像素比
     */
    String devicePixelRatio;
    /**
     * 设备类型
     */
    String deviceType;
    /**
     * 设备字体设置
     */
    String fontSizeSetting;
    /**
     * 主机字体设置
     */
    String hostFontSizeSetting;
    /**
     * 主机名
     */
    String hostName;
    /**
     * 主机版本
     */
    String hostVersion;
    /**
     * 语言
     */
    String language;
    /**
     * 型号
     */
    String model;
    /**
     * 操作系统版本
     */
    String osVersion;
    /**
     * 系统
     */
    String system;
    /**
     * 浏览器ua
     */
    String ua;

}
