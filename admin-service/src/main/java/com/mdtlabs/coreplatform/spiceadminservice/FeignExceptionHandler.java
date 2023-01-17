package com.mdtlabs.coreplatform.spiceadminservice;

import java.util.Map;

import javax.servlet.http.HttpServletResponse;

import org.json.JSONObject;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import feign.FeignException;

@RestControllerAdvice
public class FeignExceptionHandler {

    @ExceptionHandler(FeignException.NotFound.class)
    public Map<String, Object> handleFeignNotFoundException(FeignException e, HttpServletResponse response) {
        response.setStatus(e.status());
        return new JSONObject(e.contentUTF8()).toMap();
    }

    @ExceptionHandler(FeignException.NotAcceptable.class)
    public Map<String, Object> handleFeignNotAcceptableException(FeignException e, HttpServletResponse response) {
        response.setStatus(e.status());
        return new JSONObject(e.contentUTF8()).toMap();
    }

    @ExceptionHandler(FeignException.BadRequest.class)
    public Map<String, Object> handleFeignBadRequestException(FeignException e, HttpServletResponse response) {
        response.setStatus(e.status());
        return new JSONObject(e.contentUTF8()).toMap();
    }

    @ExceptionHandler(FeignException.Conflict.class)
    public Map<String, Object> handleFeignConflictException(FeignException e, HttpServletResponse response) {
        response.setStatus(e.status());
        return new JSONObject(e.contentUTF8()).toMap();
    }

}
