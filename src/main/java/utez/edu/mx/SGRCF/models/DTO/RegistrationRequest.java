package utez.edu.mx.SGRCF.models.DTO;

import java.util.HashSet;
import java.util.Set;

import org.springframework.data.annotation.Id;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistrationRequest {

    @Id
    private String id;

    private String username;
    private String name;
    private String email;
    private String password;

    private Set<String> roles = new HashSet<>();

    private String regionalUnitId;

}
