package tn.iit.milestone.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import tn.iit.milestone.domain.Etudiant;
import tn.iit.milestone.dto.EtudiantForm;
import tn.iit.milestone.exception.ChampInvalideException;
import tn.iit.milestone.exception.RegleMetierException;
import tn.iit.milestone.repository.EtudiantRepository;
import tn.iit.milestone.repository.StageRepository;
import tn.iit.milestone.repository.UtilisateurRepository;

@ExtendWith(MockitoExtension.class)
class EtudiantServiceTest {

    @Mock
    private EtudiantRepository etudiants;
    @Mock
    private StageRepository stages;
    @Mock
    private UtilisateurRepository utilisateurs;
    @Mock
    private PasswordEncoder encodeur;

    private EtudiantService service;

    @BeforeEach
    void preparer() {
        service = new EtudiantService(etudiants, stages, new CompteService(utilisateurs, encodeur));
    }

    @Test
    void exigeUnMotDePasseALaCreation() {
        assertThatThrownBy(() -> service.creer(formulaire("")))
                .isInstanceOfSatisfying(ChampInvalideException.class,
                        ex -> assertThat(ex.getChamp()).isEqualTo("motDePasse"));
        verify(etudiants, never()).save(any());
    }

    @Test
    void gardeLeMotDePasseSiLeChampResteVide() {
        Etudiant existant = new Etudiant("Gharbi", "Yasmine", "y@milestone.test", "ancien", "GL-1", "GL", "3e");
        when(etudiants.findById(1L)).thenReturn(Optional.of(existant));

        service.modifier(1L, formulaire(""));

        assertThat(existant.getMotDePasse()).isEqualTo("ancien");
        assertThat(existant.getEmail()).isEqualTo("nouveau@milestone.test");
        assertThat(existant.getMatricule()).isEqualTo("GL-9");
    }

    @Test
    void refuseDeSupprimerUnEtudiantQuiAUnStage() {
        Etudiant existant = new Etudiant("Gharbi", "Yasmine", "y@milestone.test", "x", "GL-1", "GL", "3e");
        when(etudiants.findById(1L)).thenReturn(Optional.of(existant));
        when(stages.existsByEtudiantId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.supprimer(1L)).isInstanceOf(RegleMetierException.class);
        verify(etudiants, never()).delete(any());
    }

    private static EtudiantForm formulaire(String motDePasse) {
        EtudiantForm form = new EtudiantForm();
        form.setNom("Gharbi");
        form.setPrenom("Yasmine");
        form.setEmail(" Nouveau@Milestone.test ");
        form.setMotDePasse(motDePasse);
        form.setMatricule("gl-9");
        form.setFiliere("GL");
        form.setNiveau("3e");
        return form;
    }
}
