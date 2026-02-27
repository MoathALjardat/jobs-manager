package com.jobmanager.controllers;

import com.jobmanager.models.Job;
import com.jobmanager.dtos.requests.JobRequest;
import com.jobmanager.models.JobStatus;
import com.jobmanager.producers.JobProducer;
import com.jobmanager.services.JobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    private final JobProducer jobProducer;
    private final JobService jobService;

    public JobController(JobProducer jobProducer, JobService jobService) {
        this.jobProducer = jobProducer;
        this.jobService = jobService;
    }

    @PostMapping
    public ResponseEntity<Job> createJob(@RequestBody JobRequest request) {
        Job job = jobProducer.publishJob(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(job);
    }

    @GetMapping
    public ResponseEntity<List<Job>> getJobs(
            @RequestParam(required = false) JobStatus status) {

        List<Job> jobs = (status != null)
                ? jobService.getJobsByStatus(status)
                : jobService.getAllJobs();

        return ResponseEntity.ok(jobs);
    }
}
