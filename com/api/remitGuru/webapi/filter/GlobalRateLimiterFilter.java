package com.api.remitGuru.webapi.filter;

import java.io.IOException;
import java.time.Duration;

import javax.annotation.Priority;
import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RequestNotPermitted;

//@WebFilter("/services")
//@Priority(100)
public class GlobalRateLimiterFilter implements Filter {

	// Rate limiter for the /login endpoint (10 calls per minute)
	private RateLimiter versionRateLimiter;
	
	// Rate limiter for the /login endpoint (100 calls per minute)
	private RateLimiter loginRateLimiter;	

	// Rate limiter for the /signup endpoint (50 calls per minute)
	private RateLimiter signupRateLimiter;

	// Rate limiter for the /getCountry endpoint (200 calls per minute)
	private RateLimiter getCountryRateLimiter;

	@Override
	public void init(FilterConfig filterConfig) throws ServletException {
		
		versionRateLimiter = RateLimiter.of("versionRateLimiter", RateLimiterConfig.custom() //
				.limitForPeriod(5) //
				.limitRefreshPeriod(Duration.ofMinutes(1)) //
				.timeoutDuration(Duration.ofMillis(500)) //
				.build()); //
		
		/*loginRateLimiter = RateLimiter.of("loginLimiter", RateLimiterConfig.custom() //
				.limitForPeriod(100) //
				.limitRefreshPeriod(Duration.ofMinutes(1)) //
				.timeoutDuration(Duration.ofMillis(500)) //
				.build()); //

		signupRateLimiter = RateLimiter.of("signupLimiter", RateLimiterConfig.custom() //
				.limitForPeriod(50) //
				.limitRefreshPeriod(Duration.ofMinutes(1)) //
				.timeoutDuration(Duration.ofMillis(500)) //
				.build());*/

		getCountryRateLimiter = RateLimiter.of("getCountryLimiter", RateLimiterConfig.custom() //
				.limitForPeriod(5) //
				.limitRefreshPeriod(Duration.ofMinutes(1)) //
				.timeoutDuration(Duration.ofMillis(500)) //
				.build());
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		// Ensure we are working with HTTP requests/responses
		
		if (request instanceof HttpServletRequest && response instanceof HttpServletResponse) {
			HttpServletRequest httpRequest = (HttpServletRequest) request;
			String requestURI = httpRequest.getRequestURI();
			RateLimiter selectedLimiter = null;
			String errorMessage = "Too many requests.";
			
			System.out.println("RATE LIMITTEEEEEEEEEEEEEEEEEEEEEEEEEEERRRRRRRRRRRRRRRRRRRR ---- 3 : " + requestURI);

			// Identify which rate limiter to apply based on the request URI.
			
			
			if(requestURI.endsWith("/remit/version")) {
				selectedLimiter = versionRateLimiter;
				System.out.println("RATE LIMITTEEEEEEEEEEEEEEEEEEEEEEEEEEERRRRRRRRRRRRRRRRRRRR ---4 ");
				errorMessage = "Too many login attempts. Please try again later.";
			}
			else if (requestURI.endsWith("/usr/country-lists")) {
				selectedLimiter = getCountryRateLimiter;
				System.out.println("RATE LIMITTEEEEEEEEEEEEEEEEEEEEEEEEEEERRRRRRRRRRRRRRRRRRRR ---5 ");
				errorMessage = "Too many requests for country data. Please try again later.";
			}
			
			/*else if (requestURI.endsWith("/login")) {
				selectedLimiter = loginRateLimiter;
				errorMessage = "Too many login attempts. Please try again later.";
			} else if (requestURI.endsWith("/signup")) {
				selectedLimiter = signupRateLimiter;
				errorMessage = "Too many signup attempts. Please try again later.";
			} else if (requestURI.endsWith("/getCountry")) {
				selectedLimiter = getCountryRateLimiter;
				errorMessage = "Too many requests for country data. Please try again later.";
			}*/

			if (selectedLimiter != null) {
				try {
					// Wrap chain.doFilter() in the rate limiter using the executeSupplier method.
					selectedLimiter.executeSupplier(() -> {
						try {
							chain.doFilter(request, response);
						} catch (IOException | ServletException e) {
							// Wrap checked exceptions in a RuntimeException so they can be thrown.
							throw new RuntimeException(e);
						}
						return null; // Return null since chain.doFilter() is a void call.
					});
				} catch (RequestNotPermitted e) {
					// The rate limiter blocked the request.
					HttpServletResponse httpResponse = (HttpServletResponse) response;
					httpResponse.setStatus(429); // HTTP 429 Too Many Requests.
					httpResponse.getWriter().write(errorMessage);
				} catch (RuntimeException e) {
					// Unwrap and rethrow checked exceptions wrapped in RuntimeException.
					Throwable cause = e.getCause();
					if (cause instanceof ServletException) {
						throw (ServletException) cause;
					} else if (cause instanceof IOException) {
						throw (IOException) cause;
					} else {
						throw e;
					}
				}
			} else {
				// No rate limiter configured for this endpoint, so simply continue.
				chain.doFilter(request, response);
			}
		} else {
			// Not an HTTP request/response, proceed without rate limiting.
			chain.doFilter(request, response);
		}
	}

	@Override
	public void destroy() {
		// cleanup code
	}
}