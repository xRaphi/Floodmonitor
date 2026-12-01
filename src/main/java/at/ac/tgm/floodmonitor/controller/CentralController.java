package at.ac.tgm.floodmonitor.controller;

import at.ac.tgm.floodmonitor.model.Measurement;
import at.ac.tgm.floodmonitor.services.CentralService;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Profile("zentrale")
@RequestMapping("/api/v1/measurements")
public class CentralController {

    private final CentralService centralService;

    public CentralController(CentralService centralService) {
        this.centralService = centralService;
    }

    @GetMapping
    public List<Measurement> getMeasurements() {
        return centralService.getHistory();
    }
}