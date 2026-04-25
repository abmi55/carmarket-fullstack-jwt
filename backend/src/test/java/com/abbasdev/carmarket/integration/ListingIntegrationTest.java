package com.abbasdev.carmarket.integration;

import com.abbasdev.carmarket.model.Car;
import com.abbasdev.carmarket.model.FuelType;
import com.abbasdev.carmarket.model.Gearbox;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.ListingRepository;
import com.abbasdev.carmarket.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(locations = "classpath:application-test.properties")
class ListingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ListingRepository listingRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        listingRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void registerUserLoginCreateListingVerifyInDb() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        User savedUser = userRepository.findByUsername("anna").orElseThrow();

        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Volvo V70","description":"Clean car","price":180000,"brand":"Volvo","model":"V70","year":2019,"mileage":100000,"registrationNumber":"ABC 123","fuelType":"DIESEL","gearbox":"AUTOMAT"}
                                """))
                .andExpect(status().isCreated());

        List<Listing> listings = listingRepository.findAll();
        assertEquals(1, listings.size());
        assertEquals("Volvo V70", listings.get(0).getTitle());
        assertEquals(savedUser.getId(), listings.get(0).getUser().getId());
        assertEquals(Status.ACTIVE, listings.get(0).getStatus());
    }

    @Test
    void createListingSearchWithFilterReturnsCorrectResult() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");

        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "ABC 123", FuelType.DIESEL, Gearbox.AUTOMAT);
        createListing(token, "Toyota Avensis", "Toyota", "Avensis", 2021, 220000, 50000, "DEF 456", FuelType.HYBRID, Gearbox.AUTOMAT);
        createListing(token, "Toyota Corolla", "Toyota", "Corolla", 2021, 150000, 40000, "GHI 789", FuelType.HYBRID, Gearbox.MANUELL);

        String body = mockMvc.perform(get("/api/listings/search")
                        .param("brand", "Toyota")
                        .param("minPrice", "100000")
                        .param("maxPrice", "200000"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertTrue(body.contains("Toyota Corolla"));
        assertFalse(body.contains("Toyota Avensis"));
    }

    @Test
    void adminDeleteUserVerifyListingsAlsoHandled() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String userToken = loginAndGetToken("anna", "secret123");
        createListing(userToken, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "JKL 111", FuelType.DIESEL, Gearbox.AUTOMAT);

        User admin = User.builder()
                .username("admin")
                .email("admin@example.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);
        String adminToken = loginAndGetToken("admin", "admin123");

        User user = userRepository.findByUsername("anna").orElseThrow();
        mockMvc.perform(delete("/api/admin/users/" + user.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        assertTrue(userRepository.findByUsername("anna").isEmpty());
        assertTrue(listingRepository.findAll().isEmpty());
    }

    @Test
    void updateListingAsOtherUserReturns403() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String ownerToken = loginAndGetToken("anna", "secret123");
        createListing(ownerToken, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "MNO 222", FuelType.DIESEL, Gearbox.AUTOMAT);
        Listing listing = listingRepository.findAll().get(0);

        registerUser("bob", "bob@example.com", "secret123");
        String otherToken = loginAndGetToken("bob", "secret123");

        mockMvc.perform(put("/api/listings/" + listing.getId())
                        .header("Authorization", "Bearer " + otherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Updated","description":"new","price":200000}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"anna","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedEndpointWithInvalidJwtReturns401() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");

        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer invalid.jwt.token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Volvo V70","description":"Clean car","price":180000,"brand":"Volvo","model":"V70","year":2019,"mileage":100000,"registrationNumber":"PQR 333","fuelType":"DIESEL","gearbox":"AUTOMAT"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createListingWithDuplicateRegistrationNumberReturns409() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");

        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "STU 444", FuelType.DIESEL, Gearbox.AUTOMAT);

        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Annan annons","description":"desc","price":190000,"brand":"Volvo","model":"XC60","year":2020,"mileage":90000,"registrationNumber":"stu444","fuelType":"DIESEL","gearbox":"AUTOMAT"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Car with registration number STU 444 already exists"));
    }

    private void registerUser(String username, String email, String password) throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","email":"%s","password":"%s"}
                                """.formatted(username, email, password)))
                .andExpect(status().isCreated());
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return extractToken(body);
    }

    private void createListing(
            String token,
            String title,
            String brand,
            String model,
            int year,
            int price,
            int mileage,
            String registrationNumber,
            FuelType fuelType,
            Gearbox gearbox
    ) throws Exception {
        mockMvc.perform(post("/api/listings")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"%s","description":"desc","price":%d,"brand":"%s","model":"%s","year":%d,"mileage":%d,"registrationNumber":"%s","fuelType":"%s","gearbox":"%s"}
                                """.formatted(title, price, brand, model, year, mileage, registrationNumber, fuelType.name(), gearbox.name())))
                .andExpect(status().isCreated());
    }

    private String extractToken(String json) {
        Matcher matcher = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        assertTrue(matcher.find(), "token field missing in response: " + json);
        return matcher.group(1);
    }
}
