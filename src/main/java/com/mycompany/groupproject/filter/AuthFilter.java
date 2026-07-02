package com.mycompany.groupproject.filter;

import com.mycompany.groupproject.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {"/products", "/suppliers"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;
        HttpSession session = req.getSession();
        
        User user = (User) session.getAttribute("user");
        String uri = req.getRequestURI();

        if (user == null) {
            req.setAttribute("error", "You must login first!");
            req.getRequestDispatcher("login.jsp").forward(req, res);
            return;
        }

        if (user.getRole() == 3) { // Guest
            req.setAttribute("error", "You have no permission to access this function!");
            req.getRequestDispatcher("login.jsp").forward(req, res);
            return;
        }

        if (uri.endsWith("/suppliers") && user.getRole() != 1) { // Only Manager can access suppliers
            req.setAttribute("error", "Only Manager can access the Supplier Management Page.");
            req.getRequestDispatcher("products").forward(req, res);
            return;
        }

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
    }
}
