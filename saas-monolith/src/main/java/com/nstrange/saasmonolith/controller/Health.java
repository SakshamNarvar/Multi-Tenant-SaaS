package com.nstrange.saasmonolith.controller;

import com.nstrange.saasmonolith.entity.ErrorCode;
import com.nstrange.saasmonolith.exception.ChargePilotException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class Health {
    @GetMapping("/health")
    public String healthCheck() {
        log.info("Health check endpoint called");
        return "OK";
    }

    @GetMapping("/throw-exception")
    public String throwException() {
        log.info("Throw exception endpoint called");
        try {
            return throwExceptionMethod();
        } catch (Exception e) {
            log.error("Exception occurred", e);
            return "Exception occurred: " + e.getMessage();
        }
    }

    private String throwExceptionMethod() {
        throw new ChargePilotException(ErrorCode.TEST_ERROR);
    }
}