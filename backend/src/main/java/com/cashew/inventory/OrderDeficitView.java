package com.cashew.inventory;

/**
 * Per-cashew-type deficit for outstanding (ORDERED) customer demand: how much is still ordered, how
 * much is available on hand, and how much more is required to fulfill it ({@code max(0, ordered -
 * available)}).
 */
public record OrderDeficitView(
    Long cashewTypeId,
    String cashewName,
    double quantityOrdered,
    double quantityAvailable,
    double quantityRequired) {}
