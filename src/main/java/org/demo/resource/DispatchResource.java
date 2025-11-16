package org.demo.resource;


import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.demo.entity.Dispatch;

import java.util.List;

@Path("/api/dispatches")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface DispatchResource {

  @GET
  List<Dispatch> getAll();

  @GET
  @Path("/{id}")
  Dispatch getById(@PathParam("id")Long id);
}
