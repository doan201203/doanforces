package com.doanforces.common.util;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MailDetails {

    private String recipient;
    private String subject;
    private String content;
}
