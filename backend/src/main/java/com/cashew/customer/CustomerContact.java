package com.cashew.customer;

import jakarta.persistence.*;

/**
 * A contact person belonging to a customer. Persisted only through the owning {@link Customer}'s
 * cascade; the list is replaced wholesale on update.
 */
@Entity
@Table(name = "customer_contacts")
public class CustomerContact {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  @JoinColumn(name = "customer_id")
  private Customer customer;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(length = 20)
  private String phone;

  public CustomerContact() {}

  public CustomerContact(Customer customer, String name, String phone) {
    this.customer = customer;
    this.name = name;
    this.phone = phone;
  }

  public Long getId() {
    return id;
  }

  public Customer getCustomer() {
    return customer;
  }

  public void setCustomer(Customer customer) {
    this.customer = customer;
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
