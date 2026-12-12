package com.apu.hrms.web.bean;

import com.apu.hrms.entity.Booking;
import com.apu.hrms.entity.Feedback;
import com.apu.hrms.entity.Payment;
import com.apu.hrms.facade.FeedbackFacade;
import com.apu.hrms.service.BookingService;
import com.apu.hrms.service.PaymentService;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

/**
 * Customer interface: booking & payment histories and comments about
 * individual bookings (i.e. the counter staff / housekeeping service).
 */
@Named("customerBean")
@ViewScoped
public class CustomerBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private BookingService bookingService;

    @EJB
    private PaymentService paymentService;

    @EJB
    private FeedbackFacade feedbackFacade;

    @Inject
    private SessionUserBean sessionUser;

    private List<Booking> myBookings;
    private List<Payment> myPayments;
    private List<Feedback> myComments;

    private Long bookingId;
    private Integer rating = 5;
    private String newComment;
    private Feedback.CommentTarget target = Feedback.CommentTarget.COUNTER_STAFF;

    @PostConstruct
    public void init() {
        load();
    }

    private void load() {
        myBookings = bookingService.findByCustomer(sessionUser.getCurrentUser());
        myPayments = paymentService.findByCustomer(sessionUser.getCurrentUser());
        myComments = feedbackFacade.findByAuthor(sessionUser.getCurrentUser());
    }

    public void submitComment() {
        Booking booking = null;
        for (Booking b : myBookings) {
            if (b.getId().equals(bookingId)) {
                booking = b;
            }
        }
        if (booking == null) {
            message(FacesMessage.SEVERITY_ERROR, "Please select one of your bookings.");
            return;
        }
        if (newComment == null || newComment.trim().length() < 3) {
            message(FacesMessage.SEVERITY_ERROR, "Comment must be at least 3 characters.");
            return;
        }
        if (target == null) {
            message(FacesMessage.SEVERITY_ERROR,
                    "Please choose who the comment is about.");
            return;
        }
        Feedback f = new Feedback();
        f.setAuthor(sessionUser.getCurrentUser());
        f.setType(Feedback.FeedbackType.CUSTOMER_COMMENT);
        f.setBooking(booking);
        f.setTarget(target);
        f.setRating(rating);
        f.setMessage(newComment.trim());
        feedbackFacade.create(f);
        newComment = null;
        rating = 5;
        target = Feedback.CommentTarget.COUNTER_STAFF;
        message(FacesMessage.SEVERITY_INFO, "Thank you for your comment!");
        load();
    }

    public Feedback.CommentTarget[] getTargets() {
        return Feedback.CommentTarget.values();
    }

    private void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, text, null));
    }

    // ---------- getters / setters ----------
    public List<Booking> getMyBookings() { return myBookings; }
    public List<Payment> getMyPayments() { return myPayments; }
    public List<Feedback> getMyComments() { return myComments; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getNewComment() { return newComment; }
    public void setNewComment(String newComment) { this.newComment = newComment; }
    public Feedback.CommentTarget getTarget() { return target; }
    public void setTarget(Feedback.CommentTarget target) { this.target = target; }
}
