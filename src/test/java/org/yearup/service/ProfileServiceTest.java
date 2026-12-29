package org.yearup.service;

import org.junit.jupiter.api.Test;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProfileServiceTest
{
    private final ProfileRepository repository = mock(ProfileRepository.class);
    private final ProfileService service = new ProfileService(repository);

    private Profile existingProfile()
    {
        Profile profile = new Profile();
        profile.setUserId(4);
        when(repository.findById(4)).thenReturn(Optional.of(profile));
        when(repository.save(profile)).thenReturn(profile);
        return profile;
    }

    @Test
    void getReturnsTheRequestedProfile()
    {
        Profile profile = existingProfile();
        assertSame(profile, service.getByUserId(4));
    }

    @Test
    void getReturnsNullForMissingProfile()
    {
        when(repository.findById(7)).thenReturn(Optional.empty());
        assertNull(service.getByUserId(7));
    }

    @Test
    void updateSavesAllContactFields()
    {
        Profile profile = existingProfile();
        Profile changes = new Profile(0, "Test", "User", "555-123-4567",
                "testuser@example.com", "123 Test Street", "Test City", "TX", "01234");

        Profile result = service.update(4, changes);

        verify(repository).save(profile);
        assertEquals("Test", result.getFirstName());
        assertEquals("User", result.getLastName());
        assertEquals("555-123-4567", result.getPhone());
        assertEquals("testuser@example.com", result.getEmail());
        assertEquals("123 Test Street", result.getAddress());
        assertEquals("Test City", result.getCity());
        assertEquals("TX", result.getState());
        assertEquals("01234", result.getZip());
    }

    @Test
    void updateIgnoresAnotherUsersIdInTheBody()
    {
        Profile profile = existingProfile();
        Profile changes = new Profile();
        changes.setUserId(7);
        changes.setCity("Seattle");

        Profile result = service.update(4, changes);

        assertEquals(4, result.getUserId());
        assertEquals("Seattle", result.getCity());
        verify(repository, never()).findById(7);
        verify(repository).save(profile);
    }

    @Test
    void updateDoesNotInsertAMissingProfile()
    {
        when(repository.findById(7)).thenReturn(Optional.empty());
        assertNull(service.update(7, new Profile()));
        verify(repository, never()).save(any(Profile.class));
    }
}
