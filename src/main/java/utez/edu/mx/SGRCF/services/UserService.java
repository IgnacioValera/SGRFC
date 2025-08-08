package utez.edu.mx.SGRCF.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import utez.edu.mx.SGRCF.email.EmailService;
import utez.edu.mx.SGRCF.models.DTO.RegistrationRequest;
import utez.edu.mx.SGRCF.models.RegionalUnit;
import utez.edu.mx.SGRCF.models.User;
import utez.edu.mx.SGRCF.repositories.RegionalUnitRepository;
import utez.edu.mx.SGRCF.repositories.UserRepository;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RegionalUnitRepository regionalUnitRepository;

    @Autowired
    private EmailService emailService;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(String id) {
        return userRepository.findById(id);
    }

    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public User saveOrUpdateUser(User user) {
        return userRepository.save(user);
    }

    public void deleteUserById(String id) {
        userRepository.deleteById(id);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public String registerUserWithVerification(RegistrationRequest request) {
        Optional<User> existingUser = getUserByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            throw new RuntimeException("Ya existe una cuenta con este correo.");
        }

        String code = generateVerificationCode();

        RegionalUnit regionalUnit = null;
        if (request.getRegionalUnitId() != null && !request.getRegionalUnitId().isEmpty()) {
            regionalUnit = regionalUnitRepository.findById(request.getRegionalUnitId())
                    .orElseThrow(() -> new RuntimeException(
                            "Unidad Regional con ID " + request.getRegionalUnitId() + " no encontrada."));
        }

        User user = new User(
                null,
                request.getUsername(),
                request.getName(),
                request.getEmail(),
                request.getPassword(),
                null,
                null,
                request.getRoles(),
                regionalUnit,
                false, // for 'enabled'
                code // for 'verificationToken'
        );

        userRepository.save(user);

        emailService.sendVerificationEmail(user.getEmail(), code);

        return "Código de verificación enviado al correo.";
    }

    public String generateVerificationCode() {
        int code = (int) (Math.random() * 900000) + 100000; // 6 dígitos
        return String.valueOf(code);
    }

    @Transactional
    public User updateUser(User user) {
        Optional<User> existingUserOpt = userRepository.findById(user.getId());
        if (!existingUserOpt.isPresent()) {
            throw new RuntimeException("Usuario no encontrado");
        }
        User existingUser = existingUserOpt.get();

        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setUsername(user.getUsername());
        existingUser.setRoles(user.getRoles());
        existingUser.setRegionalUnit(user.getRegionalUnit());

        existingUser.setEnabled(user.isEnabled());
        existingUser.setVerificationToken(user.getVerificationToken());

        if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
            existingUser.setPassword(user.getPassword());
        }

        return userRepository.save(existingUser);
    }

}
