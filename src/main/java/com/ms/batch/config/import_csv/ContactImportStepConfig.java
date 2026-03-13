package com.ms.batch.config.import_csv;

import com.ms.batch.dto.ContactRowDto;
import com.ms.batch.processor.ContactProcessor;
import com.ms.batch.processor.ContactSkipListener;
import com.ms.model.Person;


import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class ContactImportStepConfig {

    @Bean
    public Step contactImportStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            FlatFileItemReader<ContactRowDto> reader,
            ContactProcessor processor,
            JdbcBatchItemWriter<Person> writer,
            AsyncTaskExecutor taskExecutor
    ) {

        return new StepBuilder("contactImportStep", jobRepository)
                .<ContactRowDto, Person>chunk(1000)      // process 1000 records per transaction
                .transactionManager(transactionManager)           // manages transaction commit
                .reader(reader)                                    // reads CSV rows
                .processor(processor)                               // converts DTO → Person entity
                .writer(writer)                                 // batch insert into database
                .faultTolerant()                              // enables skip handling
                .skip(FlatFileParseException.class)             // skip invalid CSV rows
                .skipLimit(500)                                  // maximum skipped rows allowed
                .listener(new ContactSkipListener())            // logs skipped rows
                .taskExecutor(taskExecutor)                   // enables parallel processing
                .build();
    }
}