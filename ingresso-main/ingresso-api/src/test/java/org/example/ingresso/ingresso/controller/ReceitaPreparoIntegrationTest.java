package org.example.ingresso.ingresso.controller;

import com.jayway.jsonpath.JsonPath;
import org.example.ingresso.ingresso.model.Usuario;
import org.example.ingresso.ingresso.model.enums.UsuarioPerfil;
import org.example.ingresso.ingresso.repository.UsuarioRepository;
import org.example.ingresso.ingresso.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:receitas-integration;DB_CLOSE_DELAY=-1",
    "token.secret=0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
})
@AutoConfigureMockMvc
class ReceitaPreparoIntegrationTest {

    private static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TokenService tokenService;

    private String chefToken;
    private String secondChefToken;
    private String cookToken;
    private String secondCookToken;
    private String suffix;

    @BeforeEach
    void setUp() {
        suffix = UUID.randomUUID().toString().replace("-", "");
        chefToken = createAccount("Chef " + suffix, "chef-" + suffix + "@example.test", UsuarioPerfil.CHEF);
        secondChefToken = createAccount(
            "Chef 2 " + suffix, "chef-2-" + suffix + "@example.test", UsuarioPerfil.CHEF
        );
        cookToken = createAccount(
            "Cozinheiro " + suffix, "cook-" + suffix + "@example.test", UsuarioPerfil.COZINHEIRO
        );
        secondCookToken = createAccount(
            "Cozinheiro 2 " + suffix, "cook-2-" + suffix + "@example.test", UsuarioPerfil.COZINHEIRO
        );
    }

