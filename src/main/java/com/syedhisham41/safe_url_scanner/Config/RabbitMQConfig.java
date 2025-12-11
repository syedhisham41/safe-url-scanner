package com.syedhisham41.safe_url_scanner.Config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQConfig {

    // Exchange
    public static final String EXCHANGE = "worker.url.scanner.exchange";

    // Queues
    public static final String REQUEST_QUEUE = "worker.url.scanner.requests.queue";
    public static final String RESULTS_QUEUE = "worker.url.scanner.results.queue";
    public static final String STATUS_QUEUE = "worker.url.scanner.status.queue";

    // Routing Keys
    public static final String REQUEST_KEY = "url.request";
    public static final String RESULT_KEY = "url.result";
    public static final String STATUS_KEY = "url.status";

    @Bean
    public TopicExchange urlExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue requestsQueue() {
        return new Queue(REQUEST_QUEUE, false);
    }

    @Bean
    public Queue resultsQueue() {
        return new Queue(RESULTS_QUEUE, false);
    }

    @Bean
    public Queue statusQueue() {
        return new Queue(STATUS_QUEUE, false);
    }

    @Bean
    public Binding bindRequestQueue() {
        return BindingBuilder.bind(requestsQueue()).to(urlExchange()).with(REQUEST_KEY);
    }

    @Bean
    public Binding bindResultQueue() {
        return BindingBuilder.bind(resultsQueue()).to(urlExchange()).with(RESULT_KEY);
    }

    @Bean
    public Binding bindStatusQueue() {
        return BindingBuilder.bind(statusQueue()).to(urlExchange()).with(STATUS_KEY);
    }

    @Bean
    public MessageConverter jsonConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
