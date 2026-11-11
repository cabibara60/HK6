package hotel.payment;

public final class PaymentFactory {
    private PaymentFactory() {}
    public static PaymentCreator creatorFor(String method) {
        return switch (method.toLowerCase()) {
            case "cash" -> new CashPaymentCreator();
            case "credit_card" -> new CreditCardPaymentCreator();
            case "ewallet" -> new EWalletPaymentCreator();
            default -> throw new IllegalArgumentException("Unsupported payment method: " + method);
        };
    }
}
