package com.cashew.common;

/**
 * Implemented by JPA entities that expose a Long primary key, so {@link BaseRepository} can persist
 * them generically.
 */
public interface Identifiable {
  Long getId();
}
