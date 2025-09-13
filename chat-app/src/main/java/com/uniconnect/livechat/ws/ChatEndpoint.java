package com.uniconnect.livechat.ws;

import jakarta.servlet.http.HttpSession;
import jakarta.websocket.*;                      // Session, OnOpen, OnMessage, etc.
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.ServerEndpointConfig;
import jakarta.websocket.server.HandshakeRequest; // stays in .server
import jakarta.websocket.HandshakeResponse;       // <-- correct package

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint(value = "/chat", configurator = ChatEndpoint.EndpointConfigurator.class)
public class ChatEndpoint {
    private static final Set<Session> sessions = ConcurrentHashMap.newKeySet();
    private static final Map<Session, String> usernames = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, EndpointConfig config) throws IOException {
        HttpSession httpSession = (HttpSession) config.getUserProperties().get("httpSession");
        String user = httpSession == null ? null : (String) httpSession.getAttribute("user");
        if (user == null || user.isBlank()) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Not authenticated"));
            return;
        }
        usernames.put(session, user);
        sessions.add(session);
        broadcast("\uD83D\uDFE2 " + user + " joined the chat");
    }

    @OnMessage
    public void onMessage(Session session, String message) {
        String user = usernames.get(session);
        String text = message == null ? "" : message.trim();
        if (user == null || text.isEmpty()) return;
        broadcast(user + ": " + text);
    }

    @OnClose
    public void onClose(Session session, CloseReason reason) {
        String user = usernames.remove(session);
        sessions.remove(session);
        if (user != null) broadcast("\u26AB " + user + " left the chat");
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        try {
            if (session != null && session.isOpen()) {
                session.close(new CloseReason(CloseReason.CloseCodes.UNEXPECTED_CONDITION, "Server error"));
            }
        } catch (IOException ignored) {}
    }

    private static void broadcast(String msg) {
        for (Session s : sessions) {
            if (s.isOpen()) {
                try { s.getBasicRemote().sendText(msg); }
                catch (IOException ignored) {}
            }
        }
    }

    public static class EndpointConfigurator extends ServerEndpointConfig.Configurator {
        @Override
        public void modifyHandshake(ServerEndpointConfig sec,
                                    HandshakeRequest request,
                                    HandshakeResponse response) {
            HttpSession httpSession = (HttpSession) request.getHttpSession();
            sec.getUserProperties().put("httpSession", httpSession);
        }
    }
}
