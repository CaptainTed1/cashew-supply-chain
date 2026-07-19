package com.cashew.customer;

import com.cashew.common.Deactivatable;
import com.cashew.common.UserOwned;
import com.cashew.user.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * A customer to whom cashews are assigned out of inventory. Shaped like {@link
 * com.cashew.supplier.Supplier}: owner-scoped, soft-deactivated via the {@code active} flag, with a
 * replaceable collection of contact persons.
 */
@Entity
@Table(name = "customers")
public class Customer implements UserOwned, Deactivatable {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 100)
  private String name;

  @ManyToOne(optional = false)
  @JoinColumn(name = "user_id")
  private User user;

  @Column(length = 200)
  private String address;

  @Column(length = 100)
  private String city;

  @Column(length = 50)
  private String state;

  @Column(length = 20)
  private String pincode;

  @Column(length = 100)
  private String email;

  @Column(nullable = false)
  private boolean active = true;

  @Column(name = "created_at", nullable = false, updatable = false)
  private LocalDateTime createdAt;

  @Column(name = "updated_at")
  private LocalDateTime updatedAt;

  // EAGER: contacts are always serialized with the customer in CustomerResponse,
  // which is built in the controller after the session closes. Only one eager bag
  // on this entity, so no MultipleBagFetchException.
  @OneToMany(
      mappedBy = "customer",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.EAGER)
  private List<CustomerContact> contacts = new ArrayList<>();

  @PrePersist
  protected void onCreate() {
    createdAt = LocalDateTime.now();
    updatedAt = LocalDateTime.now();
  }

  @PreUpdate
  protected void onUpdate() {
    updatedAt = LocalDateTime.now();
  }

  public Customer() {}

  @Override
  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  @Override
  public User getUser() {
    return user;
  }

  @Override
  public void setUser(User user) {
    this.user = user;
  }

  public String getAddress() {
    return address;
  }

  public void setAddress(String address) {
    this.address = address;
  }

  public String getCity() {
    return city;
  }

  public void setCity(String city) {
    this.city = city;
  }

  public String getState() {
    return state;
  }

  public void setState(String state) {
    this.state = state;
  }

  public String getPincode() {
    return pincode;
  }

  public void setPincode(String pincode) {
    this.pincode = pincode;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public boolean isActive() {
    return active;
  }

  public void setActive(boolean active) {
    this.active = active;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public LocalDateTime getUpdatedAt() {
    return updatedAt;
  }

  public List<CustomerContact> getContacts() {
    return contacts;
  }

  /** Replaces all contacts (clear + re-add) so orphanRemoval deletes the old rows. */
  public void replaceContacts(List<CustomerContact> newContacts) {
    contacts.clear();
    if (newContacts != null) {
      for (CustomerContact contact : newContacts) {
        contact.setCustomer(this);
        contacts.add(contact);
      }
    }
  }
}
