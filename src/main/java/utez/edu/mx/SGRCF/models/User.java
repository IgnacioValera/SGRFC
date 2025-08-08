package utez.edu.mx.SGRCF.models;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "user")
public class User {

    @Id
    private String id;

    private String username;
    private String name;
    private String email;
    private String password;
    private String resetPasswordCode;
    private Date resetCodeExpiry;

    private Set<String> roles = new HashSet<>();

    @DBRef(lazy = true)
    private RegionalUnit regionalUnit;

    private boolean enabled = false;
    private String verificationToken;

    public void addRole(String role) {
        if (this.roles == null) {
            this.roles = new HashSet<>();
        }
        this.roles.add(role);
    }

    public boolean hasRole(String role) {
        return this.roles != null && this.roles.contains(role);
    }

}
