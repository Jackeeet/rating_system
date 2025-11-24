package com.pg.leverx.RatingSystem.exceptions;

import java.util.UUID;

public class SellerNotApprovedException extends RuntimeException {
    public SellerNotApprovedException(UUID sellerId) {
        super("Seller with id " + sellerId + " is not approved");
    }

    public SellerNotApprovedException(String message) {
        super(message);
    }
}
