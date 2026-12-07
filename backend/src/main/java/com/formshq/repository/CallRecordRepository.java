package com.formshq.repository;

import com.formshq.domain.entity.CallRecord;
import com.formshq.domain.enums.CallStatus;
import com.formshq.dto.dashboard.CallDashboardRow;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CallRecordRepository extends JpaRepository<CallRecord, UUID> {

    boolean existsByExternalCallId(String externalCallId);

    Optional<CallRecord> findByExternalCallId(String externalCallId);

    @EntityGraph(attributePaths = {"analyst", "analyst.manager", "customer", "evaluation"})
    List<CallRecord> findAllByOrderByCallDateDesc();

    @EntityGraph(attributePaths = {"analyst", "analyst.manager", "customer", "evaluation"})
    List<CallRecord> findByStatusOrderByCallDateDesc(CallStatus status);

    @EntityGraph(attributePaths = {"analyst", "analyst.manager", "customer", "evaluation"})
    List<CallRecord> findByAnalystIdOrderByCallDateDesc(UUID analystId);

    @EntityGraph(attributePaths = {"analyst", "analyst.manager", "customer", "evaluation"})
    List<CallRecord> findByAnalystIdAndStatusOrderByCallDateDesc(UUID analystId, CallStatus status);

    @EntityGraph(attributePaths = {"analyst", "analyst.manager", "customer", "evaluation"})
    List<CallRecord> findByCustomerIdOrderByCallDateDesc(UUID customerId);

    @EntityGraph(attributePaths = {"analyst", "analyst.manager", "customer", "evaluation"})
    List<CallRecord> findByCustomerIdentifierContainingOrderByCallDateDesc(String phoneFragment);

    @EntityGraph(attributePaths = {"analyst", "analyst.manager", "customer", "evaluation"})
    Optional<CallRecord> findWithDetailsById(UUID id);

    long countByStatus(CallStatus status);

    long countByAnalystIdAndStatus(UUID analystId, CallStatus status);

    @Query("""
            SELECT new com.formshq.dto.dashboard.CallDashboardRow(
                c.id,
                a.id,
                a.department,
                c.status,
                c.callDate,
                e.id,
                e.analystSectorSnapshot
            )
            FROM CallRecord c
            LEFT JOIN c.analyst a
            LEFT JOIN c.evaluation e
            ORDER BY c.callDate DESC
            """)
    List<CallDashboardRow> findAllDashboardRows();

    @Query("""
            SELECT new com.formshq.dto.dashboard.CallDashboardRow(
                c.id,
                a.id,
                a.department,
                c.status,
                c.callDate,
                e.id,
                e.analystSectorSnapshot
            )
            FROM CallRecord c
            LEFT JOIN c.analyst a
            LEFT JOIN c.evaluation e
            WHERE a.id = :analystId
            ORDER BY c.callDate DESC
            """)
    List<CallDashboardRow> findDashboardRowsByAnalystId(@Param("analystId") UUID analystId);
}
