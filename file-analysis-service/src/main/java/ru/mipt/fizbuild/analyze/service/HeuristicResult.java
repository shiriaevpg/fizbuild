package ru.mipt.fizbuild.analyze.service;

import ru.mipt.fizbuild.analyze.model.BuildStatus;

public record HeuristicResult(BuildStatus status, String details) {

    public static HeuristicResult success(String details) {
        return new HeuristicResult(BuildStatus.SUCCESS, details);
    }

    public static HeuristicResult failed(String details) {
        return new HeuristicResult(BuildStatus.FAILED, details);
    }
}
