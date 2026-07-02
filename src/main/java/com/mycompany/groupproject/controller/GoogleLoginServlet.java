package com.mycompany.groupproject.controller;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.mycompany.groupproject.dao.UserDAO;
import com.mycompany.groupproject.model.User;
import com.mycompany.groupproject.util.GoogleLoginUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet(name = "GoogleLoginServlet", urlPatterns = {"/google-login"})
public class GoogleLoginServlet extends HttpServlet {

    private static final String CLIENT_ID = "210522659641-c8mpm9uih98bscrj78pai7urlg87cijv.apps.googleusercontent.com";
    private UserDAO userDAO = new UserDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String credential = request.getParameter("credential");

        if (credential == null || credential.isEmpty()) {
            request.setAttribute("error", "Google ID Token is missing.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
            return;
        }

        Payload payload = GoogleLoginUtil.verifyToken(credential, CLIENT_ID);

        if (payload != null) {
            String email = payload.getEmail();
            User user = userDAO.findByUsername(email);

            if (user == null) {
                // Auto-register user as Staff (role 2) or Guest (role 3)
                // We use their Google email as username, and a placeholder password
                user = new User(email, "GOOGLE_LOGIN_NO_PASSWORD", 2);
                userDAO.insert(user);
            }
            
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            response.sendRedirect(request.getContextPath() + "/products");
        } else {
            request.setAttribute("error", "Invalid Google ID Token.");
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }
}
