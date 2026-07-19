package com.cashew.common;

import com.cashew.authentication.CurrentUserId;
import com.cashew.controller.DataResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Standard user-scoped CRUD endpoints (create / list / get / update / delete), wrapped in the
 * single {@link DataResponse} envelope. A concrete controller extends this, declares its type-level
 * {@code @RequestMapping} path, supplies a {@link UserScopedCrudService} and {@link Mapper}, and
 * adds only resource-specific endpoints. Resources with divergent write semantics simply don't
 * extend it.
 *
 * @param <E> the entity type
 * @param <REQ> the create/update request DTO type
 * @param <RES> the response DTO type
 */
public abstract class UserScopedCrudController<E extends UserOwned, REQ, RES> {

  protected final UserScopedCrudService<E> service;
  protected final Mapper<E, REQ, RES> mapper;

  protected UserScopedCrudController(UserScopedCrudService<E> service, Mapper<E, REQ, RES> mapper) {
    this.service = service;
    this.mapper = mapper;
  }

  @PostMapping
  public ResponseEntity<DataResponse<RES>> create(
      @Valid @RequestBody REQ request, @CurrentUserId Long userId) {
    E created = service.create(userId, mapper.toEntity(request));
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(DataResponse.of(mapper.toResponse(created)));
  }

  @GetMapping
  public ResponseEntity<DataResponse<List<RES>>> list(@CurrentUserId Long userId) {
    List<RES> body = service.list(userId).stream().map(mapper::toResponse).toList();
    return ResponseEntity.ok(DataResponse.ofFullList(body));
  }

  @GetMapping("/{id}")
  public ResponseEntity<DataResponse<RES>> get(@PathVariable Long id, @CurrentUserId Long userId) {
    return ResponseEntity.ok(DataResponse.of(mapper.toResponse(service.get(userId, id))));
  }

  @PutMapping("/{id}")
  public ResponseEntity<DataResponse<RES>> update(
      @PathVariable Long id, @Valid @RequestBody REQ request, @CurrentUserId Long userId) {
    E updated = service.update(userId, id, entity -> mapper.applyUpdate(request, entity));
    return ResponseEntity.ok(DataResponse.of(mapper.toResponse(updated)));
  }
}
