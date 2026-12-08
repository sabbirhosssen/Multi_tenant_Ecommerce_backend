package com.sabbirhosssen.saas_ecommerce_backend.security;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public final class JsonErrors {
    private JsonErrors() {}

    public static void write(HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message.replace("\"", "'") + "\"}");
    }
}
