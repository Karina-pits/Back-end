package com.clinic.notification.messaging;

import com.clinic.common.dto.AppointmentEvent;
import com.clinic.notification.service.NotificationProcessingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AppointmentEventListener {

    private final NotificationProcessingService processingService;

    @RabbitListener(queues = NotificationMessagingConfig.QUEUE)
    public void onAppointmentEvent(AppointmentEvent event) {
        log.info("[CONSUMER] received {} for appointment {}", event.type(), event.appointmentId());
        processingService.process(event);
    }
}