package com.ms.batch.config;

import com.ms.batch.dto.ContactRowDto;
import com.ms.batch.processor.ContactProcessor;
import com.ms.batch.processor.ContactSkipListener;
import com.ms.model.Person;
import com.ms.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.data.RepositoryItemWriter;
import org.springframework.batch.infrastructure.item.data.builder.RepositoryItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
@RequiredArgsConstructor
public class BatchConfig {

    private final PersonRepository personRepository;

    @Bean
    public AsyncTaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);   // Number of threads always running
        executor.setMaxPoolSize(20);   // Maximum threads if the queue gets full
        executor.setQueueCapacity(100); // How many chunks can wait in line
        executor.setThreadNamePrefix("BatchThread-");
        // FIX 1: This prevents the TaskRejectedException.
        // Instead of crashing, the main thread will help process the chunk
        // when the queue is full, providing "back-pressure".
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }

    @Bean
    @StepScope
    public FlatFileItemReader<ContactRowDto> reader(@Value("#{jobParameters['filePath']}") String filePath) {
        return new FlatFileItemReaderBuilder<ContactRowDto>()
                .name("csvReader")
                .resource(new FileSystemResource(filePath))
                .saveState(false) // FIX 2: MUST be false for multi-threading!
                .linesToSkip(1)
                .delimited()
                .names("businessCategory", "companyName", "websiteUrl", "jobTitle", "firstName", "lastName",
                        "fullName", "emailAddress", "phoneNumber", "mailingAddress", "city", "state", "zipCode", "country")
                .targetType(ContactRowDto.class)
                .build();
    }

    @Bean
    public ContactProcessor processor() {
        return new ContactProcessor();
    }

    @Bean
    public RepositoryItemWriter<Person> writer() {
        return new RepositoryItemWriterBuilder<Person>()
                .repository(personRepository)
                .methodName("save")
                .build();
    }

    @Bean
    public Step contactImportStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<ContactRowDto> reader,
            ContactProcessor processor,
            RepositoryItemWriter<Person> writer
    ) {
        return new StepBuilder("contactImportStep", jobRepository)
                .<ContactRowDto, Person>chunk(100) // chunk size
                .transactionManager(transactionManager) // set transaction manager separately
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .faultTolerant()
                .skip(FlatFileParseException.class)
                .skipLimit(500)
                .listener(new ContactSkipListener()) // <--- REGISTER HERE
                .taskExecutor(taskExecutor())
                .build();

    }

    @Bean
    public Job importUserJob(JobRepository jobRepository, Step contactImportStep) {
        return new JobBuilder("importUserJob", jobRepository)
                .start(contactImportStep)
                .build();
    }
}