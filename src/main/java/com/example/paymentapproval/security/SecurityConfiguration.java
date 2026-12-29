package com.example.paymentapproval.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfiguration {
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean UserDetailsService userDetailsService(Environment env,PasswordEncoder encoder){
        String employeeName=required(env,"APP_EMPLOYEE_USERNAME"); String employeePassword=required(env,"APP_EMPLOYEE_PASSWORD");
        String managerName=required(env,"APP_MANAGER_USERNAME"); String managerPassword=required(env,"APP_MANAGER_PASSWORD");
        if(employeeName.equals(managerName)) throw new IllegalStateException("Employee and manager usernames must be different.");
        return new InMemoryUserDetailsManager(
                User.withUsername(employeeName).password(encoder.encode(employeePassword)).roles("EMPLOYEE").build(),
                User.withUsername(managerName).password(encoder.encode(managerPassword)).roles("EMPLOYEE","MANAGER").build());
    }
    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http)throws Exception{
        return http.csrf(csrf->csrf.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a->a.requestMatchers("/api/health").permitAll()
                        .requestMatchers("/api/approvals/**").hasRole("MANAGER")
                        .requestMatchers("/api/payments/**").authenticated().anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults()).build();
    }
    private static String required(Environment env,String name){String value=env.getProperty(name);if(value==null||value.isBlank())throw new IllegalStateException("Set "+name+" environment variable before starting the application.");return value;}
}
