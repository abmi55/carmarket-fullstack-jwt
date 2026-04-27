package com.abbasdev.carmarket.slice;

import com.abbasdev.carmarket.controller.ListingController;
import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.security.SecurityConfig;
import com.abbasdev.carmarket.service.ListingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ListingController.class)
@Import(SecurityConfig.class)
class ListingControllerSliceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListingService listingService;

    @MockitoBean
    private com.abbasdev.carmarket.security.JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void getListingsReturnsOkForPublicEndpoint() throws Exception {
        when(listingService.getAllListings()).thenReturn(List.of(
                new ListingResponse(1L, "t", "d", 100000, "ACTIVE", "owner", "Volvo", "V70", 2019, 10000)
        ));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk());
    }

    @Test
    void postListingWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"t\",\"description\":\"d\",\"price\":100000,\"brand\":\"Volvo\",\"model\":\"V70\",\"year\":2019,\"mileage\":10000,\"registrationNumber\":\"ABC 123\",\"fuelType\":\"DIESEL\",\"gearbox\":\"AUTOMAT\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "owner", roles = "USER")
    void postListingWithMockUserReturnsCreated() throws Exception {
        when(listingService.createListing(any(), eq("owner")))
                .thenReturn(new ListingResponse(1L, "t", "d", 100000, "ACTIVE", "owner", "Volvo", "V70", 2019, 10000));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"t\",\"description\":\"d\",\"price\":100000,\"brand\":\"Volvo\",\"model\":\"V70\",\"year\":2019,\"mileage\":10000,\"registrationNumber\":\"ABC 123\",\"fuelType\":\"DIESEL\",\"gearbox\":\"AUTOMAT\"}"))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(username = "owner", roles = "USER")
    void postListingWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"price\":-1}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "other", roles = "USER")
    void deleteListingAsWrongUserReturnsForbidden() throws Exception {
        doThrow(new UnauthorizedException("Not owner")).when(listingService).deleteListing(anyLong(), eq("other"));

        mockMvc.perform(delete("/api/listings/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getSearchWithFilterReturnsOk() throws Exception {
        when(listingService.searchListings("Volvo", null, null, null, null, null))
                .thenReturn(List.of(new ListingResponse(1L, "t", "d", 100000, "ACTIVE", "owner", "Volvo", "V70", 2019, 5000)));

        mockMvc.perform(get("/api/listings/search").param("brand", "Volvo"))
                .andExpect(status().isOk());
    }
}
