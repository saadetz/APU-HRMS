package com.apu.hrms.facade;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Role;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.NoResultException;
import javax.persistence.PersistenceContext;

/**
 * Database access API for the APP_USER table.
 */
@Stateless
public class AppUserFacade extends AbstractFacade<AppUser> {

    @PersistenceContext(unitName = "APU-HRMS-PU")
    private EntityManager em;

    @Override
    protected EntityManager getEntityManager() {
        return em;
    }

    public AppUserFacade() {
        super(AppUser.class);
    }

    /**
     * Look a user up by username, ignoring letter case, so that "Staff1"
     * and "staff1" both sign in. Usernames are stored as entered.
     */
    public AppUser findByUsername(String username) {
        if (username == null) {
            return null;
        }
        try {
            return em.createNamedQuery("AppUser.findByUsername", AppUser.class)
                    .setParameter("username", username.trim().toLowerCase())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }

    public List<AppUser> findByRole(Role role) {
        return em.createNamedQuery("AppUser.findByRole", AppUser.class)
                .setParameter("role", role)
                .getResultList();
    }

    /** All managers, counter staff and housekeepers (everyone except customers). */
    public List<AppUser> findAllStaff() {
        return em.createNamedQuery("AppUser.findStaff", AppUser.class)
                .getResultList();
    }

    /** Case-insensitive keyword search within one role across name/username/IC/email. */
    public List<AppUser> search(Role role, String keyword) {
        return em.createNamedQuery("AppUser.search", AppUser.class)
                .setParameter("role", role)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }
}
