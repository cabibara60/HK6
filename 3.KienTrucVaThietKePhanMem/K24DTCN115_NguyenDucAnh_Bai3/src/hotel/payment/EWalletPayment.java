package hotel.payment;
public final class EWalletPayment implements Payment {
    public String pay(double amount) { return "E-wallet charged: " + String.format("%,.0f VND", amount); }
}
