package com.learn.oauth.configs;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfiguration {

	@Autowired
	private JwtAuthenticationFilter authenticationFilter;
	@Autowired
	private OAuth2SuccessHandler auth2SuccessHandler;

	@Bean
	SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {

		//
		httpSecurity.csrf(csrf -> csrf.disable());

		httpSecurity.authorizeHttpRequests(http -> http.requestMatchers("/auth/**", "/oauth2/**").permitAll()
				.requestMatchers(HttpMethod.OPTIONS).permitAll().anyRequest().authenticated());

		httpSecurity.oauth2Login(oauth -> oauth.successHandler(auth2SuccessHandler));
		httpSecurity.addFilterBefore(authenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return httpSecurity.build();
	}

}
