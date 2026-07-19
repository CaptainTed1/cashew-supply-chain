package com.cashew.controller;

/**
 * Single source of truth for the REST base path and per-resource prefixes. Controllers reference
 * these in {@code @RequestMapping}, and {@code PublicEndpoint} builds its allow-list from them, so
 * changing the API prefix is a one-line edit. Values are compile-time constants so they are valid
 * in annotations.
 */
public final class ApiPaths {

  private ApiPaths() {}

  public static final String API = "/api";

  public static final String AUTH = API + "/auth";
  public static final String USERS = API + "/users";
  public static final String SUPPLIERS = API + "/suppliers";
  public static final String CASHEW_TYPES = API + "/cashew-types";
  public static final String PURCHASE_BATCHES = API + "/purchase-batches";
  public static final String CUSTOMERS = API + "/customers";
  public static final String CUSTOMER_ORDERS = API + "/customer-orders";
  public static final String INVENTORY = API + "/inventory";
  public static final String HEALTH = API + "/health";
}
