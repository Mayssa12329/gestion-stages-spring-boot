package tn.iit.stages.controllers.mvc;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SsrWebConfig implements WebMvcConfigurer {

    private final SsrAuthInterceptor ssrAuthInterceptor;

    public SsrWebConfig(SsrAuthInterceptor ssrAuthInterceptor) {
        this.ssrAuthInterceptor = ssrAuthInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(ssrAuthInterceptor)
                .addPathPatterns("/admin/**", "/enseignant/**", "/etudiant/**");
    }
}