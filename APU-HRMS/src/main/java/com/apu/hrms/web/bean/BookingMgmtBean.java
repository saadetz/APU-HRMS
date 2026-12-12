package com.apu.hrms.web.bean;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Booking;
import com.apu.hrms.entity.Role;
import com.apu.hrms.entity.Room;
import com.apu.hrms.service.BookingService;
import com.apu.hrms.service.UserService;
import java.io.Serializable;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

/**
 * Counter staff interface: assist customers with bookings (next 5 days
 * only), check-in and check-out.
 */
@Named("bookingMgmtBean")
@ViewScoped
public class BookingMgmtBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private BookingService bookingService;

    @EJB
    private UserService userService;

    @Inject
    private SessionUserBean sessionUser;

    private List<Booking> bookings;
    private List<AppUser> customers;

    // new booking form
    private Long customerId;
    private Date checkIn;
    private Date checkOut;
    private List<Room> availableRooms;
    private Long roomId;

    @PostConstruct
    public void init() {
        bookings = bookingService.findAll();
        customers = userService.findByRole(Role.CUSTOMER);
    }

    /** Step 1: find rooms free for the selected date range. */
    public void findRooms() {
        if (checkIn == null || checkOut == null) {
            message(FacesMessage.SEVERITY_ERROR, "Please select both dates.");
            return;
        }
        availableRooms = bookingService.findAvailableRooms(checkIn, checkOut);
        if (availableRooms.isEmpty()) {
            message(FacesMessage.SEVERITY_WARN,
                    "No rooms are available for the selected dates.");
        }
    }

    /** Step 2: confirm the booking. */
    public void book() {
        try {
            AppUser customer = userService.find(customerId);
            Room room = null;
            if (availableRooms != null) {
                for (Room r : availableRooms) {
                    if (r.getId().equals(roomId)) {
                        room = r;
                    }
                }
            }
            if (customer == null || room == null) {
                message(FacesMessage.SEVERITY_ERROR,
                        "Please select a customer and an available room.");
                return;
            }
            Booking b = bookingService.book(customer, room, checkIn, checkOut,
                    sessionUser.getCurrentUser());
            message(FacesMessage.SEVERITY_INFO, "Booking #" + b.getId()
                    + " confirmed for " + customer.getFullName()
                    + " (Room " + room.getRoomNumber() + ", RM "
                    + b.getTotalAmount() + ").");
            reset();
        } catch (IllegalArgumentException e) {
            message(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    public void checkIn(Booking booking) {
        try {
            bookingService.checkIn(booking);
            message(FacesMessage.SEVERITY_INFO, "Booking #" + booking.getId()
                    + " checked in. Room " + booking.getRoom().getRoomNumber()
                    + " is now occupied.");
            bookings = bookingService.findAll();
        } catch (IllegalArgumentException e) {
            message(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    public void checkOut(Booking booking) {
        try {
            bookingService.checkOut(booking);
            message(FacesMessage.SEVERITY_INFO, "Booking #" + booking.getId()
                    + " checked out. Room " + booking.getRoom().getRoomNumber()
                    + " is awaiting cleaning.");
            bookings = bookingService.findAll();
        } catch (IllegalArgumentException e) {
            message(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    public void cancel(Booking booking) {
        try {
            bookingService.cancel(booking);
            message(FacesMessage.SEVERITY_INFO,
                    "Booking #" + booking.getId() + " cancelled.");
            bookings = bookingService.findAll();
        } catch (IllegalArgumentException e) {
            message(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    private void reset() {
        bookings = bookingService.findAll();
        customerId = null;
        roomId = null;
        checkIn = null;
        checkOut = null;
        availableRooms = null;
    }

    /** Earliest selectable check-in date (today). */
    public Date getMinDate() {
        return new Date();
    }

    /** Latest selectable check-in date (today + 5 days). */
    public Date getMaxCheckInDate() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, BookingService.BOOKING_WINDOW_DAYS);
        return cal.getTime();
    }

    private void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, text, null));
    }

    // ---------- getters / setters ----------
    public List<Booking> getBookings() { return bookings; }
    public List<AppUser> getCustomers() { return customers; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Date getCheckIn() { return checkIn; }
    public void setCheckIn(Date checkIn) { this.checkIn = checkIn; }
    public Date getCheckOut() { return checkOut; }
    public void setCheckOut(Date checkOut) { this.checkOut = checkOut; }
    public List<Room> getAvailableRooms() { return availableRooms; }
    public Long getRoomId() { return roomId; }
    public void setRoomId(Long roomId) { this.roomId = roomId; }
}
