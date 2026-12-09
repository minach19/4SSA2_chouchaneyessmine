
package tn.esprit.backend.service.impl;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;
import tn.esprit.backend.service.IProjetDetailleService;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional
public class ProjetDetailleServiceImpl implements IProjetDetailleService {

    private final ProjetDetailleRepository projetDetailleRepository;
    private final ProjetRepository projetRepository;

    @Override
    public ProjetDetaille addProjetDetaille(ProjetDetaille projetDetaille) {

        if (projetDetaille == null) {
            throw new IllegalArgumentException(
                    "Le projet détaillé ne peut pas être null"
            );
        }

        return projetDetailleRepository.save(projetDetaille);
    }

    @Override
    public ProjetDetaille updateProjetDetaille(ProjetDetaille projetDetaille) {

        if (projetDetaille == null || projetDetaille.getId() == null) {
            throw new IllegalArgumentException(
                    "Projet détaillé ou ID invalide"
            );
        }

        projetDetailleRepository.findById(projetDetaille.getId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Projet détaillé introuvable avec l'ID : "
                                + projetDetaille.getId()
                ));

        return projetDetailleRepository.save(projetDetaille);
    }

    @Override
    public void deleteProjetDetaille(Long id) {

        if (id == null) {
            throw new IllegalArgumentException("ID invalide");
        }

        if (!projetDetailleRepository.existsById(id)) {
            throw new IllegalArgumentException(
                    "Projet détaillé introuvable avec l'ID : " + id
            );
        }

        projetDetailleRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjetDetaille getProjetDetailleById(Long id) {

        if (id == null) {
            throw new IllegalArgumentException("ID invalide");
        }

        return projetDetailleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Projet détaillé introuvable avec l'ID : " + id
                ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjetDetaille> getAllProjetsDetailles() {
        return projetDetailleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjetDetaille> getProjetDetaillesByProjet(Long projetId) {

        if (projetId == null) {
            throw new IllegalArgumentException("ID projet invalide");
        }

        return projetDetailleRepository.findByProjetId(projetId);
    }

    @Override
    public ProjetDetaille assignProjetDetailleToProjet(
            Long projetDetailleId,
            Long projetId
    ) {

        if (projetDetailleId == null || projetId == null) {
            throw new IllegalArgumentException(
                    "Les IDs du projet détaillé et du projet sont obligatoires"
            );
        }

        ProjetDetaille projetDetaille =
                projetDetailleRepository.findById(projetDetailleId)
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Projet détaillé introuvable avec l'ID : "
                                        + projetDetailleId
                        ));

        Projet projet = projetRepository.findById(projetId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Projet introuvable avec l'ID : " + projetId
                ));

        projetDetaille.setProjet(projet);

        return projetDetailleRepository.save(projetDetaille);
    }
}
