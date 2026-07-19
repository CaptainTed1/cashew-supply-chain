package com.cashew.batches;

import com.cashew.cashew.CashewType;
import com.cashew.common.UserOwned;
import com.cashew.supplier.Supplier;
import com.cashew.user.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "batches")
public class PurchaseBatch implements UserOwned {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "batch_code", nullable = false, unique = true, length = 50)
  private String batchCode;

  @ManyToOne(optional = false)
  @JoinColumn(name = "user_id")
  private User user;

  @ManyToOne(optional = false)
  @JoinColumn(name = "supplier_id")
  private Supplier supplier;

  @ManyToOne(optional = false)
  @JoinColumn(name = "cashew_type_id")
  private CashewType cashewType;

  @Column(name = "quantity", nullable = false)
  private Double quantityKg;

  @Column(name = "unit_buy_price")
  private BigDecimal pricePerKg;

  @Column(name = "total_amount")
  private BigDecimal totalAmount;

  @Column(name = "batch_date", nullable = false)
  private LocalDate purchaseDate;

  @Column(length = 500)
  private String notes;

  @Column(nullable = false)
  private String status = BatchStatus.ORDERED.name();

  @Column(name = "transport_mode", length = 20)
  private String transportMode;

  @Column(name = "transport_cost")
  private BigDecimal transportCost;

  @Column(name = "transporter_name", length = 120)
  private String transporterName;

  @Column(name = "vehicle_number", length = 40)
  private String vehicleNumber;

  @Column(name = "transport_contact", length = 20)
  private String transportContact;

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  @PrePersist
  protected void onCreate() {
    createdAt = LocalDateTime.now();
    updatedAt = LocalDateTime.now();
  }

  @PreUpdate
  protected void onUpdate() {
    updatedAt = LocalDateTime.now();
  }

  public PurchaseBatch() {}

  public Long getId() {
    return id;
  }

  public String getBatchCode() {
    return batchCode;
  }

  public void setBatchCode(String batchCode) {
    this.batchCode = batchCode;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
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

  public LocalDate getPurchaseDate() {
    return purchaseDate;
  }

  public void setPurchaseDate(LocalDate purchaseDate) {
    this.purchaseDate = purchaseDate;
  }

  public String getNotes() {
    return notes;
  }

  public void setNotes(String notes) {
    this.notes = notes;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getTransportMode() {
    return transportMode;
  }

  public void setTransportMode(String transportMode) {
    this.transportMode = transportMode;
  }

  public BigDecimal getTransportCost() {
    return transportCost;
  }

  public void setTransportCost(BigDecimal transportCost) {
    this.transportCost = transportCost;
  }

  public String getTransporterName() {
    return transporterName;
  }

  public void setTransporterName(String transporterName) {
    this.transporterName = transporterName;
  }

  public String getVehicleNumber() {
    return vehicleNumber;
  }

  public void setVehicleNumber(String vehicleNumber) {
    this.vehicleNumber = vehicleNumber;
  }

  public String getTransportContact() {
    return transportContact;
  }

  public void setTransportContact(String transportContact) {
    this.transportContact = transportContact;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }
}
