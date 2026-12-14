package br.edu.ifpb.academia.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import br.edu.ifpb.academia.exception.RegraDeNegocioException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

class StorageServiceTest {

	private S3Client s3Client;
	private StorageService storageService;

	@BeforeEach
	void preparar() {
		s3Client = mock(S3Client.class);
		storageService = new StorageService(s3Client);
		ReflectionTestUtils.setField(storageService, "bucketName", "meus-arquivos");
	}

	@Test
	void enviaArquivoComPastaUuidEExtensao() {
		MockMultipartFile arquivo = new MockMultipartFile(
				"file", "foto.png", "image/png", "conteudo".getBytes(StandardCharsets.UTF_8));

		String chave = storageService.uploadFile(arquivo, "fotos-alunos");

		assertTrue(chave.startsWith("fotos-alunos/"));
		assertTrue(chave.endsWith(".png"));

		ArgumentCaptor<PutObjectRequest> captor = ArgumentCaptor.forClass(PutObjectRequest.class);
		verify(s3Client).putObject(captor.capture(), any(RequestBody.class));
		PutObjectRequest enviado = captor.getValue();
		assertEquals("meus-arquivos", enviado.bucket());
		assertEquals(chave, enviado.key());
		assertEquals("image/png", enviado.contentType());
	}

	@Test
	void arquivoSemExtensaoGeraChaveSemPonto() {
		MockMultipartFile arquivo = new MockMultipartFile(
				"file", "foto", "application/octet-stream", "conteudo".getBytes(StandardCharsets.UTF_8));

		String chave = storageService.uploadFile(arquivo, "fotos-alunos");

		assertTrue(chave.startsWith("fotos-alunos/"));
		assertFalse(chave.contains("."));
	}

	@Test
	void rejeitaArquivoVazioSemChamarS3() {
		MockMultipartFile arquivo = new MockMultipartFile(
				"file", "foto.png", "image/png", new byte[0]);

		RegraDeNegocioException falha = assertThrows(
				RegraDeNegocioException.class,
				() -> storageService.uploadFile(arquivo, "fotos-alunos"));

		assertEquals("Arquivo vazio.", falha.getMessage());
		verifyNoInteractions(s3Client);
	}

	@Test
	void converteFalhaDoS3EmErroDeNegocio() {
		MockMultipartFile arquivo = new MockMultipartFile(
				"file", "foto.png", "image/png", "conteudo".getBytes(StandardCharsets.UTF_8));
		doThrow(S3Exception.builder().message("bucket indisponível").build())
				.when(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));

		RegraDeNegocioException falha = assertThrows(
				RegraDeNegocioException.class,
				() -> storageService.uploadFile(arquivo, "fotos-alunos"));

		assertTrue(falha.getMessage().startsWith("Erro ao enviar arquivo para o Storage:"));
	}
}
