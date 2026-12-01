package at.ac.tgm.floodmonitor.services;

import at.ac.tgm.floodmonitor.model.Station;
import at.ac.tgm.floodmonitor.model.StationStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class StationService {

    private final List<Station> stations = new ArrayList<>();
    private final boolean stationProcess;
    private long nextId = 4L;

    public StationService(
            @Value("${station.id:0}") Long stationId,
            @Value("${station.name:}") String stationName,
            @Value("${station.location:}") String stationLocation
    ) {
        stationProcess = stationId != 0L;

        if (stationProcess) {
            // Ein Stationsprozess kennt nur seine eigene Station.
            stations.add(new Station(
                    stationId,
                    stationName,
                    stationLocation,
                    StationStatus.ONLINE
            ));
        } else {
            // Die Zentrale kennt vorerst die drei festen Stationen.
            stations.add(new Station(
                    1L, "Station Donau", "Wien", StationStatus.ONLINE
            ));
            stations.add(new Station(
                    2L, "Station March", "Gänserndorf",
                    StationStatus.MAINTENANCE
            ));
            stations.add(new Station(
                    3L, "Station Inn", "Innsbruck", StationStatus.ONLINE
            ));
        }
    }

    public synchronized List<Station> getAllStations() {
        return new ArrayList<>(stations);
    }

    public synchronized Station getStationById(Long id) {
        for (Station station : stations) {
            if (station.getId().equals(id)) {
                return station;
            }
        }

        return null;
    }

    public synchronized int getStationCount() {
        return stations.size();
    }

    public synchronized Station addStation(Station station) {
        if (stationProcess) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Neue Stationen können nur in der Zentrale angelegt werden."
            );
        }

        station.setId(nextId++);
        stations.add(station);
        return station;
    }
}