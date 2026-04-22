package com.doanforces.modules.judge.client;

import com.doanforces.modules.judge.dto.GoJudgeRequest;
import com.doanforces.modules.judge.dto.GoJudgeResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Component
@Slf4j
public class GoJudgeClient {

    private final RestTemplate restTemplate;

    @Value("${app.judge.url:http://localhost:5050/run}")
    private String judgeUrl;

    public GoJudgeClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<GoJudgeResponse> run(GoJudgeRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<GoJudgeRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<GoJudgeResponse[]> exchange = restTemplate.exchange(
                    judgeUrl,
                    HttpMethod.POST,
                    entity,
                    GoJudgeResponse[].class
            );

            GoJudgeResponse[] responses = exchange.getBody();
            log.info("Go-Judge raw response: {}", Arrays.toString(responses));

            return responses != null ? Arrays.asList(responses) : List.of();

        } catch (RestClientException e) {
            log.error("Lỗi khi gọi Go-Judge API: {}", e.getMessage(), e);

            throw new RuntimeException("Không thể kết nối tới hệ thống chấm bài");
        }
    }
}