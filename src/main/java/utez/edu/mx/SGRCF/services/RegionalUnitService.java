package utez.edu.mx.SGRCF.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import utez.edu.mx.SGRCF.models.RegionalUnit;
import utez.edu.mx.SGRCF.repositories.RegionalUnitRepository;

@Service
public class RegionalUnitService {

    @Autowired
    private RegionalUnitRepository regionalUnitRepository;

    public List<RegionalUnit> getAllRegionalUnits() {
        return regionalUnitRepository.findAll();
    }

    public Optional<RegionalUnit> getRegionalUnitById(String id) {
        return regionalUnitRepository.findById(id);
    }

    public RegionalUnit saveOrUpdateRegionalUnit(RegionalUnit regionalUnit) {
        return regionalUnitRepository.save(regionalUnit);
    }
}
