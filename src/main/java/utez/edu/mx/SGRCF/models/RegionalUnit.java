package utez.edu.mx.SGRCF.models;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "regional_unit")
public class RegionalUnit {

    @Id
    private String id;

    private String name;
    private String description;

}