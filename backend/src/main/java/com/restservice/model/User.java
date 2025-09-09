package com.restservice.model;

import jakarta.persistence.*;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "\"user\"")
public class User {

  @Id
  @UuidGenerator               // Hibernate 6 UUID generator
  @Column(columnDefinition = "uuid")
  private UUID id;

  @Column(nullable = false)
  private String type;

  @Column(nullable = false)
  private String name;

  // Let the DB default (NOW()) set this. Don't send on insert.
  @Column(name = "created_date", nullable = false, updatable = false, insertable = false)
  private LocalDateTime createdDate;

  protected User() {} // JPA

  public User(String type, String name) {
    this.type = type;
    this.name = name;
  }

  public UUID getId() { return id; }
  public String getType() { return type; }
  public void setType(String type) { this.type = type; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public LocalDateTime getCreatedDate() { return createdDate; }
}
