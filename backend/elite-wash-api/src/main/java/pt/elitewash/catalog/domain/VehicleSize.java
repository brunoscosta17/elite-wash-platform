package pt.elitewash.catalog.domain;

import java.math.BigDecimal;
import java.time.Duration;

/**
 * Porte do veículo: influencia o preço e o tempo de cada serviço.
 */
public enum VehicleSize {

    SMALL("Citadino", new BigDecimal("1.00"), Duration.ZERO),
    MEDIUM("Berlina / Hatchback", new BigDecimal("1.15"), Duration.ofMinutes(15)),
    LARGE("SUV / Carrinha", new BigDecimal("1.30"), Duration.ofMinutes(30)),
    EXTRA_LARGE("Monovolume / Comercial", new BigDecimal("1.50"), Duration.ofMinutes(45));

    private final String description;
    private final BigDecimal priceMultiplier;
    private final Duration extraTime;

    // O construtor de um enum é sempre private: ninguém cria novas instâncias.
    VehicleSize(String description, BigDecimal priceMultiplier, Duration extraTime) {
        this.description = description;
        this.priceMultiplier = priceMultiplier;
        this.extraTime = extraTime;
    }

    public String description() {
        return description;
    }

    public BigDecimal priceMultiplier() {
        return priceMultiplier;
    }

    public Duration extraTime() {
        return extraTime;
    }
}
