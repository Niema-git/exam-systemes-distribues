package ma.enset.analyticsservice.web;

import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.apache.kafka.streams.state.WindowStoreIterator;
import org.springframework.http.MediaType;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import static ma.enset.analyticsservice.streams.OrdersStreamConfig.ALL_ORDERS;
import static ma.enset.analyticsservice.streams.OrdersStreamConfig.STATS_STORE;

@RestController
public class AnalyticsController {
    private final StreamsBuilderFactoryBean factoryBean;

    public AnalyticsController(StreamsBuilderFactoryBean factoryBean) {
        this.factoryBean = factoryBean;
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("count", 0L);
        result.put("total", 0.0);
        result.put("time", Instant.now().toString());
        KafkaStreams streams = factoryBean.getKafkaStreams();
        if (streams == null || streams.state() != KafkaStreams.State.RUNNING) return result;
        ReadOnlyWindowStore<String, String> store = streams.store(
                StoreQueryParameters.fromNameAndType(STATS_STORE, QueryableStoreTypes.windowStore()));
        Instant now = Instant.now();
        try (WindowStoreIterator<String> iterator = store.fetch(ALL_ORDERS, now.minusSeconds(5), now)) {
            while (iterator.hasNext()) {
                KeyValue<Long, String> next = iterator.next();
                String[] parts = next.value.split(":");
                result.put("count", Long.parseLong(parts[0]));
                result.put("total", Double.parseDouble(parts[1]));
            }
        }
        return result;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Map<String, Object>> stream() {
        return Flux.interval(Duration.ofSeconds(1)).map(tick -> stats());
    }
}
