package org.demo.deserialization;

import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;
import org.demo.dto.OrderCancelledEvent;
import org.demo.dto.OrderCreatedEvent;

public class OrderCancelledEventDeserializer extends ObjectMapperDeserializer<OrderCancelledEvent> {
  public OrderCancelledEventDeserializer() {
    super(OrderCancelledEvent.class);
  }
}
