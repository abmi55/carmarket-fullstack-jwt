package com.abbasdev.carmarket.unit;

import com.abbasdev.carmarket.exception.ResourceNotFoundException;
import com.abbasdev.carmarket.model.Car;
import com.abbasdev.carmarket.model.FuelType;
import com.abbasdev.carmarket.model.Gearbox;
import com.abbasdev.carmarket.model.Listing;
import com.abbasdev.carmarket.model.Role;
import com.abbasdev.carmarket.model.Status;
import com.abbasdev.carmarket.model.User;
import com.abbasdev.carmarket.repository.ListingRepository;
import com.abbasdev.carmarket.repository.UserRepository;
import com.abbasdev.carmarket.service.AdminService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private ListingRepository listingRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminService adminService;

    @Test
    void getAllListingsAdminReturnsAllStatuses() {
        when(listingRepository.findAll()).thenReturn(List.of(
                listing(1L, Status.ACTIVE),
                listing(2L, Status.SOLD),
                listing(3L, Status.REMOVED)
        ));

        var result = adminService.getAllListingsAdmin();

        assertEquals(3, result.size());
        assertEquals("ABC 123", result.getFirst().registrationNumber());
    }

    @Test
    void permanentDeleteListingDeletesFromDb() {
        Listing listing = listing(4L, Status.ACTIVE);
        when(listingRepository.findById(4L)).thenReturn(Optional.of(listing));

        adminService.permanentDeleteListing(4L);

        verify(listingRepository).delete(listing);
    }

    @Test
    void deleteUserRemovesUserAndListings() {
        User user = user(5L, Role.USER);
        when(userRepository.findById(5L)).thenReturn(Optional.of(user));

        adminService.deleteUser(5L);

        verify(userRepository).delete(user);
    }

    @Test
    void updateListingStatusChangesStatusCorrectly() {
        Listing listing = listing(6L, Status.ACTIVE);
        when(listingRepository.findById(6L)).thenReturn(Optional.of(listing));
        when(listingRepository.save(listing)).thenReturn(listing);

        adminService.updateListingStatus(6L, Status.SOLD);

        assertEquals(Status.SOLD, listing.getStatus());
        verify(listingRepository).save(listing);
    }

    @Test
    void updateListingStatusThrowsWhenListingMissing() {
        when(listingRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> adminService.updateListingStatus(99L, Status.ACTIVE));
    }

    private Listing listing(Long id, Status status) {
        User user = user(1L, Role.ADMIN);
        Car car = Car.builder()
                .id(1L)
                .brand("Volvo")
                .model("V70")
                .year(2018)
                .mileage(12345)
                .registrationNumber("ABC 123")
                .fuelType(FuelType.DIESEL)
                .gearbox(Gearbox.AUTOMAT)
                .build();
        return Listing.builder()
                .id(id)
                .title("t")
                .description("d")
                .price(100000)
                .status(status)
                .user(user)
                .car(car)
                .build();
    }

    private User user(Long id, Role role) {
        return User.builder()
                .id(id)
                .username("user" + id)
                .email("user" + id + "@example.com")
                .password("pw")
                .role(role)
                .build();
    }
}
