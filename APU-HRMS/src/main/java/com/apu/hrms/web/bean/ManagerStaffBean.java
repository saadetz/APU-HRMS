package com.apu.hrms.web.bean;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Role;
import com.apu.hrms.service.UserService;
import java.io.Serializable;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;

/**
 * Manager interface: register / search / update / delete managers,
 * counter staff and housekeepers.
 */
@Named("managerStaffBean")
@ViewScoped
public class ManagerStaffBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private UserService userService;

    private Role roleFilter = Role.COUNTER_STAFF;
    private String keyword = "";
    private List<AppUser> staffList;

    private AppUser selected = new AppUser();
    private String plainPassword;
    private boolean editing;

    @PostConstruct
    public void init() {
        search();
    }

    public void search() {
        staffList = userService.search(roleFilter, keyword);
    }

    public void prepareNew() {
        selected = new AppUser();
        selected.setRole(roleFilter == null ? Role.COUNTER_STAFF : roleFilter);
        plainPassword = null;
        editing = false;
    }

    public void prepareEdit(AppUser user) {
        selected = userService.find(user.getId());
        plainPassword = null;
        editing = true;
    }

    public void save() {
        try {
            if (editing) {
                userService.update(selected);
                if (plainPassword != null && !plainPassword.trim().isEmpty()) {
                    userService.resetPassword(selected, plainPassword.trim());
                }
                message(FacesMessage.SEVERITY_INFO,
                        selected.getFullName() + " updated successfully.");
            } else {
                if (plainPassword == null
                        || !plainPassword.matches("^(?=.*[A-Za-z])(?=.*\\d).{8,}$")) {
                    message(FacesMessage.SEVERITY_ERROR,
                            "Password must be at least 8 characters with letters and digits.");
                    return;
                }
                userService.register(selected, plainPassword);
                message(FacesMessage.SEVERITY_INFO,
                        selected.getFullName() + " registered as "
                        + selected.getRoleLabel() + ".");
            }
            search();
        } catch (IllegalArgumentException e) {
            message(FacesMessage.SEVERITY_ERROR, e.getMessage());
        }
    }

    public void delete(AppUser user) {
        userService.deactivate(user);
        message(FacesMessage.SEVERITY_INFO,
                user.getFullName() + "'s account has been deactivated.");
        search();
    }

    public Role[] getStaffRoles() {
        return new Role[]{Role.MANAGER, Role.COUNTER_STAFF, Role.HOUSEKEEPER};
    }

    private void message(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(severity, text, null));
    }

    // ---------- getters / setters ----------
    public Role getRoleFilter() { return roleFilter; }
    public void setRoleFilter(Role roleFilter) { this.roleFilter = roleFilter; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public List<AppUser> getStaffList() { return staffList; }
    public AppUser getSelected() { return selected; }
    public void setSelected(AppUser selected) { this.selected = selected; }
    public String getPlainPassword() { return plainPassword; }
    public void setPlainPassword(String plainPassword) { this.plainPassword = plainPassword; }
    public boolean isEditing() { return editing; }
}
