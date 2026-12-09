package hotelbooking.notifications.api;

import java.time.LocalDate;

/** Stable cross-module message contract; notification adapters do not depend on booking domain classes. */
public record NotificationMessage(String reservationId, String guestName, String email,
                                  String roomNumber, LocalDate checkIn, LocalDate checkOut) { }
