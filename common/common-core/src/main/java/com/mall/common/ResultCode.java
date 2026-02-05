package com.mall.common;

public interface ResultCode {

    Integer SUCCESS = 200;
    Integer ERROR = 201;
    Integer TOO_MANY_REQUESTS = 429;

    Integer INVALID_REQUEST = 400;
    int LOGIN_ERROR = 401;
    int PARAM_ERROR = 402;
    int SYSTEM_ERROR = 403;
    int PERMISSION_ERROR = 405;
}
