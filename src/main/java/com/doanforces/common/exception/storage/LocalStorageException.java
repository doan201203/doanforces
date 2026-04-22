package com.doanforces.common.exception.storage;

import com.doanforces.common.enums.LocalStorageErrorCode;

public class LocalStorageException extends RuntimeException {

    private final LocalStorageErrorCode errorCode;

    public LocalStorageException(LocalStorageErrorCode errorCode, Throwable e) {
        super(errorCode.getMessage(), e);
        this.errorCode = errorCode;
    }
}
