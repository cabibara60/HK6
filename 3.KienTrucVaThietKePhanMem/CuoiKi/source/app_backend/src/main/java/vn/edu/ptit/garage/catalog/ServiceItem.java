package vn.edu.ptit.garage.catalog;

import java.math.BigDecimal;

public record ServiceItem(long id,String name,String description,BigDecimal price,int durationMinutes,boolean active) {}
