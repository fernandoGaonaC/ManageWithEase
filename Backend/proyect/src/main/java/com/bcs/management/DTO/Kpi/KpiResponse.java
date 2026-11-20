package com.bcs.management.DTO.Kpi;

public record KpiResponse(
    String id,
    String label,
    String value,
    String subtitle,
    String icon,
    String tone,
    Integer progress,
    String badge,
    String badgeTone,
    String footerLabel,
    String footerValue,
    String link
) {

}
