package com.inventory.agent.api;

import com.inventory.agent.runtime.AgentException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AgentExceptionHandler {
    @ExceptionHandler(AgentException.class)
    public ApiResponse<Void> handle(AgentException ex) {
        return ApiResponse.fail(ex.getCode(), ex.getMessage());
    }
}
