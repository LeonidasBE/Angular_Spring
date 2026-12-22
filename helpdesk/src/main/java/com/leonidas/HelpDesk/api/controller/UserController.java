package com.leonidas.HelpDesk.api.controller;

import com.leonidas.HelpDesk.api.dto.UserResponse;
import com.leonidas.HelpDesk.api.entity.User;
import com.leonidas.HelpDesk.api.response.Response;
import com.leonidas.HelpDesk.api.service.UserService;
import com.mongodb.DuplicateKeyException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Response<UserResponse>> create(HttpServletRequest request, @RequestBody User user, BindingResult result) {
        Response<UserResponse> userResponse  = new Response<UserResponse>();
        try {
            validateCreateUser(user, result);
            if(result.hasErrors()) {
                result.getAllErrors().forEach(error -> userResponse.getErrors().add(error.getDefaultMessage()));
                return ResponseEntity.badRequest().body(userResponse);
            }
            String encodedPassword = passwordEncoder.encode(user.getPassword());
            user.setPassword(encodedPassword);
            User persisteduser = userService.createOrUpdate(user);
            userResponse.setData(UserResponse.from(persisteduser));
        } catch (DuplicateKeyException duplicateKey) {
            userResponse.getErrors().add("E-mail already registered");
            return ResponseEntity.badRequest().body(userResponse);
        } catch (Exception e) {
            userResponse.getErrors().add("Unable to save user");
            return ResponseEntity.badRequest().body(userResponse);
        }
        return ResponseEntity.ok(userResponse);
    }

    private void validateCreateUser(User user, BindingResult result) {
        if(user.getEmail() == null)
            result.addError(new ObjectError("User", "Email not informed"));
    }

    private void validateUpdateUser(User user, BindingResult result) {
        if(user.getId() == null) {
            result.addError(new ObjectError("User", "Id not informed"));
        }

        if(user.getEmail() == null)
            result.addError(new ObjectError("User", "Email not informed"));
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Response<UserResponse>> update(HttpServletRequest request, @RequestBody User user, BindingResult result) {
        Response<UserResponse> userResponse  = new Response<UserResponse>();
        try {
            validateUpdateUser(user, result);
            if(result.hasErrors()) {
                result.getAllErrors().forEach(error -> userResponse.getErrors().add(error.getDefaultMessage()));
                return ResponseEntity.badRequest().body(userResponse);
            }
            if (user.getPassword() == null || user.getPassword().isBlank()) {
                user.setPassword(userService.findById(user.getId()).orElseThrow().getPassword());
            } else {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
            User persisteduser = userService.createOrUpdate(user);
            userResponse.setData(UserResponse.from(persisteduser));
        } catch (DuplicateKeyException duplicateKey) {
            userResponse.getErrors().add("E-mail already registered");
            return ResponseEntity.badRequest().body(userResponse);
        } catch (Exception e) {
            userResponse.getErrors().add("Unable to save user");
            return ResponseEntity.badRequest().body(userResponse);
        }
        return ResponseEntity.ok(userResponse);
    }

    @GetMapping("{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Response<UserResponse>> findById(@PathVariable("id") String id) {
        Response<UserResponse> userResponse = new Response<UserResponse>();
        Optional<User> optionalUser = userService.findById(id);
        if(optionalUser.isEmpty()){
            userResponse.getErrors().add("User not found");
            return ResponseEntity.badRequest().body(userResponse);
        }
        userResponse.setData(UserResponse.from(optionalUser.get()));
        return ResponseEntity.ok(userResponse);
    }

    @DeleteMapping("{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Response<String>> delete(@PathVariable("id") String id) {
        Response<String> response = new Response<String>();
        Optional<User> user = userService.findById(id);
        if (user.isEmpty()) {
            response.getErrors().add("Register not found id:" + id);
            return ResponseEntity.badRequest().body(response);
        }
        userService.delete(id);
        return ResponseEntity.ok(new Response<String>());
    }

    @GetMapping("{page}/{count}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Response<Page<UserResponse>>> findAll(@PathVariable("page") int page, @PathVariable("count") int count) {
        Response<Page<UserResponse>> pageResponse = new Response<>();
        Page<User> users = userService.findAllUsers(page, count);
        pageResponse.setData(users.map(UserResponse::from));
        return ResponseEntity.ok(pageResponse);
    }
}
