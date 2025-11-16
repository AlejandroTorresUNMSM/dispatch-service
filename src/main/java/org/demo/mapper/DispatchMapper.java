package org.demo.mapper;

import org.demo.dto.OrderCreatedEvent;
import org.demo.entity.Dispatch;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Mapper
public interface DispatchMapper {
  DispatchMapper INSTANCE = Mappers.getMapper(DispatchMapper.class);

  @Mapping(target = "trackingCode", expression = "java(createTracking(orderRequest))")
  Dispatch orderRequestToDispatchPending(OrderCreatedEvent orderRequest);

  @Named("getTracking")
  default String createTracking(OrderCreatedEvent event) {
    String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    return today.concat(String.valueOf(event.getOrderId())).concat(String.valueOf(event.getClientId()));
  }
}
