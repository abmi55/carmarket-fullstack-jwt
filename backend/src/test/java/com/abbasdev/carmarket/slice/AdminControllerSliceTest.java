package com.abbasdev.carmarket.slice;

import com.abbasdev.carmarket.security.SecurityConfig;
import com.abbasdev.carmarket.dto.response.ListingResponse;
import com.abbasdev.carmarket.dto.response.UserResponse;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.service.AdminService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = com.abbasdev.carmarket.controller.AdminController.class)
@Import(SecurityConfig.class)
class AdminControllerSliceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminService adminService;

    @MockitoBean
    private com.abbasdev.carmarket.security.JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    void getAdminListingsWithoutTokenReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/admin/listings"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void getAdminListingsAsUserReturnsForbidden() throws Exception {
        mockMvc.perform(get("/api/admin/listings"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAdminListingsAsAdminReturnsOk() throws Exception {
        when(adminService.getAllListingsAdmin()).thenReturn(List.of(
                new ListingResponse(1L, "t", "d", 100, "ACTIVE", "admin", "Volvo", "V70", 2018, 10000, "ABC 123", List.of())
        ));

        mockMvc.perform(get("/api/admin/listings"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "USER")
    void deleteUserAsUserReturnsForbidden() throws Exception {
        mockMvc.perform(delete("/api/admin/users/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteUserAsAdminReturnsOk() throws Exception {
        doNothing().when(adminService).deleteUser(1L);

        mockMvc.perform(delete("/api/admin/users/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateListingStatusAsAdminReturnsOk() throws Exception {
        when(adminService.updateListingStatus(eq(1L), any(Status.class)))
                .thenReturn(new ListingResponse(1L, "t", "d", 100, "SOLD", "admin", "Volvo", "V70", 2018, 10000, "ABC 123", List.of()));

        mockMvc.perform(put("/api/admin/listings/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SOLD\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getUsersAsAdminReturnsOk() throws Exception {
        when(adminService.getAllUsers()).thenReturn(List.of(
                new UserResponse(1L, "admin", "admin@example.com", "ADMIN")
        ));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk());
    }
}
