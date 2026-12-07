package com.formshq.dto.dashboard;

import com.formshq.domain.enums.CallStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Projeção escalar ultraleve de ligações para o Dashboard (omite metadata_json, transcrições, cliente e gestores).
 */
public record CallDashboardRow(
        UUID id,
        UUID analystId,
        String analystDepartment,
        CallStatus status,
        OffsetDateTime callDate,
        UUID evaluationId,
        String evaluationSectorSnapshot
) {
    public String resolvedSector() {
        if (evaluationSectorSnapshot != null && !evaluationSectorSnapshot.isBlank()) {
            return evaluationSectorSnapshot.trim();
        }
        if (analystDepartment != null && !analystDepartment.isBlank()) {
            return analystDepartment.trim();
        }
        return "Geral";
    }
}
