package com.cashew.common;

/**
 * Single mapping contract between an entity and its request/response DTOs. One implementation per
 * resource is the only place that knows how that resource's fields move between layers — reused by
 * both the generic CRUD service (create/update) and controller (response).
 *
 * @param <E> the entity type
 * @param <REQ> the request DTO type (create + update)
 * @param <RES> the response DTO type
 */
public interface Mapper<E, REQ, RES> {

  /** Builds a new entity from a create request (owner/id are set elsewhere). */
  E toEntity(REQ request);

  /** Copies the non-null fields of an update request onto an existing entity. */
  void applyUpdate(REQ request, E entity);

  /** Maps a persisted entity to its response DTO. */
  RES toResponse(E entity);
}
