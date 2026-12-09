package com.lcs.findraco.user.controller;

import com.lcs.findraco.shared.security.AuthenticatedUser;
import com.lcs.findraco.shared.security.CurrentUser;
import com.lcs.findraco.user.request.UpdateLanguageRequest;
import com.lcs.findraco.user.request.UpdateTimeZoneRequest;
import com.lcs.findraco.user.response.UserResponse;
import com.lcs.findraco.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Users")
@RestController
@RequestMapping(UserRoutes.USER)
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Returns the authenticated user's data")
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@CurrentUser AuthenticatedUser user) {
        return ResponseEntity.ok(userService.getById(user.id()));
    }

    @Operation(summary = "Pins a time zone, or hands the zone back to the device's Time-Zone header")
    @PatchMapping("/me/time-zone")
    public ResponseEntity<UserResponse> updateTimeZone(
            @RequestBody @Valid UpdateTimeZoneRequest dto, @CurrentUser AuthenticatedUser user) {
        return ResponseEntity.ok(userService.updateTimeZone(dto, user.id()));
    }

    @Operation(summary = "Saves the language the user picked; it applies on every device at sign-in")
    @PatchMapping("/me/language")
    public ResponseEntity<UserResponse> updateLanguage(
            @RequestBody @Valid UpdateLanguageRequest dto, @CurrentUser AuthenticatedUser user) {
        return ResponseEntity.ok(userService.updateLanguage(dto, user.id()));
    }
}
