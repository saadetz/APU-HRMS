package com.apu.hrms.web;

import com.apu.hrms.entity.AppUser;
import com.apu.hrms.service.AuthService;
import java.io.IOException;
import java.util.regex.Pattern;
import javax.ejb.EJB;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

/**
 * Presentation tier (Servlet): processes the login form submitted by
 * login.jsp. Demonstrates servlet-based validation of input fields against
 * predefined string formats (regular expressions) before the business tier
 * is ever called, as required by the assignment brief.
 */
@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {

    /** Username: 4-30 letters, digits or underscores. */
    private static final Pattern USERNAME_FORMAT =
            Pattern.compile("^[A-Za-z0-9_]{4,30}$");

    /** Password: at least 8 characters, one letter and one digit. */
    private static final Pattern PASSWORD_FORMAT =
            Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{8,}$");

    @EJB
    private AuthService authService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // direct GETs simply show the login page
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String username = trim(request.getParameter("username"));
        String password = request.getParameter("password") == null
                ? "" : request.getParameter("password");

        // ---- servlet-side format validation ----
        String error = null;
        if (!USERNAME_FORMAT.matcher(username).matches()) {
            error = "Username must be 4-30 characters (letters, digits, underscore only).";
        } else if (!PASSWORD_FORMAT.matcher(password).matches()) {
            error = "Password must be at least 8 characters with letters and digits.";
        }

        if (error == null) {
            AppUser user = authService.authenticate(username, password);
            if (user == null) {
                error = "Invalid username or password.";
            } else {
                // prevent session fixation: issue a brand-new session on login
                HttpSession old = request.getSession(false);
                if (old != null) {
                    old.invalidate();
                }
                HttpSession session = request.getSession(true);
                session.setAttribute("currentUser", user);
                response.sendRedirect(request.getContextPath() + homeOf(user));
                return;
            }
        }

        request.setAttribute("error", error);
        request.setAttribute("username", username);
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    /** Landing page of each role after a successful login. */
    public static String homeOf(AppUser user) {
        switch (user.getRole()) {
            case MANAGER:       return "/manager/dashboard.xhtml";
            case COUNTER_STAFF: return "/staff/dashboard.xhtml";
            case HOUSEKEEPER:   return "/housekeeper/dashboard.xhtml";
            default:            return "/customer/dashboard.xhtml";
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
