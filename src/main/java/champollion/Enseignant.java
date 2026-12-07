package champollion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    // TODO : rajouter les autres méthodes présentes dans le diagramme UML

    // Le service prévu de l'enseignant, pour chaque UE
    private final Map<UE, ServicePrevu> enseignements = new HashMap<>();
    // Les interventions planifiées pour cet enseignant
    private final List<Intervention> interventionsPlanifiees = new ArrayList<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu s : enseignements.values()) {
            total = total + equivalentTD(s);
        }
        return (int) Math.round(total);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            return 0; // Aucun service prévu dans cette UE
        }
        return (int) Math.round(equivalentTD(s));
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            s = new ServicePrevu(ue);
            enseignements.put(ue, s);
        }
        s.ajouteHeures(volumeCM, volumeTD, volumeTP);
    }

    /**
     * Un enseignant est en sous-service si son nombre d'heures prévues est inférieur à 192
     *
     * @return vrai si l'enseignant est en sous-service
     */
    public boolean enSousService() {
        return heuresPrevues() < 192;
    }

    /**
     * Ajoute une intervention planifiée pour cet enseignant
     *
     * @param inter l'intervention à ajouter
     * @throws IllegalArgumentException si l'intervention dépasse le service prévu pour cette UE et ce type
     */
    public void ajouteIntervention(Intervention inter) {
        if (inter.getDuree() > resteAPlanifier(inter.getMatiere(), inter.getType())) {
            throw new IllegalArgumentException("L'intervention dépasse le service prévu");
        }
        interventionsPlanifiees.add(inter);
    }

    /**
     * Calcule le nombre d'heures restant à planifier pour cet enseignant, dans cette UE et pour ce type d'intervention
     *
     * @param ue l'UE concernée
     * @param type le type d'intervention
     * @return le volume prévu moins le volume déjà planifié
     */
    public int resteAPlanifier(UE ue, TypeIntervention type) {
        int planifie = 0;
        for (Intervention inter : interventionsPlanifiees) {
            if (inter.getMatiere() == ue && inter.getType() == type) {
                planifie = planifie + inter.getDuree();
            }
        }
        return volumePrevu(ue, type) - planifie;
    }

    // Volume d'heures prévu (non converti) pour cette UE et ce type d'intervention
    private int volumePrevu(UE ue, TypeIntervention type) {
        ServicePrevu s = enseignements.get(ue);
        if (s == null) {
            return 0;
        }
        switch (type) {
            case CM:
                return s.getVolumeCM();
            case TD:
                return s.getVolumeTD();
            default:
                return s.getVolumeTP();
        }
    }

    // Conversion d'un service prévu en heures "équivalent TD"
    private double equivalentTD(ServicePrevu s) {
        return 1.5 * s.getVolumeCM() + s.getVolumeTD() + 0.75 * s.getVolumeTP();
    }

}
