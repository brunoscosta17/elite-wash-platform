package pt.elitewash.catalog.domain;

import pt.elitewash.shared.domain.Money;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

/**
 * Serviço oferecido pela Elite Wash (ex.: Lavagem Exterior, Polimento, Coating Cerâmico).
 * Entidade: a identidade é o id, não os atributos.
 */
public final class DetailingService {

    private final UUID id;
    private String name;
    private Money basePrice;
    private Duration baseDuration;
    private boolean active;

    private DetailingService(UUID id, String name, Money basePrice, Duration baseDuration, boolean active) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = validateName(name);
        this.basePrice = Objects.requireNonNull(basePrice, "basePrice must not be null");
        this.baseDuration = validateDuration(baseDuration);
        this.active = active;
    }

    /** Cria um serviço novo no catálogo. */
    public static DetailingService create(String name, Money basePrice, Duration baseDuration) {
        return new DetailingService(UUID.randomUUID(), name, basePrice, baseDuration, true);
    }

    /** Recria um serviço já existente (ex.: carregado do banco de dados). */
    public static DetailingService reconstitute(UUID id, String name, Money basePrice,
                                                Duration baseDuration, boolean active) {
        return new DetailingService(id, name, basePrice, baseDuration, active);
    }

    // ===== Regras de negócio =====

    public Money priceFor(VehicleSize size) {
        Objects.requireNonNull(size, "size must not be null");
        ensureActive();
        return basePrice.times(size.priceMultiplier());
    }

    public Duration durationFor(VehicleSize size) {
        Objects.requireNonNull(size, "size must not be null");
        ensureActive();
        return baseDuration.plus(size.extraTime());
    }

    public void changePrice(Money newPrice) {
        this.basePrice = Objects.requireNonNull(newPrice, "newPrice must not be null");
    }

    public void rename(String newName) {
        this.name = validateName(newName);
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    // ===== Validações internas =====

    private void ensureActive() {
        if (!active) {
            throw new IllegalStateException("Service '%s' is not active".formatted(name));
        }
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        return name.strip();
    }

    private static Duration validateDuration(Duration duration) {
        Objects.requireNonNull(duration, "baseDuration must not be null");
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("baseDuration must be positive: " + duration);
        }
        return duration;
    }

    // ===== Getters (sem setters: o estado só muda pelas regras acima) =====

    public UUID id() { return id; }
    public String name() { return name; }
    public Money basePrice() { return basePrice; }
    public Duration baseDuration() { return baseDuration; }
    public boolean isActive() { return active; }

    // ===== Identidade =====

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DetailingService other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "DetailingService[id=%s, name=%s, basePrice=%s, active=%s]"
            .formatted(id, name, basePrice, active);
    }
}
