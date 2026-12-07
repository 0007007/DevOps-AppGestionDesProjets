package tn.esprit.backend.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.dto.EntrepriseDTO;
import tn.esprit.backend.dto.EquipeDTO;
import tn.esprit.backend.dto.ProjetDTO;
import tn.esprit.backend.dto.ProjetDetailleDTO;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.service.IEntrepriseService;
import tn.esprit.backend.service.IEquipeService;
import tn.esprit.backend.service.IProjetDetailleService;
import tn.esprit.backend.service.IProjetService;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ControllersTest {

    @Mock
    IEntrepriseService entrepriseService;

    @Mock
    IEquipeService equipeService;

    @Mock
    IProjetService projetService;

    @Mock
    IProjetDetailleService projetDetailleService;

    // ---------- Entreprise ----------

    @Test
    void entreprise_add_mapsDtoAndIgnoresId() {
        EntrepriseController controller = new EntrepriseController(entrepriseService);
        when(entrepriseService.addEntreprise(any())).thenAnswer(i -> i.getArgument(0));

        Entreprise result = controller.addEntreprise(new EntrepriseDTO(99L, "Esprit", "Tunis"));

        assertNull(result.getId());
        assertEquals("Esprit", result.getNom());
        assertEquals("Tunis", result.getAdresse());
    }

    @Test
    void entreprise_update_keepsId() {
        EntrepriseController controller = new EntrepriseController(entrepriseService);
        when(entrepriseService.updateEntreprise(any())).thenAnswer(i -> i.getArgument(0));

        Entreprise result = controller.updateEntreprise(new EntrepriseDTO(1L, "New", "Sousse"));

        assertEquals(1L, result.getId());
        assertEquals("New", result.getNom());
    }

    @Test
    void entreprise_readAndDelete_delegate() {
        EntrepriseController controller = new EntrepriseController(entrepriseService);
        Entreprise e = new Entreprise();
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(e);
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(e));

        assertSame(e, controller.getEntrepriseById(1L));
        assertEquals(1, controller.getAllEntreprises().size());
        controller.deleteEntreprise(1L);
        verify(entrepriseService).deleteEntreprise(1L);
    }

    // ---------- Equipe ----------

    @Test
    void equipe_add_mapsDtoWithEntreprise() {
        EquipeController controller = new EquipeController(equipeService);
        when(equipeService.addEquipe(any())).thenAnswer(i -> i.getArgument(0));
        EntrepriseDTO ent = new EntrepriseDTO(5L, null, null);

        Equipe result = controller.addEquipe(new EquipeDTO(99L, "Team", "Backend", ent));

        assertNull(result.getId());
        assertEquals("Team", result.getNom());
        assertEquals("Backend", result.getSpecialite());
        assertEquals(5L, result.getEntreprise().getId());
    }

    @Test
    void equipe_update_withoutEntreprise() {
        EquipeController controller = new EquipeController(equipeService);
        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        when(equipeService.updateEquipe(captor.capture())).thenAnswer(i -> i.getArgument(0));

        controller.updateEquipe(new EquipeDTO(1L, "Team", "Front", null));

        assertEquals(1L, captor.getValue().getId());
        assertNull(captor.getValue().getEntreprise());
    }

    @Test
    void equipe_update_withEntrepriseWithoutId() {
        EquipeController controller = new EquipeController(equipeService);
        when(equipeService.updateEquipe(any())).thenAnswer(i -> i.getArgument(0));

        Equipe result = controller.updateEquipe(new EquipeDTO(1L, "Team", "Front", new EntrepriseDTO()));

        assertNull(result.getEntreprise());
    }

    @Test
    void equipe_otherEndpoints_delegate() {
        EquipeController controller = new EquipeController(equipeService);
        Equipe e = new Equipe();
        when(equipeService.getEquipeById(1L)).thenReturn(e);
        when(equipeService.getAllEquipes()).thenReturn(List.of(e));
        when(equipeService.getEquipesByEntreprise(2L)).thenReturn(List.of(e, e));
        when(equipeService.assignEquipeToEntreprise(1L, 2L)).thenReturn(e);
        when(equipeService.assignEquipeToProjet(1L, 3L)).thenReturn(e);

        assertSame(e, controller.getEquipeById(1L));
        assertEquals(1, controller.getAllEquipes().size());
        assertEquals(2, controller.getEquipesByEntreprise(2L).size());
        assertSame(e, controller.assignEquipeToEntreprise(1L, 2L));
        assertSame(e, controller.assignEquipeToProjet(1L, 3L));
        controller.deleteEquipe(1L);
        verify(equipeService).deleteEquipe(1L);
    }

    // ---------- Projet ----------

    @Test
    void projet_addAndUpdate_mapDto() {
        ProjetController controller = new ProjetController(projetService);
        when(projetService.addProjet(any())).thenAnswer(i -> i.getArgument(0));
        when(projetService.updateProjet(any())).thenAnswer(i -> i.getArgument(0));

        Projet added = controller.addProjet(new ProjetDTO(99L, "Sujet"));
        Projet updated = controller.updateProjet(new ProjetDTO(1L, "Autre"));

        assertNull(added.getId());
        assertEquals("Sujet", added.getSujet());
        assertEquals(1L, updated.getId());
        assertEquals("Autre", updated.getSujet());
    }

    @Test
    void projet_readAndDelete_delegate() {
        ProjetController controller = new ProjetController(projetService);
        Projet p = new Projet();
        when(projetService.getProjetById(1L)).thenReturn(p);
        when(projetService.getAllProjets()).thenReturn(List.of(p));

        assertSame(p, controller.getProjetById(1L));
        assertEquals(1, controller.getAllProjets().size());
        controller.deleteProjet(1L);
        verify(projetService).deleteProjet(1L);
    }

    // ---------- ProjetDetaille ----------

    @Test
    void projetDetaille_addAndUpdate_mapDto() {
        ProjetDetailleController controller = new ProjetDetailleController(projetDetailleService);
        when(projetDetailleService.addProjetDetaille(any())).thenAnswer(i -> i.getArgument(0));
        when(projetDetailleService.updateProjetDetaille(any())).thenAnswer(i -> i.getArgument(0));
        LocalDate date = LocalDate.of(2026, 3, 1);

        ProjetDetaille added = controller.addProjetDetaille(
                new ProjetDetailleDTO(99L, "Desc", "Spring", 500.0, date));
        ProjetDetaille updated = controller.updateProjetDetaille(
                new ProjetDetailleDTO(1L, "Desc2", "Angular", 700.0, date));

        assertNull(added.getId());
        assertEquals("Desc", added.getDescription());
        assertEquals("Spring", added.getTechnologie());
        assertEquals(500.0, added.getCoutProvisoire());
        assertEquals(date, added.getDateDebut());
        assertEquals(1L, updated.getId());
    }

    @Test
    void projetDetaille_otherEndpoints_delegate() {
        ProjetDetailleController controller = new ProjetDetailleController(projetDetailleService);
        ProjetDetaille d = new ProjetDetaille();
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(d);
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(d));
        when(projetDetailleService.getProjetDetaillesByProjet(2L)).thenReturn(List.of(d));
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 2L)).thenReturn(d);

        assertSame(d, controller.getProjetDetailleById(1L));
        assertEquals(1, controller.getAllProjetsDetailles().size());
        assertEquals(1, controller.getProjetDetaillesByProjet(2L).size());
        assertSame(d, controller.assignProjetDetailleToProjet(1L, 2L));
        controller.deleteProjetDetaille(1L);
        verify(projetDetailleService).deleteProjetDetaille(1L);
    }
}
