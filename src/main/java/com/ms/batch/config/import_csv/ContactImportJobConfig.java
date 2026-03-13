package com.ms.batch.config.import_csv;


import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ContactImportJobConfig {

    @Bean
    public Job contactImportJob( JobRepository jobRepository,  Step contactImportStep) {
        return new JobBuilder("contactImportJob", jobRepository)
                .start(contactImportStep)                // first step of job
                .build();
    }
}