package hotel;
public final class EWalletPaymentCreator extends PaymentCreator {
    protected Payment createPayment() { return new EWalletPayment(); }
}
