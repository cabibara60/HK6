package hotel.config;

import java.time.LocalTime;

public final class HotelSystemConfig {
    private static final HotelSystemConfig INSTANCE = new HotelSystemConfig();
    private String systemName = "Hotel Booking System";
    private double vatRate = 0.10;
    private double serviceFeeRate = 0.05;
    private LocalTime defaultCheckIn = LocalTime.of(14, 0);
    private LocalTime defaultCheckOut = LocalTime.of(12, 0);

    private HotelSystemConfig() {}
    public static HotelSystemConfig getInstance() { return INSTANCE; }
    public String getSystemName() { return systemName; }
    public double getVatRate() { return vatRate; }
    public double getServiceFeeRate() { return serviceFeeRate; }
    public LocalTime getDefaultCheckIn() { return defaultCheckIn; }
    public LocalTime getDefaultCheckOut() { return defaultCheckOut; }
}
