package com.nstrange.saasmonolith.exception;

import com.nstrange.saasmonolith.entity.ErrorCode;
import lombok.Getter;

@Getter
public class ChargePilotException extends RuntimeException {

    private final ErrorCode errorCode;

    public ChargePilotException(ErrorCode errorCode) {
        this.errorCode = errorCode;
    }
}