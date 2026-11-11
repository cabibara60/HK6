package di;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ServiceProvider implements AutoCloseable {
    private final Map<Class<?>, ServiceDescriptor<?>> descriptors;
    private final Map<Class<?>, Object> singletonInstances;
    private final Map<Class<?>, Object> scopedInstances = new LinkedHashMap<>();
    private final boolean root;

    private ServiceProvider(
            Map<Class<?>, ServiceDescriptor<?>> descriptors,
            Map<Class<?>, Object> singletonInstances,
            boolean root) {
        this.descriptors = descriptors;
        this.singletonInstances = singletonInstances;
        this.root = root;
    }

    static ServiceProvider createRoot(Map<Class<?>, ServiceDescriptor<?>> descriptors) {
        return new ServiceProvider(descriptors, new LinkedHashMap<>(), true);
    }

    public ServiceProvider createScope() {
        return new ServiceProvider(descriptors, singletonInstances, false);
    }

    public <T> T getRequiredService(Class<T> serviceType) {
        ServiceDescriptor<?> descriptor = descriptors.get(serviceType);
        if (descriptor == null) {
            throw new IllegalArgumentException("Dịch vụ chưa được đăng ký: " + serviceType.getName());
        }

        Object instance = switch (descriptor.lifetime()) {
            case TRANSIENT -> descriptor.factory().apply(this);
            case SCOPED -> getOrCreate(scopedInstances, serviceType, descriptor);
            case SINGLETON -> getOrCreate(singletonInstances, serviceType, descriptor);
        };
        return serviceType.cast(instance);
    }

    /* Không dùng Map.computeIfAbsent vì factory có thể resolve dependency khác
       và thay đổi chính map instance trong lúc factory đang chạy. */
    private Object getOrCreate(
            Map<Class<?>, Object> instances,
            Class<?> serviceType,
            ServiceDescriptor<?> descriptor) {
        Object existing = instances.get(serviceType);
        if (existing != null) return existing;

        Object created = descriptor.factory().apply(this);
        instances.put(serviceType, created);
        return created;
    }

    @Override
    public void close() {
        closeInstances(scopedInstances);
        if (root) closeInstances(singletonInstances);
    }

    private static void closeInstances(Map<Class<?>, Object> instances) {
        List<Object> values = new ArrayList<>(instances.values());
        for (int index = values.size() - 1; index >= 0; index--) {
            if (values.get(index) instanceof AutoCloseable closeable) {
                try {
                    closeable.close();
                } catch (Exception exception) {
                    throw new IllegalStateException("Không thể giải phóng dịch vụ.", exception);
                }
            }
        }
        instances.clear();
    }
}
