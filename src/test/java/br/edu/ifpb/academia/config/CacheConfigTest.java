package br.edu.ifpb.academia.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import br.edu.ifpb.academia.dto.response.Responses.PlanoResponse;
import br.edu.ifpb.academia.enums.TipoPlano;

class CacheConfigTest {

	@Test
	void serializaPlanoEmJsonNoCachePlanos() {
		RedisCacheManager.RedisCacheManagerBuilder builder = RedisCacheManager.builder();
		new CacheConfig().planosEmJson().customize(builder);

		RedisCacheConfiguration configuration = builder.getCacheConfigurationFor("planos").orElseThrow();
		SerializationPair<Object> pair = configuration.getValueSerializationPair();
		PlanoResponse plano = new PlanoResponse(
				1L, TipoPlano.DIARIO, new BigDecimal("20.00"), 1, BigDecimal.ZERO, "Acesso diario");

		ByteBuffer serialized = pair.write(plano);
		String json = StandardCharsets.UTF_8.decode(serialized.duplicate()).toString();

		assertTrue(json.contains("\"tipo\":\"DIARIO\""));
		assertEquals(plano, pair.read(serialized));
	}
}
