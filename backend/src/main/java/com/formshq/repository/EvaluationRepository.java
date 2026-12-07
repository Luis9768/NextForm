package com.formshq.repository;

import com.formshq.domain.entity.Evaluation;
import com.formshq.dto.dashboard.EvaluationDashboardRow;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EvaluationRepository extends JpaRepository<Evaluation, UUID> {

    @EntityGraph(attributePaths = {
            "callRecord",
            "callRecord.customer",
            "evaluator",
            "evaluator.manager",
            "analyst",
            "analyst.manager",
            "formTemplate"
    })
    List<Evaluation> findAllByOrderByEvaluatedAtDesc();

    @EntityGraph(attributePaths = {
            "callRecord",
            "callRecord.customer",
            "evaluator",
            "evaluator.manager",
            "analyst",
            "analyst.manager",
            "formTemplate"
    })
    List<Evaluation> findByAnalystIdOrderByEvaluatedAtDesc(UUID analystId);

    @EntityGraph(attributePaths = {
            "callRecord",
            "callRecord.customer",
            "evaluator",
            "evaluator.manager",
            "analyst",
            "analyst.manager",
            "formTemplate"
    })
    @Query("SELECT e FROM Evaluation e ORDER BY e.evaluatedAt DESC")
    List<Evaluation> findAllSummaryByOrderByEvaluatedAtDesc();

    @EntityGraph(attributePaths = {
            "callRecord",
            "callRecord.customer",
            "evaluator",
            "evaluator.manager",
            "analyst",
            "analyst.manager",
            "formTemplate"
    })
    @Query("SELECT e FROM Evaluation e WHERE e.analyst.id = :analystId ORDER BY e.evaluatedAt DESC")
    List<Evaluation> findSummaryByAnalystIdOrderByEvaluatedAtDesc(@Param("analystId") UUID analystId);

    @EntityGraph(attributePaths = {
            "callRecord",
            "callRecord.customer",
            "evaluator",
            "evaluator.manager",
            "analyst",
            "analyst.manager",
            "formTemplate",
            "itemSnapshots"
    })
    Optional<Evaluation> findWithDetailsById(UUID id);

    @EntityGraph(attributePaths = {
            "callRecord",
            "callRecord.customer",
            "evaluator",
            "evaluator.manager",
            "analyst",
            "analyst.manager",
            "formTemplate",
            "itemSnapshots"
    })
    Optional<Evaluation> findByCallRecordId(UUID callRecordId);

    boolean existsByCallRecordId(UUID callRecordId);

    @Query("""
            SELECT COALESCE(s.categorySnapshot, 'Geral'),
                   MIN(s.labelSnapshot),
                   COUNT(s),
                   SUM(CASE WHEN s.checked = true THEN 1L ELSE 0L END)
            FROM EvaluationItemSnapshot s
            WHERE s.fatalErrorSnapshot = false
            GROUP BY COALESCE(s.categorySnapshot, 'Geral')
            """)
    List<Object[]> aggregateAllCriteriaPerformance();

    @Query("""
            SELECT COALESCE(s.categorySnapshot, 'Geral'),
                   MIN(s.labelSnapshot),
                   COUNT(s),
                   SUM(CASE WHEN s.checked = true THEN 1L ELSE 0L END)
            FROM EvaluationItemSnapshot s
            WHERE s.fatalErrorSnapshot = false
              AND s.evaluation.id IN :evaluationIds
            GROUP BY COALESCE(s.categorySnapshot, 'Geral')
            """)
    List<Object[]> aggregateCriteriaPerformanceByEvaluationIds(@Param("evaluationIds") java.util.Collection<UUID> evaluationIds);

    @Query("""
            SELECT new com.formshq.dto.dashboard.EvaluationDashboardRow(
                e.id,
                c.id,
                c.externalCallId,
                c.audioUrl,
                c.durationSeconds,
                c.callDate,
                c.status,
                c.channel,
                c.campaign,
                c.customerIdentifier,
                a.id,
                a.name,
                a.email,
                a.department,
                a.active,
                ev.id,
                ev.name,
                ev.email,
                ev.role,
                ev.department,
                e.analystSectorSnapshot,
                ft.id,
                e.formNameSnapshot,
                e.formVersionSnapshot,
                e.passingScoreSnapshot,
                e.obtainedPoints,
                e.maxPossiblePoints,
                e.rawScorePercentage,
                e.finalScorePercentage,
                e.fatalErrorTriggered,
                e.status,
                e.generalFeedback,
                e.evaluatedAt
            )
            FROM Evaluation e
            JOIN e.callRecord c
            JOIN e.analyst a
            JOIN e.evaluator ev
            LEFT JOIN e.formTemplate ft
            ORDER BY e.evaluatedAt DESC
            """)
    List<EvaluationDashboardRow> findAllDashboardRows();

    @Query("""
            SELECT new com.formshq.dto.dashboard.EvaluationDashboardRow(
                e.id,
                c.id,
                c.externalCallId,
                c.audioUrl,
                c.durationSeconds,
                c.callDate,
                c.status,
                c.channel,
                c.campaign,
                c.customerIdentifier,
                a.id,
                a.name,
                a.email,
                a.department,
                a.active,
                ev.id,
                ev.name,
                ev.email,
                ev.role,
                ev.department,
                e.analystSectorSnapshot,
                ft.id,
                e.formNameSnapshot,
                e.formVersionSnapshot,
                e.passingScoreSnapshot,
                e.obtainedPoints,
                e.maxPossiblePoints,
                e.rawScorePercentage,
                e.finalScorePercentage,
                e.fatalErrorTriggered,
                e.status,
                e.generalFeedback,
                e.evaluatedAt
            )
            FROM Evaluation e
            JOIN e.callRecord c
            JOIN e.analyst a
            JOIN e.evaluator ev
            LEFT JOIN e.formTemplate ft
            WHERE a.id = :analystId
            ORDER BY e.evaluatedAt DESC
            """)
    List<EvaluationDashboardRow> findDashboardRowsByAnalystId(@Param("analystId") UUID analystId);
}
