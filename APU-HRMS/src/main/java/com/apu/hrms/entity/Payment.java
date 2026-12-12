package com.apu.hrms.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotNull;

/**
 * A payment collected by counter staff for one booking. The generated
 * receipt number (RCP-yyyyMMdd-#####) is printed on the receipt page.
 */
@Entity
@Table(name = "PAYMENT", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"RECEIPT_NO"})
})
@NamedQueries({
    @NamedQuery(name = "Payment.findAll",
            query = "SELECT p FROM Payment p ORDER BY p.paidAt DESC"),
    @NamedQuery(name = "Payment.findByCustomer",
            query = "SELECT p FROM Payment p WHERE p.booking.customer = :customer ORDER BY p.paidAt DESC"),
    @NamedQuery(name = "Payment.findBetween",
            query = "SELECT p FROM Payment p WHERE p.paidAt BETWEEN :fromDate AND :toDate ORDER BY p.paidAt")
})
public class Payment implements Serializable {

    public enum PaymentMethod { CASH, CREDIT_CARD, DEBIT_CARD, E_WALLET, ONLINE_BANKING }

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @OneToOne(optional = false)
    @JoinColumn(name = "BOOKING_ID", nullable = false)
    private Booking booking;

    @NotNull
    @Column(name = "AMOUNT", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "METHOD", nullable = false, length = 20)
    private PaymentMethod method = PaymentMethod.CASH;

    @NotNull
    @Column(name = "RECEIPT_NO", nullable = false, length = 25)
    private String receiptNo;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "PAID_AT")
    private Date paidAt = new Date();

    /** Counter staff who collected the payment. */
    @ManyToOne
    @JoinColumn(name = "COLLECTED_BY_ID")
    private AppUser collectedBy;

    public Payment() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Booking getBooking() { return booking; }
    public void setBooking(Booking booking) { this.booking = booking; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public PaymentMethod getMethod() { return method; }
    public void setMethod(PaymentMethod method) { this.method = method; }
    public String getReceiptNo() { return receiptNo; }
    public void setReceiptNo(String receiptNo) { this.receiptNo = receiptNo; }
    public Date getPaidAt() { return paidAt; }
    public void setPaidAt(Date paidAt) { this.paidAt = paidAt; }
    public AppUser getCollectedBy() { return collectedBy; }
    public void setCollectedBy(AppUser collectedBy) { this.collectedBy = collectedBy; }

    @Override
    public int hashCode() {
        return (id != null ? id.hashCode() : 0);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Payment)) {
            return false;
        }
        Payment other = (Payment) object;
        return !((this.id == null && other.id != null)
                || (this.id != null && !this.id.equals(other.id)));
    }

    @Override
    public String toString() {
        return "Payment " + receiptNo;
    }
}
