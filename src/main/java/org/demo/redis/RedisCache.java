package org.demo.redis;

import io.quarkus.logging.Log;
import io.quarkus.redis.client.RedisClient;
import io.vertx.core.json.Json;
import io.vertx.redis.client.Response;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.demo.entity.Dispatch;

import java.util.List;

@ApplicationScoped
public class RedisCache {
  @Inject
  RedisClient redis;

  public Dispatch getFromRedis(String key) {
    Log.infof("Buscando dispatch con clave Redis: %s", key);
    Response response = redis.get(key);

    if (response != null) {
      Log.info("Dispatch encontrado en Redis");
      return Json.decodeValue(response.toString(), Dispatch.class);
    }

    Log.info("Dispatch no encontrado en Redis");
    return null;
  }

  public String buildRedisKey(Long id) {
    return "dispatch:" + id;
  }

  public void cacheInRedis(String key, Dispatch dispatch) {
    String value = Json.encode(dispatch);
    //redis.set(List.of(key, value));
    redis.setex(key, "20", value);
    Log.info("Dispatch cacheado en Redis desde BD");
  }

}
