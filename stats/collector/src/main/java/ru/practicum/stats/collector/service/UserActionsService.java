package ru.practicum.stats.collector.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.ewm.stats.avro.UserActionAvro;
import ru.practicum.ewm.stats.proto.UserActionProto;
import ru.practicum.stats.collector.mapper.UserActionMapper;
import ru.practicum.stats.collector.messaging.KafkaUserActionProducer;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserActionsService {

    private final KafkaUserActionProducer producer;

    public void collect(UserActionProto action) {
        UserActionAvro avro = UserActionMapper.toAvro(action);
        producer.send(avro);
        log.info("User action [{}] sent to Kafka.", action);
    }

}
