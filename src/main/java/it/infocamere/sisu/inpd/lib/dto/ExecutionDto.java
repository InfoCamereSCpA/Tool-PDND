package it.infocamere.sisu.inpd.lib.dto;

import java.util.UUID;

public class ExecutionDto {

    private UUID eserviceId;
    private String clientId;
    private Integer dailyCallsPerConsumer;

    public UUID getEserviceId() {
        return eserviceId;
    }

    public void setEserviceId(UUID eserviceId) { this.eserviceId = eserviceId; }

    public Integer getDailyCallsPerConsumer() { return dailyCallsPerConsumer; }

    public void setDailyCallsPerConsumer(Integer dailyCallsPerConsumer) { this.dailyCallsPerConsumer = dailyCallsPerConsumer; }

    public String getClientId() { return clientId; }

    public void setClientId(String clientId) { this.clientId = clientId; }
    // --
}
