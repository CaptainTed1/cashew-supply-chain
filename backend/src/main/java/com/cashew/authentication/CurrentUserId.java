package com.cashew.authentication;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Resolves to the authenticated user's id (the {@code authenticatedUserId} request attribute set by
 * {@link JwtAuthenticationFilter}). Use on a {@code Long} controller parameter instead of taking
 * {@code HttpServletRequest} and calling {@link CurrentUserProvider} by hand.
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
public @interface CurrentUserId {}
