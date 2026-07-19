package com.cashew.order;

import com.cashew.cashew.CashewType;
import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * A single line of a {@link CustomerOrder}: a cashew type, quantity assigned, and unit price.
 * Persisted only through the owning order's cascade.
 */
@Entity
@Table(name = "customer_order_items")
public class CustomerOrderItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "order_id")
  private CustomerOrder order;

  @ManyToOne(optional = false)
  @JoinColumn(name = "cashew_type_id")
  private CashewType cashewType;

  @Column(name = "quantity", nullable = false)
  private Double quantityKg;

  @Column(name = "unit_sale_price")
  private BigDecimal pricePerKg;

  @Column(name = "total_amount")
  private BigDecimal totalAmount;

  public CustomerOrderItem() {}

  public Long getId() {
    return id;
  }

  public CustomerOrder getOrder() {
    return order;
  }

  public void setOrder(CustomerOrder order) {
    this.order = order;
  }

  public CashewType getCashewType() {
    return cashewType;
  }

  public void setCashewType(CashewType cashewType) {
    this.cashewType = cashewType;
  }

  public Double getQuantityKg() {
    return quantityKg;
  }

  public void setQuantityKg(Double quantityKg) {
    this.quantityKg = quantityKg;
  }

  public BigDecimal getPricePerKg() {
    return pricePerKg;
  }

  public void setPricePerKg(BigDecimal pricePerKg) {
    this.pricePerKg = pricePerKg;
  }

  public BigDecimal getTotalAmount() {
    return totalAmount;
  }

  public void setTotalAmount(BigDecimal totalAmount) {
    this.totalAmount = totalAmount;
  }
}
