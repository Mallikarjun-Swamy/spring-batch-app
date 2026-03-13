package com.ms.batch.processor;

import com.ms.batch.dto.ContactRowDto;
import com.ms.model.Person;
import org.springframework.batch.infrastructure.item.ItemProcessor;

import java.time.LocalDateTime;

public class ContactProcessor implements ItemProcessor<ContactRowDto, Person> {

    @Override
    public Person process(ContactRowDto dto) {
        // Skip empty rows
        if (dto.getFirstName() == null && dto.getLastName() == null) return null;

        //System.out.println(Thread.currentThread().getName() + " is processing: " + dto.getEmailAddress());

        return Person.builder()
                .businessCategory(dto.getBusinessCategory())
                .companyName(dto.getCompanyName())
                .websiteUrl(dto.getWebsiteUrl())
                .jobTitle(dto.getJobTitle())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .fullName(dto.getFullName().toUpperCase()) // The transformation
                .emailAddress(dto.getEmailAddress())
                .phoneNumber(dto.getPhoneNumber())
                .mailingAddress(dto.getMailingAddress())
                .city(dto.getCity())
                .state(dto.getState())
                .zipCode(dto.getZipCode())
                .country(dto.getCountry())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }
}