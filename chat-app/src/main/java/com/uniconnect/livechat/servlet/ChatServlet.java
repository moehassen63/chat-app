package com.uniconnect.livechat.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** Alias/guard for conversations page to satisfy deliverable. */
@WebServlet(name = "ChatServlet", urlPatterns = "/chat-page")
public class ChatServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        String user = session == null ? null : (String) session.getAttribute("user");
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login.html?error=Login%20required");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/conversations.html?user=" +
                java.net.URLEncoder.encode(user, java.nio.charset.StandardCharsets.UTF_8));
    }
}
