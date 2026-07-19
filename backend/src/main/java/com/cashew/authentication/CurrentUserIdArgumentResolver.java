package com.cashew.authentication;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

/**
 * Binds {@code @CurrentUserId Long} controller parameters to the authenticated user's id, replacing
 * the per-method {@code currentUserProvider.getCurrentUserId(request)} boilerplate.
 */
@Component
public class CurrentUserIdArgumentResolver implements HandlerMethodArgumentResolver {

  private final CurrentUserProvider currentUserProvider;

  public CurrentUserIdArgumentResolver(CurrentUserProvider currentUserProvider) {
    this.currentUserProvider = currentUserProvider;
  }

  @Override
  public boolean supportsParameter(MethodParameter parameter) {
    return parameter.hasParameterAnnotation(CurrentUserId.class)
        && Long.class.equals(parameter.getParameterType());
  }

  @Override
  public Object resolveArgument(
      MethodParameter parameter,
      ModelAndViewContainer mavContainer,
      NativeWebRequest webRequest,
      WebDataBinderFactory binderFactory) {
    HttpServletRequest request = webRequest.getNativeRequest(HttpServletRequest.class);
    return currentUserProvider.getCurrentUserId(request);
  }
}
