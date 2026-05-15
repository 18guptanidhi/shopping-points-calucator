package com.shopping.points.exception;

public class InvalidMonthException extends RuntimeException {

    public InvalidMonthException(int months) {
        super("Invalid month provided : " + months + ". Should be between 1 to 12");
    }
}