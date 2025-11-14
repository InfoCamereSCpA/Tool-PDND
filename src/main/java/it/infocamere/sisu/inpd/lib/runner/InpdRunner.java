package it.infocamere.sisu.inpd.lib.runner;

import it.infocamere.sisu.inpd.lib.config.PdndProperties;
import it.infocamere.sisu.inpd.lib.dto.AgreementDto;
import it.infocamere.sisu.inpd.lib.dto.ExecutionDto;
import it.infocamere.sisu.inpd.lib.dto.PurposeDto;
import it.infocamere.sisu.inpd.lib.service.FruitionService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
public class InpdRunner implements org.springframework.boot.CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(InpdRunner.class);

    private final FruitionService fruitionService;
    private final PdndProperties pdndProperties;
    private final ResourceLoader resourceLoader;

    public InpdRunner(FruitionService fruitionService, PdndProperties pdndProperties, ResourceLoader resourceLoader) {
        this.fruitionService = fruitionService;
        this.pdndProperties = pdndProperties;
        this.resourceLoader = resourceLoader;
    }

    @Override
    public void run(String... args) {
        logger.info("-- Batch started --");

        String filePath = pdndProperties.getCsvPath();
        logger.info("Loading CSV file from path: {}", filePath);

        CSVFormat csvFormat = CSVFormat.Builder.create()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreHeaderCase(true)
                .setTrim(true)
                .build();

        try {
            Resource resource = resourceLoader.getResource(filePath);
            try (Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8);
                 CSVParser csvParser = new CSVParser(reader, csvFormat)) {
                for (CSVRecord record : csvParser) {
                    processCsvRecords(record);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to read CSV file or execute batch", e);
        }

        logger.info("-- Batch completed --");
    }

    private void processCsvRecords(CSVRecord record) {
        try {
            ExecutionDto exec = new ExecutionDto();
            exec.setEserviceId(UUID.fromString(record.get("eserviceId")));
            exec.setClientId(record.get("clientId"));
            exec.setDailyCallsPerConsumer(Integer.parseInt(record.get("dailyCallsPerConsumer")));

            AgreementDto agreement = fruitionService.executeAgreementsStep(exec);
            PurposeDto purpose = fruitionService.executePurposeStep(agreement);
            fruitionService.executeBindPurposeStep(purpose);

            logger.info("Successfully processed [eserviceId: {}]", exec.getEserviceId());

        } catch (Exception e) {
            logger.error("Failed to process record [record: {}]", record, e);
        }
    }
}
