package br.edu.ifpb.academia.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Configuration;

/**
 * Mantém a leitura disponível quando o Redis falha. O erro é registrado e o
 * fluxo segue para o banco, em vez de devolver erro ao cliente.
 */
@Configuration
public class CacheConfig implements CachingConfigurer {

	private static final Logger log = LoggerFactory.getLogger(CacheConfig.class);

	@Override
	public CacheErrorHandler errorHandler() {
		return new CacheErrorHandler() {

			@Override
			public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {
				log.warn("Falha ao ler o cache '{}' da chave '{}'. A leitura segue para o banco. Causa: {}",
						cache.getName(), key, exception.getMessage());
			}

			@Override
			public void handleCachePutError(RuntimeException exception, Cache cache, Object key, Object value) {
				log.warn("Falha ao gravar o cache '{}' da chave '{}'. A resposta segue para o cliente. Causa: {}",
						cache.getName(), key, exception.getMessage());
			}

			@Override
			public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {
				log.warn("Falha ao invalidar o cache '{}' da chave '{}'. A escrita segue confirmada. Causa: {}",
						cache.getName(), key, exception.getMessage());
			}

			@Override
			public void handleCacheClearError(RuntimeException exception, Cache cache) {
				log.warn("Falha ao limpar o cache '{}'. A operação segue. Causa: {}",
						cache.getName(), exception.getMessage());
			}
		};
	}
}
