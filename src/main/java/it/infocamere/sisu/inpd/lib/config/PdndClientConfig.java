package it.infocamere.sisu.inpd.lib.config;

import it.infocamere.pdnd.client.api.*;
import it.infocamere.pdnd.client.invoker.ApiClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PdndClientConfig {

    private final PdndProperties pdndProperties;

    public PdndClientConfig(PdndProperties pdndProperties) {
        this.pdndProperties = pdndProperties;
    }

    @Bean
    public ApiClient pdndApiClient() {
        ApiClient client = new ApiClient();
        client.setBasePath(pdndProperties.getApi().getBaseUrl());
        return client;
    }

    @Bean
    public EservicesApi eservicesApi(ApiClient pdndApiClient) {
        return new EservicesApi(pdndApiClient);
    }

    @Bean
    public TenantsApi tenantsApi(ApiClient pdndApiClient) {
        return new TenantsApi(pdndApiClient);
    }

    @Bean
    public AgreementsApi agreementsApi(ApiClient pdndApiClient) {
        return new AgreementsApi(pdndApiClient);
    }

    @Bean
    public PurposesApi purposesApi(ApiClient pdndApiClient) {
        return new PurposesApi(pdndApiClient);
    }

    @Bean
    public ClientsApi clientsApi(ApiClient pdndApiClient) {
        return new ClientsApi(pdndApiClient);
    }
}
