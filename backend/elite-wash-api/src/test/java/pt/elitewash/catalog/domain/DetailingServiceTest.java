package pt.elitewash.catalog.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pt.elitewash.shared.domain.Money;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DetailingServiceTest {

    private static final Money BASE_PRICE = Money.euros("40.00");
    private static final Duration BASE_DURATION = Duration.ofMinutes(60);

    private DetailingService exteriorWash() {
        return DetailingService.create("Lavagem Exterior", BASE_PRICE, BASE_DURATION);
    }

    @Nested
    @DisplayName("Criação")
    class Creation {

        @Test
        @DisplayName("gera id, fica ativo e remove espaços do nome")
        void createsActiveServiceWithTrimmedName() {
            DetailingService service =
                DetailingService.create("  Lavagem Exterior  ", BASE_PRICE, BASE_DURATION);

            assertThat(service.id()).isNotNull();
            assertThat(service.isActive()).isTrue();
            assertThat(service.name()).isEqualTo("Lavagem Exterior");
        }

        @Test
        @DisplayName("rejeita nome em branco")
        void rejectsBlankName() {
            assertThatThrownBy(() -> DetailingService.create("   ", BASE_PRICE, BASE_DURATION))
                .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("rejeita duração zero")
        void rejectsZeroDuration() {
            assertThatThrownBy(() -> DetailingService.create("Lavagem", BASE_PRICE, Duration.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Preço e duração por porte")
    class PricingBySize {

        @ParameterizedTest(name = "{0} → {1} EUR, {2} min")
        @CsvSource({
            "SMALL,       40.00, 60",
            "MEDIUM,      46.00, 75",
            "LARGE,       52.00, 90",
            "EXTRA_LARGE, 60.00, 105"
        })
        void calculatesPriceAndDuration(VehicleSize size, String expectedPrice, long expectedMinutes) {
            DetailingService service = exteriorWash();

            assertThat(service.priceFor(size)).isEqualTo(Money.euros(expectedPrice));
            assertThat(service.durationFor(size)).isEqualTo(Duration.ofMinutes(expectedMinutes));
        }

        @Test
        @DisplayName("serviço inativo não pode ser orçado")
        void inactiveServiceCannotBeQuoted() {
            DetailingService service = exteriorWash();
            service.deactivate();

            assertThatThrownBy(() -> service.priceFor(VehicleSize.SMALL))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("not active");
        }
    }

    @Nested
    @DisplayName("Identidade")
    class Identity {

        @Test
        @DisplayName("dois serviços com os mesmos dados mas ids diferentes NÃO são iguais")
        void differentIdsAreNotEqual() {
            assertThat(exteriorWash()).isNotEqualTo(exteriorWash());
        }

        @Test
        @DisplayName("mesmo id é o mesmo serviço, mesmo com atributos diferentes")
        void sameIdIsEqual() {
            UUID id = UUID.randomUUID();
            var original = DetailingService.reconstitute(id, "Lavagem", BASE_PRICE, BASE_DURATION, true);
            var renamed = DetailingService.reconstitute(id, "Lavagem Premium", Money.euros("55"), BASE_DURATION, false);

            assertThat(original).isEqualTo(renamed);
            assertThat(original).hasSameHashCodeAs(renamed);
        }

        @Test
        @DisplayName("alterar o preço não muda a identidade, o Set continua a encontrá-lo")
        void changingStateKeepsIdentity() {
            DetailingService service = exteriorWash();
            Set<DetailingService> catalog = Set.of(service);

            service.changePrice(Money.euros("45.00"));

            assertThat(catalog).contains(service);
            assertThat(service.priceFor(VehicleSize.SMALL)).isEqualTo(Money.euros("45.00"));
        }
    }
}
