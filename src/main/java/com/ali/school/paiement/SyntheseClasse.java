package com.ali.school.paiement;

import com.ali.school.classe.Classe;

/**
 * Chiffres d'une classe pour son année. {@code resteARecouvrer} additionne seulement les restes positifs :
 * un trop-perçu d'un élève ne compense pas la dette d'un autre.
 */
public record SyntheseClasse(Classe classe, long effectif, long totalDu, long totalPaye, long resteARecouvrer,
		long elevesAvecImpaye) {

}
