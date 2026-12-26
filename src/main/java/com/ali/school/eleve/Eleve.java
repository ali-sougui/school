package com.ali.school.eleve;

import com.ali.school.commun.RegleMetierException;
import com.ali.school.commun.TexteRecherche;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;

/** La personne : son identité ne dépend pas de l'année. Ses années sont dans {@link Inscription}. */
@Entity
public class Eleve {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long etablissementId;

	private String matricule;

	private String nom;

	private String prenom;

	@Enumerated(EnumType.STRING)
	private Sexe sexe;

	private LocalDate dateNaissance;

	private String nomTuteur;

	private String telephoneTuteur;

	private String recherche;

	protected Eleve() {
		// pour JPA
	}

	public Eleve(Long etablissementId, String matricule, IdentiteEleve identite, LocalDate aujourdhui) {
		this.etablissementId = etablissementId;
		this.matricule = matricule;
		modifierIdentite(identite, aujourdhui);
	}

	public final void modifierIdentite(IdentiteEleve identite, LocalDate aujourdhui) {
		// D6 : nom, prénom et sexe obligatoires ; le reste est facultatif.
		this.nom = obligatoire(identite.nom(), "Le nom", 100);
		this.prenom = obligatoire(identite.prenom(), "Le prénom", 100);
		if (identite.sexe() == null) {
			throw new RegleMetierException("Le sexe est obligatoire.");
		}
		this.sexe = identite.sexe();
		if (identite.dateNaissance() != null && !identite.dateNaissance().isBefore(aujourdhui)) {
			throw new RegleMetierException("La date de naissance doit être dans le passé.");
		}
		this.dateNaissance = identite.dateNaissance();
		this.nomTuteur = facultatif(identite.nomTuteur(), "Le nom du tuteur", 200);
		String telephone = facultatif(identite.telephoneTuteur(), "Le téléphone du tuteur", 30);
		if (telephone != null && !telephone.matches("[+0-9 .-]{6,30}")) {
			throw new RegleMetierException("Le téléphone du tuteur ne doit contenir que des chiffres (ex. 66 12 34 56).");
		}
		this.telephoneTuteur = telephone;
		this.recherche = TexteRecherche.normaliser(this.nom + " " + this.prenom + " " + this.matricule);
	}

	private static String obligatoire(String valeur, String champ, int longueurMax) {
		if (valeur == null || valeur.isBlank()) {
			throw new RegleMetierException(champ + " est obligatoire.");
		}
		return facultatif(valeur, champ, longueurMax);
	}

	private static String facultatif(String valeur, String champ, int longueurMax) {
		if (valeur == null || valeur.isBlank()) {
			return null;
		}
		String nettoye = valeur.trim().replaceAll("\\s+", " ");
		if (nettoye.length() > longueurMax) {
			throw new RegleMetierException(champ + " ne doit pas dépasser " + longueurMax + " caractères.");
		}
		return nettoye;
	}

	public IdentiteEleve identite() {
		return new IdentiteEleve(nom, prenom, sexe, dateNaissance, nomTuteur, telephoneTuteur);
	}

	public String nomComplet() {
		return nom + " " + prenom;
	}

	public Long getId() {
		return id;
	}

	public Long getEtablissementId() {
		return etablissementId;
	}

	public String getMatricule() {
		return matricule;
	}

	public String getNom() {
		return nom;
	}

	public String getPrenom() {
		return prenom;
	}

	public Sexe getSexe() {
		return sexe;
	}

	public LocalDate getDateNaissance() {
		return dateNaissance;
	}

	public String getNomTuteur() {
		return nomTuteur;
	}

	public String getTelephoneTuteur() {
		return telephoneTuteur;
	}

}
