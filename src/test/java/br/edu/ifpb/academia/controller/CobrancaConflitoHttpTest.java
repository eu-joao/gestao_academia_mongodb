package br.edu.ifpb.academia.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.edu.ifpb.academia.dto.request.CobrancaRequest;
import br.edu.ifpb.academia.exception.GlobalExceptionHandler;
import br.edu.ifpb.academia.service.CobrancaService;

class CobrancaConflitoHttpTest {

	@Test
	void atualizacaoConcorrenteRetornaHttp409() throws Exception {
		CobrancaService service = mock(CobrancaService.class);
		when(service.atualizar(eq(1L), any(CobrancaRequest.class)))
				.thenThrow(new OptimisticLockingFailureException("conflito de versão"));

		MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new CobrancaController(service))
				.setControllerAdvice(new GlobalExceptionHandler())
				.build();

		mockMvc.perform(put("/cobrancas/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"contratoId\":1,\"dataVencimento\":\"2026-12-31\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.erro")
						.value("O registro foi alterado por outra operação. Atualize os dados e tente novamente."));
	}
}
