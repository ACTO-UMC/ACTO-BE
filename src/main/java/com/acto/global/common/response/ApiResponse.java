package com.acto.global.common.response;

import com.acto.global.exception.ErrorCode;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;
import org.springframework.http.HttpStatus;

@Builder
public record ApiResponse<T>(
        boolean isSuccess,
        String code,
        String message,
        T result,
        @JsonIgnore HttpStatus httpStatus
) {

    public static <T> ApiResponse<T> onSuccess(BaseResponse successCode, T result) {
        return ApiResponse.<T>builder()
                .isSuccess(true)
                .code(successCode.getCode())
                .message(successCode.getMessage())
                .result(result)
                .httpStatus(successCode.getHttpStatus())
                .build();
    }

    public static ApiResponse<Void> onSuccess(BaseResponse successCode) {
        return onSuccess(successCode, null);
    }

    public static ApiResponse<Void> onFailure(ErrorCode errorCode) {
        return onFailure(errorCode, null);
    }

    public static <T> ApiResponse<T> onFailure(ErrorCode errorCode, T result) {
        return ApiResponse.<T>builder()
                .isSuccess(false)
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .result(result)
                .httpStatus(errorCode.getHttpStatus())
                .build();
    }
}
