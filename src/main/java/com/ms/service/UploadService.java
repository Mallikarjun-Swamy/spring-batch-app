package com.ms.service;

import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;

@Service
@RequiredArgsConstructor
public class UploadService {

    private final Job contactImportJob;
    private final JobOperator jobOperator;

    public void upload(MultipartFile file) throws Exception {
        Path tempFile = Files.createTempFile("contacts", ".csv");        // create temporary file
        file.transferTo(tempFile);                                                  // save uploaded file to temp location
        JobParametersBuilder params = new JobParametersBuilder();
        params.addString("filePath", tempFile.toString());        // pass CSV file path to job
        params.addLong("time", System.currentTimeMillis());        // unique job parameter to allow rerun
        jobOperator.start(contactImportJob, params.toJobParameters());   // starts batch job
    }
}