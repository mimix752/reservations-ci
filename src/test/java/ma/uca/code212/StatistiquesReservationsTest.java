package ma.uca.code212;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StatistiquesReservationsTest {
    private static final LocalDate JOUR = LocalDate.of(2026, 12, 21);
    private ServiceReservations service;
    private StatistiquesReservations stats;

    @BeforeEach
    void preparer() {
        service = new ServiceReservations();
        stats = new StatistiquesReservations(service);
    }

    private LocalDateTime a(int heure) {
        return JOUR.atTime(heure, 0);
    }

    @Test
    void serviceObligatoire() {
        assertThrows(NullPointerException.class, () -> new StatistiquesReservations(null));
    }

    @Test
    void aucuneReservation() {
        assertTrue(stats.nombreParMateriel().isEmpty());
        assertNull(stats.materielLePlusReserve());
        assertEquals(0, stats.dureeTotaleMinutes("CAM-01"));
        assertEquals(0.0, stats.tauxOccupation("CAM-01", JOUR));
        assertTrue(stats.demandeursDe("CAM-01").isEmpty());
    }

    @Test
    void compteLesReservationsParMateriel() {
        service.reserver("CAM-01", "Amina", a(9), a(10));
        service.reserver("CAM-01", "Youssef", a(10), a(11));
        service.reserver("VR-01", "Amina", a(14), a(16));
        assertEquals(Map.of("CAM-01", 2, "VR-01", 1), stats.nombreParMateriel());
    }

    @Test
    void additionneLaDureeReservee() {
        service.reserver("CAM-01", "Amina", a(9), a(10));
        service.reserver("CAM-01", "Youssef", a(14), a(16));
        assertEquals(180, stats.dureeTotaleMinutes("CAM-01"));
    }

    @Test
    void trouveLeMaterielLePlusReserve() {
        service.reserver("VR-01", "Amina", a(9), a(10));
        service.reserver("CAM-01", "Youssef", a(9), a(10));
        service.reserver("CAM-01", "Amina", a(11), a(12));
        assertEquals("CAM-01", stats.materielLePlusReserve());
    }

    @Test
    void calculeLeTauxOccupationDuneJournee() {
        service.reserver("CAM-01", "Amina", a(6), a(12));
        assertEquals(25.0, stats.tauxOccupation("CAM-01", JOUR), 0.001);
    }

    @Test
    void limiteLeTauxAuxBornesDeLaJournee() {
        service.reserver("CAM-01", "Amina", JOUR.minusDays(1).atTime(22, 0), JOUR.atTime(2, 0));
        service.reserver("CAM-01", "Youssef", JOUR.atTime(22, 0), JOUR.plusDays(1).atTime(2, 0));
        service.reserver("CAM-01", "Sara", JOUR.plusDays(2).atTime(9, 0), JOUR.plusDays(2).atTime(10, 0));
        assertEquals(4 * 60 * 100.0 / (24 * 60), stats.tauxOccupation("CAM-01", JOUR), 0.001);
    }

    @Test
    void tauxOccupationExigeUnJour() {
        assertThrows(IllegalArgumentException.class, () -> stats.tauxOccupation("CAM-01", null));
    }

    @Test
    void listeLesDemandeursSansDoublon() {
        service.reserver("CAM-01", "Amina", a(9), a(10));
        service.reserver("CAM-01", "Youssef", a(10), a(11));
        service.reserver("CAM-01", "Amina", a(14), a(15));
        assertEquals(List.of("Amina", "Youssef"), stats.demandeursDe("CAM-01"));
    }
}