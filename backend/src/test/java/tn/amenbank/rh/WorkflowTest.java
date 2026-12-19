package tn.amenbank.rh;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class WorkflowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    String login(String email) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"" + email + "\",\"motDePasse\":\"Amen@2025\"}")).andExpect(status().isOk()).andReturn();
        return "Bearer " + om.readTree(r.getResponse().getContentAsString()).get("token").asText();
    }

    @Test
    void loginInvalideRetourne401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"rh@amenbank.tn\",\"motDePasse\":\"faux\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void accesSansJetonRefuse() throws Exception {
        mvc.perform(get("/api/conges/mes-demandes")).andExpect(status().isUnauthorized());
    }

    @Test
    void employeNePeutPasListerLesEmployes() throws Exception {
        mvc.perform(get("/api/employes").header("Authorization", login("mohamed.jlassi@amenbank.tn")))
                .andExpect(status().isForbidden());
    }

    @Test
    void cycleCompletDemandeEtApprobation() throws Exception {
        String emp = login("yassine.khelifi@amenbank.tn");
        String mgr = login("manager.agence@amenbank.tn");
        LocalDate lundi = LocalDate.now().plusMonths(6).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        String body = "{\"type\":\"ANNUEL\",\"dateDebut\":\"" + lundi + "\",\"dateFin\":\"" + lundi.plusDays(4) + "\",\"motif\":\"test\"}";

        MvcResult r = mvc.perform(post("/api/conges").header("Authorization", emp).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.statut", is("EN_ATTENTE"))).andReturn();
        JsonNode created = om.readTree(r.getResponse().getContentAsString());
        long id = created.get("id").asLong();
        // jours ouvrés : au plus 5 (moins si jour férié)
        org.junit.jupiter.api.Assertions.assertTrue(created.get("nbJours").asDouble() <= 5);

        // chevauchement refusé
        mvc.perform(post("/api/conges").header("Authorization", emp).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        // l'employé ne peut pas approuver
        mvc.perform(put("/api/conges/" + id + "/approuver").header("Authorization", emp)).andExpect(status().isForbidden());
        // un manager d'une autre équipe ne peut pas approuver
        mvc.perform(put("/api/conges/" + id + "/approuver").header("Authorization", login("manager.dsi@amenbank.tn")))
                .andExpect(status().isBadRequest());
        // son manager approuve
        mvc.perform(put("/api/conges/" + id + "/approuver").header("Authorization", mgr))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut", is("APPROUVEE")));
        // le solde a été débité
        mvc.perform(get("/api/me").header("Authorization", emp)).andExpect(jsonPath("$.soldeConges", lessThan(30.0)));
        // annulation => solde restitué
        mvc.perform(put("/api/conges/" + id + "/annuler").header("Authorization", emp))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut", is("ANNULEE")));
        mvc.perform(get("/api/me").header("Authorization", emp)).andExpect(jsonPath("$.soldeConges", is(30.0)));
    }

    @Test
    void soldeInsuffisantRefuse() throws Exception {
        String emp = login("ines.benammar@amenbank.tn"); // solde 18
        LocalDate d = LocalDate.now().plusMonths(8).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        mvc.perform(post("/api/conges").header("Authorization", emp).contentType(MediaType.APPLICATION_JSON)
                .content("{\"type\":\"ANNUEL\",\"dateDebut\":\"" + d + "\",\"dateFin\":\"" + d.plusDays(40) + "\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message", containsString("Solde insuffisant")));
    }

    @Test
    void rhCreeUnEmployeEtDashboard() throws Exception {
        String rh = login("rh@amenbank.tn");
        mvc.perform(post("/api/employes").header("Authorization", rh).contentType(MediaType.APPLICATION_JSON)
                .content("{\"matricule\":\"E900\",\"nom\":\"Test\",\"prenom\":\"Nouveau\",\"email\":\"nouveau@amenbank.tn\","
                        + "\"motDePasse\":\"secret123\",\"role\":\"EMPLOYE\",\"departement\":\"Ressources Humaines\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.email", is("nouveau@amenbank.tn")));
        mvc.perform(get("/api/dashboard").header("Authorization", rh)).andExpect(status().isOk())
                .andExpect(jsonPath("$.employesActifs", greaterThan(5)));
    }

    @Test
    void planningManagerPeutAffecterSonEquipe() throws Exception {
        String mgr = login("manager.dsi@amenbank.tn");
        LocalDate lundi = LocalDate.now().plusMonths(9).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        MvcResult me = mvc.perform(get("/api/employes").header("Authorization", mgr)).andExpect(status().isOk()).andReturn();
        long idEquipe = om.readTree(me.getResponse().getContentAsString()).get(0).get("id").asLong();
        mvc.perform(post("/api/planning").header("Authorization", mgr).contentType(MediaType.APPLICATION_JSON)
                .content("{\"employeId\":" + idEquipe + ",\"date\":\"" + lundi + "\",\"shift\":\"MATIN\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.heureDebut", is("08:00")));
    }

    @Test
    void adminNeValidePasLesCongesEtRhNeCreePasdAdmin() throws Exception {
        String admin = login("admin@amenbank.tn"), rh = login("rh@amenbank.tn");
        mvc.perform(put("/api/conges/1/approuver").header("Authorization", admin)).andExpect(status().isForbidden());
        mvc.perform(post("/api/jours-feries").header("Authorization", admin).contentType(MediaType.APPLICATION_JSON)
                .content("{\"date\":\"2030-01-01\",\"libelle\":\"x\"}")).andExpect(status().isForbidden());
        String body = "{\"matricule\":\"A900\",\"nom\":\"Adm\",\"prenom\":\"Nouveau\",\"email\":\"adm2@amenbank.tn\","
                + "\"motDePasse\":\"secret123\",\"role\":\"ADMIN\"}";
        mvc.perform(post("/api/employes").header("Authorization", rh).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/employes").header("Authorization", admin).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(delete("/api/employes/5").header("Authorization", rh)).andExpect(status().isForbidden());
    }
}
