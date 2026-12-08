package br.com.medpro;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import br.com.medpro.infra.exception.ValidacaoException;
import br.com.medpro.model.entity.Consulta;
import br.com.medpro.service.validacoes.cancelamento.ValidadorAntecedenciaCancelamento;

@SpringBootTest
@AutoConfigureMockMvc
class ConsultaFluxoTests {

    @Autowired
    private MockMvc mvc;

    private String token;

    @Test
    void fluxoCompletoDeConsultas() throws Exception {
        mvc.perform(get("/consultas")).andExpect(status().isUnauthorized());
        mvc.perform(json(post("/login"), "{\"login\":\"admin@medpro.com\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());
        token = JsonPath.read(mvc.perform(json(post("/login"), "{\"login\":\"admin@medpro.com\",\"senha\":\"123456\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(), "$.token");

        var medico1 = criar("/medicos", medico("Ana", "1001"));
        var medico2 = criar("/medicos", medico("Bruno", "1002"));
        var paciente1 = criar("/pacientes", paciente("Carlos", "111.111.111-11"));
        var paciente2 = criar("/pacientes", paciente("Diana", "222.222.222-22"));

        auth(json(post("/medicos"), "{}")).andExpect(status().isBadRequest()).andExpect(jsonPath("$[0].campo").exists());
        auth(get("/medicos/9999")).andExpect(status().isNotFound());

        var segunda = LocalDate.now().plusDays(3).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        var dezHoras = segunda.atTime(10, 0);

        var consulta1 = JsonPath.parse(agendar(medico1, paciente1, dezHoras)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", Matchers.endsWith("/consultas/1")))
                .andReturn().getResponse().getContentAsString());
        var idConsulta1 = ((Number) consulta1.read("$.id")).longValue();

        erro(agendar(medico1, paciente2, dezHoras.plusMinutes(30)), "Médico já possui");
        erro(agendar(medico2, paciente1, segunda.atTime(15, 0)), "Paciente já possui");
        erro(agendar(medico2, paciente2, segunda.minusDays(1).atTime(10, 0)), "horário de funcionamento");
        erro(agendar(medico2, paciente2, segunda.atTime(6, 0)), "horário de funcionamento");
        erro(agendar(medico2, paciente2, segunda.atTime(18, 30)), "duração de 1 hora");
        erro(agendar(medico2, paciente2, LocalDateTime.now().plusMinutes(10)), "");

        // sem médico: o único livre às 10h é o médico 2
        agendar(null, paciente2, dezHoras).andExpect(status().isCreated()).andExpect(jsonPath("$.idMedico").value(medico2));

        var paciente3 = criar("/pacientes", paciente("Eva", "333.333.333-33"));
        auth(delete("/pacientes/" + paciente3)).andExpect(status().isNoContent());
        erro(agendar(medico2, paciente3, segunda.atTime(12, 0)), "paciente inativo");

        var medico3 = criar("/medicos", medico("Caio", "1003"));
        auth(delete("/medicos/" + medico3)).andExpect(status().isNoContent());
        erro(agendar(medico3, paciente1, segunda.plusDays(1).atTime(12, 0)), "médico inativo");
        erro(agendar(null, paciente3, segunda.plusDays(1).atTime(12, 0)), "paciente inativo");

        auth(get("/consultas")).andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].paciente").exists())
                .andExpect(jsonPath("$.content[0].cancelada").value(false));

        auth(json(delete("/consultas/" + idConsulta1), "{\"motivo\":\"XYZ\"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").exists());
        auth(json(delete("/consultas/" + idConsulta1), "{}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].campo").value("motivo"));
        auth(json(delete("/consultas/" + idConsulta1), "{\"motivo\":\"PACIENTE_DESISTIU\"}")).andExpect(status().isNoContent());
        erro(auth(json(delete("/consultas/" + idConsulta1), "{\"motivo\":\"OUTROS\"}")), "já está cancelada");
        auth(json(delete("/consultas/9999"), "{\"motivo\":\"OUTROS\"}")).andExpect(status().isNotFound());

        auth(get("/consultas/" + idConsulta1)).andExpect(jsonPath("$.motivoCancelamento").value("PACIENTE_DESISTIU"));
        // depois de cancelada, o horário do médico 1 volta a ficar livre
        agendar(medico1, paciente1, dezHoras).andExpect(status().isCreated());
    }

    @Test
    void cancelamentoExigeAntecedenciaDe24Horas() {
        var consulta = new Consulta(null, null, LocalDateTime.now().plusHours(2));
        assertThrows(ValidacaoException.class, () -> new ValidadorAntecedenciaCancelamento().validar(consulta));
    }

    private ResultActions agendar(Long medico, Long paciente, LocalDateTime data) throws Exception {
        var body = "{\"idMedico\":%s,\"idPaciente\":%d,\"data\":\"%s\"}".formatted(medico, paciente, data.withNano(0));
        return auth(json(post("/consultas"), body));
    }

    private void erro(ResultActions resultado, String trecho) throws Exception {
        resultado.andExpect(status().isBadRequest()).andExpect(jsonPath("$.mensagem", Matchers.containsString(trecho)));
    }

    private Long criar(String uri, String body) throws Exception {
        var resposta = auth(json(post(uri), body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(resposta, "$.id")).longValue();
    }

    private ResultActions auth(MockHttpServletRequestBuilder req) throws Exception {
        return mvc.perform(req.header("Authorization", "Bearer " + token));
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder req, String body) {
        return req.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static String endereco() {
        return "{\"logradouro\":\"Rua A\",\"bairro\":\"Centro\",\"cep\":\"13000-000\",\"cidade\":\"Campinas\",\"uf\":\"SP\"}";
    }

    private static String medico(String nome, String crm) {
        return "{\"nome\":\"%s\",\"email\":\"%s@medpro.com\",\"crm\":\"%s\",\"telefone\":\"1999999999\",\"especialidade\":\"CARDIOLOGIA\",\"endereco\":%s}"
                .formatted(nome, nome.toLowerCase(), crm, endereco());
    }

    private static String paciente(String nome, String cpf) {
        return "{\"nome\":\"%s\",\"email\":\"%s@email.com\",\"cpf\":\"%s\",\"telefone\":\"1988888888\",\"endereco\":%s}"
                .formatted(nome, nome.toLowerCase(), cpf, endereco());
    }
}
