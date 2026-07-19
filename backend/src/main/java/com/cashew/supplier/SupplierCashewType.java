package com.cashew.supplier;

import com.cashew.cashew.CashewType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "supplier_cashew_types")
public class SupplierCashewType {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "supplier_id")
  private Supplier supplier;

  @ManyToOne(optional = false)
  @JoinColumn(name = "cashew_type_id")
  private CashewType cashewType;

  @Column(name = "added_at", nullable = false, updatable = false)
  private LocalDateTime addedAt;

  @Column(name = "price_per_kg", nullable = false, updatable = true)
  private Double pricePerKg;

  @PrePersist
  protected void onCreate() {
    addedAt = LocalDateTime.now();
  }

  public SupplierCashewType() {}

  public SupplierCashewType(Supplier supplier, CashewType cashewType) {
    this.supplier = supplier;
    this.cashewType = cashewType;
    this.pricePerKg = 0.0;
  }

  public Long getId() {
    return id;
  }

  public Supplier getSupplier() {
    return supplier;
  }

  public void setSupplier(Supplier supplier) {
    this.supplier = supplier;
  }

  public CashewType getCashewType() {
    return cashewType;
  }

  public void setCashewType(CashewType cashewType) {
    this.cashewType = cashewType;
  }

  public void setPricePerKg(Double pricePerKg) {
    this.pricePerKg = pricePerKg;
  }

  public Double getPricePerKg() {
    return pricePerKg;
  }

  public LocalDateTime getAddedAt() {
    return addedAt;
  }
}
