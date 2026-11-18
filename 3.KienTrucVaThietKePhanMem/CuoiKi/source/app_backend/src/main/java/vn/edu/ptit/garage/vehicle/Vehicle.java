package vn.edu.ptit.garage.vehicle;

public record Vehicle(long id,long customerId,String plate,String brand,String model,Integer manufactureYear,boolean active) {}
