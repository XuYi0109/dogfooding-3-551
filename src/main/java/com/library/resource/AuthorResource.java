package com.library.resource;

import com.library.dto.ApiResponse;
import com.library.dto.AuthorDTO;
import com.library.service.AuthorService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/authors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthorResource {

    @Inject
    AuthorService authorService;

    @GET
    public Response findAll() {
        List<AuthorDTO> authors = authorService.findAll();
        return Response.ok(ApiResponse.success(authors)).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        AuthorDTO author = authorService.findById(id);
        return Response.ok(ApiResponse.success(author)).build();
    }

    @POST
    public Response create(@Valid AuthorDTO authorDTO) {
        AuthorDTO created = authorService.create(authorDTO);
        return Response.status(Response.Status.CREATED)
                .entity(ApiResponse.success("Author created successfully", created))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, @Valid AuthorDTO authorDTO) {
        AuthorDTO updated = authorService.update(id, authorDTO);
        return Response.ok(ApiResponse.success("Author updated successfully", updated)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        authorService.delete(id);
        return Response.ok(ApiResponse.success("Author deleted successfully", null)).build();
    }
}
