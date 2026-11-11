package di;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public final class ServiceCollection {
    private final Map<Class<?>, ServiceDescriptor<?>> descriptors = new LinkedHashMap<>();

    public <T> ServiceCollection add(
            Class<T> serviceType,
            ServiceLifetime lifetime,
            Function<ServiceProvider, T> factory) {
        descriptors.put(serviceType, new ServiceDescriptor<>(serviceType, lifetime, factory));
        return this;
    }

    public ServiceProvider buildServiceProvider() {
        return ServiceProvider.createRoot(Map.copyOf(descriptors));
    }
}
