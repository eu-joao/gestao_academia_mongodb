package br.edu.ifpb.academia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.hibernate.StaleObjectStateException;
import org.hibernate.StaleStateException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import br.edu.ifpb.academia.entity.Aluno;
import br.edu.ifpb.academia.entity.Cobranca;
import br.edu.ifpb.academia.entity.Contrato;
import br.edu.ifpb.academia.entity.Plano;
import br.edu.ifpb.academia.entity.Unidade;
import br.edu.ifpb.academia.enums.NivelExperiencia;
import br.edu.ifpb.academia.enums.StatusCobranca;
import br.edu.ifpb.academia.enums.TipoPlano;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.OptimisticLockException;

@DataJpaTest
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class CobrancaConcorrenciaTest {

	private static final long ESPERA_SEGUNDOS = 20;

	@Autowired
	private EntityManagerFactory entityManagerFactory;

	private Long cobrancaId;

	@BeforeEach
	void prepararCobranca() {
		EntityManager em = entityManagerFactory.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();

		Aluno aluno = new Aluno();
		aluno.setNome("Aluno de teste");
		aluno.setCpf("000.000.000-00");
		aluno.setTelefone("(00) 00000-0000");
		aluno.setEmail("aluno.teste@example.invalid");
		aluno.setDataNascimento(LocalDate.of(2000, 1, 1));
		aluno.setPeso(new BigDecimal("70.00"));
		aluno.setAltura(new BigDecimal("1.75"));
		aluno.setNivelExperiencia(NivelExperiencia.INICIANTE);
		aluno.setFrequenciaSemanal(3);
		em.persist(aluno);

		Unidade unidade = new Unidade();
		unidade.setNome("Unidade de teste");
		unidade.setEndereco("Rua de teste, 1");
		unidade.setCnpj("00.000.000/0000-00");
		unidade.setTelefone("(00) 00000-0000");
		em.persist(unidade);

		Plano plano = new Plano();
		plano.setTipo(TipoPlano.MENSAL);
		plano.setValor(new BigDecimal("100.00"));
		plano.setDuracao(30);
		plano.setPercentualDesconto(BigDecimal.ZERO);
		plano.setDescricao("Plano mensal de teste");
		em.persist(plano);

		Contrato contrato = new Contrato();
		contrato.setAluno(aluno);
		contrato.setUnidade(unidade);
		contrato.setDataInicio(LocalDate.now());
		contrato.setPlano(plano);
		em.persist(contrato);

		Cobranca cobranca = new Cobranca();
		cobranca.setContrato(contrato);
		cobranca.setDataVencimento(LocalDate.now().plusDays(10));
		cobranca.setValor(plano.getValor());
		em.persist(cobranca);

		tx.commit();
		cobrancaId = cobranca.getId();
		em.close();
	}

	@AfterEach
	void limparDados() {
		EntityManager em = entityManagerFactory.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		em.createQuery("delete from Cobranca").executeUpdate();
		em.createQuery("delete from Contrato").executeUpdate();
		em.createQuery("delete from Plano").executeUpdate();
		em.createQuery("delete from Unidade").executeUpdate();
		em.createQuery("delete from Aluno").executeUpdate();
		tx.commit();
		em.close();
	}

	@Test
	void atualizacaoComVersaoObsoletaEhRejeitadaSemSobrescreverAPrimeira() throws Exception {
		CountDownLatch carregaram = new CountDownLatch(2);
		CountDownLatch primeiraConfirmada = new CountDownLatch(1);
		CountDownLatch liberada = new CountDownLatch(0);
		CountDownLatch semEspera = new CountDownLatch(1);

		ExecutorService executor = Executors.newFixedThreadPool(2);
		try {
			Future<Throwable> primeira = executor.submit(
					() -> atualizar(StatusCobranca.PAGO, carregaram, liberada, primeiraConfirmada));
			Future<Throwable> segunda = executor.submit(
					() -> atualizar(StatusCobranca.ATRASADO, carregaram, primeiraConfirmada, semEspera));

			assertNull(primeira.get(ESPERA_SEGUNDOS, TimeUnit.SECONDS),
					"a primeira atualização deve ser confirmada");

			Throwable falha = segunda.get(ESPERA_SEGUNDOS, TimeUnit.SECONDS);
			assertNotNull(falha, "a atualização com versão obsoleta deve ser rejeitada");
			assertTrue(conflitoDeVersao(falha),
					"a falha deve ser de bloqueio otimista, mas foi: " + falha);
		} finally {
			executor.shutdownNow();
		}

		Cobranca persistida = carregarCobranca();
		assertEquals(StatusCobranca.PAGO, persistida.getStatus(),
				"a segunda atualização não pode sobrescrever a primeira");
		assertEquals(1L, persistida.getVersion(),
				"a versão deve avançar apenas uma vez");
	}

	@Test
	void atualizacaoComVersaoAtualEhConfirmada() {
		atualizarDireto(StatusCobranca.PAGO);

		EntityManager em = entityManagerFactory.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Cobranca cobranca = em.find(Cobranca.class, cobrancaId);
		cobranca.setStatus(StatusCobranca.ATRASADO);
		tx.commit();
		em.close();

		Cobranca persistida = carregarCobranca();
		assertEquals(StatusCobranca.ATRASADO, persistida.getStatus());
		assertEquals(2L, persistida.getVersion(),
				"cada atualização confirmada deve avançar a versão");
	}

	private Throwable atualizar(
			StatusCobranca novoStatus,
			CountDownLatch carregaram,
			CountDownLatch espera,
			CountDownLatch terminou) {
		EntityManager em = entityManagerFactory.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		try {
			tx.begin();
			Cobranca cobranca = em.find(Cobranca.class, cobrancaId);
			carregaram.countDown();
			if (!carregaram.await(ESPERA_SEGUNDOS, TimeUnit.SECONDS)) {
				throw new IllegalStateException("as transações não leram a cobrança ao mesmo tempo");
			}
			if (!espera.await(ESPERA_SEGUNDOS, TimeUnit.SECONDS)) {
				throw new IllegalStateException("tempo esgotado aguardando a outra transação");
			}
			cobranca.setStatus(novoStatus);
			tx.commit();
			return null;
		} catch (Throwable falha) {
			if (tx.isActive()) {
				tx.rollback();
			}
			return falha;
		} finally {
			terminou.countDown();
			em.close();
		}
	}

	private void atualizarDireto(StatusCobranca novoStatus) {
		EntityManager em = entityManagerFactory.createEntityManager();
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		Cobranca cobranca = em.find(Cobranca.class, cobrancaId);
		cobranca.setStatus(novoStatus);
		tx.commit();
		em.close();
	}

	private Cobranca carregarCobranca() {
		EntityManager em = entityManagerFactory.createEntityManager();
		try {
			return em.find(Cobranca.class, cobrancaId);
		} finally {
			em.close();
		}
	}

	private boolean conflitoDeVersao(Throwable falha) {
		Throwable atual = falha;
		while (atual != null) {
			if (atual instanceof OptimisticLockException
					|| atual instanceof OptimisticLockingFailureException
					|| atual instanceof StaleObjectStateException
					|| atual instanceof StaleStateException) {
				return true;
			}
			atual = atual.getCause();
		}
		return false;
	}
}
