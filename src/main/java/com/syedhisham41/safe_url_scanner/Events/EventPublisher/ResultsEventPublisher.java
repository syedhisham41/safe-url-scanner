package com.syedhisham41.safe_url_scanner.Events.EventPublisher;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import com.syedhisham41.safe_url_scanner.Config.RabbitMQConfig;
import com.syedhisham41.safe_url_scanner.Events.DTO.UrlEventResponse;

@Component
public class ResultsEventPublisher {

    private RabbitTemplate template;

    public ResultsEventPublisher(RabbitTemplate template) {
        this.template = template;
    }

    public void publishResult(UrlEventResponse response) {
        template.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.RESULT_KEY, response);
    }
}
