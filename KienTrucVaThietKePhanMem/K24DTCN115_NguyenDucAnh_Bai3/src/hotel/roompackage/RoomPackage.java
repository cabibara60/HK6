package hotel.roompackage;

import java.util.ArrayList;
import java.util.List;

public class RoomPackage implements Cloneable {
    private String name, roomType;
    private List<String> services;

    public RoomPackage(String name, String roomType, List<String> services) {
        this.name = name;
        this.roomType = roomType;
        this.services = new ArrayList<>(services);
    }

    public void addService(String service) {
        services.add(service);
    }

    public String summary() {
        return name + " | " + roomType + " | " + services;
    }

    @Override
    public RoomPackage clone() {
        return new RoomPackage(name, roomType, services);
    }
}
