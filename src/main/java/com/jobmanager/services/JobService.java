package com.jobmanager.services;

import com.jobmanager.models.Job;
import com.jobmanager.dtos.requests.JobRequest;
import com.jobmanager.models.JobStatus;
import com.jobmanager.repositories.JobRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class JobService {
    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @Transactional
    public Job createJob(JobRequest request) {
        Job job = Job.builder()
                .title(request.getTitle())
                .payload(request.getPayload())
                .status(JobStatus.PENDING)
                .build();

        Job saved = jobRepository.save(job);
        log.info("✅ Job created → id={} title='{}' status={}", saved.getId(), saved.getTitle(), saved.getStatus());
        return saved;
    }

    @Transactional
    public void updateJobStatus(Long jobId, JobStatus status) {
        jobRepository.findById(jobId).ifPresentOrElse(job -> {
            job.setStatus(status);
            jobRepository.save(job);
            log.info("🔄 Job updated → id={} status={}", jobId, status);
        }, () -> log.warn("⚠️  Job not found → id={}", jobId));
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public List<Job> getJobsByStatus(JobStatus status) {
        return jobRepository.findByStatus(status);
    }
}
