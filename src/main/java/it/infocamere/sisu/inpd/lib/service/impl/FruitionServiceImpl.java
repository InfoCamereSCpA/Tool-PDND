package it.infocamere.sisu.inpd.lib.service.impl;

import it.infocamere.pdnd.client.api.AgreementsApi;
import it.infocamere.pdnd.client.api.ClientsApi;
import it.infocamere.pdnd.client.api.EservicesApi;
import it.infocamere.pdnd.client.api.PurposesApi;
import it.infocamere.pdnd.client.model.*;

import it.infocamere.sisu.inpd.lib.config.PdndProperties;
import it.infocamere.sisu.inpd.lib.dto.AgreementDto;
import it.infocamere.sisu.inpd.lib.dto.ExecutionDto;
import it.infocamere.sisu.inpd.lib.dto.PurposeDto;
import it.infocamere.sisu.inpd.lib.service.FruitionService;
import it.infocamere.sisu.inpd.lib.utility.RiskAnalysisLoader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


@Service
public class FruitionServiceImpl implements FruitionService {

    private static final Logger logger = LoggerFactory.getLogger(FruitionServiceImpl.class);

    private final AgreementsApi agreementsApi;
    private final EservicesApi eservicesApi;
    private final PurposesApi purposesApi;
    private final ClientsApi clientsApi;
    private final PdndProperties pdndProperties;

    private final RiskAnalysisLoader riskAnalysisLoader;

    // --
    public FruitionServiceImpl(
            AgreementsApi agreementsApi,
            EservicesApi eservicesApi,
            PurposesApi purposesApi,
            ClientsApi clientsApi,
            PdndProperties pdndProperties,
            RiskAnalysisLoader riskAnalysisLoader
    ) {
        this.agreementsApi = agreementsApi;
        this.eservicesApi = eservicesApi;
        this.purposesApi = purposesApi;
        this.clientsApi = clientsApi;
        this.pdndProperties = pdndProperties;
        this.riskAnalysisLoader = riskAnalysisLoader;
    }

    public AgreementDto executeAgreementsStep(ExecutionDto executionDto) throws Exception {

        UUID eserviceId = executionDto.getEserviceId();

        logger.info("Invoked executeAgreementsStep. Parameters: [eserviceId: {}]", eserviceId);

        List<EServiceDescriptor> eServiceDescriptorsResult;
        try {
            eServiceDescriptorsResult = eservicesApi.getEServiceDescriptors(eserviceId, 0, 1, EServiceDescriptorState.PUBLISHED).getResults();
        } catch (Exception e) {
            logger.error("Failed to fetch EServiceDescriptors for [eserviceId: {}]", eserviceId, e);
            throw new Exception("Failed to fetch EServiceDescriptors for eserviceId " + eserviceId, e);
        }

        if (eServiceDescriptorsResult.isEmpty()) {
            logger.error("EServiceDescriptor returned an empty result list for [eserviceId: {}]", eserviceId);
            throw new Exception("EServiceDescriptor returned an empty result list for eserviceId " + eserviceId);
        }

        EServiceDescriptor chosen = eServiceDescriptorsResult.get(0);

        AgreementSeed agSeed = new AgreementSeed();
        agSeed.setEserviceId(eserviceId);
        agSeed.setDescriptorId(chosen.getId());

        Agreement agreement;
        try {
            agreement = agreementsApi.createAgreement(agSeed);
        } catch (Exception e) {
            logger.error("Failed to create agreement via API for [eserviceId: {}]", eserviceId, e);
            throw new Exception("Failed to create agreement via API for eserviceId " + eserviceId, e);
        }

        AgreementDto agreementDto = new AgreementDto();
        agreementDto.setEserviceId(eserviceId);
        agreementDto.setDescriptorId(chosen.getId());
        agreementDto.setAgreementId(agreement.getId());
        agreementDto.setState(agreement.getState().getValue());
        agreementDto.setDailyCallsTotal(chosen.getDailyCallsTotal());
        agreementDto.setDailyCallsPerConsumer(executionDto.getDailyCallsPerConsumer());
        agreementDto.setLastModified(LocalDateTime.now());

        agreementDto.setClientId(executionDto.getClientId());

        AgreementSubmission submission = new AgreementSubmission();
        Agreement agreementResponse;

        try {
            agreementResponse = agreementsApi.submitAgreement(agreement.getId(), submission);
        } catch (Exception e) {
            logger.error("Failed to submit agreement via API for [agreementId: {}, eserviceId: {}]", agreement.getId(), eserviceId, e);
            throw new Exception("Failed to submit agreement via API for agreementId " + agreement.getId() + " - eserviceId " + eserviceId, e);
        }

        agreementDto.setState(agreementResponse.getState().getValue());
        agreementDto.setLastModified(LocalDateTime.now());

        return agreementDto;
    }

