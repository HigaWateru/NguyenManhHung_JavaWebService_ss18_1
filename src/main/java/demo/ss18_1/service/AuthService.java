package demo.ss18_1.service;

import demo.ss18_1.dto.request.LoginRequest;
import demo.ss18_1.dto.request.RegisterRequest;
import demo.ss18_1.dto.response.JwtResponse;
import demo.ss18_1.entity.Role;
import demo.ss18_1.entity.User;
import demo.ss18_1.exception.CustomException;
import demo.ss18_1.repository.RoleRepository;
import demo.ss18_1.repository.UserRepository;
import demo.ss18_1.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public String register(RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) throw new CustomException("Username already exists");
        if (userRepository.existsByEmail(request.getEmail())) throw new CustomException("Email already exists");

        Role role = roleRepository.findByName(request.getRole()).orElseThrow(() -> new CustomException("Role not found"));
        User user = User.builder().username(request.getUsername()).password(passwordEncoder.encode(request.getPassword()))
            .email(request.getEmail()).phone(request.getPhone()).role(role).build();

        userRepository.save(user);
        return "Register successfully";
    }

    public JwtResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow(() -> new CustomException("Invalid username or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) throw new CustomException("Invalid username or password");

        String token = jwtProvider.generateToken(user);
        return JwtResponse.builder().token(token).username(user.getUsername()).role(user.getRole().getName()).build();
    }
}
