package ru.mipt.fizbuild.analyze.exception;

public class UpstreamServiceException extends RuntimeException {

    private final String serviceName;

    public UpstreamServiceException(String serviceName, Throwable cause) {
        super("Сервис " + serviceName + " недоступен: " + cause.getMessage(), cause);
        this.serviceName = serviceName;
    }

    public String getServiceName() {
        return serviceName;
    }
}
