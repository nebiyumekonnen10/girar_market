package org.yearup.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    public Profile getByUserId(int userId)
    {
        return profileRepository.findById(userId).orElse(null);
    }

    @Transactional
    public Profile update(int userId, Profile changes)
    {
        Profile profile = getByUserId(userId);
        if (profile == null)
        {
            return null;
        }

        // Keep the owner from the stored profile.
        profile.setFirstName(changes.getFirstName());
        profile.setLastName(changes.getLastName());
        profile.setPhone(changes.getPhone());
        profile.setEmail(changes.getEmail());
        profile.setAddress(changes.getAddress());
        profile.setCity(changes.getCity());
        profile.setState(changes.getState());
        profile.setZip(changes.getZip());

        return profileRepository.save(profile);
    }
}
