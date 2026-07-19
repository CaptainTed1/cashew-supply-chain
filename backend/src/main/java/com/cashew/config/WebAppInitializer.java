package com.cashew.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRegistration;
import org.h2.server.web.JakartaWebServlet;
import org.springframework.lang.NonNull;
import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.filter.DelegatingFilterProxy;
import org.springframework.web.servlet.DispatcherServlet;

public class WebAppInitializer implements WebApplicationInitializer {

  @Override
  public void onStartup(@NonNull ServletContext servletContext) throws ServletException {
    AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext();
    context.register(AppConfig.class, WebConfig.class);

    // 1. Register DispatcherServlet
    DispatcherServlet servlet = new DispatcherServlet(context);
    ServletRegistration.Dynamic registration = servletContext.addServlet("dispatcher", servlet);
    registration.setLoadOnStartup(1);
    registration.addMapping("/");

    // 2. Register CORS Filter (MUST BE BEFORE JWT FILTER)
    jakarta.servlet.FilterRegistration.Dynamic corsFilter =
        servletContext.addFilter("corsFilter", new DelegatingFilterProxy("corsFilter"));
    corsFilter.addMappingForUrlPatterns(null, false, "/*");

    // 3. Register JWT Auth Filter
    jakarta.servlet.FilterRegistration.Dynamic jwtFilter =
        servletContext.addFilter(
            "jwtAuthFilter", new DelegatingFilterProxy("jwtAuthenticationFilter"));
    jwtFilter.addMappingForUrlPatterns(null, false, "/api/*");

    // 4. Register H2 Console
    ServletRegistration.Dynamic h2Console =
        servletContext.addServlet("h2-console", new JakartaWebServlet());
    h2Console.setLoadOnStartup(2);
    h2Console.addMapping("/h2-console/*");
    h2Console.setInitParameter("webAllowOthers", "false");
    h2Console.setInitParameter("trace", "false");
  }
}
