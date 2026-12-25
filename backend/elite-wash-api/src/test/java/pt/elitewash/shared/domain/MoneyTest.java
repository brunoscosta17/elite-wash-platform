package pt.elitewash.shared.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoneyTest {

    @Nested
    @DisplayName("Criação")
    class Creation {

        @Test
        @DisplayName("normaliza para 2 casas decimais, então 10 e 10.00 são iguais")
        void normalizesScale() {
            assertThat(Money.euros("10")).isEqualTo(Money.euros("10.00"));
            assertThat(Money.euros("10").amount()).isEqualByComparingTo("10.00");
        }

        @Test
        @DisplayName("rejeita valores negativos")
        void rejectsNegative() {
            assertThatThrownBy(() -> Money.euros("-0.01"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
        }

        @Test
        @DisplayName("rejeita null")
        void rejectsNull() {
            assertThatNullPointerException().isThrownBy(() -> new Money(null));
        }
    }

    @Nested
    @DisplayName("Arredondamento bancário (HALF_EVEN)")
    class Rounding {

        @Test
        @DisplayName("2.345 arredonda para 2.34 (o 4 já é par)")
        void roundsDownToEven() {
            assertThat(Money.euros("2.345")).isEqualTo(Money.euros("2.34"));
        }

        @Test
        @DisplayName("2.355 arredonda para 2.36 (sobe para o par)")
        void roundsUpToEven() {
            assertThat(Money.euros("2.355")).isEqualTo(Money.euros("2.36"));
        }
    }

    @Nested
    @DisplayName("Operações")
    class Operations {

        @Test
        @DisplayName("soma retorna um novo Money sem alterar os originais")
        void plusIsImmutable() {
            Money a = Money.euros("10.00");
            Money b = Money.euros("5.50");

            Money result = a.plus(b);

            assertThat(result).isEqualTo(Money.euros("15.50"));
            assertThat(a).isEqualTo(Money.euros("10.00"));
        }

        @Test
        @DisplayName("multiplicação aplica o fator e arredonda")
        void timesAppliesFactor() {
            assertThat(Money.euros("10.05").times(new BigDecimal("1.15")))
                .isEqualTo(Money.euros("11.56")); // 11.5575 → 11.56
        }

        @Test
        @DisplayName("compara valores corretamente")
        void comparesValues() {
            assertThat(Money.euros("20").isGreaterThan(Money.euros("19.99"))).isTrue();
            assertThat(Money.euros("20")).isEqualByComparingTo(Money.euros("20.00"));
        }
    }

    @Test
    @DisplayName("teste de aprendizagem: double não serve para dinheiro")
    void doubleIsImprecise() {
        assertThat(0.1 + 0.2).isNotEqualTo(0.3);
        assertThat(Money.euros("0.1").plus(Money.euros("0.2"))).isEqualTo(Money.euros("0.3"));
    }
}
