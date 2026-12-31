package com.acto.global.common.response;

import java.util.List;

public record ValidationErrorResponse(
        List<ValidationError> errors
) {
}
