package com.ms.batch.processor;

import com.ms.batch.dto.ContactRowDto;
import com.ms.model.Person;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.listener.SkipListener;
import org.springframework.batch.infrastructure.item.file.FlatFileParseException;

@Slf4j
public class ContactSkipListener implements SkipListener<ContactRowDto, Person> {

    @Override
    public void onSkipInRead(Throwable t) {
        if (t instanceof FlatFileParseException ffpe) {
            log.error(">>> [READ SKIP] Line {}: Error: {}. Content: {}",
                    ffpe.getLineNumber(), t.getMessage(), ffpe.getInput());
        }
    }

    @Override
    public void onSkipInProcess(ContactRowDto item, Throwable t) {
        log.error(">>> [PROCESS SKIP] Error processing: {}", item.getEmailAddress());
    }

    @Override
    public void onSkipInWrite(Person item, Throwable t) {
        log.error(">>> [WRITE SKIP] Error saving Person: {}", item.getLastName());
    }
}