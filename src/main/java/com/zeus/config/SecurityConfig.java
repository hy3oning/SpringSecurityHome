package com.zeus.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import com.zeus.common.security.CustomAccessDeniedHandler;
import com.zeus.common.security.CustomLoginSuccessHandler2;

import jakarta.servlet.DispatcherType;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		http.csrf(csrf -> csrf.disable())

				.authorizeHttpRequests(auth -> auth
						// ✅ JSP forward / 에러 디스패치는 보안 적용에서 제외 (무한루프 핵심 해결)
						.dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()

						// ✅ 공통 허용
						.requestMatchers("/login", "/accessError", "/error", "/css/**", "/js/**", "/images/**",
								"/favicon.ico")
						.permitAll()

						// ✅ 게시판
						.requestMatchers("/board/list").permitAll().requestMatchers("/board/register").authenticated()

						// ✅ 공지사항
						.requestMatchers("/notice/list").hasRole("MEMBER").requestMatchers("/notice/register")
						.hasRole("ADMIN")

						.anyRequest().authenticated())

				// ✅ 권한 부족 처리
				.exceptionHandling(ex -> ex.accessDeniedHandler(accessDeniedHandler()))

				// ✅ 로그인
				.formLogin(form -> form.loginPage("/login").loginProcessingUrl("/login")
						.successHandler(loginSuccessHandler()) // ✅ new 대신 Bean 사용
						.failureUrl("/login?error").permitAll())

				// ✅ 로그아웃
				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?logout")
						.invalidateHttpSession(true).deleteCookies("JSESSIONID"));

		return http.build();
	}

	@Bean
	UserDetailsService userDetailsService() {
		UserDetails member = User.withUsername("member").password("{noop}1234").roles("MEMBER").build();

		UserDetails admin = User.withUsername("admin").password("{noop}1234").roles("ADMIN").build();

		return new InMemoryUserDetailsManager(member, admin);
	}

	@Bean
	AccessDeniedHandler accessDeniedHandler() {
		return new CustomAccessDeniedHandler();
	}

	// ✅ successHandler도 Bean으로 분리
	@Bean
	AuthenticationSuccessHandler loginSuccessHandler() {
		return new CustomLoginSuccessHandler2();
	}
}