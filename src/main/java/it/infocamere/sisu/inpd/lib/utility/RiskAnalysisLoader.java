package it.infocamere.sisu.inpd.lib.utility;

import com.fasterxml.jackson.databind.ObjectMapper;
import it.infocamere.sisu.inpd.lib.config.PdndProperties;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import it.infocamere.pdnd.client.model.RiskAnalysisFormSeed;
import java.io.IOException;

@Component
public class RiskAnalysisLoader {

    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;
    private final PdndProperties pdndProperties;

    public RiskAnalysisLoader(ResourceLoader resourceLoader, ObjectMapper objectMapper, PdndProperties pdndProperties) {
        this.resourceLoader = resourceLoader;
        this.objectMapper = objectMapper;
        this.pdndProperties = pdndProperties;
    }

    public RiskAnalysisFormSeed getResource() throws IOException {

        return objectMapper.readValue(
            resourceLoader.getResource(pdndProperties.getRiskAnalysisPath()).getInputStream(),
            RiskAnalysisFormSeed.class
        );
        // --
    }
    // --
}
