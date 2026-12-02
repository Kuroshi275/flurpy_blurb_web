package com.flurpyblurb.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Єдиний формат помилок API (RFC 9457 Problem Details):
 * {"type":"about:blank","title":"Conflict","status":409,"detail":"Нік вже зайнятий", ...}
 * Помилки валідації, 404, 409 тощо обробляє базовий клас ResponseEntityExceptionHandler.
 */
@RestControllerAdvice(basePackages = "com.flurpyblurb.api")
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail accessDenied(AccessDeniedException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, "Недостатньо прав");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail badRequest(IllegalArgumentException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Некоректний запит");
    }
}
