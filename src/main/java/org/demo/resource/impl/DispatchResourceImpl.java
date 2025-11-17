package org.demo.resource.impl;

import io.quarkus.logging.Log;
import io.quarkus.redis.client.RedisClient;
import io.vertx.core.json.Json;
import io.vertx.redis.client.Response;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.AllArgsConstructor;
import org.demo.entity.Dispatch;
import org.demo.redis.RedisCache;
import org.demo.resource.DispatchResource;

import java.util.List;

@ApplicationScoped
@AllArgsConstructor
public class DispatchResourceImpl implements DispatchResource {
  @Inject
  RedisCache redisCache;

  @Override
  public List<Dispatch> getAll() {
    Log.info("DispatchResourceImpl -> Trayendo todos los despachos");
    return Dispatch.listAll();
  }

  @Override
  public Dispatch getById(Long id) {
    String key = redisCache.buildRedisKey(id);

    Dispatch cachedDispatch = redisCache.getFromRedis(key);
    if (cachedDispatch != null) {
      return cachedDispatch;
    }

    Dispatch dispatch = Dispatch.findById(id);
    if (dispatch != null) {
      redisCache.cacheInRedis(key, dispatch);
    } else {
      Log.infof("Dispatch con id %d no encontrado en BD", id);
    }

    return dispatch;
  }

}
