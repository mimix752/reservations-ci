package ma.uca.code212;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

public final class StatistiquesReservations {
    private static final ZoneId FUSEAU = ZoneId.of("Africa/Casablanca");
    private final ServiceReservations service;

    public StatistiquesReservations(ServiceReservations service) {
        this.service = Objects.requireNonNull(service, "Service obligatoire");
    }

    public Map<String, Integer> nombreParMateriel() {
        Map<String, Integer> resultat = new TreeMap<>();
        for (Reservation reservation : service.lister()) {
            resultat.merge(reservation.materiel(), 1, Integer::sum);
        }
        return resultat;
    }

    public long dureeTotaleMinutes(String code) {
        long total = 0;
        for (Reservation reservation : service.listerParMateriel(code)) {
            total += Duration.between(reservation.debut().atZone(FUSEAU), reservation.fin().atZone(FUSEAU)).toMinutes();
        }
        return total;
    }

    public String materielLePlusReserve() {
        String meilleur = null;
        int maximum = 0;
        for (Map.Entry<String, Integer> entree : nombreParMateriel().entrySet()) {
            if (entree.getValue() > maximum) {
                maximum = entree.getValue();
                meilleur = entree.getKey();
            }
        }
        return meilleur;
    }

    public double tauxOccupation(String code, LocalDate jour) {
        if (jour == null) {
            throw new IllegalArgumentException("Jour obligatoire");
        }
        LocalDateTime debutJour = jour.atStartOfDay();
        LocalDateTime finJour = debutJour.plusDays(1);
        long minutesOccupees = 0;
        for (Reservation reservation : service.listerParMateriel(code)) {
            LocalDateTime debut = reservation.debut().isAfter(debutJour) ? reservation.debut() : debutJour;
            LocalDateTime fin = reservation.fin().isBefore(finJour) ? reservation.fin() : finJour;
            if (debut.isBefore(fin)) {
                minutesOccupees += Duration.between(debut.atZone(FUSEAU), fin.atZone(FUSEAU)).toMinutes();
            }
        }
        return minutesOccupees * 100.0 / (24 * 60);
    }

    public List<String> demandeursDe(String code) {
        List<String> demandeurs = new ArrayList<>();
        for (Reservation reservation : service.listerParMateriel(code)) {
            if (!demandeurs.contains(reservation.demandeur())) {
                demandeurs.add(reservation.demandeur());
            }
        }
        return demandeurs;
    }
}