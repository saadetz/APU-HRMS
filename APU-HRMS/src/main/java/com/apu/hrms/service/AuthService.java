package com.apu.hrms.service;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.facade.AppUserFacade;
import com.apu.hrms.util.PasswordUtil;
import javax.ejb.EJB;
import javax.ejb.Stateless;

/**
 * Business tier: authentication. Looks the user up by username and verifies
 * the salted SHA-256 hash. Returns null when the credentials are invalid so
 * the LoginServlet can show a generic error (no username enumeration).
 */
@Stateless
public class AuthService {

    @EJB
    private AppUserFacade userFacade;

    public AppUser authenticate(String username, String plainPassword) {
        if (username == null || plainPassword == null) {
            return null;
        }
        AppUser user = userFacade.findByUsername(username.trim());
        if (user != null && PasswordUtil.verify(plainPassword, user.getPasswordHash())) {
            // Transparent upgrade: an account still holding a legacy SHA-256
            // hash is re-hashed with PBKDF2 the first time it signs in, so no
            // password reset is needed after the algorithm change.
            if (PasswordUtil.needsUpgrade(user.getPasswordHash())) {
                user.setPasswordHash(PasswordUtil.hash(plainPassword));
                userFacade.edit(user);
            }
            return user;
        }
        return null;
    }

    public boolean changePassword(AppUser user, String currentPassword, String newPassword) {
        AppUser fresh = userFacade.find(user.getId());
        if (fresh == null || !PasswordUtil.verify(currentPassword, fresh.getPasswordHash())) {
            return false;
        }
        fresh.setPasswordHash(PasswordUtil.hash(newPassword));
        userFacade.edit(fresh);
        return true;
    }
}
