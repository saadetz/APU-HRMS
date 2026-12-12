package com.apu.hrms.web;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.entity.Role;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

/**
 * Additional feature: role-based authorization filter. Each role's pages
 * live under their own URL space (/manager/*, /staff/*, /housekeeper/*,
 * /customer/*). Unauthenticated requests are sent to the login page and
 * authenticated users who try to open another role's URL get HTTP 403.
 */
@WebFilter(filterName = "AuthorizationFilter",
        urlPatterns = {"/manager/*", "/staff/*", "/housekeeper/*", "/customer/*"})
public class AuthorizationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        AppUser user = session == null
                ? null : (AppUser) session.getAttribute("currentUser");

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String path = request.getServletPath();
        if (!path.startsWith(prefixOf(user.getRole()))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // never cache authenticated pages (back button after logout)
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        chain.doFilter(req, res);
    }

    private static String prefixOf(Role role) {
        switch (role) {
            case MANAGER:       return "/manager/";
            case COUNTER_STAFF: return "/staff/";
            case HOUSEKEEPER:   return "/housekeeper/";
            default:            return "/customer/";
        }
    }

    @Override
    public void destroy() {
    }
}
