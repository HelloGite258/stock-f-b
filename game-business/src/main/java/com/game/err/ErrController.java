package com.game.err;

import com.game.utils.formatting.ProResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

//import javax.validation.ConstraintViolationException;

/**
 * @author GUIJING
 */
@RestControllerAdvice
public class ErrController {

    private final static Logger logger = LoggerFactory.getLogger(ErrController.class);

    /**
     * 总异常，除业务外的异常
     *
     * @param e 总异常
     * @return 系统异常消息体
     */
    @ExceptionHandler(Exception.class)
    public ProResult<?> arithmeticExceptionHandle(Exception e) {
        logger.error(e.getMessage(), e);
        //系统异常
        return ProResult.systemError("System exception!");
    }

    /**
     * 文件大小限制异常
     *
     * @param ignoredE 文件大小限制异常
     * @return 普通异常消息体
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ProResult<?> arithmeticExceptionHandle(MaxUploadSizeExceededException ignoredE) {
        return ProResult.error("500", "文件大小超出限制");
    }

//    /**
//     * 接口参数校验异常
//     *
//     * @param e 接口参数校验异常
//     * @return 普通异常消息体
//     */
//    @ExceptionHandler(ConstraintViolationException.class)
//    public ProResult<?> arithmeticExceptionHandle(ConstraintViolationException e) {
//        return ProResult.error(getConstraintViolationExceptionErr(e.getMessage()));
//    }

    /**
     * 处理参数校验异常消息
     *
     * @param errMessage 异常消息
     * @return 普通异常消息体
     */
    private String getConstraintViolationExceptionErr(String errMessage) {
        StringBuilder stringBuilder = new StringBuilder();
        String[] split = errMessage.split(", ");
        for (String s : split) {
            stringBuilder.append(s.substring(s.indexOf(":") + 2)).append(",");
        }
        return stringBuilder.deleteCharAt(stringBuilder.length() - 1).toString();
    }

    /**
     * 普通业务异常
     *
     * @param e 普通业务异常
     * @return 普通异常消息体
     */
    @ExceptionHandler(ServiceException.class)
    public ProResult<?> arithmeticExceptionHandle(ServiceException e) {
        return ProResult.error("500", e.getMessage());
    }


    /**
     * 普通业务异常
     *
     * @param e 普通业务异常
     * @return 普通异常消息体
     */
    @ExceptionHandler(ServiceBaseException.class)
    public ProResult<?> arithmeticExceptionHandle(ServiceBaseException e) {
        logger.error(e.getMessage(),e);
        return ProResult.error(e.getErrorId(), e.getMessage());
    }

    /**
     * 用户未登录异常
     *
     * @param e 用户未登录异常
     * @return 用户未登录访问返回结果
     */
    @ExceptionHandler(NoLoginException.class)
    public ProResult<?> arithmeticExceptionHandle(NoLoginException e) {
        return ProResult.noLoginError(e.getMessage());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ProResult<?> arithmeticExceptionHandle(HttpRequestMethodNotSupportedException e) {
        logger.error(e.getMessage(),e);
        return ProResult.systemError(e.getMessage());
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ProResult<?> arithmeticExceptionHandle(MissingServletRequestParameterException e) {
        logger.error(e.getMessage(),e);
        return ProResult.systemError(e.getMessage());
    }

    /**
     * 用户密钥异常
     *
     * @param e 用户密钥异常
     * @return 用户密钥异常返回结果
     */
    @ExceptionHandler(EadException.class)
    public ProResult<?> arithmeticExceptionHandle(EadException e) {
        return ProResult.eadError();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProResult<?> arithmeticExceptionHandle(HttpMessageNotReadableException e) {
        logger.error(e.getMessage(), e);
        //post body参数缺失
        return ProResult.error("500", "Incorrect request parameters!");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProResult<?> arithmeticExceptionHandle(MethodArgumentNotValidException e) {
        logger.error(e.getMessage(), e);
        //post body参数缺失
        return ProResult.error("500", "Incorrect request parameters!");
    }
}
