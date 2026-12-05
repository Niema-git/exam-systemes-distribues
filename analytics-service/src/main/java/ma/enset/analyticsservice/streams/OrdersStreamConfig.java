package ma.enset.analyticsservice.streams;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.Stores;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.config.TopicBuilder;

import java.time.Duration;
import java.util.Locale;

@Configuration
@EnableKafkaStreams
public class OrdersStreamConfig {
    public static final String ORDERS_TOPIC = "orders";
    public static final String ANALYTICS_TOPIC = "orders-analytics";
    public static final String STATS_STORE = "orders-stats";
    public static final String ALL_ORDERS = "ALL";
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Bean
    public NewTopic ordersTopic() {
        return TopicBuilder.name(ORDERS_TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic analyticsTopic() {
        return TopicBuilder.name(ANALYTICS_TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    public KStream<String, String> ordersStream(StreamsBuilder builder) {
        KStream<String, String> orders = builder.stream(ORDERS_TOPIC, Consumed.with(Serdes.String(), Serdes.String()));
        orders.mapValues(this::total)
                .groupBy((key, total) -> ALL_ORDERS, Grouped.with(Serdes.String(), Serdes.Double()))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(Duration.ofSeconds(5)))
                .aggregate(() -> "0:0.0",
                        (key, total, stats) -> add(stats, total),
                        Materialized.<String, String>as(Stores.inMemoryWindowStore(STATS_STORE,
                                        Duration.ofMinutes(10), Duration.ofSeconds(5), false))
                                .withKeySerde(Serdes.String())
                                .withValueSerde(Serdes.String()))
                .toStream((windowedKey, stats) -> windowedKey.key() + "@" + windowedKey.window().start())
                .to(ANALYTICS_TOPIC, Produced.with(Serdes.String(), Serdes.String()));
        return orders;
    }

    private Double total(String json) {
        try {
            JsonNode node = objectMapper.readTree(json);
            return node.get("total").asDouble();
        } catch (Exception e) {
            return 0.0;
        }
    }

    private String add(String stats, Double total) {
        String[] parts = stats.split(":");
        long count = Long.parseLong(parts[0]) + 1;
        double sum = Double.parseDouble(parts[1]) + total;
        return String.format(Locale.ROOT, "%d:%.2f", count, sum);
    }
}
