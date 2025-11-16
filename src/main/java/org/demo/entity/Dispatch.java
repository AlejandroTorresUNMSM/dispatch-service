package org.demo.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.demo.dto.DispatchStatus;
import org.demo.dto.OrderStatus;

import java.time.LocalDateTime;

@Entity
public class Dispatch extends PanacheEntity {
  public Long orderId;
  public Long clientId;
  @Enumerated(EnumType.STRING)
  public DispatchStatus status;
  public String trackingCode;
  public String createdAt;

  public static Dispatch findByTrackingCode(Long orderId){
    return find("orderId", orderId).firstResult();
  }
}