package utez.edu.mx.SGRCF.security;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import utez.edu.mx.SGRCF.email.EmailService;
import utez.edu.mx.SGRCF.models.DTO.LoginRequest;
import utez.edu.mx.SGRCF.models.DTO.RegistrationRequest;
import utez.edu.mx.SGRCF.models.User;
import utez.edu.mx.SGRCF.services.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;

    public AuthController(UserService userService, JwtUtil jwtUtil, EmailService emailService) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
        this.emailService = emailService;
    }

    @PostMapping("/validate-account")
    public ResponseEntity<?> validateAccount(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String roles = request.get("roles");

        if (email == null || roles == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "isValid", false,
                    "message", "Email and roles are required"));
        }

        Optional<User> userOptional = userService.getUserByEmail(email);

        if (userOptional.isEmpty()) {
            return ResponseEntity.ok(Map.of("isValid", true));
        }

        User user = userOptional.get();
        boolean isValid = user.getRoles().equals(roles);

        return ResponseEntity.ok(Map.of(
                "isValid", isValid,
                "actualRoles", user.getRoles()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        Optional<User> optionalUser = userService.getUserByEmail(loginRequest.getEmail());

        if (optionalUser.isEmpty() || !optionalUser.get().getPassword().equals(loginRequest.getPassword())) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales inválidas"));
        }

        User user = optionalUser.get();

        if (!user.isEnabled()) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Tu correo no ha sido verificado. Revisa tu bandeja de entrada 📩"));
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRoles().stream().toList());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "userId", user.getId(),
                "roles", user.getRoles()));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegistrationRequest request) {
        try {
            String message = userService.registerUserWithVerification(request);
            return ResponseEntity.ok(Map.of("message", message));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage(), "exception", e.toString()));
        }
    }

    @PostMapping("/verify-code")
    public ResponseEntity<?> verifyCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String code = request.get("code");

        if (email == null || code == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email y código son requeridos"));
        }

        Optional<User> optionalUser = userService.getUserByEmail(email);

        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Usuario no encontrado"));
        }

        User user = optionalUser.get();

        if (user.isEnabled()) {
            return ResponseEntity.ok(Map.of("message", "El correo ya ha sido verificado"));
        }

        if (!code.equals(user.getVerificationToken())) {
            return ResponseEntity.status(400).body(Map.of("error", "Código de verificación incorrecto"));
        }

        user.setEnabled(true);
        user.setVerificationToken(null);
        userService.updateUser(user);

        return ResponseEntity.ok(Map.of("message", "Correo verificado correctamente ✅"));
    }

    @PostMapping("/resend-code")
    public ResponseEntity<?> resendVerificationCode(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El correo es obligatorio"));
        }

        Optional<User> optionalUser = userService.getUserByEmail(email);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "No se encontró ningún usuario con ese correo"));
        }

        User user = optionalUser.get();

        if (user.isEnabled()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Este correo ya fue verificado"));
        }

        String newCode = String.format("%06d", (int) (Math.random() * 1000000));
        user.setVerificationToken(newCode);
        userService.saveOrUpdateUser(user);

        emailService.sendVerificationEmail(user.getEmail(), newCode);

        return ResponseEntity.ok(Map.of("message", "Nuevo código de verificación enviado"));
    }

    @PostMapping("/request-password-reset")
    public ResponseEntity<?> requestPasswordReset(@RequestBody Map<String, String> request) {
        String email = request.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "El correo es obligatorio"));
        }

        Optional<User> optionalUser = userService.getUserByEmail(email);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Correo no encontrado"));
        }

        User user = optionalUser.get();

        if (!user.isEnabled()) {
            return ResponseEntity.status(403).body(Map.of("error", "Tu correo aún no ha sido verificado"));
        }

        String code = String.format("%06d", (int) (Math.random() * 1000000));
        user.setResetPasswordCode(code);
        user.setResetCodeExpiry(new Date(System.currentTimeMillis() + 15 * 60 * 1000));
        userService.updateUser(user);

        emailService.sendEmail(user.getEmail(), "Restablecer contraseña", "Tu código es: " + code);

        return ResponseEntity.ok(Map.of("message", "Código enviado al correo 📩"));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String code = request.get("code");
        String newPassword = request.get("newPassword");

        Optional<User> optionalUser = userService.getUserByEmail(email);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Correo no encontrado"));
        }

        User user = optionalUser.get();

        if (!code.equals(user.getResetPasswordCode())) {
            return ResponseEntity.status(400).body(Map.of("error", "Código incorrecto"));
        }

        if (user.getResetCodeExpiry() != null && user.getResetCodeExpiry().before(new Date())) {
            return ResponseEntity.status(400).body(Map.of("error", "El código ha expirado"));
        }

        user.setPassword(newPassword);
        user.setResetPasswordCode(null);
        user.setResetCodeExpiry(null);
        userService.updateUser(user);

        return ResponseEntity.ok(Map.of("message", "Contraseña restablecida con éxito"));
    }

}
