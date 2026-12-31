package com.acto.global.exception;

import com.acto.global.common.response.ApiResponse;
import com.acto.global.common.response.ValidationError;
import com.acto.global.common.response.ValidationErrorResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GeneralException.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(
            GeneralException e
    ) {
        ErrorCode errorCode = e.getErrorCode();

        if (errorCode.getHttpStatus().is5xxServerError()) {
            log.atError()
                    .addKeyValue("event", "api.request.failed")
                    .addKeyValue("outcome", "failed")
                    .addKeyValue("errorCode", errorCode.getCode())
                    .addKeyValue("httpStatus", errorCode.getHttpStatus().value())
                    .log("API request failed.");
        }

        return failure(errorCode);
    }

    @ExceptionHandler({
            NoResourceFoundException.class,
            NoHandlerFoundException.class
    })
    public ResponseEntity<ApiResponse<Void>> handleApiNotFound(
            Exception e
    ) {
        return failure(GeneralErrorCode.RESOURCE_NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentTypeMismatchException(
            MethodArgumentTypeMismatchException e
    ) {
        return failure(GeneralErrorCode.INVALID_PARAMETER);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingServletRequestParameterException(
            MissingServletRequestParameterException e
    ) {
        return failure(GeneralErrorCode.REQUIRED_FIELD_MISSING);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<ValidationErrorResponse>> handleValidationException(
            MethodArgumentNotValidException e
    ) {
        List<ValidationError> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ValidationError(
                        error.getField(),
                        getRejectedValue(error.getField(), error.getRejectedValue()),
                        error.getDefaultMessage()
                ))
                .toList();

        return validationFailure(GeneralErrorCode.INVALID_REQUEST, errors);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<ValidationErrorResponse>> handleConstraintViolationException(
            ConstraintViolationException e
    ) {
        List<ValidationError> errors = e.getConstraintViolations()
                .stream()
                .map(violation -> {
                    String path = violation.getPropertyPath().toString();
                    String field = path.substring(path.lastIndexOf('.') + 1);

                    return new ValidationError(
                            field,
                            getRejectedValue(path, violation.getInvalidValue()),
                            violation.getMessage()
                    );
                })
                .toList();

        return validationFailure(GeneralErrorCode.INVALID_REQUEST, errors);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<ValidationErrorResponse>> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException e
    ) {
        if (e.getCause() instanceof InvalidFormatException ex
                && !ex.getPath().isEmpty()) {

            String field = ex.getPath().getLast().getPropertyName();
            String path = ex.getPath().stream()
                    .map(ref -> ref.getPropertyName() == null
                            ? "[" + ref.getIndex() + "]" : ref.getPropertyName())
                    .collect(Collectors.joining("."));

            ValidationError error = new ValidationError(
                    field == null ? path : field,
                    getRejectedValue(path, ex.getValue()),
                    "올바르지 않은 값입니다."
            );

            return validationFailure(GeneralErrorCode.INVALID_REQUEST, List.of(error));
        }

        return ResponseEntity
                .status(GeneralErrorCode.INVALID_JSON.getHttpStatus())
                .body(ApiResponse.onFailure(GeneralErrorCode.INVALID_JSON, null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(
            Exception e
    ) {
        // 요청 본문이나 인증 정보가 포함될 수 있는 예외 메시지는 로그에서 제외한다.
        String stackFrames = Arrays.stream(e.getStackTrace())
                .limit(30)
                .map(StackTraceElement::toString)
                .collect(Collectors.joining("\n"));

        log.atError()
                .addKeyValue("event", "api.request.failed")
                .addKeyValue("outcome", "failed")
                .addKeyValue("httpStatus", 500)
                .addKeyValue("errorCode", GeneralErrorCode.INTERNAL_SERVER_ERROR.getCode())
                .addKeyValue("exceptionType", e.getClass().getName())
                .addKeyValue("stackFrames", stackFrames)
                .log("Unexpected exception occurred.");

        return failure(GeneralErrorCode.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ApiResponse<Void>> failure(ErrorCode errorCode) {
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.onFailure(errorCode));
    }

    private ResponseEntity<ApiResponse<ValidationErrorResponse>> validationFailure(
            ErrorCode errorCode,
            List<ValidationError> errors
    ) {
        return ResponseEntity
                .status(errorCode.getHttpStatus())
                .body(ApiResponse.onFailure(errorCode, new ValidationErrorResponse(errors)));
    }

    private Object getRejectedValue(String field, Object value) {
        if (field == null) {
            return "********";
        }

        String normalizedField = field.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");

        if (normalizedField.contains("password")
                || normalizedField.contains("passwd")
                || normalizedField.contains("token")
                || normalizedField.contains("secret")
                || normalizedField.contains("authorization")
                || normalizedField.contains("credential")
                || normalizedField.contains("apikey")
                || normalizedField.contains("cookie")) {
            return "********";
        }

        if (value == null || value instanceof String
                || value instanceof Number || value instanceof Boolean) {
            return value;
        }

        return "********";
    }
}
