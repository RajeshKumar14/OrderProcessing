package com.kpmg.OrderService.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.JobParametersInvalidException;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobExecutionAlreadyRunningException;
import org.springframework.batch.core.repository.JobInstanceAlreadyCompleteException;
import org.springframework.batch.core.repository.JobRestartException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/batch")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Batch Opertion", description = "Admin batch Retry Jobs")
public class PaymentRetryBatchController {

	private static final Logger log = LoggerFactory.getLogger(PaymentRetryBatchController.class);

	@Autowired
	private JobLauncher jobLauncher;

	@Autowired
	private Job paymentRetryJob;

	@Autowired
	private JobExplorer jobExplorer;


	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Trigger multi-threaded payment retry job for stale PAYMENT_PENDING orders (ADMIN)")
	@PostMapping("/payment-retry")
	public ResponseEntity<Map<String, Object>> triggerRetryJob(Authentication authentication) throws JobExecutionAlreadyRunningException, JobRestartException, JobInstanceAlreadyCompleteException, JobParametersInvalidException {
		JobParameters params = new JobParametersBuilder().addLong("runAt", System.currentTimeMillis())
				.toJobParameters();
		
		JobExecution execution=jobLauncher.run(paymentRetryJob, params);
		return ResponseEntity.accepted().body(Map.of("executionId",execution.getId(),"status",execution.getStatus().name()));

	}
	
	@PreAuthorize("hasRole('ADMIN')")
	@Operation(summary = "Check batch job execution status by ID (ADMIN)")
	@GetMapping("/payment-retry/{executionId}")
	public ResponseEntity<Map<String, Object>> getJobStatus(@PathVariable Long executionId,  Authentication authentication)  {
		
		JobExecution execution=jobExplorer.getJobExecution(executionId);
		if(execution==null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok().body(Map.of("executionId",execution.getId(),"status",execution.getStatus().name(), "exitStatus", execution.getExitStatus().getExitCode()));

	}
}
