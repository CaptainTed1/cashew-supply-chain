package com.cashew.config;

import com.cashew.authentication.CurrentUserIdArgumentResolver;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.validation.Validator;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
public class WebConfig implements WebMvcConfigurer {

  private final ObjectMapper objectMapper;
  private final Validator validator;
  private final CurrentUserIdArgumentResolver currentUserIdArgumentResolver;

  public WebConfig(
      ObjectMapper objectMapper,
      Validator validator,
      CurrentUserIdArgumentResolver currentUserIdArgumentResolver) {
    this.objectMapper = objectMapper;
    this.validator = validator;
    this.currentUserIdArgumentResolver = currentUserIdArgumentResolver;
  }

  @Override
  public void configureMessageConverters(
      @SuppressWarnings("null") List<HttpMessageConverter<?>> converters) {
    MappingJackson2HttpMessageConverter jacksonConverter =
        new MappingJackson2HttpMessageConverter();
    jacksonConverter.setObjectMapper(objectMapper);
    converters.add(jacksonConverter);
  }

  @Override
  public void addResourceHandlers(@SuppressWarnings("null") ResourceHandlerRegistry registry) {
    // Serve static resources from webapp folder
    registry.addResourceHandler("/**").addResourceLocations("/");
  }

  @Override
  public void addViewControllers(@SuppressWarnings("null") ViewControllerRegistry registry) {
    // Forward root to index.html
    registry.addViewController("/").setViewName("forward:/index.html");
  }

  @Override
  public Validator getValidator() {
    return validator;
  }

  @Override
  public void addArgumentResolvers(
      @SuppressWarnings("null") List<HandlerMethodArgumentResolver> resolvers) {
    resolvers.add(currentUserIdArgumentResolver);
  }
}
