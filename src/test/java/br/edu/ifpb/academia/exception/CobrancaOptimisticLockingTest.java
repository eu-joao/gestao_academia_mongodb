package br.edu.ifpb.academia.exception;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

import br.edu.ifpb.academia.entity.Cobranca;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.Version;

class CobrancaOptimisticLockingTest {

	@Test
	void cobrancaDeclaraCampoDeVersaoJPA() throws NoSuchFieldException {
		Field version = Cobranca.class.getDeclaredField("version");

		assertEquals(Long.class, version.getType());
		assertNotNull(version.getAnnotation(Version.class));
	}

	@Test
	void conflitoDeVersaoRetornaHttp409() throws NoSuchMethodException {
		Method method = GlobalExceptionHandler.class.getMethod(
				"handleBloqueioOtimista", RuntimeException.class);
		ExceptionHandler exceptionHandler = method.getAnnotation(ExceptionHandler.class);
		ResponseStatus responseStatus = method.getAnnotation(ResponseStatus.class);

		assertArrayEquals(
				new Class<?>[] { OptimisticLockException.class, OptimisticLockingFailureException.class },
				exceptionHandler.value());
		assertEquals(HttpStatus.CONFLICT, responseStatus.value());

		Map<String, String> body = new GlobalExceptionHandler()
				.handleBloqueioOtimista(new OptimisticLockException());

		assertEquals(
				"O registro foi alterado por outra operação. Atualize os dados e tente novamente.",
				body.get("erro"));
	}
}
