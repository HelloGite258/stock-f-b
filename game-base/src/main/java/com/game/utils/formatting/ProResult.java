package com.game.utils.formatting;


import io.swagger.annotations.ApiModelProperty;

/**
 * 接口返回数据格式
 *
 * @author ZSH
 */
public class ProResult<T> {

    final static Integer CODE_SUCCESS = 200;
    final static Integer CODE_NORMAL_ERROR = 500;
    final static Integer CODE_SYSTEM_ERROR = 503;

    final static Integer CODE_NO_AUTH_ERROR = 403;
    final static Integer CODE_NO_LOGIN_ERROR = 401;
    final static Integer CODE_EAD_ERROR = 409;

    /**
     * 成功标志
     */
    @ApiModelProperty(value = "成功标志")
    private boolean success;
    /**
     * 状态码
     */
    @ApiModelProperty(value = "返回状态码")
    private Integer code;

    /**
     * 返回消息
     */
    @ApiModelProperty(value = "返回处理消息")
    private String message;
    /**
     * 返回数据
     */
    @ApiModelProperty(value = "返回数据对象")
    private T data;

    private ProResult(boolean success, Integer code, String message, T data) {
        this.success=success;
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

//    public void setData(T data) {
//        this.data = data;
//    }

    /**
     * 成功
     *
     * @return 异常返回体
     */
    public static ProResult<?> success() {
        return new ProResult<>(true, CODE_SUCCESS, null, null);
    }

    /**
     * 成功-携带消息
     *
     * @param message 成功消息
     * @return 异常返回体
     */
    public static ProResult<?> successMessage(String message) {
        return new ProResult<>(true, CODE_SUCCESS, message, null);
    }

    /**
     * 成功-数据
     *
     * @param data 数据
     * @param <T>  数据类型
     * @return 异常返回体
     */
    public static <T> ProResult<T> success(T data) {
        return new ProResult<>(true, CODE_SUCCESS, null, data);
    }

    /**
     * 成功-携带消息 + 数据
     *
     * @param message 成功消息
     * @param data    数据
     * @param <T>     数据类型
     * @return 异常返回体
     */
    public static <T> ProResult<T> success(String message, T data) {
        return new ProResult<>(true, CODE_SUCCESS, message, data);
    }

    /**
     * 普通异常
     *
     * @return 异常返回体
     */
    public static ProResult<?> error() {
        return new ProResult<>(false, CODE_NORMAL_ERROR, null, null);
    }

    /**
     * 普通异常-携带消息
     *
     * @param message 异常消息
     * @return 异常返回体
     */
    public static ProResult<?> errorMessage(String message) {
        return new ProResult<>(false, CODE_NORMAL_ERROR, message, null);
    }

    public static ProResult<?> error(String code,String message) {
        return new ProResult<>(false, Integer.valueOf(code), message, null);
    }

    /**
     * 普通异常-携带数据
     *
     * @param data 数据
     * @param <T>  数据类型
     * @return 异常返回体
     */
    public static <T> ProResult<T> error(T data) {
        return new ProResult<>(false, CODE_NORMAL_ERROR, null, data);
    }

    /**
     * 普通异常-携带消息 + 数据
     *
     * @param message 异常消息
     * @param data    数据
     * @param <T>     数据类型
     * @return 异常返回体
     */
    public static <T> ProResult<T> error(String message, T data) {
        return new ProResult<>(false, CODE_NORMAL_ERROR, message, data);
    }

    /**
     * 系统异常
     */
    public static ProResult<?> systemError(String message) {
        return new ProResult<>(false, CODE_SYSTEM_ERROR, message, null);
    }

    /**
     * 无权限访问返回结果
     */
    public static ProResult<?> noAuthError(String msg) {
        return new ProResult<>(false, CODE_NO_AUTH_ERROR, msg, null);
    }

    /**
     * 用户未登录访问返回结果
     */
    public static ProResult<?> noLoginError(String msg) {
        return new ProResult<>(false, CODE_NO_LOGIN_ERROR, msg, null);
    }

    /**
     * 用户未登录访问返回结果
     */
    public static ProResult<?> eadError() {
        return new ProResult<>(false, CODE_EAD_ERROR, null, null);
    }

}
