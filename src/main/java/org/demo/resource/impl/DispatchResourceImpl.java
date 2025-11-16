package org.demo.resource.impl;

import io.quarkus.logging.Log;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;
import org.demo.entity.Dispatch;
import org.demo.resource.DispatchResource;

import java.util.List;

@ApplicationScoped
@AllArgsConstructor
public class DispatchResourceImpl implements DispatchResource {
  @Override
  public List<Dispatch> getAll() {
    Log.info("DispatchResourceImpl -> Trayendo todos los despachos");
    return Dispatch.listAll();
  }

  @Override
  public Dispatch getById(Long id) {
    Log.info("DispatchResourceImpl -> Trayendo dispatch por id");
    return Dispatch.findById(id);
  }
}
