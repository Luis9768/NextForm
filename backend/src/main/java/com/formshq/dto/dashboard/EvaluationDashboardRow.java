package com.formshq.dto.dashboard;

import com.formshq.domain.enums.CallStatus;
import com.formshq.domain.enums.EvaluationStatus;
import com.formshq.domain.enums.Role;
import com.formshq.dto.auth.UserSummaryDto;
import com.formshq.dto.call.CallRecordResponse;
import com.formshq.dto.evaluation.EvaluationResponse;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Projeção escalar ultraleve de avaliações para o Dashboard:
 * elimina a leitura de call_records.metadata_json (transcrições ~20KB), customers (18 colunas)
 * e os 32 evaluation_item_snapshots por avaliação.
 */
public record EvaluationDashboardRow(
        UUID id,
        UUID callRecordId,
        String externalCallId,
        String audioUrl,
        Integer durationSeconds,
        OffsetDateTime callDate,
        CallStatus callStatus,
        String callChannel,
        String callCampaign,
        String customerIdentifier,
        UUID analystId,
        String analystName,
        String analystEmail,
        String analystDepartment,
        boolean analystActive,
        UUID evaluatorId,
        String evaluatorName,
        String evaluatorEmail,
        Role evaluatorRole,
        String evaluatorDepartment,
        String analystSectorSnapshot,
        UUID formTemplateId,
        String formNameSnapshot,
        Integer formVersionSnapshot,
        BigDecimal passingScoreSnapshot,
        Integer obtainedPoints,
        Integer maxPossiblePoints,
        BigDecimal rawScorePercentage,
        BigDecimal finalScorePercentage,
        boolean fatalErrorTriggered,
        EvaluationStatus status,
        String generalFeedback,
        OffsetDateTime evaluatedAt
) {
    public String resolvedSector() {
        if (analystSectorSnapshot != null && !analystSectorSnapshot.isBlank()) {
            return analystSectorSnapshot.trim();
        }
        if (analystDepartment != null && !analystDepartment.isBlank()) {
            return analystDepartment.trim();
        }
        return "Geral";
    }

    public EvaluationResponse toSummaryResponse() {
        UserSummaryDto analystDto = new UserSummaryDto(
                analystId,
                analystName,
                analystEmail,
                Role.ROLE_ANALISTA,
                analystDepartment,
                null,
                null,
                List.of(),
                analystActive,
                false
        );

        UserSummaryDto evaluatorDto = new UserSummaryDto(
                evaluatorId,
                evaluatorName,
                evaluatorEmail,
                evaluatorRole != null ? evaluatorRole : Role.ROLE_GESTOR,
                evaluatorDepartment,
                null,
                null,
                List.of(),
                true,
                false
        );

        CallRecordResponse callDto = new CallRecordResponse(
                callRecordId,
                externalCallId,
                analystDto,
                null,
                customerIdentifier,
                callDate,
                durationSeconds,
                audioUrl,
                callStatus,
                callChannel,
                callCampaign,
                null,
                id,
                finalScorePercentage,
                status,
                fatalErrorTriggered,
                callDate
        );

        return new EvaluationResponse(
                id,
                callDto,
                evaluatorDto,
                analystDto,
                resolvedSector(),
                formTemplateId,
                formNameSnapshot,
                formVersionSnapshot,
                passingScoreSnapshot,
                obtainedPoints,
                maxPossiblePoints,
                rawScorePercentage,
                finalScorePercentage,
                fatalErrorTriggered,
                status,
                generalFeedback,
                List.of(),
                evaluatedAt
        );
    }
}
