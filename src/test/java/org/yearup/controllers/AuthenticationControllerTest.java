package org.yearup.controllers;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.models.authentication.LoginDto;
import org.yearup.models.authentication.RegisterUserDto;
import org.yearup.security.UserModelDetailsService;
import org.yearup.security.jwt.TokenProvider;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationControllerTest
{
    private UserService userService;
    private ProfileService profileService;
    private AuthenticationController controller;

    @BeforeEach
    void setUp()
    {
        userService = mock(UserService.class);
        profileService = mock(ProfileService.class);

        controller = new AuthenticationController(
                mock(TokenProvider.class),
                mock(AuthenticationManager.class),
                userService,
                profileService);
    }

    private RegisterUserDto registration(
            String password,
            String confirmation,
            String role)
    {
        RegisterUserDto request = new RegisterUserDto();

        request.setUsername("securitytest");
        request.setPassword(password);
        request.setConfirmPassword(confirmation);
        request.setRole(role);

        return request;
    }

    private void mockUserCreation()
    {
        when(userService.create(any(User.class)))
                .thenAnswer(invocation ->
                {
                    User user = invocation.getArgument(0);
                    user.setId(100);
                    return user;
                });
    }

    @Test
    void registerCreatesCustomerAndProfile()
    {
        mockUserCreation();

        ResponseEntity<User> response = controller.register(
                registration("TestPassword123",
                        "TestPassword123", "USER"));

        assertEquals(HttpStatus.CREATED,
                response.getStatusCode());

        assertNotNull(response.getBody());

        assertEquals("ROLE_USER",
                response.getBody().getRole());

        verify(profileService).create(argThat(
                profile -> profile.getUserId() == 100));
    }

    @Test
    void registerCannotCreateAdministrator()
    {
        mockUserCreation();

        ResponseEntity<User> response = controller.register(
                registration("TestPassword123",
                        "TestPassword123", "ROLE_ADMIN"));

        User user = response.getBody();

        assertNotNull(user);
        assertEquals("ROLE_USER", user.getRole());

        assertFalse(user.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getName())));
    }

    @Test
    void registerRejectsMismatchedPasswords()
    {
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.register(
                        registration("PasswordOne",
                                "PasswordTwo", "USER")));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verify(userService, never()).create(any(User.class));
        verify(profileService, never()).create(any(Profile.class));
    }

    @Test
    void registerRejectsDuplicateUsername()
    {
        when(userService.exists("securitytest"))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> controller.register(
                        registration("TestPassword123",
                                "TestPassword123", "USER")));

        assertEquals(HttpStatus.BAD_REQUEST,
                exception.getStatusCode());

        verify(userService, never()).create(any(User.class));
        verify(profileService, never()).create(any(Profile.class));
    }

    @Test
    void unknownUsernameIsHandledSafely()
    {
        UserModelDetailsService securityService =
                new UserModelDetailsService(userService);

        when(userService.getByUserName("unknownuser"))
                .thenReturn(null);

        assertThrows(
                UsernameNotFoundException.class,
                () -> securityService.loadUserByUsername(
                        "unknownuser"));
    }

    @Test
    void loginDtoDoesNotExposePassword()
    {
        LoginDto login = new LoginDto();

        login.setUsername("securitytest");
        login.setPassword("PrivateTestPassword123");

        assertFalse(login.toString()
                .contains("PrivateTestPassword123"));
    }
}
