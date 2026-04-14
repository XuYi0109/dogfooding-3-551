package com.library.resource;

import com.library.dto.ApiResponse;
import com.library.dto.BookDTO;
import com.library.service.BookService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/books")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookResource {

    @Inject
    BookService bookService;

    @GET
    public Response findAll() {
        List<BookDTO> books = bookService.findAll();
        return Response.ok(ApiResponse.success(books)).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        BookDTO book = bookService.findById(id);
        return Response.ok(ApiResponse.success(book)).build();
    }

    @GET
    @Path("/search")
    public Response searchByTitle(@QueryParam("title") String title) {
        List<BookDTO> books = bookService.searchByTitle(title);
        return Response.ok(ApiResponse.success(books)).build();
    }

    @GET
    @Path("/author/{authorId}")
    public Response findByAuthor(@PathParam("authorId") Long authorId) {
        List<BookDTO> books = bookService.findByAuthor(authorId);
        return Response.ok(ApiResponse.success(books)).build();
    }

    @GET
    @Path("/category/{categoryId}")
    public Response findByCategory(@PathParam("categoryId") Long categoryId) {
        List<BookDTO> books = bookService.findByCategory(categoryId);
        return Response.ok(ApiResponse.success(books)).build();
    }

    @POST
    public Response create(@Valid BookDTO bookDTO) {
        BookDTO created = bookService.create(bookDTO);
        return Response.status(Response.Status.CREATED)
                .entity(ApiResponse.success("Book created successfully", created))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, @Valid BookDTO bookDTO) {
        BookDTO updated = bookService.update(id, bookDTO);
        return Response.ok(ApiResponse.success("Book updated successfully", updated)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        bookService.delete(id);
        return Response.ok(ApiResponse.success("Book deleted successfully", null)).build();
    }
}
