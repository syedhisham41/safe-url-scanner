package com.syedhisham41.safe_url_scanner.Events.EventPublisher;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.syedhisham41.safe_url_scanner.Config.RabbitMQConfig;
import com.syedhisham41.safe_url_scanner.Events.DTO.UrlEventStatusResponse;

@Component
public class StatusEventsPublisher {

    private RabbitTemplate template;

    public StatusEventsPublisher(RabbitTemplate template) {
        this.template = template;
    }

    public void publishStatus(UrlEventStatusResponse response) {
        template.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.STATUS_KEY, response);
    }
}
