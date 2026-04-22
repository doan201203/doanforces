package com.doanforces.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;


@Getter
@RequiredArgsConstructor
public enum LocalStorageErrorCode implements BaseErrorCode {

    UPLOAD_FAILED(6001, "Upload failed", HttpStatus.INTERNAL_SERVER_ERROR),
    DOWNLOAD_FAILED(6002, "Download failed", HttpStatus.INTERNAL_SERVER_ERROR),
    DELETE_FAILED(6003, "Delete failed", HttpStatus.INTERNAL_SERVER_ERROR),
    SIGN_URL_FAILED(6004, "Generate signed URL failed", HttpStatus.INTERNAL_SERVER_ERROR),
    CREATE_FAILED(6005, "Create failed", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_NOT_FOUND(6006, "File not found", HttpStatus.INTERNAL_SERVER_ERROR),
    UNZIP_FAILED(6007, "Unzip failed", HttpStatus.INTERNAL_SERVER_ERROR),
    SAVE_FAILED(6008, "Save failed", HttpStatus.INTERNAL_SERVER_ERROR);

    private final int code;
    private final String message;
    private final HttpStatus status;
}