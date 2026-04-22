package com.doanforces.common.exception.storage;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum LocalStorageErrorCode {

    FILE_WRITE_ERROR(5001, "Failed to write file to storage"),
    FILE_READ_ERROR(5002, "Failed to read file from storage"),
    FILE_DELETE_ERROR(5003, "Failed to delete file from storage"),
    FILE_NOT_FOUND(5004, "File not found"),
    STORAGE_UNAVAILABLE(5005, "Storage is unavailable"),
    DISK_FULL(5006, "No space left on device"),
    INVALID_FILE_PATH(5007, "Invalid file path");

    private final int code;
    private final String message;
}