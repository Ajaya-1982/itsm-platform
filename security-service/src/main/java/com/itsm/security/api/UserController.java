package com.itsm.security.api;

import com.itsm.common.annotation.TenantScoped;
import com.itsm.common.tenant.TenantContext;
import com.itsm.security.domain.model.User;
import com.itsm.security.infrastructure.SecurityRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@TenantScoped
public class UserController {

    private final SecurityRepository.UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    public UserController(SecurityRepository.UserRepo userRepo,
                           PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public ResponseEntity<List<User>> listUsers() {
        return ResponseEntity.ok(userRepo.findAllByTenantId(TenantContext.getRequired()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable String id) {
        return ResponseEntity.ok(userRepo.findById(id)
                .orElseThrow(() -> new com.itsm.common.exception.RecordNotFoundException("User", id)));
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody CreateUserRequest req) {
        String tenantId = TenantContext.getRequired();
        User user = new User(req.username(), req.email(),
                passwordEncoder.encode(req.password()), tenantId);
        user.setLocale(req.locale());
        return ResponseEntity.status(HttpStatus.CREATED).body(userRepo.save(user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable String id) {
        userRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    public record CreateUserRequest(String username, String email, String password, String locale) {}
}
