package com.library.resource;

import com.library.dto.ApiResponse;
import com.library.dto.BorrowRecordDTO;
import com.library.dto.CreateBorrowRequest;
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
    public Response createBorrow(@Valid CreateBorrowRequest request) {
        BorrowRecordDTO record = borrowService.createBorrowRecord(request);
        return Response.status(Response.Status.CREATED)
                .entity(ApiResponse.success("Book borrowed successfully", record))
                .build();
    }

    @PUT
    @Path("/{id}/return")
    public Response returnBook(@PathParam("id") Long id) {
        BorrowRecordDTO record = borrowService.returnBook(id);
        String message = record.getOverdueFee() != null && record.getOverdueFee().doubleValue() > 0
                ? "Book returned successfully. Overdue fee: $" + record.getOverdueFee()
                : "Book returned successfully";
        return Response.ok(ApiResponse.success(message, record)).build();
    }

    @GET
    @Path("/user/{userId}")
    public Response findByUserId(@PathParam("userId") Long userId) {
        List<BorrowRecordDTO> records = borrowService.findByUserId(userId);
        return Response.ok(ApiResponse.success(records)).build();
    }

    @GET
    @Path("/user/{userId}/active")
    public Response findActiveByUserId(@PathParam("userId") Long userId) {
        List<BorrowRecordDTO> records = borrowService.findActiveByUserId(userId);
        return Response.ok(ApiResponse.success(records)).build();
    }

    @GET
    @Path("/{id}")
    public Response findById(@PathParam("id") Long id) {
        BorrowRecordDTO record = borrowService.findById(id);
        return Response.ok(ApiResponse.success(record)).build();
    }

    @GET
    public Response findAll() {
        List<BorrowRecordDTO> records = borrowService.findAll();
        return Response.ok(ApiResponse.success(records)).build();
    }
}
