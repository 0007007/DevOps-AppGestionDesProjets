package tn.esprit.backend.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.service.impl.EntrepriseServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl service;

    private Entreprise entreprise(Long id) {
        Entreprise e = new Entreprise();
        e.setId(id);
        e.setNom("Esprit");
        e.setAdresse("Tunis");
        return e;
    }

    @Test
    void addEntreprise_savesAndReturns() {
        Entreprise e = entreprise(null);
        when(entrepriseRepository.save(e)).thenReturn(entreprise(1L));

        Entreprise result = service.addEntreprise(e);

        assertEquals(1L, result.getId());
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise_saves() {
        Entreprise e = entreprise(1L);
        when(entrepriseRepository.save(e)).thenReturn(e);

        assertSame(e, service.updateEntreprise(e));
    }

    @Test
    void deleteEntreprise_deletesById() {
        service.deleteEntreprise(5L);
        verify(entrepriseRepository).deleteById(5L);
    }

    @Test
    void getEntrepriseById_found() {
        Entreprise e = entreprise(1L);
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));

        assertSame(e, service.getEntrepriseById(1L));
    }

    @Test
    void getEntrepriseById_notFound_returnsNull() {
        when(entrepriseRepository.findById(9L)).thenReturn(Optional.empty());

        assertNull(service.getEntrepriseById(9L));
    }

    @Test
    void getAllEntreprises_returnsAll() {
        List<Entreprise> all = List.of(entreprise(1L), entreprise(2L));
        when(entrepriseRepository.findAll()).thenReturn(all);

        assertEquals(2, service.getAllEntreprises().size());
    }
}
