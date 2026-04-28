package com.crio.rentalvdoauth.learnjwtauth.exception;

public class RentalLimitExceededException extends RuntimeException {
    public RentalLimitExceededException(String message) {
        super(message);
    }
}
