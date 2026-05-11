package com.abbasdev.carmarket.slice;

import com.abbasdev.carmarket.controller.AuthController;
import com.abbasdev.carmarket.controller.ListingController;
import com.abbasdev.carmarket.exception.DuplicateRegistrationNumberException;
import com.abbasdev.carmarket.exception.ImageStorageException;
import com.abbasdev.carmarket.exception.InvalidImageException;
import com.abbasdev.carmarket.exception.ListingImageNotFoundException;
import com.abbasdev.carmarket.exception.ResourceNotFoundException;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.exception.UsernameAlreadyExistsException;
import com.abbasdev.carmarket.security.JwtTokenProvider;
import com.abbasdev.carmarket.security.SecurityConfig;
import com.abbasdev.carmarket.service.ListingImageService;
import com.abbasdev.carmarket.service.AuthService;
import com.abbasdev.carmarket.service.ListingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, ListingController.class})
@Import(SecurityConfig.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private ListingService listingService;

    @MockitoBean
    private ListingImageService listingImageService;

    @MockitoBean
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void resourceNotFoundReturns404WithCorrectJsonFormat() throws Exception {
        when(listingService.getListingById(1L)).thenThrow(new ResourceNotFoundException("Listing not found with id: 1"));

        mockMvc.perform(get("/api/listings/1"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Listing not found with id: 1"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void unauthorizedReturns403WithCorrectJsonFormat() throws Exception {
        doThrow(new UnauthorizedException("You are not allowed to delete this listing"))
                .when(listingService)
                .deleteListing(1L, "user");

        mockMvc.perform(delete("/api/listings/1"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("Forbidden"))
                .andExpect(jsonPath("$.message").value("You are not allowed to delete this listing"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void usernameAlreadyExistsReturns409WithCorrectJsonFormat() throws Exception {
        when(authService.register(any())).thenThrow(new UsernameAlreadyExistsException("Username already exists"));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"anna","email":"anna@example.com","password":"secret123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Username already exists"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void validationErrorReturns400WithFieldInfo() throws Exception {
        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"","description":"desc","price":0,"brand":"","model":"","year":1800,"mileage":-1,"registrationNumber":"ABC 123","fuelType":"DIESEL","gearbox":"AUTOMAT"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("title")))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void unexpectedExceptionReturns500WithCorrectJsonFormat() throws Exception {
        when(listingService.getListingById(1L)).thenThrow(new RuntimeException("Boom"));

        mockMvc.perform(get("/api/listings/1"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(INTERNAL_SERVER_ERROR.value()))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Unexpected error occurred"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void illegalArgumentReturns400WithCorrectJsonFormat() throws Exception {
        when(listingService.searchListings(null, null, null, null, null, "INVALID"))
                .thenThrow(new IllegalArgumentException("No enum constant FuelType.INVALID"));

        mockMvc.perform(get("/api/listings/search").param("fuelType", "INVALID"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("No enum constant FuelType.INVALID"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void duplicateRegistrationNumberReturns409WithCorrectJsonFormat() throws Exception {
        when(listingService.createListing(any(), any()))
                .thenThrow(new DuplicateRegistrationNumberException("Car with registration number ABC 123 already exists"));

        mockMvc.perform(post("/api/listings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Test","description":"desc","price":100000,"brand":"Volvo","model":"V70","year":2019,"mileage":10000,"registrationNumber":"ABC 123","fuelType":"DIESEL","gearbox":"AUTOMAT"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Car with registration number ABC 123 already exists"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void duplicateRegistrationNumberOnUpdateReturns409WithCorrectJsonFormat() throws Exception {
        when(listingService.updateListing(any(), any(), any()))
                .thenThrow(new DuplicateRegistrationNumberException("Car with registration number ABC 123 already exists"));

        mockMvc.perform(put("/api/listings/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Test","description":"desc","price":100000,"registrationNumber":"ABC 123"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Car with registration number ABC 123 already exists"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void invalidImageReturns400WithCorrectJsonFormat() throws Exception {
        when(listingImageService.addImages(any(), any(), any()))
                .thenThrow(new InvalidImageException("Unsupported image type: image/gif"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/api/listings/1/images")
                        .file(new org.springframework.mock.web.MockMultipartFile("files", "car.gif", "image/gif", "img".getBytes())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Unsupported image type: image/gif"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void listingImageNotFoundReturns404WithCorrectJsonFormat() throws Exception {
        when(listingImageService.getImage(1L, 2L))
                .thenThrow(new ListingImageNotFoundException("Image not found with id: 2"));

        mockMvc.perform(get("/api/listings/1/images/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Image not found with id: 2"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void imageStorageReturns500WithCorrectJsonFormat() throws Exception {
        when(listingImageService.getImage(1L, 2L))
                .thenThrow(new ImageStorageException("Image file not found on disk: car.png", null));

        mockMvc.perform(get("/api/listings/1/images/2"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("Image file not found on disk: car.png"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}
