package hotel.payment;
public final class CashPayment implements Payment {
    public String pay(double amount) { return "Cash payment accepted: " + String.format("%,.0f VND", amount); }
}
