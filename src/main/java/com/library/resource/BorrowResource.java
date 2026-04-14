package com.library.resource;

import com.library.dto.ApiResponse;
import com.library.dto.BorrowDTO;
import com.library.dto.BorrowRequestDTO;
import com.library.service.BorrowService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/borrow")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BorrowResource {

    @Inject
    BorrowService borrowService;

    @POST
    public Response createBorrow(@Valid BorrowRequestDTO request) {
        BorrowDTO borrow = borrowService.createBorrow(request);
        return Response.status(Response.Status.CREATED)
                .entity(ApiResponse.success("Book borrowed successfully", borrow))
                .build();
    }

    @PUT
    @Path("/{id}/return")
    public Response returnBook(@PathParam("id") Long id) {
        BorrowDTO borrow = borrowService.returnBook(id);
        return Response.ok(ApiResponse.success("Book returned successfully", borrow)).build();
    }

    @GET
    @Path("/user/{userId}")
    public Response findByUserId(@PathParam("userId") Long userId) {
        List<BorrowDTO> borrows = borrowService.findByUserId(userId);
        return Response.ok(ApiResponse.success(borrows)).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        BorrowDTO borrow = borrowService.findById(id);
        return Response.ok(ApiResponse.success(borrow)).build();
    }

    @GET
    public Response findAll() {
        List<BorrowDTO> borrows = borrowService.findAll();
        return Response.ok(ApiResponse.success(borrows)).build();
    }
}
