package com.uniconnect.livechat.store;

import java.util.concurrent.ConcurrentHashMap;

public class UserStore {
    private static final UserStore INSTANCE = new UserStore();
    private final ConcurrentHashMap<String, String> users = new ConcurrentHashMap<>();

    private UserStore() {}

    public static UserStore getInstance() {
        return INSTANCE;
    }

    public boolean register(String username, String password) {
        if (username == null || password == null) return false;
        String u = username.trim();
        String p = password.trim();
        if (u.isEmpty() || p.isEmpty()) return false;
        return users.putIfAbsent(u, p) == null;
    }

    public boolean authenticate(String username, String password) {
        if (username == null || password == null) return false;
        String stored = users.get(username.trim());
        return stored != null && stored.equals(password.trim());
    }
}
