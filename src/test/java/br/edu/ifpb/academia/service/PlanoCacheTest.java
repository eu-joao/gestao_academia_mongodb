package br.edu.ifpb.academia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import br.edu.ifpb.academia.dto.request.PlanoRequest;
import br.edu.ifpb.academia.dto.response.Responses.PlanoResponse;
import br.edu.ifpb.academia.entity.Plano;
import br.edu.ifpb.academia.enums.TipoPlano;
import br.edu.ifpb.academia.repository.PlanoRepository;

@SpringJUnitConfig(PlanoCacheTest.Config.class)
class PlanoCacheTest {

	@Configuration
	@EnableCaching
	static class Config {

		@Bean
		CacheManager cacheManager() {
			return new ConcurrentMapCacheManager("planos");
		}

		@Bean
		PlanoRepository planoRepository() {
			return mock(PlanoRepository.class);
		}

		@Bean
		PlanoService planoService(PlanoRepository repository) {
			return new PlanoService(repository);
		}
	}

	@Autowired
	private PlanoService service;

	@Autowired
	private PlanoRepository repository;

	@Autowired
	private CacheManager cacheManager;

	private Plano plano;

	@BeforeEach
	void preparar() {
		reset(repository);
		plano = new Plano();
		plano.setId(1L);
		plano.setTipo(TipoPlano.MENSAL);
		plano.setValor(new BigDecimal("100.00"));
		plano.setDuracao(30);
		plano.setPercentualDesconto(BigDecimal.ZERO);
		plano.setDescricao("Plano mensal");
		when(repository.findById(1L)).thenReturn(Optional.of(plano));
		when(repository.save(any(Plano.class))).thenAnswer(invocation -> invocation.getArgument(0));
	}

	@AfterEach
	void limpar() {
		cacheManager.getCache("planos").clear();
	}

	@Test
	void segundaBuscaUsaCache() {
		PlanoResponse primeira = service.buscar(1L);
		PlanoResponse segunda = service.buscar(1L);

		assertEquals("Plano mensal", primeira.descricao());
		assertEquals(primeira, segunda);
		verify(repository, times(1)).findById(1L);
	}

	@Test
	void atualizacaoInvalidaCache() {
		service.buscar(1L);

		PlanoRequest request = new PlanoRequest(
				TipoPlano.MENSAL, new BigDecimal("120.00"), 30, BigDecimal.ZERO, "Plano reajustado");
		service.atualizar(1L, request);

		PlanoResponse resposta = service.buscar(1L);

		assertEquals("Plano reajustado", resposta.descricao());
		// primeira busca, busca interna do atualizar e busca após a invalidação
		verify(repository, times(3)).findById(1L);
	}
}
