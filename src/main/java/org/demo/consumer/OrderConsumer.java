package org.demo.consumer;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.demo.dto.DispatchStatus;
import org.demo.dto.OrderCancelledEvent;
import org.demo.dto.OrderCreatedEvent;
import org.demo.entity.Dispatch;
import org.demo.mapper.DispatchMapper;
import org.eclipse.microprofile.reactive.messaging.Incoming;

import java.time.LocalDateTime;

@ApplicationScoped
public class OrderConsumer {

  @Incoming("orders-in")
  @Transactional
  public void consume(OrderCreatedEvent event) {
    Log.infof("📦 Recibido evento de orden id: %s", event.orderId);

    if (event.getOrderStatus() == null || !"CONFIRMED".equals(event.getOrderStatus().name())) {
      Log.info("Orden no confirmada — no se crea despacho");
      return;
    }
    Dispatch dispatch = DispatchMapper.INSTANCE.orderRequestToDispatchPending(event);
    dispatch.status = DispatchStatus.CREATED;
    dispatch.createdAt = String.valueOf(LocalDateTime.now());
    Dispatch.persist(dispatch);

    Log.infof("Despacho creado para la orden %s", event.orderId);
  }

  @Incoming("orders-cancel")
  @Transactional
  public void consumeCancel(OrderCancelledEvent event) {
    Log.infof("Recibido evento cancelacion orderId: %s", event.orderId);

    Dispatch dispatch = Dispatch.findByTrackingCode(event.orderId);

    if(dispatch == null){
      Log.info("Numero de orden no existe");
    }else {
      dispatch.status = DispatchStatus.CANCELLED;
      Dispatch.persist(dispatch);
      Log.info("Dispatch cancelado con exito");

    }
  }
}