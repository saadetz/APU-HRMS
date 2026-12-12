package com.apu.hrms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

/**
 * A room reservation made by counter staff on behalf of a customer.
 * Bookings may be made for check-in dates within the next 5 days only
 * (enforced in BookingService).
 */
@Entity
@Table(name = "BOOKING")
@NamedQueries({
    @NamedQuery(name = "Booking.findAll",
            query = "SELECT b FROM Booking b ORDER BY b.checkInDate DESC"),
    @NamedQuery(name = "Booking.findByCustomer",
            query = "SELECT b FROM Booking b WHERE b.customer = :customer ORDER BY b.checkInDate DESC"),
    @NamedQuery(name = "Booking.findByStatus",
            query = "SELECT b FROM Booking b WHERE b.status = :status ORDER BY b.checkInDate"),
    @NamedQuery(name = "Booking.findOverlapping",
            query = "SELECT b FROM Booking b WHERE b.room = :room "
                  + "AND b.status IN :activeStatuses "
                  + "AND b.checkInDate < :checkOut AND b.checkOutDate > :checkIn")
})
public class Booking implements Serializable {

    public enum BookingStatus { BOOKED, CHECKED_IN, COMPLETED, CANCELLED }

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "CUSTOMER_ID", nullable = false)
    private AppUser customer;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "ROOM_ID", nullable = false)
    private Room room;

    /** The counter staff who created the booking. */
    @ManyToOne
    @JoinColumn(name = "BOOKED_BY_ID")
    private AppUser bookedBy;

    @NotNull
    @Temporal(TemporalType.DATE)
    @Column(name = "CHECK_IN_DATE", nullable = false)
    private Date checkInDate;

    @NotNull
    @Temporal(TemporalType.DATE)
    @Column(name = "CHECK_OUT_DATE", nullable = false)
    private Date checkOutDate;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ACTUAL_CHECK_IN")
    private Date actualCheckIn;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "ACTUAL_CHECK_OUT")
    private Date actualCheckOut;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false, length = 15)
    private BookingStatus status = BookingStatus.BOOKED;

    @Column(name = "TOTAL_AMOUNT", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "CREATED_AT")
    private Date createdAt = new Date();

    public Booking() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public AppUser getCustomer() { return customer; }
    public void setCustomer(AppUser customer) { this.customer = customer; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public AppUser getBookedBy() { return bookedBy; }
    public void setBookedBy(AppUser bookedBy) { this.bookedBy = bookedBy; }
    public Date getCheckInDate() { return checkInDate; }
    public void setCheckInDate(Date checkInDate) { this.checkInDate = checkInDate; }
    public Date getCheckOutDate() { return checkOutDate; }
    public void setCheckOutDate(Date checkOutDate) { this.checkOutDate = checkOutDate; }
    public Date getActualCheckIn() { return actualCheckIn; }
    public void setActualCheckIn(Date actualCheckIn) { this.actualCheckIn = actualCheckIn; }
    public Date getActualCheckOut() { return actualCheckOut; }
    public void setActualCheckOut(Date actualCheckOut) { this.actualCheckOut = actualCheckOut; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    /** Number of nights between the planned check-in and check-out dates. */
    public long getNights() {
        if (checkInDate == null || checkOutDate == null) {
            return 0;
        }
        long ms = checkOutDate.getTime() - checkInDate.getTime();
        return Math.max(1, ms / (24L * 60 * 60 * 1000));
    }

    @Override
    public int hashCode() {
        return (id != null ? id.hashCode() : 0);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Booking)) {
            return false;
        }
        Booking other = (Booking) object;
        return !((this.id == null && other.id != null)
                || (this.id != null && !this.id.equals(other.id)));
    }

    @Override
    public String toString() {
        return "Booking #" + id;
    }
}
