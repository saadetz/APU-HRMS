package com.apu.hrms.web.bean;

import com.apu.hrms.entity.AppUser;
import java.io.Serializable;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import javax.servlet.http.HttpSession;

/**
 * Bridges the servlet-based login (LoginServlet stores the AppUser in the
 * HttpSession) and the JSF pages, which access the current user through
 * #{sessionUser.currentUser}.
 */
@Named("sessionUser")
@SessionScoped
public class SessionUserBean implements Serializable {

    private static final long serialVersionUID = 1L;

    public AppUser getCurrentUser() {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(false);
        return session == null ? null : (AppUser) session.getAttribute("currentUser");
    }

    /** Called by ProfileBean after a profile update so the header stays fresh. */
    public void refresh(AppUser updated) {
        HttpSession session = (HttpSession) FacesContext.getCurrentInstance()
                .getExternalContext().getSession(false);
        if (session != null) {
            session.setAttribute("currentUser", updated);
        }
    }

    public String getDisplayName() {
        AppUser u = getCurrentUser();
        return u == null ? "" : u.getFullName();
    }

    public String getRoleLabel() {
        AppUser u = getCurrentUser();
        return u == null ? "" : u.getRoleLabel();
    }
}
