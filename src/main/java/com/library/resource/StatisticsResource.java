package com.library.resource;

import com.library.dto.ApiResponse;
import com.library.dto.BorrowTrendDTO;
import com.library.dto.CategoryStatDTO;
import com.library.dto.TopBookDTO;
import com.library.service.StatisticsService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.util.List;

@Path("/api/statistics")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StatisticsResource {

    @Inject
    StatisticsService statisticsService;

    @GET
    @Path("/top-books")
    public Response getTopBooks(
            @QueryParam("limit") @DefaultValue("10") int limit) {
        List<TopBookDTO> topBooks = statisticsService.getTopBooks(limit);
        return Response.ok(ApiResponse.success(topBooks)).build();
    }

    @GET
    @Path("/borrow-trend")
    public Response getBorrowTrend(
            @QueryParam("startDate") String startDateStr,
            @QueryParam("endDate") String endDateStr) {

        LocalDate startDate = startDateStr != null ? LocalDate.parse(startDateStr) : LocalDate.now().minusDays(30);
        LocalDate endDate = endDateStr != null ? LocalDate.parse(endDateStr) : LocalDate.now();

        List<BorrowTrendDTO> trends = statisticsService.getBorrowTrend(startDate, endDate);
        return Response.ok(ApiResponse.success(trends)).build();
    }

    @GET
    @Path("/category-stats")
    public Response getCategoryStats() {
        List<CategoryStatDTO> stats = statisticsService.getCategoryStats();
        return Response.ok(ApiResponse.success(stats)).build();
    }
}
