package com.example.codeflowbackend.DTO;

import lombok.Data;

@Data
public class SmsWebhookDto {

    private String content;
    private String from;
    private String clientId;
}