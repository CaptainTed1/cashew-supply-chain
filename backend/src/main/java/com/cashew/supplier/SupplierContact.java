package com.cashew.supplier;

import jakarta.persistence.*;

/**
 * A contact person belonging to a supplier. Persisted only through the owning {@link Supplier}'s
 * cascade; the list is replaced wholesale on update.
 */
@Entity
@Table(name = "supplier_contacts")
public class SupplierContact {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "supplier_id")
  private Supplier supplier;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(length = 20)
  private String phone;

  public SupplierContact() {}

  public SupplierContact(Supplier supplier, String name, String phone) {
    this.supplier = supplier;
    this.name = name;
    this.phone = phone;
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

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getPhone() {
    return phone;
  }

  public void setPhone(String phone) {
    this.phone = phone;
  }
}
