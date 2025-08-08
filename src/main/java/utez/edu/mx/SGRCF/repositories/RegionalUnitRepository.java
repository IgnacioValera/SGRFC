package utez.edu.mx.SGRCF.repositories;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import utez.edu.mx.SGRCF.models.RegionalUnit;

@Repository
public interface RegionalUnitRepository extends MongoRepository<RegionalUnit, String> {

    Optional<RegionalUnit> findByName(String name);

    boolean existsByName(String name);

}
