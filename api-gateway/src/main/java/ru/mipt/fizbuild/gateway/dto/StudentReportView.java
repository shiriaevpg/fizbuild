package ru.mipt.fizbuild.gateway.dto;

import java.time.Instant;

/**
 * Одна строка сводки по заданию для преподавателя: "у кого зелёный билд, у кого красный".
 * Склеивается Gateway из двух источников:
 *  - studentName / filename - от Store (submission);
 *  - status / success / details / analyzedAt - от Analyze (build report), если он уже создан.
 */
public record StudentReportView(
        String submissionId,
        String studentName,
        String filename,
        String status,
        boolean success,
        String details,
        Instant analyzedAt
) {}
