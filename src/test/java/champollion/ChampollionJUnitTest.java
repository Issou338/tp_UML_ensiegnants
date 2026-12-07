package champollion;

import java.util.Date;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
		
	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");		
	}
	

	@Test
	public void testNouvelEnseignantSansService() {
		assertEquals(0, untel.heuresPrevues(),
                        "Un nouvel enseignant doit avoir 0 heures prévues");
	}
	
	@Test
	public void testAjouteHeures() {
                // 10h TD pour UML
		untel.ajouteEnseignement(uml, 0, 10, 0);

		assertEquals(10, untel.heuresPrevuesPourUE(uml),
                        "L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

		// 20h TD pour UML
        untel.ajouteEnseignement(uml, 0, 20, 0);
                
		assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
                         "L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");		
		
	}
	

	@Test
	// Conversion en heures "équivalent TD" : CM x 1,5 / TD x 1 / TP x 0,75, arrondi
	public void testHeuresEquivalentTD() {
		untel.ajouteEnseignement(uml, 10, 10, 10); // 15 + 10 + 7,5 = 32,5
		assertEquals(33, untel.heuresPrevues());
	}

	@Test
	// heuresPrevues additionne toutes les UE, heuresPrevuesPourUE une seule
	public void testPlusieursUE() {
		untel.ajouteEnseignement(uml, 0, 10, 0);
		untel.ajouteEnseignement(java, 0, 20, 0);
		assertEquals(30, untel.heuresPrevues());
		assertEquals(20, untel.heuresPrevuesPourUE(java));
	}

	@Test
	// Aucune heure dans une UE où l'enseignant n'intervient pas
	public void testUESansService() {
		assertEquals(0, untel.heuresPrevuesPourUE(uml));
	}

	@Test
	// En sous-service si moins de 192 heures prévues
	public void testEnSousService() {
		assertTrue(untel.enSousService());
		untel.ajouteEnseignement(uml, 0, 192, 0);
		assertFalse(untel.enSousService());
	}

	@Test
	// Reste à planifier pour chaque type, avant toute intervention
	public void testResteAPlanifierSansIntervention() {
		untel.ajouteEnseignement(uml, 10, 20, 30);
		assertEquals(10, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(20, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(30, untel.resteAPlanifier(uml, TypeIntervention.TP));
		assertEquals(0, untel.resteAPlanifier(java, TypeIntervention.TD));
	}

	@Test
	// Une intervention diminue le reste à planifier, seulement pour son UE et son type
	public void testAjouteIntervention() {
		Salle salle = new Salle("B105", 30);
		untel.ajouteEnseignement(uml, 10, 20, 0);
		untel.ajouteEnseignement(java, 0, 20, 0);
		untel.ajouteIntervention(new Intervention(new Date(), 2, 8, salle, uml, TypeIntervention.TD));
		untel.ajouteIntervention(new Intervention(new Date(), 2, 10, salle, uml, TypeIntervention.CM));
		untel.ajouteIntervention(new Intervention(new Date(), 2, 14, salle, java, TypeIntervention.TD));
		assertEquals(18, untel.resteAPlanifier(uml, TypeIntervention.TD));
	}

	@Test
	// On ne peut pas dépasser le service prévu
	public void testInterventionDepasseServicePrevu() {
		Salle salle = new Salle("B105", 30);
		untel.ajouteEnseignement(uml, 0, 2, 0);
		Intervention tropLongue = new Intervention(new Date(), 3, 8, salle, uml, TypeIntervention.TD);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(tropLongue));
	}

}
