package hotel.payment;
public final class CreditCardPaymentCreator extends PaymentCreator {
    protected Payment createPayment() { return new CreditCardPayment(); }
}
