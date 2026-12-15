package com.carddemo.batch;

import com.carddemo.domain.Customer;
import com.carddemo.migration.LegacyRecordParser;
import com.carddemo.repository.CustomerRepository;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** CBCUS01C customer file processing: (re)loads CUSTDATA fixed-width records into the customer table. */
@Service
public class CustomerLoadService {

    private final CustomerRepository customers;

    public CustomerLoadService(CustomerRepository customers) {
        this.customers = customers;
    }

    /** Upserts every customer record of the given ASCII CUSTDATA file; returns the number of records read. */
    @Transactional
    public int load(Path file) {
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        int count = 0;
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            Customer parsed = LegacyRecordParser.customer(line);
            Customer target = customers.findById(parsed.getCustId()).orElse(parsed);
            if (target != parsed) {
                long version = target.getVersion();
                org.springframework.beans.BeanUtils.copyProperties(parsed, target, "version");
                target.setVersion(version);
            }
            customers.save(target);
            count++;
        }
        return count;
    }
}
