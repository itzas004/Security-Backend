package com.company.security.util;

import jakarta.servlet.http.HttpSession;

public class SessionUtil {

    public static boolean isSessionExpired(HttpSession session) {

        if (session == null) return true;

        long now = System.currentTimeMillis();
        long lastAccess = session.getLastAccessedTime();
        long timeout = session.getMaxInactiveInterval() * 1000L;

        return (now - lastAccess) > timeout;
    }
}

