package it.infocamere.sisu.inpd.lib.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;


@Configuration
@ConfigurationProperties(prefix = "pdnd")
public class PdndProperties {

    private Api api;
    private String reason;
    private String finality;
    private String csvPath;
    private String riskAnalysisPath;

    public String getFinality() {
        return finality;
    }

    public void setFinality(String finality) {
        this.finality = finality;
    }

    public String getRiskAnalysisPath() {
        return riskAnalysisPath;
    }

    public void setRiskAnalysisPath(String riskAnalysisPath) {
        this.riskAnalysisPath = riskAnalysisPath;
    }

    public String getCsvPath() {
        return csvPath;
    }

    public void setCsvPath(String csvPath) {
        this.csvPath = csvPath;
    }

    public static class Api {
        private String baseUrl;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    // Getters e setters
    public Api getApi() {
        return api;
    }

    public void setApi(Api api) {
        this.api = api;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
