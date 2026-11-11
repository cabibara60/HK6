package di;

import java.util.function.Function;

record ServiceDescriptor<T>(
        Class<T> serviceType,
        ServiceLifetime lifetime,
        Function<ServiceProvider, T> factory) {
}
