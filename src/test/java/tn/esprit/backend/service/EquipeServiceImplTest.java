package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.EquipeServiceImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl service;

    private Equipe equipe(Long id) {
        Equipe e = new Equipe();
        e.setId(id);
        e.setNom("Team A");
        e.setSpecialite("Backend");
        e.setProjets(new ArrayList<>());
        return e;
    }

    @Test
    void addEquipe_saves() {
        Equipe e = equipe(null);
        when(equipeRepository.save(e)).thenReturn(equipe(1L));

        assertEquals(1L, service.addEquipe(e).getId());
    }

    @Test
    void updateEquipe_saves() {
        Equipe e = equipe(1L);
        when(equipeRepository.save(e)).thenReturn(e);

        assertSame(e, service.updateEquipe(e));
    }

    @Test
    void deleteEquipe_deletesById() {
        service.deleteEquipe(3L);
        verify(equipeRepository).deleteById(3L);
    }

    @Test
    void getEquipeById_found() {
        Equipe e = equipe(1L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));

        assertSame(e, service.getEquipeById(1L));
    }

    @Test
    void getEquipeById_notFound_returnsNull() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.empty());

        assertNull(service.getEquipeById(1L));
    }

    @Test
    void getAllEquipes_returnsAll() {
        when(equipeRepository.findAll()).thenReturn(List.of(equipe(1L)));

        assertEquals(1, service.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise_delegatesToRepository() {
        when(equipeRepository.findByEntrepriseId(7L)).thenReturn(List.of(equipe(1L), equipe(2L)));

        assertEquals(2, service.getEquipesByEntreprise(7L).size());
    }

    @Test
    void assignEquipeToEntreprise_setsEntreprise() {
        Equipe e = equipe(1L);
        Entreprise ent = new Entreprise();
        ent.setId(2L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(ent));
        when(equipeRepository.save(e)).thenReturn(e);

        Equipe result = service.assignEquipeToEntreprise(1L, 2L);

        assertSame(ent, result.getEntreprise());
    }

    @Test
    void assignEquipeToProjet_addsProjet() {
        Equipe e = equipe(1L);
        Projet p = new Projet();
        p.setId(3L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(p));
        when(equipeRepository.save(e)).thenReturn(e);

        Equipe result = service.assignEquipeToProjet(1L, 3L);

        assertTrue(result.getProjets().contains(p));
    }
}
