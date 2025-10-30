package com.example.ratingapi.security;

import org.springframework.http.HttpMethod;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

//Tells Spring this class contains configuration code 

@Configuration
//Enables Spring Security for the app 
@EnableWebSecurity
//Custom config class -- This is where you define how your custom security should work.
public class SecurityConfig {
    //Injecting the custom Jwt Filter
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }
    @Bean 
    //This method returns the security rules and filters for the app.
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        //CSRF -- Cross-Site request Forgery. Not needed for REST APIs with JWT so disabled.
        System.out.println("🔐 SecurityConfig filterChain initialized"); 
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            //here, defining what endpoints are open
            .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.POST,"/assets/*/ratings").authenticated().anyRequest().permitAll())
            //this happens if the token is missing or bad
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, ex2) -> res.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"))
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
    
    
}
