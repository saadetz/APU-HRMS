package com.apu.hrms.service;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Booking;
import com.apu.hrms.entity.Room;
import com.apu.hrms.facade.BookingFacade;
import com.apu.hrms.facade.RoomFacade;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;

/**
 * Business tier: room reservations, check-in and check-out. Encapsulates the
 * two key business rules of the brief:
 *   1. bookings may only be made for check-in dates within the next 5 days;
 *   2. a room cannot be double-booked for overlapping date ranges.
 */
@Stateless
public class BookingService {

    public static final int BOOKING_WINDOW_DAYS = 5;

    @EJB
    private BookingFacade bookingFacade;

    @EJB
    private RoomFacade roomFacade;

    /** Rooms free for the whole [checkIn, checkOut) range. */
    public List<Room> findAvailableRooms(Date checkIn, Date checkOut) {
        List<Room> available = new ArrayList<>();
        for (Room room : roomFacade.findAllOrdered()) {
            if (bookingFacade.findOverlapping(room, checkIn, checkOut).isEmpty()) {
                available.add(room);
            }
        }
        return available;
    }

    /**
     * Create a booking on behalf of a customer.
     *
     * @throws IllegalArgumentException when a business rule is violated
     */
    public Booking book(AppUser customer, Room room, Date checkIn, Date checkOut,
                        AppUser bookedBy) {
        Date today = stripTime(new Date());
        Date checkInDay = stripTime(checkIn);
        if (checkInDay.before(today)) {
            throw new IllegalArgumentException("Check-in date cannot be in the past.");
        }
        Calendar limit = Calendar.getInstance();
        limit.setTime(today);
        limit.add(Calendar.DAY_OF_MONTH, BOOKING_WINDOW_DAYS);
        if (checkInDay.after(limit.getTime())) {
            throw new IllegalArgumentException(
                    "Bookings can only be made for the next " + BOOKING_WINDOW_DAYS + " days.");
        }
        if (!stripTime(checkOut).after(checkInDay)) {
            throw new IllegalArgumentException("Check-out must be after check-in.");
        }
        if (!bookingFacade.findOverlapping(room, checkInDay, stripTime(checkOut)).isEmpty()) {
            throw new IllegalArgumentException(
                    "Room " + room.getRoomNumber() + " is already booked for the selected dates.");
        }

        Booking booking = new Booking();
        booking.setCustomer(customer);
        booking.setRoom(room);
        booking.setBookedBy(bookedBy);
        booking.setCheckInDate(checkInDay);
        booking.setCheckOutDate(stripTime(checkOut));
        booking.setStatus(Booking.BookingStatus.BOOKED);
        booking.setTotalAmount(room.getPricePerNight()
                .multiply(BigDecimal.valueOf(booking.getNights())));
        bookingFacade.create(booking);
        return booking;
    }

    /** Check the customer in: booking becomes CHECKED_IN, room becomes OCCUPIED. */
    public void checkIn(Booking booking) {
        Booking fresh = bookingFacade.find(booking.getId());
        if (fresh.getStatus() != Booking.BookingStatus.BOOKED) {
            throw new IllegalArgumentException("Only a BOOKED reservation can be checked in.");
        }
        fresh.setStatus(Booking.BookingStatus.CHECKED_IN);
        fresh.setActualCheckIn(new Date());
        bookingFacade.edit(fresh);

        Room room = fresh.getRoom();
        room.setStatus(Room.RoomStatus.OCCUPIED);
        roomFacade.edit(room);
    }

    /** Check the customer out: booking is COMPLETED, room goes to CLEANING. */
    public void checkOut(Booking booking) {
        Booking fresh = bookingFacade.find(booking.getId());
        if (fresh.getStatus() != Booking.BookingStatus.CHECKED_IN) {
            throw new IllegalArgumentException("Only a CHECKED_IN booking can be checked out.");
        }
        fresh.setStatus(Booking.BookingStatus.COMPLETED);
        fresh.setActualCheckOut(new Date());
        bookingFacade.edit(fresh);

        Room room = fresh.getRoom();
        room.setStatus(Room.RoomStatus.CLEANING);
        roomFacade.edit(room);
    }

    public void cancel(Booking booking) {
        Booking fresh = bookingFacade.find(booking.getId());
        if (fresh.getStatus() != Booking.BookingStatus.BOOKED) {
            throw new IllegalArgumentException("Only a BOOKED reservation can be cancelled.");
        }
        fresh.setStatus(Booking.BookingStatus.CANCELLED);
        bookingFacade.edit(fresh);
    }

    public List<Booking> findAll() {
        return bookingFacade.findAllOrdered();
    }

    public List<Booking> findByCustomer(AppUser customer) {
        return bookingFacade.findByCustomer(customer);
    }

    public List<Booking> findByStatus(Booking.BookingStatus status) {
        return bookingFacade.findByStatus(status);
    }

    private static Date stripTime(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}
