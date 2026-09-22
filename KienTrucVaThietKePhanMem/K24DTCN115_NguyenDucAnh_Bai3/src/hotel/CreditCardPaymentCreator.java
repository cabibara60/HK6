package hotel;
public final class CreditCardPaymentCreator extends PaymentCreator {
    protected Payment createPayment() { return new CreditCardPayment(); }
}
