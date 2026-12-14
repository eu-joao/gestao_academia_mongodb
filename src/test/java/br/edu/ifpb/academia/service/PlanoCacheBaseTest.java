package br.edu.ifpb.academia.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import br.edu.ifpb.academia.entity.Plano;
import br.edu.ifpb.academia.enums.TipoPlano;
import br.edu.ifpb.academia.repository.PlanoRepository;

/**
 * Montagem comum dos testes de cache de planos. Cada classe define só o
 * {@code CacheManager}: em memória ou com falha do Redis.
 */
abstract class PlanoCacheBaseTest {

	@Autowired
	protected PlanoService service;

	@Autowired
	protected PlanoRepository repository;

	protected Plano plano;

	@BeforeEach
	void preparar() {
		reset(repository);
		plano = planoPadrao();
		when(repository.findById(1L)).thenReturn(Optional.of(plano));
		when(repository.save(any(Plano.class))).thenAnswer(invocation -> invocation.getArgument(0));
	}

	protected static Plano planoPadrao() {
		Plano plano = new Plano();
		plano.setId(1L);
		plano.setTipo(TipoPlano.MENSAL);
		plano.setValor(new BigDecimal("100.00"));
		plano.setDuracao(30);
		plano.setPercentualDesconto(BigDecimal.ZERO);
		plano.setDescricao("Plano mensal");
		return plano;
	}

	@Configuration
	@EnableCaching
	protected static abstract class ConfiguracaoBase {

		@Bean
		PlanoRepository planoRepository() {
			return mock(PlanoRepository.class);
		}

		@Bean
		PlanoService planoService(PlanoRepository repository) {
			return new PlanoService(repository);
		}
	}
}
