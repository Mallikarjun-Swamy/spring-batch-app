package com.ms.service;

import com.ms.batch.config.ExcelProperties;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UploadService {

    private final JobOperator jobOperator;        // used to start batch job
    private final ExcelProperties excelProperties; // contains required headers from YAML
    private final Job job;

    public void handleUpload(MultipartFile file) throws Exception {

        /// 1. Create temp file // save uploaded file into temp file
        Path tempFile = Files.createTempFile("contacts-", ".csv");
        file.transferTo(tempFile);

        /// validate excel headers before processing
        validateHeader(tempFile);

        /// 3. Prepare Job Parameters (The modern way)
        JobParameters params = new JobParametersBuilder()
                .addString("filePath", tempFile.toAbsolutePath().toString())
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();

        System.out.println(tempFile.toAbsolutePath().toString());

        // 4. Run the Job
        jobOperator.start(job, params);
    }

    private void validateHeader(Path filePath) throws Exception {
        // Use try-with-resources to ensure the file is released immediately
        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isEmpty()) {
                throw new RuntimeException("CSV file is empty");
            }

            // Split by comma and trim
            List<String> actualHeaders = Arrays.stream(headerLine.split(","))
                    .map(String::trim)
                    .toList();

            List<String> required = excelProperties.getRequiredHeaders();
            if (!actualHeaders.containsAll(required)) {
                throw new RuntimeException("Missing CSV headers. Required: " + required);
            }
        }
    }

}

//    public void handleUpload(MultipartFile file) throws Exception {
//
//        /// 1. Create temp file // save uploaded file into temp file
//        Path tempFile = Files.createTempFile("contacts-", ".xlsx");
//        file.transferTo(tempFile);
//
//        /// validate excel headers before processing
//        validateExcel(tempFile);
//
//        /// 3. Prepare Job Parameters (The modern way)
//        JobParameters params = new JobParametersBuilder()
//                .addString("filePath", tempFile.toAbsolutePath().toString())
//                .addLong("time", System.currentTimeMillis())
//                .toJobParameters();
//
//        System.out.println(tempFile.toAbsolutePath().toString());
//
//        // 4. Run the Job
//        jobOperator.start(job, params);
//    }
//
//    private void validateExcel(Path filePath) throws Exception {
//        // Use try-with-resources to ensure the file is released immediately
//        try (Workbook workbook = WorkbookFactory.create(filePath.toFile())) {
//            Sheet sheet = workbook.getSheetAt(0);
//            Row headerRow = sheet.getRow(0);
//
//            if (headerRow == null) {
//                throw new RuntimeException("Excel file is empty");
//            }
//
//            Set<String> actualHeaders = new HashSet<>();
//            for (Cell cell : headerRow) {
//                actualHeaders.add(cell.getStringCellValue().trim());
//            }
//
//            List<String> required = excelProperties.getRequiredHeaders();
//            if (!actualHeaders.containsAll(required)) {
//                throw new RuntimeException("Missing headers. Required: " + required);
//            }
//        }
//    }