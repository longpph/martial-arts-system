package com.martialartssystem.exception;

import com.martialartssystem.dto.common.ApiErrorResponse;
import com.martialartssystem.service.common.UserMessageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final UserMessageService messageService;

    public GlobalExceptionHandler(UserMessageService messageService) {
        this.messageService = messageService;
    }

    @ExceptionHandler({ResourceNotFoundException.class, NoResourceFoundException.class})
    public Object handleNotFound(Exception ex, HttpServletRequest request, HttpServletResponse response) {
        String message = ex instanceof ResourceNotFoundException
                ? messageService.resolve(ex)
                : messageService.get("error.handler.notFound");
        if (isApiRequest(request)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiErrorResponse.of(
                    HttpStatus.NOT_FOUND.value(), "Not Found", "RESOURCE_NOT_FOUND",
                    message, request.getRequestURI(), Map.of()));
        }
        response.setStatus(HttpStatus.NOT_FOUND.value());
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("errorMessage", message);
        mav.addObject("requestPath", request.getRequestURI());
        return mav;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Object handleAccessDenied(AccessDeniedException ex, HttpServletRequest request, HttpServletResponse response) {
        String message = messageService.get("error.handler.accessDenied");
        if (isApiRequest(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiErrorResponse.of(
                    HttpStatus.FORBIDDEN.value(), "Forbidden", "ACCESS_DENIED",
                    message, request.getRequestURI(), Map.of()));
        }
        response.setStatus(HttpStatus.FORBIDDEN.value());
        ModelAndView mav = new ModelAndView("error/403");
        mav.addObject("errorMessage", message);
        mav.addObject("requestPath", request.getRequestURI());
        return mav;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Object handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "INVALID_PARAMETER",
                messageService.get("error.handler.invalidParamTitle"),
                messageService.get("error.handler.invalidParam"),
                request,
                response);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Object handleMissingParameter(
            MissingServletRequestParameterException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "MISSING_PARAMETER",
                messageService.get("error.handler.missingParamTitle"),
                messageService.get("error.handler.missingParam", ex.getParameterName()),
                request,
                response);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Object handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildErrorResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                "METHOD_NOT_ALLOWED",
                messageService.get("error.handler.methodNotAllowedTitle"),
                messageService.get("error.handler.methodNotAllowed"),
                request,
                response);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Object handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildErrorResponse(
                HttpStatus.PAYLOAD_TOO_LARGE,
                "FILE_TOO_LARGE",
                messageService.get("error.handler.fileTooLargeTitle"),
                messageService.get("error.handler.fileTooLarge"),
                request,
                response);
    }

    @ExceptionHandler(ScheduleConflictException.class)
    public Object handleScheduleConflict(
            ScheduleConflictException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                ex.getErrorCode(),
                messageService.get("error.handler.scheduleConflictTitle"),
                messageService.resolve(ex),
                request,
                response);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public Object handleOptimisticLock(
            ObjectOptimisticLockingFailureException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildErrorResponse(
                HttpStatus.CONFLICT,
                "OPTIMISTIC_LOCK_CONFLICT",
                messageService.get("error.handler.optimisticLockTitle"),
                messageService.get("error.handler.optimisticLock"),
                request,
                response);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public Object handleBusinessRule(
            BusinessRuleException ex, HttpServletRequest request, HttpServletResponse response) {
        return buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getErrorCode(),
                messageService.get("error.handler.businessRuleTitle"),
                messageService.resolve(ex),
                request,
                response);
    }

    @ExceptionHandler(Exception.class)
    public Object handleUnexpected(Exception ex, HttpServletRequest request, HttpServletResponse response) {
        log.error("Unhandled exception at URI {}", request.getRequestURI(), ex);
        return buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                messageService.get("error.handler.unexpectedTitle"),
                messageService.get("error.handler.unexpected"),
                request,
                response);
    }

    private Object buildErrorResponse(
            HttpStatus status,
            String errorCode,
            String title,
            String message,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        if (isApiRequest(request)) {
            return ResponseEntity.status(status).body(ApiErrorResponse.of(
                    status.value(), status.getReasonPhrase(), errorCode,
                    message, request.getRequestURI(), Map.of()));
        }
        response.setStatus(status.value());
        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("errorStatus", status.value());
        mav.addObject("errorTitle", title);
        mav.addObject("errorMessage", message);
        mav.addObject("requestPath", request.getRequestURI());
        return mav;
    }

    private boolean isApiRequest(HttpServletRequest request) {
        return request.getRequestURI() != null && request.getRequestURI().startsWith("/api/");
    }
}
