package hotel.payment;
public final class CreditCardPayment implements Payment {
    public String pay(double amount) { return "Credit card charged: " + String.format("%,.0f VND", amount); }
}