    public PurposeDto executePurposeStep(AgreementDto agreementDto) throws Exception {
        UUID eserviceId = agreementDto.getEserviceId();
        logger.info("Invoked executePurposeStep. Parameters: [eserviceId: {}]", eserviceId);

        RiskAnalysisFormSeed seed = riskAnalysisLoader.getResource();

        PurposeSeed purposeSeed = new PurposeSeed();
        purposeSeed.setEserviceId(eserviceId);
        purposeSeed.setRiskAnalysisForm(seed);

        EService eServiceResponse;
        try {
            eServiceResponse = eservicesApi.getEService(eserviceId);
        } catch (Exception e) {
            logger.error("Failed to fetch eService info for [eserviceId: {}]", eserviceId, e);
            throw new Exception("Failed to fetch eService info for eserviceId " + eserviceId, e);
        }

        String baseName = eServiceResponse.getName();
        String finality = pdndProperties.getFinality();
        purposeSeed.setTitle(String.format("%s - %s", baseName, finality));
        purposeSeed.setDescription(String.format("%s - %s", baseName, finality));
        // --

        purposeSeed.setIsFreeOfCharge(true);
        purposeSeed.setFreeOfChargeReason(pdndProperties.getReason());

        Integer dailyCallsPerConsumer = agreementDto.getDailyCallsPerConsumer();
        purposeSeed.setDailyCalls(dailyCallsPerConsumer);

        Purpose purpose;

        try {
            purpose = purposesApi.createPurpose(purposeSeed);
        } catch (Exception e) {
            logger.error("Failed to create purpose for [eserviceId: {}]", eserviceId, e);
            throw new Exception("Failed to create purpose for eserviceId " + eserviceId, e);
        }

        PurposeDto purposeDto = new PurposeDto();
        purposeDto.setAgreement(agreementDto);
        purposeDto.setPurposeId(purpose.getId());
        purposeDto.setLastModified(LocalDateTime.now());
        purposeDto.setCreatedAt(LocalDateTime.now());

        if (purpose.getCurrentVersion() != null)
            purposeDto.setState(purpose.getCurrentVersion().getState().getValue());

        Purpose activatedPurpose;
        try {
            activatedPurpose = purposesApi.activateDraftPurpose(purpose.getId());
        } catch (Exception e) {
            logger.error("Failed to activate draft purpose for [purposeId: {}, eserviceId: {}]", purpose.getId(), eserviceId, e);
            throw new Exception("Failed to activate draft purpose for purposeId " + purpose.getId() + " - eserviceId " + eserviceId, e);
        }

        if (activatedPurpose.getCurrentVersion() != null) {
            purposeDto.setState(activatedPurpose.getCurrentVersion().getState().getValue());
            purposeDto.setLastModified(LocalDateTime.now());
        }

        return purposeDto;
    }

    public void executeBindPurposeStep(PurposeDto purposeDto) throws Exception {
        logger.info("Starting bind purpose step for purposeId={}", purposeDto.getPurposeId());
        UUID purposeId = purposeDto.getPurposeId();

        AgreementDto agreementDto = purposeDto.getAgreement();

        if (agreementDto == null) {
            logger.error("No AgreementEntity associated with purposeId={}", purposeId);
            throw new IllegalStateException("AgreementEntity is null for purposeId: " + purposeId);
        }

        String clientId = agreementDto.getClientId();
        ClientAddPurpose clientAddPurpose = new ClientAddPurpose();
        clientAddPurpose.setPurposeId(purposeId);

        try {
            logger.info("Calling clientsApi.addClientPurpose with clientId={} and purposeId={}", clientId, purposeId);
            clientsApi.addClientPurpose(UUID.fromString(clientId), clientAddPurpose);
            logger.info("Successfully added purposeId={} to clientId={}", purposeId, clientId);
        } catch (Exception e) {
            logger.error("Failed to call addClientPurpose for [clientId: {}, purposeId: {}]", clientId, purposeId, e);
            throw new Exception("Failed to call addClientPurpose for clientId " + clientId + " and purposeId " + purposeId, e);
        }
        // --
    }
    // --
}
