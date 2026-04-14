package com.library.resource;

import com.library.dto.ApiResponse;
import com.library.dto.statistics.*;
import com.library.service.StatisticsService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/statistics")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StatisticsResource {

    @Inject
    StatisticsService statisticsService;

    @GET
    @Path("/popular-books")
    public Response getPopularBooks(@QueryParam("topN") Integer topN) {
        List<PopularBookDTO> books = statisticsService.getPopularBooks(topN);
        return Response.ok(ApiResponse.success(books)).build();
    }

    @GET
    @Path("/borrow-trends")
    public Response getBorrowTrends(
            @QueryParam("period") @DefaultValue("year-month") String period,
            @QueryParam("months") @DefaultValue("12") Integer months) {
        List<BorrowTrendDTO> trends = statisticsService.getBorrowTrends(period, months);
        return Response.ok(ApiResponse.success(trends)).build();
    }

    @GET
    @Path("/category-distribution")
    public Response getCategoryDistribution() {
        List<CategoryDistributionDTO> distribution = statisticsService.getCategoryDistribution();
        return Response.ok(ApiResponse.success(distribution)).build();
    }

    @GET
    public Response getLibraryStatistics() {
        LibraryStatisticsDTO stats = statisticsService.getLibraryStatistics();
        return Response.ok(ApiResponse.success(stats)).build();
    }
}
