package com.doanforces.modules.submission.websocket;

import com.doanforces.common.enums.SubmissionStatus;
import com.doanforces.common.websocket.Publisher;
import com.doanforces.modules.submission.dto.JudgeEventType;
import com.doanforces.modules.submission.dto.JudgePublisherDTO;
import com.doanforces.modules.submission.dto.JudgeRealtimeEvent;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Instant;

@Component
public class SubmissionPublisher implements Publisher<JudgePublisherDTO> {

    private final SimpMessagingTemplate messagingTemplate;

    public SubmissionPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void publish(JudgePublisherDTO data) {
        messagingTemplate.convertAndSend("/topic/submissions/" + data.submissionId(), data);
        if (StringUtils.hasText(data.userId())) {
            messagingTemplate.convertAndSendToUser(data.userId(), "/topic/submissions", data);
        }
    }

    public static JudgePublisherDTO buildData(String submissionId,
                                              String userId,
                                              JudgeEventType eventType,
                                              SubmissionStatus status,
                                              Long timePassed,
                                              Long memoryPassed,
                                              String errorMessage,
                                              Integer progress) {
        return new JudgePublisherDTO(
                submissionId,
                userId,
                eventType,
                status,
                timePassed,
                memoryPassed,
                errorMessage,
                progress
        );
    }
}
