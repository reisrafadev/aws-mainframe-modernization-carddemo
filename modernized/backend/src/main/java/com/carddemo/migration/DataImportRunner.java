package com.carddemo.migration;

import com.carddemo.batch.BatchJobService;
import com.carddemo.batch.BatchJobs;
import com.carddemo.config.CardDemoProperties;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Runs the legacy data migration at start-up when the database is empty (or when forced), and can
 * act as a one-shot migration command ({@code carddemo.import.exit-after-import=true}).
 */
@Component
@Order(1)
public class DataImportRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataImportRunner.class);

    private final LegacyDataImporter importer;
    private final CardDemoProperties properties;
    private final BatchJobService batchJobs;
    private final ConfigurableApplicationContext context;
    private final TransactionTemplate transaction;

    public DataImportRunner(LegacyDataImporter importer, CardDemoProperties properties, BatchJobService batchJobs,
                            ConfigurableApplicationContext context, TransactionTemplate transaction) {
        this.importer = importer;
        this.properties = properties;
        this.batchJobs = batchJobs;
        this.context = context;
        this.transaction = transaction;
    }

    @Override
    public void run(ApplicationArguments args) {
        CardDemoProperties.Import cfg = properties.importConfig();
        if (cfg == null || !cfg.enabled()) {
            return;
        }
        if (!cfg.force() && !importer.isEmpty()) {
            log.info("Database already contains data, skipping legacy import");
        } else {
            importData(cfg);
        }
        if (cfg.exitAfterImport()) {
            System.exit(SpringApplication.exit(context, () -> 0));
        }
    }

    public Map<String, Integer> importData(CardDemoProperties.Import cfg) {
        String source = cfg.source() == null ? "ascii" : cfg.source().toLowerCase(Locale.ROOT);
        Path ascii = Path.of(cfg.asciiDir());
        Path usrsec = Path.of(cfg.usrsecFile());
        if (!Files.isDirectory(ascii)) {
            log.warn("Legacy data directory {} not found, skipping import", ascii.toAbsolutePath());
            return Map.of();
        }
        // Clear and reload in one transaction so a failed replacement keeps the previous data.
        Map<String, Integer> counts = transaction.execute(status -> {
            if (cfg.force()) {
                importer.clear();
            }
            return switch (source) {
                case "ebcdic" -> importer.importEbcdic(Path.of(cfg.exportFile()).getParent(), usrsec);
                case "export" -> importer.importExport(Path.of(cfg.exportFile()), ascii, usrsec);
                default -> importer.importAscii(ascii, usrsec);
            };
        });
        log.info("Legacy data imported from {}: {}", source, counts);
        if (cfg.postDailyTransactions() && !"export".equals(source)) {
            var execution = batchJobs.launch(BatchJobs.TRANSACTION_POSTING, Map.of());
            log.info("Initial CBTRN02C posting finished with {}", execution.exitCode());
        }
        return counts;
    }
}
