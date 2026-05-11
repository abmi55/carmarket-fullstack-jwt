package com.abbasdev.carmarket.unit;

import com.abbasdev.carmarket.dto.request.CreateListingRequest;
import com.abbasdev.carmarket.dto.request.UpdateListingRequest;
import com.abbasdev.carmarket.exception.DuplicateRegistrationNumberException;
import com.abbasdev.carmarket.exception.ResourceNotFoundException;
import com.abbasdev.carmarket.exception.UnauthorizedException;
import com.abbasdev.carmarket.model.Car;
import com.abbasdev.carmarket.model.FuelType;
import com.abbasdev.carmarket.model.Gearbox;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.CarRepository;
import com.abbasdev.carmarket.repository.ListingRepository;
import com.abbasdev.carmarket.repository.UserRepository;
import com.abbasdev.carmarket.service.ListingImageService;
import com.abbasdev.carmarket.service.ListingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListingServiceTest {

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CarRepository carRepository;

    @Mock
    private ListingImageService listingImageService;

    @InjectMocks
    private ListingService listingService;

    @Test
    void getAllListingsReturnsOnlyActiveListings() {
        when(listingRepository.findByStatus(Status.ACTIVE)).thenReturn(List.of(
                listing(1L, "owner", Role.USER, Status.ACTIVE),
                listing(2L, "owner", Role.USER, Status.ACTIVE)
        ));

        var result = listingService.getAllListings();

        assertEquals(2, result.size());
        assertEquals("ACTIVE", result.get(0).status());
        assertEquals("ACTIVE", result.get(1).status());
        assertEquals("ABC 123", result.get(0).registrationNumber());
        assertEquals("ABC 123", result.get(1).registrationNumber());
    }

    @Test
    void getListingByIdThrowsNotFoundExceptionWhenNotFound() {
        when(listingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> listingService.getListingById(99L));
    }

    @Test
    void createListingSavesCorrectly() {
        User user = user("owner", Role.USER);
        Car savedCar = Car.builder()
                .id(5L)
                .brand("Volvo")
                .model("V70")
                .year(2019)
                .mileage(10000)
                .registrationNumber("ABC 123")
                .fuelType(FuelType.DIESEL)
                .gearbox(Gearbox.AUTOMAT)
                .build();
        Listing savedListing = Listing.builder()
                .id(6L)
                .title("Nice car")
                .description("desc")
                .price(150000)
                .status(Status.ACTIVE)
                .user(user)
                .car(savedCar)
                .build();

        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user));
        when(listingRepository.existsByRegistrationNumberAndListingActive(anyString())).thenReturn(false);
        when(carRepository.save(any(Car.class))).thenReturn(savedCar);
        when(listingRepository.save(any(Listing.class))).thenReturn(savedListing);

        CreateListingRequest request = new CreateListingRequest(
                "Nice car", "desc", 150000, "Volvo", "V70", 2019, 10000, "ABC 123", FuelType.DIESEL, Gearbox.AUTOMAT
        );

        var response = listingService.createListing(request, "owner");

        assertEquals(6L, response.id());
        assertEquals("owner", response.username());
        assertEquals("Volvo", response.brand());
        assertEquals("ABC 123", response.registrationNumber());
    }

    @Test
    void createListingThrowsConflictWhenRegistrationNumberAlreadyExists() {
        User user = user("owner", Role.USER);
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(user));
        when(listingRepository.existsByRegistrationNumberAndListingActive("ABC 123")).thenReturn(true);

        CreateListingRequest request = new CreateListingRequest(
                "Nice car", "desc", 150000, "Volvo", "V70", 2019, 10000, "abc123", FuelType.DIESEL, Gearbox.AUTOMAT
        );

        assertThrows(DuplicateRegistrationNumberException.class, () -> listingService.createListing(request, "owner"));
        verify(carRepository, never()).save(any(Car.class));
        verify(listingRepository, never()).save(any(Listing.class));
    }

    @Test
    void deleteListingThrowsUnauthorizedWhenNotOwner() {
        Listing listing = listing(10L, "owner", Role.USER, Status.ACTIVE);
        User actor = user("other", Role.USER);
        when(listingRepository.findById(10L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("other")).thenReturn(Optional.of(actor));

        assertThrows(UnauthorizedException.class, () -> listingService.deleteListing(10L, "other"));
    }

    @Test
    void deleteListingSetsStatusRemovedWhenOwner() {
        Listing listing = listing(11L, "owner", Role.USER, Status.ACTIVE);
        String originalRegistrationNumber = listing.getCar().getRegistrationNumber();
        User actor = user("owner", Role.USER);
        when(listingRepository.findById(11L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(actor));
        when(listingRepository.saveAndFlush(any(Listing.class))).thenAnswer(invocation -> invocation.getArgument(0));

        listingService.deleteListing(11L, "owner");

        ArgumentCaptor<Listing> captor = ArgumentCaptor.forClass(Listing.class);
        verify(listingRepository).saveAndFlush(captor.capture());
        assertEquals(Status.REMOVED, captor.getValue().getStatus());
        assertEquals(listing.getCar(), captor.getValue().getCar());
        org.junit.jupiter.api.Assertions.assertNotEquals(originalRegistrationNumber, captor.getValue().getCar().getRegistrationNumber());
    }

    @Test
    void deleteListingDeletesImagesBeforeSavingListing() {
        Listing listing = listing(13L, "owner", Role.USER, Status.ACTIVE);
        User actor = user("owner", Role.USER);
        when(listingRepository.findById(13L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(actor));
        when(listingRepository.saveAndFlush(any(Listing.class))).thenAnswer(invocation -> invocation.getArgument(0));

        listingService.deleteListing(13L, "owner");

        InOrder inOrder = org.mockito.Mockito.inOrder(listingImageService, listingRepository);
        inOrder.verify(listingImageService).deleteAllImagesForListing(13L);
        inOrder.verify(listingRepository).saveAndFlush(any(Listing.class));
    }

    @Test
    void updateListingAllowsAdminEvenIfNotOwner() {
        Listing listing = listing(12L, "owner", Role.USER, Status.ACTIVE);
        User admin = user("admin", Role.ADMIN);
        when(listingRepository.findById(12L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(listingRepository.existsByRegistrationNumberAndListingActiveAndIdNot("XYZ 987", 12L)).thenReturn(false);
        when(listingRepository.saveAndFlush(any(Listing.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateListingRequest request = new UpdateListingRequest("Updated", "new", 200000, "xyz987");
        var response = listingService.updateListing(12L, request, "admin");

        assertEquals("Updated", response.title());
        assertEquals(200000, response.price());
        assertEquals("XYZ 987", response.registrationNumber());
        assertEquals("XYZ 987", listing.getCar().getRegistrationNumber());
        verify(listingRepository).saveAndFlush(listing);
    }

    @Test
    void updateListingAllowsUnchangedRegistrationNumberForSameListing() {
        Listing listing = listing(14L, "owner", Role.USER, Status.ACTIVE);
        User owner = user("owner", Role.USER);
        when(listingRepository.findById(14L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(listingRepository.existsByRegistrationNumberAndListingActiveAndIdNot("ABC 123", 14L)).thenReturn(false);
        when(listingRepository.saveAndFlush(any(Listing.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UpdateListingRequest request = new UpdateListingRequest("Updated", "new", 200000, "ABC 123");

        var response = listingService.updateListing(14L, request, "owner");

        assertEquals("ABC 123", response.registrationNumber());
        verify(listingRepository).saveAndFlush(listing);
    }

    @Test
    void updateListingThrowsConflictWhenRegistrationNumberAlreadyExistsOnAnotherActiveListing() {
        Listing listing = listing(15L, "owner", Role.USER, Status.ACTIVE);
        User owner = user("owner", Role.USER);
        when(listingRepository.findById(15L)).thenReturn(Optional.of(listing));
        when(userRepository.findByUsername("owner")).thenReturn(Optional.of(owner));
        when(listingRepository.existsByRegistrationNumberAndListingActiveAndIdNot("DEF 456", 15L)).thenReturn(true);

        UpdateListingRequest request = new UpdateListingRequest("Updated", "new", 200000, "def456");

        assertThrows(DuplicateRegistrationNumberException.class, () -> listingService.updateListing(15L, request, "owner"));
        verify(listingRepository, never()).saveAndFlush(any(Listing.class));
    }

    private Listing listing(Long id, String ownerUsername, Role ownerRole, Status status) {
        User owner = user(ownerUsername, ownerRole);
        Car car = Car.builder()
                .id(1L)
                .brand("Volvo")
                .model("V70")
                .year(2019)
                .mileage(10000)
                .registrationNumber("ABC 123")
                .fuelType(FuelType.DIESEL)
                .gearbox(Gearbox.AUTOMAT)
                .build();
        return Listing.builder()
                .id(id)
                .title("title")
                .description("desc")
                .price(100000)
                .status(status)
                .user(owner)
                .car(car)
                .build();
    }

    private User user(String username, Role role) {
        return User.builder()
                .id(1L)
                .username(username)
                .email(username + "@example.com")
                .password("pw")
                .role(role)
                .build();
    }
}
