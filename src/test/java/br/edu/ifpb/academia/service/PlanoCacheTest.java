package br.edu.ifpb.academia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterEach;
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
import br.edu.ifpb.academia.enums.TipoPlano;

@SpringJUnitConfig(PlanoCacheTest.Config.class)
class PlanoCacheTest extends PlanoCacheBaseTest {

	@Configuration
	@EnableCaching
	static class Config extends ConfiguracaoBase {

		@Bean
		CacheManager cacheManager() {
			return new ConcurrentMapCacheManager("planos");
		}
	}

	@Autowired
	private CacheManager cacheManager;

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
