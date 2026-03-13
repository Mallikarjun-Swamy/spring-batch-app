package com.ms.batch.config.export_csv;

import com.ms.model.Person;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class ExportStepConfig {

    @Bean
    public Step exportPersonsStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            JdbcCursorItemReader<Person> personReader,
            FlatFileItemWriter<Person> personWriter
    ) {

        return new StepBuilder("exportPersonsStep", jobRepository)
                .<Person, Person>chunk(1000)
                .reader(personReader)
                .writer(personWriter)
                .transactionManager(transactionManager)
                .build();
    }
}