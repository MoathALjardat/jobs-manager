package com.jobmanager.producers;

import com.jobmanager.models.Job;
import com.jobmanager.models.JobMessage;
import com.jobmanager.dtos.requests.JobRequest;
import com.jobmanager.services.JobService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class JobProducer {
    private final RabbitTemplate rabbitTemplate;
    private final JobService jobService;

    @Value("${app.rabbitmq.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.routing-key}")
    private String routingKey;

    public JobProducer(RabbitTemplate rabbitTemplate, JobService jobService) {
        this.rabbitTemplate = rabbitTemplate;
        this.jobService = jobService;
    }

    public Job publishJob(JobRequest request) {
        Job job = jobService.createJob(request);

        JobMessage message = JobMessage.builder()
                .jobId(job.getId())
                .title(job.getTitle())
                .payload(job.getPayload())
                .build();

        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        log.info("📤 Job published to RabbitMQ → id={} exchange='{}' routingKey='{}'",
                job.getId(), exchange, routingKey);

        return job;
    }
}
