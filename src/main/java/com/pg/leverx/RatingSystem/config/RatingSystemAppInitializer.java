package com.pg.leverx.RatingSystem.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRegistration;
import org.springframework.web.WebApplicationInitializer;
import org.springframework.web.context.ContextLoaderListener;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.filter.DelegatingFilterProxy;
import org.springframework.web.servlet.DispatcherServlet;

public class RatingSystemAppInitializer implements WebApplicationInitializer {
    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext();
        context.getEnvironment().setActiveProfiles("dev");
        context.register(AppConfig.class);
        context.register(JpaConfig.class);
        context.register(WebMvcConfig.class);
        context.register(SecurityConfig.class);
        context.register(CacheConfig.class);

        servletContext.addListener(new ContextLoaderListener(context));

        ServletRegistration.Dynamic servlet = servletContext.addServlet(
                "app", new DispatcherServlet(context)
        );
        servlet.setLoadOnStartup(1);
        servlet.addMapping("/");

        servletContext.addFilter(
                "securityFilter",
                new DelegatingFilterProxy("springSecurityFilterChain")
        ).addMappingForUrlPatterns(null, false, "/*");
    }
}
