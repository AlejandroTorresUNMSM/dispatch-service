package org.demo.consumer;

import io.quarkus.hibernate.orm.panache.Panache;
import io.quarkus.logging.Log;
import io.quarkus.redis.datasource.ReactiveRedisDataSource;
import io.quarkus.redis.datasource.keys.ReactiveKeyCommands;
import io.quarkus.redis.datasource.value.ReactiveValueCommands;
import io.quarkus.redis.datasource.value.ValueCommands;
import io.smallrye.mutiny.Uni;
import io.vertx.core.json.Json;
import io.quarkus.redis.client.RedisClient;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.demo.dto.DispatchStatus;
import org.demo.dto.OrderCancelledEvent;
import org.demo.dto.OrderCreatedEvent;
import org.demo.entity.Dispatch;
import org.demo.mapper.DispatchMapper;
import org.eclipse.microprofile.reactive.messaging.Incoming;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class OrderConsumer {

  @Inject
  RedisClient redis;

  @Incoming("orders-in")
  @Transactional
  public void consume(OrderCreatedEvent event) {
    Log.infof("📦 Recibido evento de orden id: %s", event.orderId);

    if (event.getOrderStatus() == null || !"CONFIRMED".equals(event.getOrderStatus().name())) {
      Log.info("Orden no confirmada — no se crea despacho");
      return;
    }

    Dispatch dispatch = DispatchMapper.INSTANCE.orderRequestToDispatchPending(event);
    dispatch.status = DispatchStatus.PENDING;
    dispatch.createdAt = String.valueOf(LocalDateTime.now());

    Dispatch.persist(dispatch);
    Panache.getEntityManager().flush();

    Log.info("ID generado: " + dispatch.id);

    writeRedis(dispatch);
  }

  @Incoming("orders-cancel")
  @Transactional
  public void consumeCancel(OrderCancelledEvent event) {
    Log.infof("Recibido evento cancelación orderId: %s", event.orderId);

    Dispatch dispatch = Dispatch.findByTrackingCode(event.orderId);

    if (dispatch == null) {
      Log.info("Número de orden no existe");
    } else {
      dispatch.status = DispatchStatus.CANCELLED;
      Dispatch.persist(dispatch);
      Log.info("Dispatch cancelado con éxito");
      writeRedis(dispatch);
    }
  }

  private void writeRedis(Dispatch dispatch){
    String key = "dispatch:" + dispatch.id;
    String value = Json.encode(dispatch);

    //redis.set(List.of(key, value));
    redis.setex(key, "20", value);
    Log.infof("Despacho creado y cacheado en Redis con clave: %s", key);
  }
}