package com.apu.hrms.web.bean;

import com.apu.hrms.entity.Booking;
import com.apu.hrms.entity.Payment;
import com.apu.hrms.service.BookingService;
import com.apu.hrms.service.PaymentService;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

/**
 * Counter staff interface: collect payments and generate printable receipts.
 */
@Named("paymentBean")
@ViewScoped
public class PaymentBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private PaymentService paymentService;

    @EJB
    private BookingService bookingService;

    @Inject
    private SessionUserBean sessionUser;

    private List<Payment> payments;
    private List<Booking> unpaidBookings;

    private Long bookingId;
    private Payment.PaymentMethod method = Payment.PaymentMethod.CASH;
    private Payment lastReceipt;

    @PostConstruct
    public void init() {
        load();
    }

    private void load() {
        payments = paymentService.findAll();
        // bookings that are completed or in-house but have no payment yet
        unpaidBookings = new ArrayList<>();
        List<Long> paidIds = new ArrayList<>();
        for (Payment p : payments) {
            paidIds.add(p.getBooking().getId());
        }
        for (Booking b : bookingService.findAll()) {
            boolean chargeable = b.getStatus() == Booking.BookingStatus.CHECKED_IN
                    || b.getStatus() == Booking.BookingStatus.COMPLETED;
            if (chargeable && !paidIds.contains(b.getId())) {
                unpaidBookings.add(b);
            }
        }
    }

    public void collect() {
        Booking booking = null;
        for (Booking b : unpaidBookings) {
            if (b.getId().equals(bookingId)) {
                booking = b;
            }
        }
        if (booking == null) {
            message(FacesMessage.SEVERITY_ERROR, "Please select a booking.");
            return;
        }
        lastReceipt = paymentService.collect(booking, booking.getTotalAmount(),
                method, sessionUser.getCurrentUser());
        message(FacesMessage.SEVERITY_INFO, "Payment collected. Receipt "
                + lastReceipt.getReceiptNo() + " generated.");
        load();
    }

    public Payment.PaymentMethod[] getMethods() {
        return Payment.PaymentMethod.values();
    }

    private void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, text, null));
    }

    // ---------- getters / setters ----------
    public List<Payment> getPayments() { return payments; }
    public List<Booking> getUnpaidBookings() { return unpaidBookings; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Payment.PaymentMethod getMethod() { return method; }
    public void setMethod(Payment.PaymentMethod method) { this.method = method; }
    public Payment getLastReceipt() { return lastReceipt; }
}
