package com.example.sosintervention;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

// Tests unitaires bech nthabtou fi les contraintes mta3 el mini-projet SOS Intervention
public class ExampleUnitTest {

    @Test
    public void verifierModeleExpertEtFormatTarif() {
        // Nasn3ou expert w nthabtou fi les getters w formatage mta3 el tarif
        Expert expert = new Expert(
                "Youssef Kammoun",
                "Plombier d'urgence",
                45.0,
                "+21652340112",
                "youssef.kammoun@sos-intervention.tn",
                36.8065,
                10.1815,
                true,
                1
        );

        assertEquals("Youssef Kammoun", expert.getNom());
        assertEquals("Plombier d'urgence", expert.getSpecialite());
        assertEquals(45.0, expert.getTarifHoraire(), 0.001);
        assertTrue(expert.isEstDisponible());
        assertEquals("45 DT/h", ExpertAdapter.formaterTarif(expert.getTarifHoraire()));
    }

    @Test
    public void verifierPrefixeInitialesEtSignatureAdmins() {
        // Nthabtou elli kol les cles putExtra yabdew bel initiales YFOA_
        assertTrue(IntentKeys.YFOA_EXPERT_NOM.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_SPECIALITE.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_TARIF.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_TELEPHONE.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_EMAIL.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_LATITUDE.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_LONGITUDE.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_DISPONIBLE.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_ICONE.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_POSITION.startsWith("YFOA_"));
        assertTrue(IntentKeys.YFOA_EXPERT_TOTAL.startsWith("YFOA_"));

        // Nthabtou fi signature el kemla mta3 les admins
        assertEquals("Yassine Frikha et Omar Ayachi", IntentKeys.YFOA_SIGNATURE_ADMINS);
    }

    @Test
    public void verifierRegleConditionnelleTarif50DT() {
        // Cas 1 : Indisponible W tarif > 50 (65 DT) -> lezem true (gris clair + rouge barre)
        Expert cas1 = new Expert("Mahdi Frikha", "Serrurier", 65.0, "1", "a@b.tn", 0, 0, false, 1);
        assertTrue(!cas1.isEstDisponible() && cas1.getTarifHoraire() > 50.0);

        // Cas 2 : Indisponible W tarif == 50 (mouch > 50 strictement) -> lezem false
        Expert cas2 = new Expert("Houssem Moala", "Clim", 50.0, "1", "a@b.tn", 0, 0, false, 1);
        assertFalse(!cas2.isEstDisponible() && cas2.getTarifHoraire() > 50.0);

        // Cas 3 : Disponible W tarif > 50 -> lezem false
        Expert cas3 = new Expert("Med Amine Frikha", "Telecom", 55.0, "1", "a@b.tn", 0, 0, true, 1);
        assertFalse(!cas3.isEstDisponible() && cas3.getTarifHoraire() > 50.0);
    }
}
