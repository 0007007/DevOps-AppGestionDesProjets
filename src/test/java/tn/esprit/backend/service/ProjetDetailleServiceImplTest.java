package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetDetailleServiceImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl service;

    private ProjetDetaille detail(Long id) {
        ProjetDetaille d = new ProjetDetaille();
        d.setId(id);
        d.setDescription("Desc");
        d.setTechnologie("Spring");
        d.setCoutProvisoire(1000.0);
        d.setDateDebut(LocalDate.of(2026, 1, 1));
        return d;
    }

    @Test
    void addProjetDetaille_saves() {
        ProjetDetaille d = detail(null);
        when(projetDetailleRepository.save(d)).thenReturn(detail(1L));

        assertEquals(1L, service.addProjetDetaille(d).getId());
    }

    @Test
    void updateProjetDetaille_saves() {
        ProjetDetaille d = detail(1L);
        when(projetDetailleRepository.save(d)).thenReturn(d);

        assertSame(d, service.updateProjetDetaille(d));
    }

    @Test
    void deleteProjetDetaille_deletesById() {
        service.deleteProjetDetaille(2L);
        verify(projetDetailleRepository).deleteById(2L);
    }

    @Test
    void getProjetDetailleById_found() {
        ProjetDetaille d = detail(1L);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(d));

        assertSame(d, service.getProjetDetailleById(1L));
    }

    @Test
    void getProjetDetailleById_notFound_returnsNull() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.empty());

        assertNull(service.getProjetDetailleById(1L));
    }

    @Test
    void getAllProjetsDetailles_returnsAll() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(detail(1L)));

        assertEquals(1, service.getAllProjetsDetailles().size());
    }

    @Test
    void getProjetDetaillesByProjet_delegatesToRepository() {
        when(projetDetailleRepository.findByProjetId(3L)).thenReturn(List.of(detail(1L), detail(2L)));

        assertEquals(2, service.getProjetDetaillesByProjet(3L).size());
    }

    @Test
    void assignProjetDetailleToProjet_setsProjet() {
        ProjetDetaille d = detail(1L);
        Projet p = new Projet();
        p.setId(3L);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(d));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(p));
        when(projetDetailleRepository.save(d)).thenReturn(d);

        assertSame(p, service.assignProjetDetailleToProjet(1L, 3L).getProjet());
    }
}
