//package com.bankingApp.banking_app.config;
//
//import jakarta.servlet.DispatcherType;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//
//@Configuration
//// Defines Spring Security beans and application security rules.
//public class SecurityConfig {
//
////    Build the chain of security filters for my application.
////multiple filters are linked together.
////
////            Plain Text
////    Request
////↓
////    Filter A
////↓
////    Filter B
////↓
////    Filter C
////↓
////    Controller
//@Bean
//    public SecurityFilterChain securityFilterChain(
//            HttpSecurity http
//    ) throws Exception {
//        http
////            Registration is public and does not use an existing login.
////            Keep CSRF protection enabled for other endpoints.
//
////    Cross-Site Request Forgery
//
////    CSRF protects a logged-in user from being tricked into sending unwanted requests from another website. Spring normally requires a CSRF token for state-changing requests, but registration is public and doesn't use an existing login session, so it's safe to exclude that endpoint from CSRF checks.
//
//                // CSRF protection is enabled by default.
//                // Registration is a public endpoint and users do not yet
//                // have a login session or CSRF token, so exclude only this
//                // endpoint from CSRF checks.
//                .csrf(csrf -> csrf
//                        .ignoringRequestMatchers("/api/auth/register")
//                )
//
//                // Define authorization rules for incoming requests.
//                .authorizeHttpRequests(authorize ->  authorize
//                        // Anyone may call POST /api/auth/register.
//                        // No authentication is required.
//                        .requestMatchers(
//                                HttpMethod.POST,
//                                "/api/auth/register"
//                        ).permitAll()
//
//                                // Allow Spring's internal error dispatches.
//                                // Without this, an exception could trigger a
//                                // secondary security failure while rendering an
//                                // error response.
////                        Allow Spring Boot to render error responses.
//                                .dispatcherTypeMatchers(
//                                        DispatcherType.ERROR
//                                ).permitAll()
//
//                                // Every other endpoint requires authentication.
//                                .anyRequest().authenticated()
//                )
//
////                Login behavior will be configured in its own checkpoint.
//                // Disable Spring Security's default HTML login page.
//                // This API will use its own authentication mechanism later.
//                .formLogin(form -> form.disable())
//
//                // Disable browser popup basic authentication.
//                .httpBasic(basic -> basic.disable())
//
////                Return an HTTP status instead of redirecting to a login page.
//
//                // When an unauthenticated user accesses a protected
//                // endpoint, return HTTP 401 instead of redirecting
//                // to a login page.
//                .exceptionHandling(errors -> errors
//                        .authenticationEntryPoint(
//                                (request, response, exception) ->
//                                        response.sendError(401)
//                        )
//                );
//
//    // Build and return the configured security filter chain.
//        return http.build();
//    }
//}
//
////Big Picture
////
//// security rules say:
////
////Plain Text
////POST /api/auth/register
////↓
////Allowed for everyone
//// 
////Internal error dispatches
////↓
////Allowed
//// 
////Everything else
////        ↓
////Must be authenticated
//// 
////Don't use default login page
////Don't use HTTP Basic popup
////Return 401 when not authenticated
////
////That's the entire purpose of this class. It creates the chain of security filters that every incoming request passes through before reaching your controllers.