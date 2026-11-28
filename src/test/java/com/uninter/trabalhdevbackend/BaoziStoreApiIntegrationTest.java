package com.uninter.trabalhdevbackend;

import com.uninter.trabalhdevbackend.repository.ClienteRepository;
import com.uninter.trabalhdevbackend.repository.PedidoRepository;
import com.uninter.trabalhdevbackend.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class BaoziStoreApiIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        pedidoRepository.deleteAll();
        clienteRepository.deleteAll();
        produtoRepository.deleteAll();
    }

    @Test
    void deveExecutarFluxoCompletoCrudBaoziStore() throws Exception {
        // 1. Criar Cliente
        String clienteJson = """
                {
                  "nome": "Alexandre123456",
                  "clienteDesde": "2026-03-01"
                }
                """;

        MvcResult clienteResult = mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(clienteJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Alexandre123456"))
                .andExpect(jsonPath("$.clienteDesde").value("2026-03-01"))
                .andReturn();

        Long clienteId = extractId(clienteResult);

        // 2. Criar Produto
        String produtoJson = """
                {
                  "nome": "Baozi Tradicional de Carne Suína",
                  "preco": 12.50,
                  "estoque": true
                }
                """;

        MvcResult produtoResult = mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(produtoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.nome").value("Baozi Tradicional de Carne Suína"))
                .andExpect(jsonPath("$.preco").value(12.50))
                .andExpect(jsonPath("$.estoque").value(true))
                .andReturn();

        Long produtoId = extractId(produtoResult);

        // 3. Criar Pedido
        String pedidoJson = """
                {
                  "clienteId": %d,
                  "produtoId": %d,
                  "quantidade": 4
                }
                """.formatted(clienteId, produtoId);

        MvcResult pedidoResult = mockMvc.perform(post("/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pedidoJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.clienteId").value(clienteId))
                .andExpect(jsonPath("$.produtoId").value(produtoId))
                .andExpect(jsonPath("$.quantidade").value(4))
                .andReturn();

        Long pedidoId = extractId(pedidoResult);

        // 4. Listagem geral (GET)
        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // 5. Consulta por ID (GET /{id})
        mockMvc.perform(get("/clientes/{id}", clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Alexandre123456"));

        mockMvc.perform(get("/produtos/{id}", produtoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Baozi Tradicional de Carne Suína"));

        mockMvc.perform(get("/pedidos/{id}", pedidoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(4));

        // 6. Atualização (PUT /{id})
        String pedidoAtualizadoJson = """
                {
                  "clienteId": %d,
                  "produtoId": %d,
                  "quantidade": 6
                }
                """.formatted(clienteId, produtoId);

        mockMvc.perform(put("/pedidos/{id}", pedidoId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pedidoAtualizadoJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidade").value(6));

        // 7. Não deve permitir deletar cliente ou produto vinculado a pedido (409 Conflict)
        mockMvc.perform(delete("/clientes/{id}", clienteId))
                .andExpect(status().isConflict());

        mockMvc.perform(delete("/produtos/{id}", produtoId))
                .andExpect(status().isConflict());

        // 8. Deletar Pedido, depois Produto e Cliente (DELETE /{id})
        mockMvc.perform(delete("/pedidos/{id}", pedidoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/pedidos/{id}", pedidoId))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/produtos/{id}", produtoId))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/clientes/{id}", clienteId))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveValidarErrosDeEntradaERegrasDeNegocio() throws Exception {
        // Cliente sem nome -> 400 Bad Request
        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nome").exists());

        // Produto fora de estoque não pode receber pedido -> 400 Bad Request
        MvcResult clienteRes = mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Cliente Teste\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        MvcResult produtoRes = mockMvc.perform(post("/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\": \"Baozi Especial\", \"preco\": 15.00, \"estoque\": false}"))
                .andExpect(status().isCreated())
                .andReturn();

        String pedidoSemEstoque = """
                {
                  "clienteId": %d,
                  "produtoId": %d,
                  "quantidade": 2
                }
                """.formatted(extractId(clienteRes), extractId(produtoRes));

        mockMvc.perform(post("/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pedidoSemEstoque))
                .andExpect(status().isBadRequest());

        // Consulta inexistente -> 404 Not Found
        mockMvc.perform(get("/clientes/99999"))
                .andExpect(status().isNotFound());
    }

    private Long extractId(MvcResult result) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get("id").asLong();
    }
}
