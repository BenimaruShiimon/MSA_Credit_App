package com.example.creditappservice.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "loan-decision-exchange";
    public static final String QUEUE = "loan-decision-queue";
    public static final String ROUTING_KEY = "loan-decision";

    @Bean
    public DirectExchange loanDecisionExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue loanDecisionQueue() {
        return new Queue(QUEUE, true);
    }

    @Bean
    public Binding loanDecisionBinding(Queue loanDecisionQueue, DirectExchange loanDecisionExchange) {
        return BindingBuilder.bind(loanDecisionQueue)
                .to(loanDecisionExchange)
                .with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}