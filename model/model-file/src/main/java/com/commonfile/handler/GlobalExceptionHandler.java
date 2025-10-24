package com.commonfile.handler;

import com.mall.common.Result;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;

@Slf4j
@Hidden
@RestControllerAdvice
public class GlobalExceptionHandler {

//    /**
//     * 捕获所有剩余异常 -> HTTP 500
//     */
//    @ExceptionHandler(Exception.class)
//    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
//    public Result<String> handleAll(Exception ex) {
//        // 记录日志
//        log.error("文件服务器内部错误", ex);
//        return Result.error(500, "文件服务器内部错误，请联系管理员");
//    }


    @ExceptionHandler(MultipartException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public Result<String> MaxUploadSizeExceededException(Exception ex) {
        // 记录日志
        log.error("上传文件大小超限", ex);
        return Result.error(413, "上传文件大小超过限制");
    }

}
