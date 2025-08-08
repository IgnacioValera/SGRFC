package utez.edu.mx.SGRCF.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import utez.edu.mx.SGRCF.models.RegionalUnit;
import utez.edu.mx.SGRCF.services.RegionalUnitService;

@RestController
@RequestMapping("/api/regionalUnit")
public class RegionalUnitController {

    @Autowired
    private RegionalUnitService regionalUnitService;

    @GetMapping
    public List<RegionalUnit> getAllRegionalUnits() {
        return regionalUnitService.getAllRegionalUnits();
    }

    @PostMapping
    public RegionalUnit createRegionalUnit(@RequestBody RegionalUnit regionalUnit) {
        return regionalUnitService.saveOrUpdateRegionalUnit(regionalUnit);
    }

}
