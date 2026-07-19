package com.cashew.controller;

import java.util.List;

/**
 * Standard success envelope for every body-bearing response.
 *
 * <p>{@code data} is the resource (or list of resources). {@code pagination} is {@code null} for a
 * single resource and populated for collections. There is intentionally no {@code success} flag —
 * the HTTP status line conveys the outcome. Resource-less mutations (delete/logout) return 204 No
 * Content instead of this envelope.
 *
 * @param <T> the payload type
 */
public class DataResponse<T> {

  private T data;
  private PaginationMeta pagination;

  public DataResponse() {}

  public DataResponse(T data, PaginationMeta pagination) {
    this.data = data;
    this.pagination = pagination;
  }

  /** Single resource; {@code pagination} is {@code null}. */
  public static <T> DataResponse<T> of(T data) {
    return new DataResponse<>(data, null);
  }

  /** Collection returned as a single full page (current phase, no real paging yet). */
  public static <T> DataResponse<List<T>> ofFullList(List<T> content) {
    return new DataResponse<>(content, PaginationMeta.singlePage(content.size()));
  }

  public T getData() {
    return data;
  }

  public void setData(T data) {
    this.data = data;
  }

  public PaginationMeta getPagination() {
    return pagination;
  }

  public void setPagination(PaginationMeta pagination) {
    this.pagination = pagination;
  }
}
