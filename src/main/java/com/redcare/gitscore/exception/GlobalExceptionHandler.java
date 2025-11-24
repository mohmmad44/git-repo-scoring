package com.redcare.gitscore.exception;

import feign.FeignException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Handles exceptions from the GitHub API (via Feign).
     * Now smarter: Extracts the specific error message from GitHub's response body.
     */
    @ExceptionHandler(FeignException.class)
    public ProblemDetail handleFeignException(FeignException ex) {
        log.error("Upstream API Error: Status {} - Body: {}", ex.status(), ex.contentUTF8());

        // Client Side Errors
        if (ex.status() >= 400 && ex.status() < 500) {
            ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

            if (ex.status() == 404) {
                pd.setStatus(HttpStatus.NOT_FOUND);
                pd.setTitle("Resource Not Found");
                pd.setDetail("The requested data was not found on GitHub.");
            } else if (ex.status() == 422) {
                pd.setTitle("Validation Failed at GitHub");
                pd.setDetail("GitHub rejected the request parameters. Please check your date or language inputs.");
            } else if (ex.status() == 403 || ex.status() == 429) {
                pd.setStatus(HttpStatus.TOO_MANY_REQUESTS);
                pd.setTitle("Rate Limit Exceeded");
                pd.setDetail("GitHub API rate limit reached. Please try again later.");
            } else {
                pd.setTitle("Invalid Request");
                String upstreamMessage = ex.contentUTF8();
                pd.setDetail(upstreamMessage != null && !upstreamMessage.isBlank()
                        ? "GitHub Error: " + upstreamMessage
                        : "The request was rejected by GitHub.");
            }
            return pd;
        }

        // Server Side Errors (500+)
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_GATEWAY);
        pd.setTitle("Upstream Service Error");
        pd.setDetail("GitHub API is currently unavailable or returning server errors.");
        return pd;
    }

    /**
     * Handles local validation errors (e.g. Regex failure).
     */
    @ExceptionHandler({
            ConstraintViolationException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public ProblemDetail handleValidationErrors(Exception ex) {
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        pd.setTitle("Invalid Request Parameters");
        pd.setDetail("Input validation failed. Ensure dates are real (YYYY-MM-DD) and parameters are correct.");
        return pd;
    }

    /**
     * Catch-all for unexpected bugs.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneralException(Exception ex) {
        log.error("Unexpected error", ex);
        ProblemDetail pd = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        pd.setTitle("Internal Server Error");
        pd.setDetail("An unexpected error occurred.");
        return pd;
    }
}
