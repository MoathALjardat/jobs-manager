package com.jobmanager.consumers;

import com.jobmanager.models.JobMessage;
import com.jobmanager.models.JobStatus;
import com.jobmanager.services.JobService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Random;

@Slf4j
@Component
public class JobConsumer {
    private final JobService jobService;
    private final Random random = new Random();
    private static final int PROCESSING_TIME_MS = 1500;
    private static final double SUCCESS_RATE = 0.7;

    public JobConsumer(JobService jobService) {
        this.jobService = jobService;
    }

    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void consumeJob(JobMessage message) {
        log.info("📥 Job received from RabbitMQ → id={} title='{}'", message.getJobId(), message.getTitle());

        try {
            processJob(message);
            boolean success = random.nextDouble() < SUCCESS_RATE;

            if (success) {
                jobService.updateJobStatus(message.getJobId(), JobStatus.DONE);
                log.info("✅ Job processed successfully → id={}", message.getJobId());
            } else {
                jobService.updateJobStatus(message.getJobId(), JobStatus.FAILED);
                log.warn("❌ Job processing failed (simulated) → id={}", message.getJobId());
            }

        } catch (Exception e) {
            log.error("💥 Unexpected error while processing job id={} → {}", message.getJobId(), e.getMessage());
            jobService.updateJobStatus(message.getJobId(), JobStatus.FAILED);
        }
    }

    private void processJob(JobMessage message) throws InterruptedException {
        log.info("⚙️  Processing job → id={} payload='{}'", message.getJobId(), message.getPayload());
        Thread.sleep(PROCESSING_TIME_MS);
    }
}
