package com.careflow.mobile.booking;

/** Thrown when a booking rule is broken, with a message the user can read. */
public class BookingException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BookingException(String message) {
        super(message);
    }
}
