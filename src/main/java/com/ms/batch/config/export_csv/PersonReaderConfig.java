package com.ms.batch.config.export_csv;

import com.ms.model.Person;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class PersonReaderConfig {

    @Bean
    public JdbcCursorItemReader<Person> personReader(DataSource dataSource) {

        return new JdbcCursorItemReaderBuilder<Person>()
                .name("personReader")
                .dataSource(dataSource)
                .sql("""
                        SELECT business_category,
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
                        FROM persons
                        """)
                .beanRowMapper(Person.class)
                .build();
    }
}