package br.edu.ifpb.academia.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import com.zaxxer.hikari.HikariDataSource;

class DataSourceConfigTest {

	@Test
	void exigeUriDeConexaoConfigurada() {
		MockEnvironment environment = new MockEnvironment()
				.withProperty("SUPABASE_DATABASE_URL", "");

		IllegalStateException exception = assertThrows(
				IllegalStateException.class,
				() -> new DataSourceConfig().dataSource(environment));

		assertEquals(
				"Defina SUPABASE_DATABASE_URL no arquivo .env com a URI de conexão do PostgreSQL do Supabase",
				exception.getMessage());
	}

	@Test
	void converteUriPostgresqlParaUrlJdbc() {
		MockEnvironment environment = new MockEnvironment()
				.withProperty(
						"SUPABASE_DATABASE_URL",
						"postgresql://usuario:senha%40teste@db.example.supabase.co:5432/postgres");

		try (HikariDataSource dataSource = (HikariDataSource) new DataSourceConfig().dataSource(environment)) {
			assertEquals(
					"jdbc:postgresql://db.example.supabase.co:5432/postgres?sslmode=require",
					dataSource.getJdbcUrl());
			assertEquals("usuario", dataSource.getUsername());
			assertEquals("senha@teste", dataSource.getPassword());
		}
	}
}
