package com.abbasdev.carmarket.slice;

import com.abbasdev.carmarket.controller.ListingController;
import com.abbasdev.carmarket.dto.request.UpdateListingImagesRequest;
import com.abbasdev.carmarket.dto.response.ListingImageResponse;
import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.exception.InvalidImageException;
import com.abbasdev.carmarket.exception.ListingImageNotFoundException;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.security.SecurityConfig;
import com.abbasdev.carmarket.service.ListingImageService;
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
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ListingController.class)
@Import(SecurityConfig.class)
class ListingControllerSliceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListingService listingService;

    @MockitoBean
    private ListingImageService listingImageService;

    @MockitoBean
    private com.abbasdev.carmarket.security.JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void getListingsReturnsOkForPublicEndpoint() throws Exception {
        when(listingService.getAllListings()).thenReturn(List.of(
                new ListingResponse(1L, "t", "d", 100000, "ACTIVE", "owner", "Volvo", "V70", 2019, 10000, "ABC 123", List.of())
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
                .thenReturn(new ListingResponse(1L, "t", "d", 100000, "ACTIVE", "owner", "Volvo", "V70", 2019, 10000, "ABC 123", List.of()));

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
                .thenReturn(List.of(new ListingResponse(1L, "t", "d", 100000, "ACTIVE", "owner", "Volvo", "V70", 2019, 5000, "ABC 123", List.of())));

        mockMvc.perform(get("/api/listings/search").param("brand", "Volvo"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "owner", roles = "USER")
    void postListingImagesWithMockUserReturnsOk() throws Exception {
        MockMultipartFile file = new MockMultipartFile("files", "car.png", "image/png", "img".getBytes());
        when(listingImageService.addImages(eq(1L), any(), eq("owner")))
                .thenReturn(List.of(new ListingImageResponse(10L, "car.png", "image/png", 3L, "/api/listings/1/images/10", 1)));

        mockMvc.perform(multipart("/api/listings/1/images").file(file))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "owner", roles = "USER")
    void postListingImagesWithInvalidTypeReturnsBadRequest() throws Exception {
        MockMultipartFile file = new MockMultipartFile("files", "car.gif", "image/gif", "img".getBytes());
        when(listingImageService.addImages(eq(1L), any(), eq("owner")))
                .thenThrow(new InvalidImageException("Unsupported image type: image/gif"));

        mockMvc.perform(multipart("/api/listings/1/images").file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "owner", roles = "USER")
    void postListingImagesWhenMaxReachedReturnsBadRequest() throws Exception {
        MockMultipartFile file = new MockMultipartFile("files", "car.png", "image/png", "img".getBytes());
        when(listingImageService.addImages(eq(1L), any(), eq("owner")))
                .thenThrow(new InvalidImageException("A listing can have at most 6 images"));

        mockMvc.perform(multipart("/api/listings/1/images").file(file))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "other", roles = "USER")
    void deleteImageAsWrongUserReturnsForbidden() throws Exception {
        doThrow(new UnauthorizedException("You are not allowed to manage images for this listing"))
                .when(listingImageService)
                .deleteImage(1L, 2L, "other");

        mockMvc.perform(delete("/api/listings/1/images/2"))
                .andExpect(status().isForbidden());
    }

    @Test
    void getMissingImageReturnsNotFound() throws Exception {
        when(listingImageService.getImage(1L, 2L))
                .thenThrow(new ListingImageNotFoundException("Image not found with id: 2"));

        mockMvc.perform(get("/api/listings/1/images/2"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "owner", roles = "USER")
    void putImageOrderWithValidListReturnsOk() throws Exception {
        when(listingImageService.reorderImages(eq(1L), any(UpdateListingImagesRequest.class), eq("owner")))
                .thenReturn(List.of(new ListingImageResponse(10L, "car.png", "image/png", 3L, "/api/listings/1/images/10", 1)));

        mockMvc.perform(put("/api/listings/1/images/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"imageIds":[10,11]}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "owner", roles = "USER")
    void putListingWithMockUserReturnsOk() throws Exception {
        when(listingService.updateListing(anyLong(), any(), eq("owner")))
                .thenReturn(new ListingResponse(1L, "updated", "d", 120000, "ACTIVE", "owner", "Volvo", "V70", 2019, 10000, "XYZ 987", List.of()));

        mockMvc.perform(put("/api/listings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"updated","description":"d","price":120000,"registrationNumber":"XYZ 987"}
                                """))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "owner", roles = "USER")
    void putListingWithInvalidBodyReturnsBadRequest() throws Exception {
        mockMvc.perform(put("/api/listings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","description":"d","price":120000,"registrationNumber":"bad"}
                                """))
                .andExpect(status().isBadRequest());
    }
}
