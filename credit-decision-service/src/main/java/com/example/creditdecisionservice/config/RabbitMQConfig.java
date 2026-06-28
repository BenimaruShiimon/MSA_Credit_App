package com.example.creditdecisionservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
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
    public Binding loanDecisionBinding(Queue loanDecisionQueue, DirectExchange loanDirectExchange) {
        return BindingBuilder.bind(loanDecisionQueue)
                .to(loanDirectExchange)
                .with(ROUTING_KEY);
    }

    @Bean
    public Jackson2JsonMessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
