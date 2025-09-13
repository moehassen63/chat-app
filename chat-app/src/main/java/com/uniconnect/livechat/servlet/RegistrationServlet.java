package com.uniconnect.livechat.servlet;

import com.uniconnect.livechat.store.UserStore;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "RegistrationServlet", urlPatterns = "/register")
public class RegistrationServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/register.html");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");
        boolean ok = UserStore.getInstance().register(username, password);
        if (ok) {
            resp.sendRedirect(req.getContextPath() + "/login.html?registered=1");
        } else {
            resp.sendRedirect(req.getContextPath() + "/register.html?error=User%20exists%20or%20invalid");
        }
    }
}
