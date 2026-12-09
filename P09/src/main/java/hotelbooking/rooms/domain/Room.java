package hotelbooking.rooms.domain;

public record Room(String number, String type) {
    public Room {
        if (number == null || number.isBlank()) throw new IllegalArgumentException("Room number is required");
        if (type == null || type.isBlank()) throw new IllegalArgumentException("Room type is required");
    }
}
