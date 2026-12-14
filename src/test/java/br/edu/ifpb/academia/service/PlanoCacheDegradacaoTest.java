package br.edu.ifpb.academia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import br.edu.ifpb.academia.config.CacheConfig;
import br.edu.ifpb.academia.dto.request.PlanoRequest;
import br.edu.ifpb.academia.dto.response.Responses.PlanoResponse;
import br.edu.ifpb.academia.enums.TipoPlano;

@SpringJUnitConfig(PlanoCacheDegradacaoTest.Config.class)
class PlanoCacheDegradacaoTest extends PlanoCacheBaseTest {

	@Configuration
	@EnableCaching
	@Import(CacheConfig.class)
	static class Config extends ConfiguracaoBase {

		@Bean
		CacheManager cacheManager() {
			return mock(CacheManager.class);
		}
	}

	@Autowired
	private CacheManager cacheManager;

	private Cache cache;

	@Override
	@BeforeEach
	void preparar() {
		super.preparar();
		reset(cacheManager);
		cache = mock(Cache.class);
		when(cacheManager.getCache("planos")).thenReturn(cache);

		RedisConnectionFailureException falha = new RedisConnectionFailureException("Redis indisponível");
		when(cache.get(1L)).thenThrow(falha);
		doThrow(falha).when(cache).put(eq(1L), any());
		doThrow(falha).when(cache).evict(1L);
	}

	@Test
	void leituraSegueParaOBancoQuandoRedisFalha() {
		PlanoResponse resposta = service.buscar(1L);

		assertNotNull(resposta);
		assertEquals("Plano mensal", resposta.descricao());
		verify(cache).get(1L);
		verify(repository).findById(1L);
	}

	@Test
	void escritaSegueQuandoInvalidacaoDoCacheFalha() {
		PlanoRequest request = new PlanoRequest(
				TipoPlano.MENSAL, new BigDecimal("130.00"), 30, BigDecimal.ZERO, "Plano atualizado");

		PlanoResponse resposta = service.atualizar(1L, request);

		assertEquals("Plano atualizado", resposta.descricao());
		verify(cache).evict(1L);
		verify(repository).save(plano);
	}
}
