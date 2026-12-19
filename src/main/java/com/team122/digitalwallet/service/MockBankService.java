package com.team122.digitalwallet.service;
public class MockBankService {
    public static final long MAX_AMOUNT_MINOR_UNITS = 5_000_000L;
    public static class Result {
        private final boolean success;
        private final String message;
        public Result(boolean success, String message) {
            this.success = success;
            this.message = message;
        }
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
    }
    public Result processTopUp(String paymentToken, long amountMinorUnits) {
        return process("Top-up", paymentToken, amountMinorUnits);
    }
    public Result processWithdrawal(String paymentToken, long amountMinorUnits) {
        return process("Withdrawal", paymentToken, amountMinorUnits);
    }
    private Result process(String operation, String paymentToken,
                           long amountMinorUnits) {
        if (paymentToken == null || paymentToken.isBlank()) {
            return new Result(false, "Mock bank declined: missing payment token.");
        }
        if (amountMinorUnits <= 0) {
            return new Result(false, "Mock bank declined: invalid amount.");
        }
        if (amountMinorUnits > MAX_AMOUNT_MINOR_UNITS) {
            return new Result(false,
                    "Mock bank declined: amount exceeds the simulated limit.");
        }
        return new Result(true, "Mock bank approved the " + operation.toLowerCase()
                + " (simulation only).");
    }
}