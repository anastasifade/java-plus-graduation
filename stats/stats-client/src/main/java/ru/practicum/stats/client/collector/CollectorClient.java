package ru.practicum.stats.client.collector;

import net.devh.boot.grpc.client.inject.GrpcClient;
import ru.practicum.common.dto.action.UserAction;
import ru.practicum.common.logging.Loggable;
import ru.practicum.ewm.stats.proto.UserActionControllerGrpc;
import ru.practicum.stats.client.mapper.UserActionMapper;

@Loggable
public class CollectorClient {

    @GrpcClient("collector")
    private UserActionControllerGrpc.UserActionControllerBlockingStub client;

    public void registerAction(UserAction action) {
        client.collectUserAction(UserActionMapper.toProto(action));
    }

}
