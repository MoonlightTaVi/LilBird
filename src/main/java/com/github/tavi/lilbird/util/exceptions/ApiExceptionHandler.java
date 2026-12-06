package com.github.tavi.lilbird.util.exceptions;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import jakarta.validation.ValidationException;
import lombok.Data;


/**
 * The exception handler that automatically produces HTTP responses
 * with standardized problem details messages when the server throws
 * exceptions.
 */
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    /** {@link HandledServerException} (HTTP 400). */
    @ExceptionHandler(HandledServerException.class)
    public ProblemDetail handleServerException(
        final HandledServerException e, final WebRequest request
    ) 
    {
        return ProblemDetail
                .forStatusAndDetail(
                    HttpStatus.BAD_REQUEST, 
                    e.getLocalizedMessage()
                );
    }

    /** {@link NotFoundException} (HTTP 404). */
    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleServerException(
        final NotFoundException e, final WebRequest request
    ) 
    {
        return ProblemDetail
                .forStatusAndDetail(
                    HttpStatus.NOT_FOUND, 
                    "The requested resource is not found"
                );
    }

    /** Database optimistic lock on existing data update (HTTP 423). */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail handleServerException(
        final OptimisticLockingFailureException e, final WebRequest request
    )
    {
        return ProblemDetail
                .forStatusAndDetail(
                    HttpStatus.LOCKED, 
                    "The resource is currently locked"
                );
    }

    /** Jakarta bean/DTO validation exception (HTTP 400). */
    @ExceptionHandler(ValidationException.class)
    public ProblemDetail handleServerException(
        final ValidationException e, final WebRequest request
    ) 
    {
        return ProblemDetail
                .forStatusAndDetail(
                    HttpStatus.BAD_REQUEST, 
                    e.getLocalizedMessage()
                );
    }

    /** Spring's validation/binding exception, for model attribute classes (HTTP 400). */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, 
            HttpHeaders headers, 
            HttpStatusCode status, 
            WebRequest request
        )
    {
        return new ErrorDetails(ex).toResponseEntity(headers, request);
    }


    /** A helper inner class for custom error details; can be converted to a {@link ResponseEntity}. */
    @Data
    public class ErrorDetails {

        Exception exception;
        HttpStatus status;
        String message;
        List<String> errors;

        /** Fetches the detailed message from the given validation exception. */
        public ErrorDetails(MethodArgumentNotValidException e) {
            exception = e;
            status = HttpStatus.BAD_REQUEST;
            message = e.getLocalizedMessage();
            errors = e
                .getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> fieldError.getDefaultMessage())
                .collect(Collectors.toList());
        }

        /** Creates a response entity with the error details. */
        public ResponseEntity<Object> toResponseEntity(HttpHeaders headers, WebRequest request) {
            return ApiExceptionHandler.this.handleExceptionInternal(
                exception,
                this,
                headers,
                status,
                request
            );
        }

    }


}
