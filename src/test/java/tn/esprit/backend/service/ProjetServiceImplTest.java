package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.impl.ProjetServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl service;

    private Projet projet(Long id) {
        Projet p = new Projet();
        p.setId(id);
        p.setSujet("Gestion des projets");
        return p;
    }

    @Test
    void addProjet_saves() {
        Projet p = projet(null);
        when(projetRepository.save(p)).thenReturn(projet(1L));

        assertEquals(1L, service.addProjet(p).getId());
    }

    @Test
    void updateProjet_saves() {
        Projet p = projet(1L);
        when(projetRepository.save(p)).thenReturn(p);

        assertSame(p, service.updateProjet(p));
    }

    @Test
    void deleteProjet_deletesById() {
        service.deleteProjet(4L);
        verify(projetRepository).deleteById(4L);
    }

    @Test
    void getProjetById_found() {
        Projet p = projet(1L);
        when(projetRepository.findById(1L)).thenReturn(Optional.of(p));

        assertSame(p, service.getProjetById(1L));
    }

    @Test
    void getProjetById_notFound_returnsNull() {
        when(projetRepository.findById(1L)).thenReturn(Optional.empty());

        assertNull(service.getProjetById(1L));
    }

    @Test
    void getAllProjets_returnsAll() {
        when(projetRepository.findAll()).thenReturn(List.of(projet(1L), projet(2L)));

        assertEquals(2, service.getAllProjets().size());
    }
}
