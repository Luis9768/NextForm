package com.formshq.dto.dashboard;

import com.formshq.security.UserPrincipal;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Value Object profundo responsável por normalizar, validar e serializar em chave de cache
 * todos os filtros analíticos do Dashboard (múltiplos setores combinados, analista e intervalo de datas).
 */
public final class DashboardFilter {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("America/Sao_Paulo");

    private final Set<String> normalizedSectors;
    private final UUID analystId;
    private final LocalDate startDate;
    private final LocalDate endDate;

    private DashboardFilter(
            Set<String> normalizedSectors,
            UUID analystId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        this.normalizedSectors = Collections.unmodifiableSet(new LinkedHashSet<>(normalizedSectors));
        this.analystId = analystId;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public static DashboardFilter empty() {
        return new DashboardFilter(Set.of(), null, null, null);
    }

    public static DashboardFilter of(
            String sectorParam,
            List<String> sectorsParam,
            UUID analystId,
            LocalDate startDate,
            LocalDate endDate
    ) {
        SortedSet<String> parsedSectors = new TreeSet<>();
        collectSectors(parsedSectors, sectorParam);
        if (sectorsParam != null) {
            for (String entry : sectorsParam) {
                collectSectors(parsedSectors, entry);
            }
        }

        LocalDate resolvedStart = startDate;
        LocalDate resolvedEnd = endDate;
        if (resolvedStart != null && resolvedEnd != null && resolvedStart.isAfter(resolvedEnd)) {
            LocalDate tmp = resolvedStart;
            resolvedStart = resolvedEnd;
            resolvedEnd = tmp;
        }

        return new DashboardFilter(parsedSectors, analystId, resolvedStart, resolvedEnd);
    }

    private static void collectSectors(Set<String> target, String raw) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        for (String token : raw.split(",")) {
            String clean = token.trim().toLowerCase(Locale.ROOT);
            if (!clean.isEmpty() && !"all".equals(clean) && !"todos".equals(clean)) {
                target.add(clean);
            }
        }
    }

    public Set<String> normalizedSectors() {
        return normalizedSectors;
    }

    public UUID analystId() {
        return analystId;
    }

    public LocalDate startDate() {
        return startDate;
    }

    public LocalDate endDate() {
        return endDate;
    }

    public boolean hasSectorFilter() {
        return !normalizedSectors.isEmpty();
    }

    public boolean hasDateFilter() {
        return startDate != null || endDate != null;
    }

    public boolean isUnfiltered() {
        return !hasSectorFilter() && analystId == null && !hasDateFilter();
    }

    public boolean matchesSector(String candidateSector) {
        if (!hasSectorFilter()) {
            return true;
        }
        if (candidateSector == null || candidateSector.isBlank()) {
            return false;
        }
        return normalizedSectors.contains(candidateSector.trim().toLowerCase(Locale.ROOT));
    }

    public boolean matchesDate(OffsetDateTime timestamp) {
        if (!hasDateFilter()) {
            return true;
        }
        if (timestamp == null) {
            return false;
        }
        LocalDate localDate = timestamp.atZoneSameInstant(BUSINESS_ZONE).toLocalDate();
        if (startDate != null && localDate.isBefore(startDate)) {
            return false;
        }
        if (endDate != null && localDate.isAfter(endDate)) {
            return false;
        }
        return true;
    }

    public String cacheKey(UUID userId) {
        return buildCacheKey("USER:" + userId);
    }

    /**
     * Chave determinística compartilhada por escopo de visibilidade:
     * todos os Admins compartilham a mesma entrada de cache; Gestores com os mesmos setores autorizados
     * compartilham a mesma entrada; Analistas permanecem isolados pelo próprio UUID.
     */
    public String cacheKey(UserPrincipal caller) {
        if (caller == null) {
            return buildCacheKey("ANON");
        }
        if (caller.isAdmin()) {
            return buildCacheKey("ADMIN");
        }
        if (caller.isGestor()) {
            String rawAllowed = caller.getAllowedSectors();
            String scopePart = (rawAllowed == null || rawAllowed.isBlank())
                    ? "ALL"
                    : Arrays.stream(rawAllowed.split(","))
                            .map(s -> s.trim().toLowerCase(Locale.ROOT))
                            .filter(s -> !s.isEmpty())
                            .sorted()
                            .distinct()
                            .collect(Collectors.joining("|"));
            return buildCacheKey("GESTOR:" + scopePart);
        }
        return buildCacheKey("ANALISTA:" + caller.getId());
    }

    private String buildCacheKey(String callerScope) {
        String sectorsKey = normalizedSectors.isEmpty()
                ? "ALL"
                : normalizedSectors.stream().collect(Collectors.joining("|"));
        return callerScope
                + ":" + sectorsKey
                + ":" + (analystId != null ? analystId : "ALL")
                + ":" + (startDate != null ? startDate : "")
                + ":" + (endDate != null ? endDate : "");
    }
}
