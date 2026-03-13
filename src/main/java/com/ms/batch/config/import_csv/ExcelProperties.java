package com.ms.batch.config.import_csv;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.excel") // maps app.excel.* from yaml
public class ExcelProperties {

    private List<String> requiredHeaders; // stores required headers list
}