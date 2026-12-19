package tn.amenbank.rh;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.UUID;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class WorkflowTest {
    private static final String PWD = "motdepasse";
    private static final String JSON = MediaType.APPLICATION_JSON_VALUE;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper om;

    record Compte(String email, long id, String matricule, String nom, String prenom) {}

    private Compte admin;
    private String adminToken;

    /** Le premier compte inscrit sur une base vierge devient administrateur. */
    @BeforeAll
    void premierCompteEstAdministrateur() throws Exception {
        admin = creer("Admin", "Systeme");
        adminToken = token(admin.email());
    }

    Compte creer(String prenom, String nom) throws Exception {
        String email = (prenom + "." + nom + "." + UUID.randomUUID().toString().substring(0, 8) + "@test.local").toLowerCase();
        MvcResult r = mvc.perform(post("/api/auth/register").contentType(JSON)
                .content("{\"nom\":\"" + nom + "\",\"prenom\":\"" + prenom + "\",\"email\":\"" + email
                        + "\",\"motDePasse\":\"" + PWD + "\",\"departement\":\"Test\"}"))
                .andExpect(status().isCreated()).andReturn();
        JsonNode e = om.readTree(r.getResponse().getContentAsString()).get("employe");
        return new Compte(email, e.get("id").asLong(), e.get("matricule").asText(), nom, prenom);
    }

    String token(String email) throws Exception {
        MvcResult r = mvc.perform(post("/api/auth/login").contentType(JSON)
                .content("{\"email\":\"" + email + "\",\"motDePasse\":\"" + PWD + "\"}"))
                .andExpect(status().isOk()).andReturn();
        return "Bearer " + om.readTree(r.getResponse().getContentAsString()).get("token").asText();
    }

    /** L'administrateur attribue rôle et manager. Le jeton doit ensuite être renouvelé (le rôle est dans le JWT). */
    void attribuer(Compte c, String role, Long managerId) throws Exception {
        String json = "{\"matricule\":\"" + c.matricule() + "\",\"nom\":\"" + c.nom() + "\",\"prenom\":\"" + c.prenom()
                + "\",\"email\":\"" + c.email() + "\",\"role\":\"" + role + "\",\"departement\":\"Test\",\"managerId\":"
                + (managerId == null ? "null" : managerId) + "}";
        mvc.perform(put("/api/employes/" + c.id()).header("Authorization", adminToken).contentType(JSON).content(json))
                .andExpect(status().isOk());
    }

    String employeJson(String role) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        return "{\"matricule\":\"T" + id + "\",\"nom\":\"Test\",\"prenom\":\"Nouveau\",\"email\":\"nouveau." + id
                + "@test.local\",\"motDePasse\":\"" + PWD + "\",\"role\":\"" + role + "\",\"departement\":\"Test\"}";
    }

    @Test
    void premierCompteEstAdminEtLesSuivantsSontEmployes() throws Exception {
        mvc.perform(get("/api/me").header("Authorization", adminToken)).andExpect(jsonPath("$.role", is("ADMIN")));
        Compte c = creer("Ines", "Benammar");
        mvc.perform(get("/api/me").header("Authorization", token(c.email()))).andExpect(jsonPath("$.role", is("EMPLOYE")));
    }

    @Test
    void inscriptionEnDoublonEtMotDePasseCourtRefuses() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(JSON)
                .content("{\"nom\":\"X\",\"prenom\":\"Y\",\"email\":\"" + admin.email() + "\",\"motDePasse\":\"" + PWD + "\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message", containsString("existe")));
        mvc.perform(post("/api/auth/register").contentType(JSON)
                .content("{\"nom\":\"X\",\"prenom\":\"Y\",\"email\":\"court." + UUID.randomUUID() + "@test.local\",\"motDePasse\":\"court\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void loginInvalideRetourne401() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(JSON)
                .content("{\"email\":\"inconnu@test.local\",\"motDePasse\":\"faux\"}")).andExpect(status().isUnauthorized());
    }

    @Test
    void accesSansJetonRefuse() throws Exception {
        mvc.perform(get("/api/conges/mes-demandes")).andExpect(status().isUnauthorized());
    }

    @Test
    void employeNePeutPasListerLesEmployes() throws Exception {
        Compte c = creer("Mohamed", "Jlassi");
        mvc.perform(get("/api/employes").header("Authorization", token(c.email()))).andExpect(status().isForbidden());
    }

    @Test
    void cycleCompletDemandeEtApprobation() throws Exception {
        Compte emp = creer("Yassine", "Khelifi");
        Compte mgr = creer("Leila", "Gharbi");
        Compte autre = creer("Ahmed", "Mansouri");
        attribuer(mgr, "MANAGER", null);
        attribuer(autre, "MANAGER", null);
        attribuer(emp, "EMPLOYE", mgr.id());
        String empT = token(emp.email()), mgrT = token(mgr.email()), autreT = token(autre.email());

        LocalDate lundi = LocalDate.now().plusMonths(6).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        String body = "{\"type\":\"ANNUEL\",\"dateDebut\":\"" + lundi + "\",\"dateFin\":\"" + lundi.plusDays(4) + "\",\"motif\":\"test\"}";
        MvcResult r = mvc.perform(post("/api/conges").header("Authorization", empT).contentType(JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.statut", is("EN_ATTENTE"))).andReturn();
        JsonNode created = om.readTree(r.getResponse().getContentAsString());
        long id = created.get("id").asLong();
        assertTrue(created.get("nbJours").asDouble() <= 5);

        mvc.perform(post("/api/conges").header("Authorization", empT).contentType(JSON).content(body)).andExpect(status().isBadRequest());
        mvc.perform(put("/api/conges/" + id + "/approuver").header("Authorization", empT)).andExpect(status().isForbidden());
        mvc.perform(put("/api/conges/" + id + "/approuver").header("Authorization", autreT)).andExpect(status().isBadRequest());
        mvc.perform(put("/api/conges/" + id + "/approuver").header("Authorization", mgrT))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut", is("APPROUVEE")));
        mvc.perform(get("/api/me").header("Authorization", empT)).andExpect(jsonPath("$.soldeConges", lessThan(30.0)));
        mvc.perform(put("/api/conges/" + id + "/annuler").header("Authorization", empT))
                .andExpect(status().isOk()).andExpect(jsonPath("$.statut", is("ANNULEE")));
        mvc.perform(get("/api/me").header("Authorization", empT)).andExpect(jsonPath("$.soldeConges", is(30.0)));
    }

    @Test
    void soldeInsuffisantRefuse() throws Exception {
        Compte emp = creer("Rim", "Chaabane");
        LocalDate d = LocalDate.now().plusMonths(8).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        mvc.perform(post("/api/conges").header("Authorization", token(emp.email())).contentType(JSON)
                .content("{\"type\":\"ANNUEL\",\"dateDebut\":\"" + d + "\",\"dateFin\":\"" + d.plusDays(56) + "\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message", containsString("Solde insuffisant")));
    }

    @Test
    void rhCreeUnEmployeEtConsulteLeTableauDeBord() throws Exception {
        Compte rh = creer("Sonia", "Trabelsi");
        attribuer(rh, "RH", null);
        String t = token(rh.email());
        mvc.perform(post("/api/employes").header("Authorization", t).contentType(JSON).content(employeJson("EMPLOYE")))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/dashboard").header("Authorization", t))
                .andExpect(status().isOk()).andExpect(jsonPath("$.employesActifs", greaterThan(0)));
    }

    @Test
    void planningDuManagerSurSonEquipe() throws Exception {
        Compte mgr = creer("Ahmed", "Mansouri");
        attribuer(mgr, "MANAGER", null);
        Compte emp = creer("Mohamed", "Jlassi");
        attribuer(emp, "EMPLOYE", mgr.id());
        LocalDate lundi = LocalDate.now().plusMonths(9).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        mvc.perform(post("/api/planning").header("Authorization", token(mgr.email())).contentType(JSON)
                .content("{\"employeId\":" + emp.id() + ",\"date\":\"" + lundi + "\",\"shift\":\"MATIN\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.heureDebut", is("08:00")));
    }

    @Test
    void regles_RhEtAdminNeSeChevauchentPas() throws Exception {
        Compte rh = creer("Sonia", "Trabelsi");
        attribuer(rh, "RH", null);
        String rhT = token(rh.email());
        Compte emp = creer("Ines", "Benammar");

        mvc.perform(put("/api/conges/1/approuver").header("Authorization", adminToken)).andExpect(status().isForbidden());
        mvc.perform(post("/api/jours-feries").header("Authorization", adminToken).contentType(JSON)
                .content("{\"date\":\"2030-01-01\",\"libelle\":\"x\"}")).andExpect(status().isForbidden());
        mvc.perform(post("/api/employes").header("Authorization", rhT).contentType(JSON).content(employeJson("ADMIN")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/employes").header("Authorization", adminToken).contentType(JSON).content(employeJson("ADMIN")))
                .andExpect(status().isCreated());
        mvc.perform(delete("/api/employes/" + emp.id()).header("Authorization", rhT)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/employes/" + emp.id()).header("Authorization", adminToken)).andExpect(status().isNoContent());
    }
}
