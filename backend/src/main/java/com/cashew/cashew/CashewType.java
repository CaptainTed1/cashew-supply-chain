package com.cashew.cashew;

import com.cashew.common.UserOwned;
import com.cashew.user.User;
import jakarta.persistence.*;

@Entity
@Table(name = "cashew_types")
public class CashewType implements UserOwned {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, length = 100)
  private String name;

  @Column(length = 500)
  private String description;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private User user;

  @Column(name = "is_default", nullable = false)
  private boolean defaultType = false;

  public CashewType() {}

  public CashewType(String name) {
    this.name = name;
  }

  public Long getId() {
    return id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public boolean isDefaultType() {
    return defaultType;
  }

  public void setDefaultType(boolean defaultType) {
    this.defaultType = defaultType;
  }
}
