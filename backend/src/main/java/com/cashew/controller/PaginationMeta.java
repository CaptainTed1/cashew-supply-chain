package com.cashew.controller;

import org.springframework.data.domain.Page;

/**
 * Shared pagination metadata for collection responses. Fields mirror Spring Data {@link Page} so
 * the migration to real paging is a drop-in.
 *
 * <ul>
 *   <li>{@code page} – current page index (0-based)
 *   <li>{@code size} – per-page limit (max items a page can hold)
 *   <li>{@code totalElements} – total items across all pages (equal to {@code size} only when the
 *       whole set fits a single page)
 *   <li>{@code totalPages}, {@code hasNext}, {@code hasPrevious}
 * </ul>
 */
public class PaginationMeta {

  private int page;
  private int size;
  private long totalElements;
  private int totalPages;
  private boolean hasNext;
  private boolean hasPrevious;

  public PaginationMeta() {}

  public PaginationMeta(
      int page,
      int size,
      long totalElements,
      int totalPages,
      boolean hasNext,
      boolean hasPrevious) {
    this.page = page;
    this.size = size;
    this.totalElements = totalElements;
    this.totalPages = totalPages;
    this.hasNext = hasNext;
    this.hasPrevious = hasPrevious;
  }

  /**
   * Metadata for a collection returned as a single full page (used until real paging is wired).
   * Here {@code size} equals {@code totalElements} because every item fits one page.
   */
  public static PaginationMeta singlePage(int count) {
    return new PaginationMeta(0, count, count, count == 0 ? 0 : 1, false, false);
  }

  /** Metadata mirroring a Spring Data {@link Page}, ready for when real pagination is wired. */
  public static PaginationMeta of(Page<?> page) {
    return new PaginationMeta(
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages(),
        page.hasNext(),
        page.hasPrevious());
  }

  public int getPage() {
    return page;
  }

  public void setPage(int page) {
    this.page = page;
  }

  public int getSize() {
    return size;
  }

  public void setSize(int size) {
    this.size = size;
  }

  public long getTotalElements() {
    return totalElements;
  }

  public void setTotalElements(long totalElements) {
    this.totalElements = totalElements;
  }

  public int getTotalPages() {
    return totalPages;
  }

  public void setTotalPages(int totalPages) {
    this.totalPages = totalPages;
  }

  public boolean isHasNext() {
    return hasNext;
  }

  public void setHasNext(boolean hasNext) {
    this.hasNext = hasNext;
  }

  public boolean isHasPrevious() {
    return hasPrevious;
  }

  public void setHasPrevious(boolean hasPrevious) {
    this.hasPrevious = hasPrevious;
  }
}
