package com.cashew.user;

import com.cashew.authentication.CurrentUserId;
import com.cashew.authentication.CurrentUserProvider;
import com.cashew.controller.ApiPaths;
import com.cashew.controller.DataResponse;
import com.cashew.exception.ErrorMessages;
import com.cashew.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.USERS)
public class UserController {

  private final UserService userService;
  private final CurrentUserProvider currentUserProvider;

  public UserController(UserService userService, CurrentUserProvider currentUserProvider) {
    this.userService = userService;
    this.currentUserProvider = currentUserProvider;
  }

  @PostMapping("/register")
  public ResponseEntity<DataResponse<UserResponse>> register(
      @Valid @RequestBody RegisterRequest request) {
    User user =
        userService.createUser(
            request.username(), request.password(), request.fullName(), request.email());

    return ResponseEntity.status(HttpStatus.CREATED).body(DataResponse.of(UserResponse.from(user)));
  }

  @GetMapping("/me")
  public ResponseEntity<DataResponse<UserResponse>> getProfile(@CurrentUserId Long userId) {
    User user =
        userService
            .findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.USER_NOT_FOUND));

    return ResponseEntity.ok(DataResponse.of(UserResponse.from(user)));
  }

  @PutMapping("/me")
  public ResponseEntity<DataResponse<UserResponse>> updateProfile(
      @Valid @RequestBody UpdateUserRequest request, @CurrentUserId Long userId) {
    User updatedUser = userService.updateUser(userId, request.fullName(), request.email());

    return ResponseEntity.ok(DataResponse.of(UserResponse.from(updatedUser)));
  }

  @GetMapping("/admin/all")
  public ResponseEntity<DataResponse<List<UserResponse>>> getAllUsers(HttpServletRequest request) {
    currentUserProvider.requireAdmin(request);

    List<UserResponse> users = userService.getAllUsers().stream().map(UserResponse::from).toList();

    return ResponseEntity.ok(DataResponse.ofFullList(users));
  }

  @DeleteMapping("/admin/{id}")
  public ResponseEntity<Void> deleteUser(@PathVariable Long id, HttpServletRequest request) {
    currentUserProvider.requireAdmin(request);

    userService.deleteUser(id);
    return ResponseEntity.noContent().build();
  }
}
