package it.infocamere.sisu.inpd.lib.service;

import it.infocamere.sisu.inpd.lib.dto.AgreementDto;
import it.infocamere.sisu.inpd.lib.dto.ExecutionDto;
import it.infocamere.sisu.inpd.lib.dto.PurposeDto;

public interface FruitionService {

    AgreementDto executeAgreementsStep(ExecutionDto executionDto) throws Exception;
    PurposeDto executePurposeStep(AgreementDto agreementDto) throws Exception;
    void executeBindPurposeStep(PurposeDto purposeDto) throws Exception;

}
