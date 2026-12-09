
package tn.esprit.backend.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IEquipeService;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class EquipeServiceImpl implements IEquipeService {

    private static final String EQUIPE_NOT_FOUND =
            "Equipe introuvable avec l'ID : ";

    private final EquipeRepository equipeRepository;
    private final EntrepriseRepository entrepriseRepository;
    private final ProjetRepository projetRepository;

    @Override
    public Equipe addEquipe(Equipe equipe) {
        if (equipe == null) {
            throw new IllegalArgumentException("L'équipe ne peut pas être null");
        }

        if (equipe.getProjets() == null) {
            equipe.setProjets(new ArrayList<>());
        }

        return equipeRepository.save(equipe);
    }

    @Override
    public Equipe updateEquipe(Equipe equipe) {
        if (equipe == null || equipe.getId() == null) {
            throw new IllegalArgumentException("Equipe ou ID invalide");
        }

        equipeRepository.findById(equipe.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        EQUIPE_NOT_FOUND + equipe.getId()
                ));

        return equipeRepository.save(equipe);
    }

    @Override
    public void deleteEquipe(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID invalide");
        }

        if (!equipeRepository.existsById(id)) {
            throw new IllegalArgumentException(EQUIPE_NOT_FOUND + id);
        }

        equipeRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Equipe getEquipeById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("ID invalide");
        }

        return equipeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        EQUIPE_NOT_FOUND + id
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipe> getAllEquipes() {
        return equipeRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipe> getEquipesByEntreprise(Long entrepriseId) {
        if (entrepriseId == null) {
            throw new IllegalArgumentException("ID entreprise invalide");
        }

        return equipeRepository.findByEntrepriseId(entrepriseId);
    }

    @Override
    public Equipe assignEquipeToEntreprise(Long equipeId, Long entrepriseId) {
        if (equipeId == null || entrepriseId == null) {
            throw new IllegalArgumentException("Les IDs sont obligatoires");
        }

        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        EQUIPE_NOT_FOUND + equipeId
                ));

        Entreprise entreprise = entrepriseRepository.findById(entrepriseId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Entreprise introuvable avec l'ID : " + entrepriseId
                ));

        equipe.setEntreprise(entreprise);

        return equipeRepository.save(equipe);
    }

    @Override
    public Equipe assignEquipeToProjet(Long equipeId, Long projetId) {
        if (equipeId == null || projetId == null) {
            throw new IllegalArgumentException("Les IDs sont obligatoires");
        }

        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        EQUIPE_NOT_FOUND + equipeId
                ));

        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Projet introuvable avec l'ID : " + projetId
                ));

        if (equipe.getProjets() == null) {
            equipe.setProjets(new ArrayList<>());
        }

        if (!equipe.getProjets().contains(projet)) {
            equipe.getProjets().add(projet);
        }

        return equipeRepository.save(equipe);
    }
}
