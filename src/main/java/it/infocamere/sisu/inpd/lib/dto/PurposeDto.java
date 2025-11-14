package it.infocamere.sisu.inpd.lib.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public class PurposeDto {

    private UUID purposeId;

    private AgreementDto agreement;

    private String state;

    private LocalDateTime lastModified;

    private LocalDateTime createdAt;

    public UUID getPurposeId() { return purposeId; }

    public void setPurposeId(UUID purposeId) { this.purposeId = purposeId; }

    public AgreementDto getAgreement() { return agreement; }

    public void setAgreement(AgreementDto agreement) { this.agreement = agreement; }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    // --
}
