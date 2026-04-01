package com.sdcp.common.exception;

import com.sdcp.common.result.ResultCode;

public class UnauthorizedException extends BizException {
    private static final long serialVersionUID = 1L;

    public UnauthorizedException() {
        super(ResultCode.UNAUTHORIZED);
    }

    public UnauthorizedException(String message) {
        super(ResultCode.UNAUTHORIZED.getCode(), message);
    }
}
