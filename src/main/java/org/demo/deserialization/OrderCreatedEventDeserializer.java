package org.demo.deserialization;

import io.quarkus.kafka.client.serialization.ObjectMapperDeserializer;
import org.demo.dto.OrderCreatedEvent;

public class OrderCreatedEventDeserializer extends ObjectMapperDeserializer<OrderCreatedEvent> {
  public OrderCreatedEventDeserializer() {
    super(OrderCreatedEvent.class);
  }
}
