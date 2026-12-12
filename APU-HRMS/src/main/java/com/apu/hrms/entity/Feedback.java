package com.apu.hrms.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Covers both feedback flows in the brief:
 *  - HOUSEKEEPER_FEEDBACK: written by housekeepers, viewable by managers.
 *  - CUSTOMER_COMMENT: written by customers about an individual booking
 *    (i.e. about the counter staff / housekeeper service for that stay).
 */
@Entity
@Table(name = "FEEDBACK")
@NamedQueries({
    @NamedQuery(name = "Feedback.findAll",
            query = "SELECT f FROM Feedback f ORDER BY f.createdAt DESC"),
    @NamedQuery(name = "Feedback.findByType",
            query = "SELECT f FROM Feedback f WHERE f.type = :type ORDER BY f.createdAt DESC"),
    @NamedQuery(name = "Feedback.findByAuthor",
            query = "SELECT f FROM Feedback f WHERE f.author = :author ORDER BY f.createdAt DESC")
})
public class Feedback implements Serializable {

    public enum FeedbackType { HOUSEKEEPER_FEEDBACK, CUSTOMER_COMMENT }

    /**
     * Who a customer comment is directed at. The brief requires customers
     * "to provide comments for the counter staff and housekeepers", so each
     * comment records which of the two services it concerns.
     */
    public enum CommentTarget { COUNTER_STAFF, HOUSEKEEPER }

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "AUTHOR_ID", nullable = false)
    private AppUser author;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "TYPE", nullable = false, length = 25)
    private FeedbackType type;

    /** Only set for CUSTOMER_COMMENT: the booking being commented on. */
    @ManyToOne
    @JoinColumn(name = "BOOKING_ID")
    private Booking booking;

    /** Only set for CUSTOMER_COMMENT: which service the comment is about. */
    @Enumerated(EnumType.STRING)
    @Column(name = "TARGET", length = 20)
    private CommentTarget target;

    /** 1-5 star rating given by customers (optional for housekeeper feedback). */
    @Column(name = "RATING")
    private Integer rating;

    @NotNull
    @Size(min = 3, max = 1000)
    @Column(name = "MESSAGE", nullable = false, length = 1000)
    private String message;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT")
    private Date createdAt = new Date();

    public Feedback() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public AppUser getAuthor() { return author; }
    public void setAuthor(AppUser author) { this.author = author; }
    public FeedbackType getType() { return type; }
    public void setType(FeedbackType type) { this.type = type; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public CommentTarget getTarget() { return target; }
    public void setTarget(CommentTarget target) { this.target = target; }

    /** Human-readable target for the manager's feedback screen. */
    public String getTargetLabel() {
        if (target == null) {
            return "-";
        }
        return target == CommentTarget.COUNTER_STAFF ? "Counter staff" : "Housekeeper";
    }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    @Override
    public int hashCode() {
        return (id != null ? id.hashCode() : 0);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Feedback)) {
            return false;
        }
        Feedback other = (Feedback) object;
        return !((this.id == null && other.id != null)
                || (this.id != null && !this.id.equals(other.id)));
    }

    @Override
    public String toString() {
        return "Feedback #" + id;
    }
}
