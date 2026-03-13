package com.ms.batch.config.import_csv;

import com.ms.batch.dto.ContactRowDto;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.infrastructure.item.file.FlatFileItemReader;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

@Configuration
public class ReaderConfig {

    @Bean
    @StepScope
    public FlatFileItemReader<ContactRowDto> reader(
            @Value("#{jobParameters['filePath']}") String filePath) {

        return new FlatFileItemReaderBuilder<ContactRowDto>()
                .name("csvReader")                                              // reader name
                .resource(new FileSystemResource(filePath))                     // CSV file path passed from job parameter
                .linesToSkip(1)                                                  // skip CSV header row
                .saveState(false)                                                // important for multi-threaded processing
                .delimited()                                                    // CSV uses delimiter
                .delimiter(",")
                .quoteCharacter('"')
                .names(
                        "businessCategory",
                        "companyName",
                        "websiteUrl",
                        "jobTitle",
                        "firstName",
                        "lastName",
                        "fullName",
                        "emailAddress",
                        "phoneNumber",
                        "mailingAddress",
                        "city",
                        "state",
                        "zipCode",
                        "country"
                )                                                   // CSV column names mapped to DTO fields
                .targetType(ContactRowDto.class)                    // each row becomes ContactRowDto object
                .build();
    }
}