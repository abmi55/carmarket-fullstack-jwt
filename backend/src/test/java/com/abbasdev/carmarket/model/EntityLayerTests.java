package com.abbasdev.carmarket.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EntityLayerTests {

    @Test
    void userEntityUsesRoleEnumAsString() throws NoSuchFieldException {
        Field roleField = User.class.getDeclaredField("role");
        Enumerated enumerated = roleField.getAnnotation(Enumerated.class);

        assertNotNull(enumerated);
        assertEquals(EnumType.STRING, enumerated.value());
    }

    @Test
    void userEntityHasOneToManyListingsCascadeAll() throws NoSuchFieldException {
        Field listingsField = User.class.getDeclaredField("listings");
        OneToMany oneToMany = listingsField.getAnnotation(OneToMany.class);

        assertNotNull(oneToMany);
        assertEquals("user", oneToMany.mappedBy());
        assertTrue(Arrays.asList(oneToMany.cascade()).contains(CascadeType.ALL));
        assertTrue(oneToMany.orphanRemoval());
    }

    @Test
    void carEntityStoresFuelTypeAsFuelTypeColumn() throws NoSuchFieldException {
        Field fuelTypeField = Car.class.getDeclaredField("fuelType");
        Enumerated enumerated = fuelTypeField.getAnnotation(Enumerated.class);
        Column column = fuelTypeField.getAnnotation(Column.class);

        assertNotNull(enumerated);
        assertEquals(EnumType.STRING, enumerated.value());
        assertNotNull(column);
        assertEquals("fuel_type", column.name());
    }

    @Test
    void carEntityHasUniqueRegistrationNumberColumn() throws NoSuchFieldException {
        Field registrationNumberField = Car.class.getDeclaredField("registrationNumber");
        Column column = registrationNumberField.getAnnotation(Column.class);

        assertNotNull(column);
        assertEquals("registration_number", column.name());
        assertTrue(column.unique());
        assertTrue(!column.nullable());
    }

    @Test
    void listingEntityHasRequiredRelationsAndTimestamps() throws NoSuchFieldException {
        Field userField = Listing.class.getDeclaredField("user");
        Field carField = Listing.class.getDeclaredField("car");
        Field imagesField = Listing.class.getDeclaredField("images");
        Field createdAtField = Listing.class.getDeclaredField("createdAt");
        Field updatedAtField = Listing.class.getDeclaredField("updatedAt");

        ManyToOne manyToOne = userField.getAnnotation(ManyToOne.class);
        JoinColumn userJoinColumn = userField.getAnnotation(JoinColumn.class);
        OneToOne oneToOne = carField.getAnnotation(OneToOne.class);
        JoinColumn carJoinColumn = carField.getAnnotation(JoinColumn.class);
        OneToMany oneToManyImages = imagesField.getAnnotation(OneToMany.class);

        assertNotNull(manyToOne);
        assertNotNull(userJoinColumn);
        assertEquals("user_id", userJoinColumn.name());

        assertNotNull(oneToOne);
        assertTrue(Arrays.asList(oneToOne.cascade()).contains(CascadeType.ALL));
        assertTrue(oneToOne.orphanRemoval());
        assertNotNull(carJoinColumn);
        assertEquals("car_id", carJoinColumn.name());

        assertNotNull(oneToManyImages);
        assertEquals("listing", oneToManyImages.mappedBy());
        assertTrue(Arrays.asList(oneToManyImages.cascade()).contains(CascadeType.ALL));
        assertTrue(oneToManyImages.orphanRemoval());

        assertNotNull(createdAtField.getAnnotation(CreationTimestamp.class));
        assertNotNull(updatedAtField.getAnnotation(UpdateTimestamp.class));
    }
}
