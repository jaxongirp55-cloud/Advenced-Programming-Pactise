package hotelbooking.reservations.domain;

public record Guest(String name, String email) {
    public Guest {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Guest name is required");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Guest email is required");
    }
}
