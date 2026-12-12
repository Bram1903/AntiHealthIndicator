package com.deathmotion.antihealthindicator;

import com.deathmotion.conduit.api.release.Release;
import com.deathmotion.conduit.api.user.ConduitUser;
import com.deathmotion.conduit.api.world.entity.EntityType;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public final class Fakes {

    private Fakes() {}

    public static <T> T answering(Class<T> type, Map<String, Function<Object[], Object>> answers) {
        return recording(type, new HashMap<>(), answers);
    }

    public static <T> T recording(
            Class<T> type, Map<String, Object> written, Map<String, Function<Object[], Object>> answers) {
        InvocationHandler handler = (proxy, method, arguments) -> {
            Object[] given = arguments == null ? new Object[0] : arguments;
            Function<Object[], Object> answer = answers.get(method.getName());
            if (answer != null) {
                return answer.apply(given);
            }
            if (given.length == 1 && method.getReturnType() == void.class) {
                written.put(method.getName(), given[0]);
                return null;
            }
            if (given.length == 0 && written.containsKey(method.getName())) {
                return written.get(method.getName());
            }
            throw new UnsupportedOperationException(type.getSimpleName() + "." + method.getName());
        };
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler));
    }

    public static ConduitUser user(Release client, int entityId, List<Object> sent) {
        return user(client, entityId, sent, Map.of());
    }

    public static ConduitUser user(Release client, int entityId, List<Object> sent, Map<Integer, EntityType> types) {
        return answering(
                ConduitUser.class,
                Map.of(
                        "protocol", arguments -> client.protocol(),
                        "release", arguments -> client,
                        "entityId", arguments -> entityId,
                        "entityType", arguments -> types.get((Integer) arguments[0]),
                        "send", arguments -> sent.add(arguments[0])));
    }
}
