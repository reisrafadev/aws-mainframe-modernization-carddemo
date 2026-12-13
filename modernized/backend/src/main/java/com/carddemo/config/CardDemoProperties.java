package com.carddemo.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "carddemo")
public record CardDemoProperties(Security security, @org.springframework.boot.context.properties.bind.Name("import") Import importConfig, Batch batch) {

    public record Security(String jwtSecret, long jwtExpirationMinutes, List<String> corsAllowedOrigins) {
    }

    public record Import(boolean enabled, boolean force, String source, String asciiDir, String exportFile,
                         String usrsecFile, boolean exitAfterImport, boolean postDailyTransactions) {
    }

    public record Batch(String outputDir, boolean schedulingEnabled, Schedule schedule) {
    }

    public record Schedule(String transactionValidation, String transactionPosting, String transactionReport,
                           String interestCalculation, String statements, String accountReports) {
    }
}
