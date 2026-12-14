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
import java.util.Optional;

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
import br.edu.ifpb.academia.entity.Plano;
import br.edu.ifpb.academia.enums.TipoPlano;
import br.edu.ifpb.academia.repository.PlanoRepository;

@SpringJUnitConfig(PlanoCacheDegradacaoTest.Config.class)
class PlanoCacheDegradacaoTest {

	@Configuration
	@EnableCaching
	@Import(CacheConfig.class)
	static class Config {

		@Bean
		CacheManager cacheManager() {
			return mock(CacheManager.class);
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

	private Cache cache;
	private Plano plano;

	@BeforeEach
	void preparar() {
		reset(repository, cacheManager);
		cache = mock(Cache.class);
		when(cacheManager.getCache("planos")).thenReturn(cache);

		plano = new Plano();
		plano.setId(1L);
		plano.setTipo(TipoPlano.MENSAL);
		plano.setValor(new BigDecimal("100.00"));
		plano.setDuracao(30);
		plano.setPercentualDesconto(BigDecimal.ZERO);
		plano.setDescricao("Plano mensal");
		when(repository.findById(1L)).thenReturn(Optional.of(plano));
		when(repository.save(any(Plano.class))).thenAnswer(invocation -> invocation.getArgument(0));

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
