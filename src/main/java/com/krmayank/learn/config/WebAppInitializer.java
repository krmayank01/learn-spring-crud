package com.krmayank.learn.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

/**
 * Replaces web.xml entirely.
 *
 * <p>The Servlet container (e.g. Tomcat) picks this class up automatically because it implements
 * {@link org.springframework.web.WebApplicationInitializer}, which is discovered via Java's
 * {@link java.util.ServiceLoader} mechanism through Spring's
 * {@code SpringServletContainerInitializer}.
 */
public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    /** Root (non-web) application context — none needed for this simple app. */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return null;
    }

    /** Web/MVC application context configuration. */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[] {AppConfig.class};
    }

    /** Map the DispatcherServlet to handle every URL. */
    @Override
    protected String[] getServletMappings() {
        return new String[] {"/"};
    }
}
