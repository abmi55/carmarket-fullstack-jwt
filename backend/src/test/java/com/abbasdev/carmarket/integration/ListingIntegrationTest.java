package com.abbasdev.carmarket.integration;

import com.abbasdev.carmarket.model.Car;
import com.abbasdev.carmarket.model.FuelType;
import com.abbasdev.carmarket.model.Gearbox;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.ListingImageRepository;
import com.abbasdev.carmarket.repository.ListingRepository;
import com.abbasdev.carmarket.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
    private ListingImageRepository listingImageRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @BeforeEach
    void cleanDatabase() throws IOException {
        listingRepository.deleteAll();
        userRepository.deleteAll();
        cleanUploadDirectory();
    }

    @AfterEach
    void cleanUploadDirectoryAfterTest() throws IOException {
        cleanUploadDirectory();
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
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.registrationNumber").value("ABC 123"));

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
        assertTrue(body.contains("\"registrationNumber\":\"GHI 789\""));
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
                                {"title":"Updated","description":"new","price":200000,"registrationNumber":"MNO 222"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void updateListingUpdatesRegistrationNumber() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "UPD 111", FuelType.DIESEL, Gearbox.AUTOMAT);
        Listing listing = listingRepository.findAll().getFirst();

        mockMvc.perform(put("/api/listings/" + listing.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Updated","description":"new","price":200000,"registrationNumber":"upd222"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value("UPD 222"));

        assertEquals("UPD 222", listingRepository.findById(listing.getId()).orElseThrow().getCar().getRegistrationNumber());
    }

    @Test
    void updateListingWithSameRegistrationNumberKeepsWorking() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "SAM 111", FuelType.DIESEL, Gearbox.AUTOMAT);
        Listing listing = listingRepository.findAll().getFirst();

        mockMvc.perform(put("/api/listings/" + listing.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Updated","description":"new","price":200000,"registrationNumber":"sam111"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value("SAM 111"));
    }

    @Test
    void updateListingToDuplicateRegistrationNumberReturns409() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "DUP 111", FuelType.DIESEL, Gearbox.AUTOMAT);
        createListing(token, "Toyota Avensis", "Toyota", "Avensis", 2020, 220000, 50000, "DUP 222", FuelType.HYBRID, Gearbox.AUTOMAT);
        List<Listing> listings = listingRepository.findAll();
        Long listingIdToUpdate = listings.stream()
                .filter(item -> "Volvo V70".equals(item.getTitle()))
                .findFirst()
                .orElseThrow()
                .getId();

        mockMvc.perform(put("/api/listings/" + listingIdToUpdate)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Updated","description":"new","price":200000,"registrationNumber":"dup222"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Car with registration number DUP 222 already exists"));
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

    @Test
    void createListingUploadImageListingResponseIncludesMetadataAndSortOrder() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "IMG 101", FuelType.DIESEL, Gearbox.AUTOMAT);
        Long listingId = listingRepository.findAll().getFirst().getId();

        byte[] imageBytes = "fake-jpeg".getBytes(StandardCharsets.UTF_8);
        uploadImages(
                listingId,
                token,
                new MockMultipartFile("files", "car.jpg", "image/jpeg", imageBytes)
        ).andExpect(status().isOk());

        Long imageId = listingImageRepository.findAllByListingId(listingId).getFirst().getId();
        mockMvc.perform(get("/api/listings/" + listingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value("IMG 101"))
                .andExpect(jsonPath("$.images[0].id").value(imageId))
                .andExpect(jsonPath("$.images[0].fileName").value("car.jpg"))
                .andExpect(jsonPath("$.images[0].contentType").value("image/jpeg"))
                .andExpect(jsonPath("$.images[0].size").value(imageBytes.length))
                .andExpect(jsonPath("$.images[0].sortOrder").value(1))
                .andExpect(jsonPath("$.images[0].url").value("/api/listings/" + listingId + "/images/" + imageId));
    }

    @Test
    void uploadSevenImagesReturns400() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "IMG 102", FuelType.DIESEL, Gearbox.AUTOMAT);
        Long listingId = listingRepository.findAll().getFirst().getId();

        MockMultipartFile[] files = new MockMultipartFile[7];
        for (int index = 0; index < files.length; index++) {
            files[index] = new MockMultipartFile(
                    "files",
                    "car-%d.jpg".formatted(index + 1),
                    "image/jpeg",
                    ("jpeg-%d".formatted(index + 1)).getBytes(StandardCharsets.UTF_8)
            );
        }

        uploadImages(listingId, token, files)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("A listing can have at most 6 images"));
    }

    @Test
    void uploadImageWithInvalidFileTypeReturns400() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "IMG 103", FuelType.DIESEL, Gearbox.AUTOMAT);
        Long listingId = listingRepository.findAll().getFirst().getId();

        uploadImages(
                listingId,
                token,
                new MockMultipartFile("files", "car.gif", "image/gif", "gif".getBytes(StandardCharsets.UTF_8))
        ).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Unsupported image type: image/gif"));
    }

    @Test
    void uploadImageDeleteImageRemovesPhysicalFile() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "IMG 104", FuelType.DIESEL, Gearbox.AUTOMAT);
        Long listingId = listingRepository.findAll().getFirst().getId();

        uploadImages(
                listingId,
                token,
                new MockMultipartFile("files", "car.jpg", "image/jpeg", "jpeg".getBytes(StandardCharsets.UTF_8))
        ).andExpect(status().isOk());

        var image = listingImageRepository.findAllByListingId(listingId).getFirst();
        Path imagePath = Path.of(image.getStoragePath());
        assertTrue(Files.exists(imagePath));

        mockMvc.perform(delete("/api/listings/{listingId}/images/{imageId}", listingId, image.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        assertFalse(Files.exists(imagePath));
        assertEquals(0L, listingImageRepository.countByListingId(listingId));
    }

    @Test
    void deleteListingRemovesAllFilesAndImageRowsFromDatabase() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "IMG 105", FuelType.DIESEL, Gearbox.AUTOMAT);
        Long listingId = listingRepository.findAll().getFirst().getId();

        uploadImages(
                listingId,
                token,
                new MockMultipartFile("files", "car-1.jpg", "image/jpeg", "jpeg-1".getBytes(StandardCharsets.UTF_8)),
                new MockMultipartFile("files", "car-2.png", "image/png", "png-2".getBytes(StandardCharsets.UTF_8))
        ).andExpect(status().isOk());

        List<Path> imagePaths = listingImageRepository.findAllByListingId(listingId).stream()
                .map(image -> Path.of(image.getStoragePath()))
                .toList();
        imagePaths.forEach(path -> assertTrue(Files.exists(path)));

        mockMvc.perform(delete("/api/listings/" + listingId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        imagePaths.forEach(path -> assertFalse(Files.exists(path)));
        assertEquals(0L, listingImageRepository.countByListingId(listingId));
        assertEquals(Status.REMOVED, listingRepository.findById(listingId).orElseThrow().getStatus());
    }

    @Test
    void uploadImageGetImageReturnsContent() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "IMG 106", FuelType.DIESEL, Gearbox.AUTOMAT);
        Long listingId = listingRepository.findAll().getFirst().getId();
        byte[] imageBytes = new byte[]{1, 2, 3, 4, 5};

        uploadImages(
                listingId,
                token,
                new MockMultipartFile("files", "car.webp", "image/webp", imageBytes)
        ).andExpect(status().isOk());

        Long imageId = listingImageRepository.findAllByListingId(listingId).getFirst().getId();
        mockMvc.perform(get("/api/listings/{listingId}/images/{imageId}", listingId, imageId))
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/webp"))
                .andExpect(content().bytes(imageBytes));
    }

    @Test
    void uploadMultipleImagesAssignsSequentialSortOrder() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");
        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "IMG 107", FuelType.DIESEL, Gearbox.AUTOMAT);
        Long listingId = listingRepository.findAll().getFirst().getId();

        uploadImages(
                listingId,
                token,
                new MockMultipartFile("files", "car-1.jpg", "image/jpeg", "jpeg-1".getBytes(StandardCharsets.UTF_8)),
                new MockMultipartFile("files", "car-2.jpg", "image/jpeg", "jpeg-2".getBytes(StandardCharsets.UTF_8)),
                new MockMultipartFile("files", "car-3.jpg", "image/jpeg", "jpeg-3".getBytes(StandardCharsets.UTF_8))
        ).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].sortOrder").value(1))
                .andExpect(jsonPath("$[1].sortOrder").value(2))
                .andExpect(jsonPath("$[2].sortOrder").value(3));

        mockMvc.perform(get("/api/listings/" + listingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value("IMG 107"))
                .andExpect(jsonPath("$.images[0].sortOrder").value(1))
                .andExpect(jsonPath("$.images[1].sortOrder").value(2))
                .andExpect(jsonPath("$.images[2].sortOrder").value(3));
    }

    @Test
    void getMyListingsIncludesRegistrationNumber() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String token = loginAndGetToken("anna", "secret123");

        createListing(token, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "XYZ 987", FuelType.DIESEL, Gearbox.AUTOMAT);

        mockMvc.perform(get("/api/listings/my-listings")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].registrationNumber").value("XYZ 987"));
    }

    @Test
    void getAdminListingsIncludesRegistrationNumber() throws Exception {
        registerUser("anna", "anna@example.com", "secret123");
        String userToken = loginAndGetToken("anna", "secret123");
        createListing(userToken, "Volvo V70", "Volvo", "V70", 2019, 180000, 100000, "ADM 123", FuelType.DIESEL, Gearbox.AUTOMAT);

        User admin = User.builder()
                .username("admin")
                .email("admin@example.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);
        String adminToken = loginAndGetToken("admin", "admin123");

        mockMvc.perform(get("/api/admin/listings")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].registrationNumber").value("ADM 123"));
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

    private ResultActions uploadImages(Long listingId, String token, MockMultipartFile... files) throws Exception {
        MockMultipartHttpServletRequestBuilder requestBuilder = multipart("/api/listings/{id}/images", listingId);
        for (MockMultipartFile file : files) {
            requestBuilder.file(file);
        }
        return mockMvc.perform(requestBuilder.header("Authorization", "Bearer " + token));
    }

    private void cleanUploadDirectory() throws IOException {
        Path uploadPath = Path.of(uploadDir).toAbsolutePath().normalize();
        if (Files.notExists(uploadPath)) {
            return;
        }

        try (Stream<Path> paths = Files.walk(uploadPath)) {
            paths.sorted((left, right) -> right.getNameCount() - left.getNameCount())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }
                    });
        } catch (RuntimeException ex) {
            if (ex.getCause() instanceof IOException ioException) {
                throw ioException;
            }
            throw ex;
        }
    }

    private String extractToken(String json) {
        Matcher matcher = Pattern.compile("\"token\"\\s*:\\s*\"([^\"]+)\"").matcher(json);
        assertTrue(matcher.find(), "token field missing in response: " + json);
        return matcher.group(1);
    }
}
