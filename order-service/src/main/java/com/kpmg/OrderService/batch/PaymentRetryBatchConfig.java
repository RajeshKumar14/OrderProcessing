package com.kpmg.OrderService.batch;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.database.JdbcPagingItemReader;
import org.springframework.batch.item.database.Order;
import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder;
import org.springframework.batch.item.database.support.H2PagingQueryProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.support.ContextPropagatingTaskDecorator;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import com.kpmg.OrderService.client.PaymentGateway;
import com.kpmg.OrderService.controller.OrderController;
import com.kpmg.OrderService.dto.OrderEvent;
import com.kpmg.OrderService.dto.PaymentClientResponse;
import com.kpmg.OrderService.entity.OrderStatus;
import com.kpmg.OrderService.repository.OrderRepository;

@Configuration
public class PaymentRetryBatchConfig {

	private static final Logger log = LoggerFactory.getLogger(OrderController.class);

	@Autowired
	private DataSource dataSource;

	@Autowired
	private PaymentGateway paymentGateway;

	@Autowired
	private OrderRepository orderRepository;

	@Autowired
	private ApplicationEventPublisher applicationEventPublisher;

	@Bean
	public ThreadPoolTaskExecutor batchTaskExecutor() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(4);
		executor.setMaxPoolSize(4);
		executor.setThreadNamePrefix("batch-retry");
		executor.setTaskDecorator(new ContextPropagatingTaskDecorator());
		executor.initialize();
		return executor;
	}

	@Bean
	@StepScope
	public JdbcPagingItemReader<Long> pendingOrderReader() {
		H2PagingQueryProvider queryProvider = new H2PagingQueryProvider();
		queryProvider.setSelectClause("SELECT id");
		queryProvider.setFromClause("FROM orders");
		queryProvider.setWhereClause("WHERE status = 'PAYMENT_PENDING' AND created_at <= :cutoff");
		queryProvider.setSortKeys(Map.of("id", Order.ASCENDING));

		return new JdbcPagingItemReaderBuilder<Long>().name("pendingOrderReader").dataSource(dataSource)
				.queryProvider(queryProvider)
				.parameterValues(Map.of("cutoff", Timestamp.valueOf(LocalDateTime.now().minusMinutes(15)))).pageSize(10)
				.saveState(false).rowMapper((rs, rowNum) -> rs.getLong("id")).build();
	}

	@Bean
	public ItemProcessor pendingOrderProcessor() {

		return orderId -> {

			com.kpmg.OrderService.entity.Order order = orderRepository.findById((Long) orderId).orElse(null);

			if (order == null || order.getStatus() != OrderStatus.PAYMENT_PENDING) {
				return null; // Skip record
			}

			log.info("Batch retrying payment for orderId={}", orderId);

			PaymentClientResponse response = paymentGateway.authorizedWithResilience(order.getId(), order.getAmount());

			if ("APPROVED".equals(response.status())) {

				order.setStatus(OrderStatus.CONFIRMED);
				order.setPaymentId(response.paymentId());

				return orderRepository.save(order);

			} else if ("REJECTED".equals(response.status())) {

				order.setStatus(OrderStatus.PAYMENT_REJECTED);
				order.setPaymentId(response.paymentId());

				return orderRepository.save(order);
			}

			return null;
		};
	}

	@Bean
	public ItemWriter<com.kpmg.OrderService.entity.Order> pendingOrderWriter() {
		return chunk -> {
			for (com.kpmg.OrderService.entity.Order order : chunk.getItems()) {

				com.kpmg.OrderService.entity.Order saved = orderRepository.save(order);

				applicationEventPublisher.publishEvent(new OrderEvent(UUID.randomUUID().toString(), saved.getId(),
						saved.getCustomerUsername(), saved.getStatus().name(), saved.getAmount(), LocalDateTime.now()));
			}
		};
	}

	@Bean
	public Step paymentRetryStep(JobRepository jobRepository, PlatformTransactionManager platformTransactionManager) {
		return new StepBuilder("paymentRetryStep", jobRepository).chunk(10, platformTransactionManager)
				.reader(pendingOrderReader()).processor(pendingOrderProcessor()).writer(pendingOrderWriter())
				.taskExecutor(batchTaskExecutor()).build();
	}
	
	@Bean
	public Job paymentRetryJob(JobRepository jobRepository, Step paymentRetryStep) {
		return new JobBuilder("paymentRetryJob",jobRepository)
				.start(paymentRetryStep)
				.build();
	}

}
