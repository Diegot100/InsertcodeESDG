package cl.insercode.camaras.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final ControlAcceso controlAcceso;

    public WebConfig(ControlAcceso controlAcceso) {
        this.controlAcceso = controlAcceso;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(controlAcceso).addPathPatterns("/api/**");
    }
}
