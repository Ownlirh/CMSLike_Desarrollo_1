package cibertec.pe.config;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/admin/angular/**")
                .addResourceLocations("classpath:/static/admin/angular/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(@Nullable String resourcePath, @NonNull Resource location) throws IOException {
                        Resource index = new ClassPathResource("static/admin/angular/index.html");
                        if (resourcePath == null || resourcePath.isEmpty() || resourcePath.equals("/")) {
                            return index.exists() ? index : null;
                        }
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        return index.exists() ? index : null;
                    }
                });
    }
}