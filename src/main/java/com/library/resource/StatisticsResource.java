package com.library.resource;

import com.library.dto.ApiResponse;
import com.library.dto.BorrowTrendDTO;
import com.library.dto.CategoryRatioDTO;
import com.library.dto.PopularBookDTO;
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
    public Response getPopularBooks(@QueryParam("topN") @DefaultValue("10") Integer topN) {
        List<PopularBookDTO> popularBooks = statisticsService.getPopularBooks(topN);
        return Response.ok(ApiResponse.success(popularBooks)).build();
    }

    @GET
    @Path("/borrow-trend/day")
    public Response getBorrowTrendByDay(@QueryParam("days") @DefaultValue("30") Integer days) {
        List<BorrowTrendDTO> trends = statisticsService.getBorrowTrendByDay(days);
        return Response.ok(ApiResponse.success(trends)).build();
    }

    @GET
    @Path("/borrow-trend/month")
    public Response getBorrowTrendByMonth(@QueryParam("months") @DefaultValue("12") Integer months) {
        List<BorrowTrendDTO> trends = statisticsService.getBorrowTrendByMonth(months);
        return Response.ok(ApiResponse.success(trends)).build();
    }

    @GET
    @Path("/category-ratio")
    public Response getCategoryRatio() {
        List<CategoryRatioDTO> ratios = statisticsService.getCategoryRatio();
        return Response.ok(ApiResponse.success(ratios)).build();
    }
}
