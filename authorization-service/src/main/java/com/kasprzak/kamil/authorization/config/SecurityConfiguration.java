package com.kasprzak.kamil.authorization.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
				.csrf(csrf -> csrf.ignoringRequestMatchers(
						request -> isPostTo(request, "/api/v1/auth/register"),
						request -> isPostTo(request, "/api/v1/auth/login")))
				.authorizeHttpRequests(authorize -> authorize
						.requestMatchers(
								"/swagger-ui.html",
								"/swagger-ui/**",
								"/v3/api-docs/**")
						.permitAll()
						.requestMatchers(HttpMethod.POST, "/api/v1/auth/register").permitAll()
						.requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll()
						.anyRequest().authenticated())
				.httpBasic(basic -> {})
				.build();
	}

	private boolean isPostTo(jakarta.servlet.http.HttpServletRequest request, String path) {
		return HttpMethod.POST.matches(request.getMethod())
				&& (request.getContextPath() + path).equals(request.getRequestURI());
	}
}
