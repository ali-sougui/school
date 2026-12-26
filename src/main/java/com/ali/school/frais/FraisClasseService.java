package com.ali.school.frais;

import com.ali.school.classe.Classe;
import com.ali.school.classe.ClasseService;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FraisClasseService {

	private final FraisClasseRepository frais;

	private final ClasseService classes;

	FraisClasseService(FraisClasseRepository frais, ClasseService classes) {
		this.frais = frais;
		this.classes = classes;
	}

	/** Crée ou modifie les frais d'une classe (D4 : modifiables à tout moment). */
	@Transactional
	public FraisClasse fixer(Long etablissementId, Long classeId, long montantInscription, long montantScolarite) {
		Classe classe = classes.trouver(etablissementId, classeId); // 404 si la classe n'est pas à cet établissement
		Optional<FraisClasse> existants = frais.findByEtablissementIdAndClasseId(etablissementId, classe.getId());
		if (existants.isPresent()) {
			existants.get().modifier(montantInscription, montantScolarite);
			return existants.get();
		}
		return frais.save(new FraisClasse(etablissementId, classe.getId(), montantInscription, montantScolarite));
	}

	@Transactional(readOnly = true)
	public Optional<FraisClasse> fraisDe(Long etablissementId, Long classeId) {
		return frais.findByEtablissementIdAndClasseId(etablissementId, classeId);
	}

	/** Frais de plusieurs classes d'un coup (pour les tableaux), indexés par id de classe. */
	@Transactional(readOnly = true)
	public Map<Long, FraisClasse> fraisDesClasses(Long etablissementId, Collection<Long> classeIds) {
		if (classeIds.isEmpty()) {
			return Map.of();
		}
		return frais.findByEtablissementIdAndClasseIdIn(etablissementId, classeIds).stream()
			.collect(Collectors.toMap(FraisClasse::getClasseId, Function.identity()));
	}

}
