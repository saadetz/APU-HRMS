package com.apu.hrms.web.bean;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.service.AuthService;
import com.apu.hrms.service.UserService;
import java.io.Serializable;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;

/**
 * "Edit individual profile" for every role, plus change-password.
 */
@Named("profileBean")
@ViewScoped
public class ProfileBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private UserService userService;

    @EJB
    private AuthService authService;

    @Inject
    private SessionUserBean sessionUser;

    private AppUser profile;

    private String currentPassword;
    private String newPassword;
    private String confirmPassword;

    @PostConstruct
    public void init() {
        // work on a fresh copy from the database
        profile = userService.find(sessionUser.getCurrentUser().getId());
    }

    public void save() {
        AppUser updated = userService.update(profile);
        sessionUser.refresh(updated);
        message(FacesMessage.SEVERITY_INFO, "Profile updated successfully.");
    }

    public void changePassword() {
        if (newPassword == null || !newPassword.equals(confirmPassword)) {
            message(FacesMessage.SEVERITY_ERROR, "New passwords do not match.");
            return;
        }
        if (!newPassword.matches("^(?=.*[A-Za-z])(?=.*\\d).{8,}$")) {
            message(FacesMessage.SEVERITY_ERROR,
                    "Password must be at least 8 characters with letters and digits.");
            return;
        }
        boolean ok = authService.changePassword(
                sessionUser.getCurrentUser(), currentPassword, newPassword);
        if (ok) {
            message(FacesMessage.SEVERITY_INFO, "Password changed successfully.");
            currentPassword = newPassword = confirmPassword = null;
        } else {
            message(FacesMessage.SEVERITY_ERROR, "Current password is incorrect.");
        }
    }

    private void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, text, null));
    }

    // ---------- getters / setters ----------
    public AppUser getProfile() { return profile; }
    public void setProfile(AppUser profile) { this.profile = profile; }
    public String getCurrentPassword() { return currentPassword; }
    public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
