package com.apu.hrms.facade;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.CleaningTask;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

/**
 * Database access API for the CLEANING_TASK table.
 */
@Stateless
public class CleaningTaskFacade extends AbstractFacade<CleaningTask> {

    @PersistenceContext(unitName = "APU-HRMS-PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public CleaningTaskFacade() {
        super(CleaningTask.class);
    }

    public List<CleaningTask> findAllOrdered() {
        return em.createNamedQuery("CleaningTask.findAll", CleaningTask.class).getResultList();
    }

    public List<CleaningTask> findByHousekeeper(AppUser housekeeper) {
        return em.createNamedQuery("CleaningTask.findByHousekeeper", CleaningTask.class)
                .setParameter("housekeeper", housekeeper)
                .getResultList();
    }

    public List<CleaningTask> findPendingByHousekeeper(AppUser housekeeper) {
        return em.createNamedQuery("CleaningTask.findPendingByHousekeeper", CleaningTask.class)
                .setParameter("housekeeper", housekeeper)
                .setParameter("status", CleaningTask.TaskStatus.ASSIGNED)
                .getResultList();
    }

    /** [housekeeperName, completedCount] rows for the housekeeping report. */
    public List<Object[]> countCompletedPerHousekeeper() {
        return em.createNamedQuery("CleaningTask.countCompletedPerHousekeeper", Object[].class)
                .setParameter("status", CleaningTask.TaskStatus.COMPLETED)
                .getResultList();
    }
}
