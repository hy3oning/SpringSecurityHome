package com.zeus.common.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.WebAttributes;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CustomLoginSuccessHandler2 implements AuthenticationSuccessHandler {

    private final RequestCache requestCache = new HttpSessionRequestCache();

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication auth
    ) throws IOException, ServletException {

        log.info("onAuthenticationSuccess");

        Object principal = auth.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            log.info("username = {}", userDetails.getUsername());
        } else {
            log.info("principal = {}", principal);
        }

        clearAuthenticationAttribute(request);

        SavedRequest savedRequest = requestCache.getRequest(request, response);

        // ✅ savedRequest는 일단 지워두는 게 안전 (루프 방지)
        requestCache.removeRequest(request, response);

        String targetUrl = null;
        if (savedRequest != null) {
            targetUrl = savedRequest.getRedirectUrl();
            log.info("savedRequest redirectUrl = {}", targetUrl);
        }

        // ✅ “보내면 안 되는” URL이면 savedRequest 무시하고 기본 페이지로 보냄
        if (targetUrl == null
                || targetUrl.contains("/login")
                || targetUrl.contains("/logout")
                || targetUrl.contains("/accessError")
                || targetUrl.contains("/WEB-INF")) {

            targetUrl = request.getContextPath() + "/"; // or "/board/list"
        }

        response.sendRedirect(targetUrl);
    }

    private void clearAuthenticationAttribute(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(WebAttributes.AUTHENTICATION_EXCEPTION);
        }
    }
}