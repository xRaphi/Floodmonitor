package at.ac.tgm.floodmonitor.controller;

import at.ac.tgm.floodmonitor.model.Measurement;
import at.ac.tgm.floodmonitor.services.SimulationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@Profile({"donau", "march", "inn"})
@RequestMapping("/api/v1/stations")
public class MeasurementController {

    private final SimulationService simulationService;
    private final Long ownStationId;

    public MeasurementController(
            SimulationService simulationService,
            @Value("${station.id}") Long ownStationId
    ) {
        this.simulationService = simulationService;
        this.ownStationId = ownStationId;
    }

    @GetMapping("/{stationId}/measurements/latest")
    public ResponseEntity<Measurement> getLatestMeasurement(
            @PathVariable("stationId") Long stationId
    ) {
        if (!ownStationId.equals(stationId)) {
            return ResponseEntity.notFound().build();
        }

        Measurement measurement =
                simulationService.getLatestMeasurement();

        if (measurement == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(measurement);
    }

    @GetMapping("/{stationId}/measurements")
    public ResponseEntity<List<Measurement>> getMeasurements(
            @PathVariable("stationId") Long stationId
    ) {
        if (!ownStationId.equals(stationId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(simulationService.getMeasurements());
    }
}