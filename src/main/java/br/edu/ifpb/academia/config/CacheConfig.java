package br.edu.ifpb.academia.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.cache.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import br.edu.ifpb.academia.dto.response.Responses.PlanoResponse;

/**
 * Serializa o cache de planos em JSON e mantém a leitura disponível quando o
 * Redis falha. O erro é registrado e o fluxo segue para o banco, em vez de
 * devolver erro ao cliente.
 */
@Configuration
public class CacheConfig implements CachingConfigurer {

	private static final Logger log = LoggerFactory.getLogger(CacheConfig.class);

	@Bean
	RedisCacheManagerBuilderCustomizer planosEmJson() {
		return builder -> {
			Jackson2JsonRedisSerializer<PlanoResponse> serializer = new Jackson2JsonRedisSerializer<>(
					PlanoResponse.class);
			RedisCacheConfiguration configuration = builder.cacheDefaults().serializeValuesWith(
					RedisSerializationContext.SerializationPair.fromSerializer(serializer));
			builder.withCacheConfiguration("planos", configuration);
		};
	}

	@Override
	public CacheErrorHandler errorHandler() {
		return new CacheErrorHandler() {

			@Override
			public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
				registrar("ler", cache, key, "A leitura segue para o banco", exception);
			}

			@Override
			public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
				registrar("gravar", cache, key, "A resposta segue para o cliente", exception);
			}

			@Override
			public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
				registrar("invalidar", cache, key, "A escrita segue confirmada", exception);
			}

			@Override
			public void handleCacheClearError(RuntimeException exception, Cache cache) {
				registrar("limpar", cache, null, "A operação segue", exception);
			}
		};
	}

	private static void registrar(String operacao, Cache cache, Object chave, String consequencia,
			RuntimeException exception) {
		if (chave != null) {
			log.warn("Falha ao {} o cache '{}' da chave '{}'. {}.", operacao, cache.getName(), chave,
					consequencia, exception);
		} else {
			log.warn("Falha ao {} o cache '{}'. {}.", operacao, cache.getName(), consequencia, exception);
		}
	}
}
