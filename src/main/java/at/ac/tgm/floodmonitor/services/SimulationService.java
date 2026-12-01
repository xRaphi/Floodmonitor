package at.ac.tgm.floodmonitor.services;

import at.ac.tgm.floodmonitor.model.Measurement;
import at.ac.tgm.floodmonitor.model.StationStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Profile({"donau", "march", "inn"})
public class SimulationService {

    private final List<Measurement> measurements = new ArrayList<>();
    private final Long stationId;
    private final WarningLevelService warningLevelService;

    public SimulationService(
            @Value("${station.id}") Long stationId,
            WarningLevelService warningLevelService
    ) {
        this.stationId = stationId;
        this.warningLevelService = warningLevelService;
    }

    @Scheduled(fixedRate = 10000)
    public synchronized void generateMeasurement() {
        double waterLevel = 1.0 + Math.random() * 3.0;

        Measurement measurement = new Measurement(
                LocalDateTime.now(),
                waterLevel,
                100 + Math.random() * 30,
                2 + Math.random() * 3,
                15 + Math.random() * 5,
                80 + Math.random() * 20,
                warningLevelService.calculateWarningLevel(waterLevel),
                StationStatus.ONLINE
        );

        measurement.setStationId(stationId);
        measurements.add(measurement);
    }

    public synchronized List<Measurement> getMeasurements() {
        return new ArrayList<>(measurements);
    }

    public synchronized Measurement getLatestMeasurement() {
        if (measurements.isEmpty()) {
            return null;
        }

        return measurements.get(measurements.size() - 1);
    }
}