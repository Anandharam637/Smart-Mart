package com.smartsupermarket;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * ServletInitializer allows the application to be deployed as a WAR file
 * into an external Apache Tomcat 10.1+ server instance.
 */
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(SmartSupermarketApplication.class);
    }
}
