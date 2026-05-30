package com.oj_system.exception.model;

import com.oj_system.pojo.enums.AuthErrorCode;

public class AuthException extends BaseException {
    public AuthException(AuthErrorCode errorCode) {
        super(errorCode.getCode(), errorCode.getMessage());
    }

    public AuthException(AuthErrorCode errorCode, String customMessage) {
        super(errorCode.getCode(), customMessage);
    }
}
