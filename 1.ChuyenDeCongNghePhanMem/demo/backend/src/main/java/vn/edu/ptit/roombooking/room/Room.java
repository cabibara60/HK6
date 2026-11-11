package vn.edu.ptit.roombooking.room;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    private UUID id;
    private String code;
    private int capacity;
    private boolean active;

    protected Room() {}
    public UUID getId() { return id; }
    public String getCode() { return code; }
    public int getCapacity() { return capacity; }
    public boolean isActive() { return active; }
}
