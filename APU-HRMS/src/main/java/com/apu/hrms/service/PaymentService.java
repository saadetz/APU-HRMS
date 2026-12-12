package com.apu.hrms.service;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Booking;
import com.apu.hrms.entity.Payment;
import com.apu.hrms.facade.PaymentFacade;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;

/**
 * Business tier: payment collection and receipt generation for counter staff.
 */
@Stateless
public class PaymentService {

    @EJB
    private PaymentFacade paymentFacade;

    /**
     * Collect payment for a booking and generate a unique receipt number
     * in the format RCP-yyyyMMdd-<paddedSequence>.
     */
    public Payment collect(Booking booking, BigDecimal amount,
                           Payment.PaymentMethod method, AppUser collectedBy) {
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(amount);
        payment.setMethod(method);
        payment.setCollectedBy(collectedBy);
        payment.setPaidAt(new Date());
        String datePart = new SimpleDateFormat("yyyyMMdd").format(payment.getPaidAt());
        payment.setReceiptNo("RCP-" + datePart + "-"
                + String.format("%05d", paymentFacade.count() + 1));
        paymentFacade.create(payment);
        return payment;
    }

    public List<Payment> findAll() {
        return paymentFacade.findAllOrdered();
    }

    public List<Payment> findByCustomer(AppUser customer) {
        return paymentFacade.findByCustomer(customer);
    }
}
