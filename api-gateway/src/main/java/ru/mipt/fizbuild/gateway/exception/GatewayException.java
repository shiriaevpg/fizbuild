package ru.mipt.fizbuild.gateway.exception;

import org.springframework.http.HttpStatus;

/**
 * Исключение, которое Gateway осознанно бросает клиенту, когда один из бизнес-сервисов
 * недоступен или вернул ошибку - чтобы клиент получил понятный ответ, а не "повисший" запрос.
 */
public class GatewayException extends RuntimeException {

    private final HttpStatus status;
    private final String service;

    public GatewayException(HttpStatus status, String service, String message) {
        super(message);
        this.status = status;
        this.service = service;
    }

    public HttpStatus getStatus() { return status; }
    public String getService() { return service; }
}
