package com.doanforces.modules.submission.websocket;

import com.doanforces.common.websocket.Publisher;
import com.doanforces.modules.submission.dto.JudgePublisherDTO;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class SubmissionPublisher implements Publisher<JudgePublisherDTO> {

    private final SimpMessagingTemplate messagingTemplate;

    public SubmissionPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void publish(JudgePublisherDTO data) {
        messagingTemplate.convertAndSend("/topic/submission/" + data.submissionId(), data);
        if (StringUtils.hasText(data.userId())) {
            messagingTemplate.convertAndSend("/topic/submissions/" + data.userId(), data);
        }
    }
}
