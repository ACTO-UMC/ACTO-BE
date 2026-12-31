package com.acto.global.exception;

import com.acto.global.common.response.BaseResponse;
import org.springframework.http.HttpStatus;

public interface ErrorCode extends BaseResponse {

    HttpStatus getHttpStatus();
}
