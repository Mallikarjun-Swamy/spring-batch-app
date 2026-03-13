package com.ms.batch.config.export_csv;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ExportJobConfig {

    @Bean
    public Job exportPersonsJob(JobRepository jobRepository, Step exportPersonsStep) {

        return new JobBuilder("exportPersonsJob", jobRepository)
                .start(exportPersonsStep)
                .build();
    }
}