package com.bikeshare.reservation.service;

/**
 * Excepción de negocio del Reservation Service.
 * Se lanza cuando una regla de negocio no se cumple.
 */
public class ServiceException extends Exception {

    private final int httpStatus;

    public ServiceException(String message, int httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
