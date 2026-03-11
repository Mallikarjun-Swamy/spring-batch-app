package com.ms.batch.processor;

import com.ms.batch.dto.ContactRowDto;
import com.ms.model.Person;
import org.springframework.batch.infrastructure.item.ItemProcessor;

public class ContactProcessor implements ItemProcessor<ContactRowDto, Person> {

    @Override
    public Person process(ContactRowDto dto) {
        // Skip empty rows
        if (dto.getFirstName() == null && dto.getLastName() == null) return null;

        // Logic: Calculate Full Name and Uppercase it
        String rawName = (dto.getFullName() == null || dto.getFullName().isBlank())
                ? (dto.getFirstName() + " " + dto.getLastName())
                : dto.getFullName();
        System.out.println(Thread.currentThread().getName() + " is processing: " + dto.getEmailAddress());

        return Person.builder()
                .businessCategory(dto.getBusinessCategory())
                .companyName(dto.getCompanyName())
                .websiteUrl(dto.getWebsiteUrl())
                .jobTitle(dto.getJobTitle())
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .fullName(rawName.trim().toUpperCase()) // The transformation
                .emailAddress(dto.getEmailAddress())
                .phoneNumber(dto.getPhoneNumber())
                .mailingAddress(dto.getMailingAddress())
                .city(dto.getCity())
                .state(dto.getState())
                .zipCode(dto.getZipCode())
                .country(dto.getCountry())
                .build();
    }
}