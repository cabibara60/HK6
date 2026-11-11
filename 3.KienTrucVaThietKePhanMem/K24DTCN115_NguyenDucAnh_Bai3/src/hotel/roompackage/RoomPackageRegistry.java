package hotel.roompackage;

import java.util.List;
import java.util.Map;

public final class RoomPackageRegistry {
    private final Map<String, RoomPackage> prototypes = Map.of(
            "standard", new RoomPackage("Standard Package", "Standard Room", List.of()),
            "business", new RoomPackage("Business Package", "Deluxe Room", List.of("Breakfast", "Airport Pickup")),
            "family", new RoomPackage("Family Package", "Family Room", List.of("Breakfast", "Extra Bed"))
    );

    public RoomPackage create(String name) {
        RoomPackage prototype = prototypes.get(name.toLowerCase());
        if (prototype == null) throw new IllegalArgumentException("Unknown package: " + name);
        return prototype.clone();
    }

    public RoomPackage prototype(String name) {
        return prototypes.get(name.toLowerCase());
    }
}
