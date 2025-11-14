package it.infocamere.sisu.inpd.lib.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class AgreementDto {

    private UUID eserviceId;

    private UUID descriptorId;

    private String state;

    private UUID agreementId;

    private String clientId;

    private LocalDateTime lastModified;

    private Integer dailyCallsPerConsumer;

    private Integer dailyCallsTotal;


    public UUID getEserviceId() {
        return eserviceId;
    }

    public void setEserviceId(UUID eserviceId) {
        this.eserviceId = eserviceId;
    }

    public UUID getDescriptorId() {
        return descriptorId;
    }

    public void setDescriptorId(UUID descriptorId) {
        this.descriptorId = descriptorId;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public UUID getAgreementId() {
        return agreementId;
    }

    public void setAgreementId(UUID agreementId) {
        this.agreementId = agreementId;
    }

    public Integer getDailyCallsPerConsumer() {
        return dailyCallsPerConsumer;
    }

    public void setDailyCallsPerConsumer(Integer dailyCallsPerConsumer) {this.dailyCallsPerConsumer = dailyCallsPerConsumer;}

    public Integer getDailyCallsTotal() {
        return dailyCallsTotal;
    }

    public void setDailyCallsTotal(Integer dailyCallsTotal) {
        this.dailyCallsTotal = dailyCallsTotal;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public String getClientId() { return clientId; }

    public void setClientId(String clientId) { this.clientId = clientId; }
    // --
}
