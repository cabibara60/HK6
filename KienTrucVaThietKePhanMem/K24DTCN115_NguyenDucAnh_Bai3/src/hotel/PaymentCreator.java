package hotel;

public abstract class PaymentCreator {
    protected abstract Payment createPayment();
    public final String process(double amount) {
        return createPayment().pay(amount);
    }
}
