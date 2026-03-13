package com.ms.batch.config.import_csv;

import com.ms.model.Person;
import org.springframework.batch.infrastructure.item.database.JdbcBatchItemWriter;
import org.springframework.batch.infrastructure.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class WriterConfig {

    @Bean
    public JdbcBatchItemWriter<Person> writer(DataSource dataSource) {

        return new JdbcBatchItemWriterBuilder<Person>()
                .dataSource(dataSource)
                .sql("""
                    INSERT INTO persons (
                        business_category,
                        company_name,
                        website_url,
                        job_title,
                        first_name,
                        last_name,
                        full_name,
                        email_address,
                        phone_number,
                        mailing_address,
                        city,
                        state,
                        zip_code,
                        country,
                        created_at,
                        updated_at
                    )
                    VALUES (
                        :businessCategory,
                        :companyName,
                        :websiteUrl,
                        :jobTitle,
                        :firstName,
                        :lastName,
                        :fullName,
                        :emailAddress,
                        :phoneNumber,
                        :mailingAddress,
                        :city,
                        :state,
                        :zipCode,
                        :country,
                        :createdAt,
                        :updatedAt
                    )
                    """)
                .beanMapped()
                .build();
    }
}