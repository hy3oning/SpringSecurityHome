package com.zeus.common.security;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class CustomLoginSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {

		log.info("onAuthenticationSuccess");

		Object principal = authentication.getPrincipal();

		if (principal instanceof UserDetails userDetails) {
			log.info("username = {}", userDetails.getUsername());
		} else {
			// principal이 문자열("anonymousUser") 등으로 오는 특수 케이스 대비
			log.info("principal = {}", principal);
		}

		super.onAuthenticationSuccess(request, response, authentication);
	}
}