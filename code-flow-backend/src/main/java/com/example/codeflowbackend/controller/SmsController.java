package com.example.codeflowbackend.controller;

import com.example.codeflowbackend.DTO.SmsWebhookDto;
import com.example.codeflowbackend.handler.SmsWebSocketHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RestController
@RequestMapping("/api/webhook")
public class SmsController {

    @Autowired
    private SmsWebSocketHandler webSocketHandler;

    private static final Pattern CODE_PATTERN = Pattern.compile("(?<!\\d)\\d{4,6}(?!\\d)");

    @PostMapping("/receive")
    public String receiveSms(@RequestBody SmsWebhookDto dto) {
        log.info("收到手机转发的短信: {}", dto.getContent());


        String code = extractCodeFromText(dto.getContent());

        if (code == null) {
            log.info("短信中未找到验证码，忽略。");
            return "ignored";
        }

        boolean success = webSocketHandler.pushToClient(dto.getClientId(), code);

        return success ? "success" : "device_offline";
    }

    private String extractCodeFromText(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        if (!text.contains("验证码") && !text.toLowerCase().contains("code")) {
            return null;
        }

        Matcher matcher = CODE_PATTERN.matcher(text);
        if (matcher.find()) {
            return matcher.group();
        }
        return null;
    }

    @lombok.Data
    public static class DingTalkDto {
        private TextBean text;

        @lombok.Data
        public static class TextBean {
            private String content;
        }
    }


    @PostMapping(value = "/dingtalk", produces = "application/json;charset=UTF-8")
    public String receiveFromDingTalk(@RequestBody DingTalkDto dto) {
        log.info("收到伪装成钉钉的短信请求: {}", dto);

        if (dto.getText() == null || dto.getText().getContent() == null) {
            return "{\"errcode\":300001,\"errmsg\":\"text content is empty\"}";
        }

        String fullContent = dto.getText().getContent();
        String code = extractCodeFromText(fullContent);

        if (code != null) {
            webSocketHandler.pushToClient("your-client-id", code);
            return "{\"errcode\":0,\"errmsg\":\"ok\"}";
        }


        return "{\"errcode\":0,\"errmsg\":\"ok\"}";
    }
}