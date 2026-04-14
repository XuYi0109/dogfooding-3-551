package com.library.resource;

import com.library.dto.ApiResponse;
import com.library.dto.CategoryDTO;
import com.library.service.CategoryService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/categories")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoryResource {

    @Inject
    CategoryService categoryService;

    @GET
    public Response findAll() {
        List<CategoryDTO> categories = categoryService.findAll();
        return Response.ok(ApiResponse.success(categories)).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        CategoryDTO category = categoryService.findById(id);
        return Response.ok(ApiResponse.success(category)).build();
    }

    @POST
    public Response create(@Valid CategoryDTO categoryDTO) {
        CategoryDTO created = categoryService.create(categoryDTO);
        return Response.status(Response.Status.CREATED)
                .entity(ApiResponse.success("Category created successfully", created))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, @Valid CategoryDTO categoryDTO) {
        CategoryDTO updated = categoryService.update(id, categoryDTO);
        return Response.ok(ApiResponse.success("Category updated successfully", updated)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        categoryService.delete(id);
        return Response.ok(ApiResponse.success("Category deleted successfully", null)).build();
    }
}
