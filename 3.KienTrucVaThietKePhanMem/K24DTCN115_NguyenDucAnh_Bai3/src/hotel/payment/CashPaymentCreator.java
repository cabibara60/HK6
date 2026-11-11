package hotel.payment;
public final class CashPaymentCreator extends PaymentCreator {
    protected Payment createPayment() { return new CashPayment(); }
}
