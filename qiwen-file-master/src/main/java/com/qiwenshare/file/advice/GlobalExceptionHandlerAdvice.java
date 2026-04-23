package com.qiwenshare.file.advice;

import com.qiwenshare.common.exception.NotLoginException;
import com.qiwenshare.common.exception.QiwenException;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.result.ResultCodeEnum;

import com.qiwenshare.ufop.exception.operation.UploadException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletResponse;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandlerAdvice {

    @ExceptionHandler(Exception.class)
    @ResponseBody
    public RestResult error(Exception e, HttpServletResponse response) {
        if (response != null && response.isCommitted()) {
            log.warn("响应已提交，跳过异常处理: {}", e.getMessage());
            return null;
        }
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return RestResult.fail();
    }

    @ExceptionHandler(NullPointerException.class)
    @ResponseBody
    public RestResult error(NullPointerException e, HttpServletResponse response) {
        if (response != null && response.isCommitted()) {
            return null;
        }
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return RestResult.setResult(ResultCodeEnum.NULL_POINT);
    }

    @ExceptionHandler(IndexOutOfBoundsException.class)
    @ResponseBody
    public RestResult error(IndexOutOfBoundsException e, HttpServletResponse response) {
        if (response != null && response.isCommitted()) {
            return null;
        }
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return RestResult.setResult(ResultCodeEnum.INDEX_OUT_OF_BOUNDS);
    }

    @ExceptionHandler(UploadException.class)
    @ResponseBody
    public RestResult error(UploadException e, HttpServletResponse response) {
        if (response != null && response.isCommitted()) {
            return null;
        }
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return RestResult.setResult(ResultCodeEnum.REQUEST_TIMEOUT);
    }

    @ExceptionHandler(NotLoginException.class)
    @ResponseBody
    public RestResult error(NotLoginException e, HttpServletResponse response) {
        if (response != null && response.isCommitted()) {
            return null;
        }
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return RestResult.setResult(ResultCodeEnum.NOT_LOGIN_ERROR);
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    @ResponseBody
    public RestResult error(UsernameNotFoundException e, HttpServletResponse response) {
        if (response != null && response.isCommitted()) {
            return null;
        }
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return RestResult.setResult(ResultCodeEnum.NOT_LOGIN_ERROR);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseBody
    public RestResult handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletResponse response) {
        if (response != null && response.isCommitted()) {
            return null;
        }
        log.error(e.getMessage(), e);
        return RestResult.setResult(ResultCodeEnum.PARAM_ERROR).message(e.getBindingResult().getFieldError().getDefaultMessage());
    }

    @ExceptionHandler(QiwenException.class)
    @ResponseBody
    public RestResult error(QiwenException e, HttpServletResponse response) {
        if (response != null && response.isCommitted()) {
            return null;
        }
        e.printStackTrace();
        log.error("全局异常捕获：" + e);
        return RestResult.fail().message(e.getMessage()).code(e.getCode());
    }
}
