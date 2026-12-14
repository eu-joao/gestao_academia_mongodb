package br.edu.ifpb.academia.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

import br.edu.ifpb.academia.entity.Cobranca;
import jakarta.persistence.Version;

class CobrancaOptimisticLockingTest {

	@Test
	void cobrancaDeclaraCampoDeVersaoJPA() throws NoSuchFieldException {
		Field version = Cobranca.class.getDeclaredField("version");

		assertEquals(Long.class, version.getType());
		assertNotNull(version.getAnnotation(Version.class));
	}
}
