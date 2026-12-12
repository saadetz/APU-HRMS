package com.apu.hrms.facade;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Feedback;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * Database access API for the FEEDBACK table.
 */
@Stateless
public class FeedbackFacade extends AbstractFacade<Feedback> {

    @PersistenceContext(unitName = "APU-HRMS-PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public FeedbackFacade() {
        super(Feedback.class);
    }

    public List<Feedback> findAllOrdered() {
        return em.createNamedQuery("Feedback.findAll", Feedback.class).getResultList();
    }

    public List<Feedback> findByType(Feedback.FeedbackType type) {
        return em.createNamedQuery("Feedback.findByType", Feedback.class)
                .setParameter("type", type)
                .getResultList();
    }

    public List<Feedback> findByAuthor(AppUser author) {
        return em.createNamedQuery("Feedback.findByAuthor", Feedback.class)
                .setParameter("author", author)
                .getResultList();
    }
}
