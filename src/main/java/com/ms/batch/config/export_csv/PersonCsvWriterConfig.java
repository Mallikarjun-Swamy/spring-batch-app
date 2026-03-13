package com.ms.batch.config.export_csv;

import com.ms.model.Person;
import org.springframework.batch.infrastructure.item.file.FlatFileItemWriter;
import org.springframework.batch.infrastructure.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.infrastructure.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.infrastructure.item.file.transform.DelimitedLineAggregator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;

@Configuration
public class PersonCsvWriterConfig {

    @Bean
    public FlatFileItemWriter<Person> personWriter() {

        BeanWrapperFieldExtractor<Person> extractor = new BeanWrapperFieldExtractor<>();
        extractor.setNames(new String[]{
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
                "country",
                "createdAt",
                "updatedAt"
        });

        DelimitedLineAggregator<Person> aggregator = new DelimitedLineAggregator<>();
        aggregator.setDelimiter(",");
        aggregator.setFieldExtractor(extractor);
        aggregator.setQuoteCharacter("\""); // IMPORTANT → handles commas inside values

        return new FlatFileItemWriterBuilder<Person>()
                .name("personCsvWriter")
                .resource(new FileSystemResource("persons_export.csv"))
                .headerCallback(writer -> writer.write(
                        "businessCategory,companyName,websiteUrl,jobTitle,firstName,lastName,fullName,emailAddress,phoneNumber,mailingAddress,city,state,zipCode,country,createdAt,updatedAt"
                ))
                .lineAggregator(aggregator)
                .build();
    }
}