    @Test
    void acceptsMaximumPreparationTimeAndRejectsValuesOutsideRange() throws Exception {
        createRecipe("Receita Limite " + suffix, 1440, chefToken).andExpect(status().isCreated());
        createRecipe("Receita Longa " + suffix, 1441, chefToken)
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("1.440 minutos")));
        createRecipe("Receita Zero " + suffix, 0, chefToken)
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message", containsString("pelo menos 1 minuto")));
    }

    @Test
    void blocksDuplicateRecipeNamesIgnoringCaseAndAccents() throws Exception {
        createRecipe("Torta de Açúcar " + suffix, 35, chefToken).andExpect(status().isCreated());
        createRecipe("TORTA DE ACUCAR " + suffix, 40, chefToken).andExpect(status().isConflict());
    }

    @Test
    void checksRoleAndRecipeOwnershipForRecipeManagement() throws Exception {
        mockMvc.perform(post("/api/receitas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(recipeJson("Sem token " + suffix, 20)))
            .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/receitas")
                .header("Authorization", bearer(cookToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(recipeJson("Sem permissão " + suffix, 20)))
            .andExpect(status().isForbidden());

        long recipeId = createRecipeId("Receita de outro chef " + suffix, 30, chefToken);
        mockMvc.perform(put("/api/receitas/{id}", recipeId)
                .header("Authorization", bearer(secondChefToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(recipeJson("Edição indevida " + suffix, 30)))
            .andExpect(status().isForbidden());
    }

    @Test
    void schedulesPreparationRejectsOverlapsAndEnforcesFivePerDay() throws Exception {
        long recipeId = createRecipeId("Receita rápida " + suffix, 1, chefToken);
        publish(recipeId);
        Instant base = nextDayAt(LocalTime.of(7, 0));
        for (int index = 0; index < 5; index++) {
            schedule(recipeId, base.plusSeconds(index * 2L * 60 * 60), cookToken)
                .andExpect(status().isCreated());
        }
        schedule(recipeId, base.plusSeconds(10L * 60 * 60), cookToken)
            .andExpect(status().isConflict());

        long longRecipe = createRecipeId("Receita demorada " + suffix, 60, chefToken);
        publish(longRecipe);
        Instant otherDay = nextDayAt(LocalTime.of(7, 0)).plusSeconds(24 * 60 * 60);
        schedule(longRecipe, otherDay, secondCookToken).andExpect(status().isCreated());
        schedule(longRecipe, otherDay.plusSeconds(30 * 60), secondCookToken)
            .andExpect(status().isConflict());
    }

    @Test
    void draftAndInactiveRecipesCannotBeScheduled() throws Exception {
        long draftId = createRecipeId("Receita rascunho " + suffix, 20, chefToken);
        schedule(draftId, Instant.now().plusSeconds(7200), cookToken).andExpect(status().isNotFound());

        long publishedId = createRecipeId("Receita inativa " + suffix, 20, chefToken);
        publish(publishedId);
        mockMvc.perform(patch("/api/receitas/{id}/inativar", publishedId)
                .header("Authorization", bearer(chefToken)))
            .andExpect(status().isNoContent());
        schedule(publishedId, Instant.now().plusSeconds(10800), cookToken)
            .andExpect(status().isNotFound());
    }

    @Test
    void enforcesCancellationWindowTransitionsAndPreparationOwnership() throws Exception {
        long recipeId = createRecipeId("Receita de fluxo " + suffix, 10, chefToken);
        publish(recipeId);

        long cancelableId = scheduleId(recipeId, Instant.now().plusSeconds(3 * 60 * 60), cookToken);
        mockMvc.perform(patch("/api/preparos/{id}/cancelar", cancelableId)
                .header("Authorization", bearer(cookToken)))
            .andExpect(status().isNoContent());

        long lateId = scheduleId(recipeId, Instant.now().plusSeconds(30 * 60), cookToken);
        mockMvc.perform(patch("/api/preparos/{id}/cancelar", lateId)
                .header("Authorization", bearer(cookToken)))
            .andExpect(status().isConflict());

        long transitionId = scheduleId(recipeId, Instant.now().plusSeconds(5 * 60 * 60), cookToken);
        mockMvc.perform(patch("/api/preparos/{id}/concluir", transitionId)
                .header("Authorization", bearer(cookToken)))
            .andExpect(status().isConflict());
        mockMvc.perform(patch("/api/preparos/{id}/iniciar", transitionId)
                .header("Authorization", bearer(cookToken)))
            .andExpect(status().isOk());
        mockMvc.perform(patch("/api/preparos/{id}/concluir", transitionId)
                .header("Authorization", bearer(cookToken)))
            .andExpect(status().isOk());
        mockMvc.perform(patch("/api/preparos/{id}/iniciar", transitionId)
                .header("Authorization", bearer(cookToken)))
            .andExpect(status().isConflict());
        mockMvc.perform(get("/api/preparos/{id}", transitionId)
                .header("Authorization", bearer(secondCookToken)))
            .andExpect(status().isForbidden());
    }

    @Test
    void publicCatalogReturnsOnlyPublishedRecipes() throws Exception {
        long recipeId = createRecipeId("Receita pública " + suffix, 15, chefToken);
        publish(recipeId);
        mockMvc.perform(get("/api/receitas/{id}", recipeId))
            .andExpect(status().isOk());
    }

    private String createAccount(String name, String email, UsuarioPerfil profile) {
        Usuario user = new Usuario(name, email, "not-used-for-token", profile);
        usuarioRepository.save(user);
        return tokenService.generateToken(email);
    }

    private ResultActions createRecipe(String name, int minutes, String token) throws Exception {
        return mockMvc.perform(post("/api/receitas")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(recipeJson(name, minutes)));
    }

    private void publish(long recipeId) throws Exception {
        mockMvc.perform(patch("/api/receitas/{id}/publicar", recipeId)
                .header("Authorization", bearer(chefToken)))
            .andExpect(status().isOk());
    }

    private ResultActions schedule(long recipeId, Instant start, String token) throws Exception {
        return mockMvc.perform(post("/api/preparos")
                .header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"receitaId\":" + recipeId
                    + ",\"inicio\":\"" + start + "\",\"porcoes\":2}"));
    }

    private static String recipeJson(String name, int minutes) {
        return """
            {
              "nome": "%s",
              "categoria": "Receitas de teste",
              "descricao": "Receita usada em teste de integração",
              "porcoes": 2,
              "modoPreparo": "Misture os ingredientes e sirva.",
              "tempoPreparoMinutos": %d,
              "dificuldade": "Fácil",
              "ingredientes": [
                {"nome": "Farinha", "quantidade": 100, "unidade": "g"}
              ]
            }
            """.formatted(name, minutes);
    }

    private Instant nextDayAt(LocalTime time) {
        return LocalDate.now(ZONE).plusDays(1).atTime(time).atZone(ZONE).toInstant();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }

    private long createRecipeId(String name, int minutes, String token) throws Exception {
        return andReturnId(createRecipe(name, minutes, token).andExpect(status().isCreated()).andReturn());
    }

    private long scheduleId(long recipeId, Instant start, String token) throws Exception {
        return andReturnId(schedule(recipeId, start, token).andExpect(status().isCreated()).andReturn());
    }

    private static long andReturnId(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
