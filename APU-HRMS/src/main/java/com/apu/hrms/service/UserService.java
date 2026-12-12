package com.apu.hrms.service;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Role;
import com.apu.hrms.facade.AppUserFacade;
import com.apu.hrms.util.PasswordUtil;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;

/**
 * Business tier: user management. Managers register/maintain staff accounts;
 * counter staff register/maintain customer accounts. Deletion is a soft
 * delete (ACTIVE = false) so historical bookings keep their references.
 */
@Stateless
public class UserService {

    @EJB
    private AppUserFacade userFacade;

    /**
     * Register a new user with a plain-text password that is hashed before
     * it ever reaches the database.
     *
     * @throws IllegalArgumentException if the username is already taken
     */
    public AppUser register(AppUser user, String plainPassword) {
        if (userFacade.findByUsername(user.getUsername()) != null) {
            throw new IllegalArgumentException(
                    "Username '" + user.getUsername() + "' is already taken.");
        }
        user.setPasswordHash(PasswordUtil.hash(plainPassword));
        user.setActive(true);
        userFacade.create(user);
        return user;
    }

    public AppUser update(AppUser user) {
        return userFacade.edit(user);
    }

    /** Soft delete: deactivates the account so it can no longer log in. */
    public void deactivate(AppUser user) {
        AppUser fresh = userFacade.find(user.getId());
        if (fresh != null) {
            fresh.setActive(false);
            userFacade.edit(fresh);
        }
    }

    public void resetPassword(AppUser user, String newPlainPassword) {
        AppUser fresh = userFacade.find(user.getId());
        if (fresh != null) {
            fresh.setPasswordHash(PasswordUtil.hash(newPlainPassword));
            userFacade.edit(fresh);
        }
    }

    public List<AppUser> findByRole(Role role) {
        return userFacade.findByRole(role);
    }

    public List<AppUser> findAllStaff() {
        return userFacade.findAllStaff();
    }

    public List<AppUser> search(Role role, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return userFacade.findByRole(role);
        }
        return userFacade.search(role, keyword.trim());
    }

    public AppUser find(Long id) {
        return userFacade.find(id);
    }
}
