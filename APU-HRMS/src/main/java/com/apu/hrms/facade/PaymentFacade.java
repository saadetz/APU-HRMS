package com.apu.hrms.facade;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Payment;
import java.util.Date;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * Database access API for the PAYMENT table.
 */
@Stateless
public class PaymentFacade extends AbstractFacade<Payment> {

    @PersistenceContext(unitName = "APU-HRMS-PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public PaymentFacade() {
        super(Payment.class);
    }

    public List<Payment> findAllOrdered() {
        return em.createNamedQuery("Payment.findAll", Payment.class).getResultList();
    }

    public List<Payment> findByCustomer(AppUser customer) {
        return em.createNamedQuery("Payment.findByCustomer", Payment.class)
                .setParameter("customer", customer)
                .getResultList();
    }

    public List<Payment> findBetween(Date fromDate, Date toDate) {
        return em.createNamedQuery("Payment.findBetween", Payment.class)
                .setParameter("fromDate", fromDate)
                .setParameter("toDate", toDate)
                .getResultList();
    }
}
