package at.ac.tgm.floodmonitor.services;

import at.ac.tgm.floodmonitor.model.Measurement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Profile("zentrale")
public class CentralService {

    private static final Logger log =
            LoggerFactory.getLogger(CentralService.class);

    private final RestClient restClient;
    private final String[] stationUrls;

    private final List<Measurement> history = new ArrayList<>();
    private final Set<String> knownMeasurements = new HashSet<>();

    public CentralService(
            RestClient.Builder builder,
            @Value("${central.station-urls}") String stationUrls
    ) {
        this.stationUrls = stationUrls.split(",");

        SimpleClientHttpRequestFactory factory =
                new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(2000);
        factory.setReadTimeout(3000);

        this.restClient = builder
                .requestFactory(factory)
                .build();
    }

    @Scheduled(fixedDelayString = "${central.poll-interval}")
    public void fetchMeasurements() {
        for (String url : stationUrls) {
            try {
                Measurement[] measurements = restClient.get()
                        .uri(url.trim())
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(Measurement[].class);

                if (measurements != null) {
                    saveNewMeasurements(measurements);
                }
            } catch (RestClientException exception) {
                log.warn(
                        "Abfrage von {} fehlgeschlagen: {}",
                        url,
                        exception.getMessage()
                );
            }
        }
    }

    private synchronized void saveNewMeasurements(
            Measurement[] measurements
    ) {
        for (Measurement measurement : measurements) {
            if (measurement == null
                    || measurement.getStationId() == null
                    || measurement.getTimestamp() == null) {
                continue;
            }

            String key = measurement.getStationId()
                    + "|" + measurement.getTimestamp();

            if (knownMeasurements.add(key)) {
                history.add(measurement);
            }
        }
    }

    public synchronized List<Measurement> getHistory() {
        return new ArrayList<>(history);
    }
}