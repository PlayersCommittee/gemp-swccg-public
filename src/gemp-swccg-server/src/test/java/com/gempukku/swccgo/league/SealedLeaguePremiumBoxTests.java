package com.gempukku.swccgo.league;

import com.gempukku.swccgo.packagedProduct.ProductName;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SealedLeaguePremiumBoxTests {
    @Test
    public void PremiereANewHopeSealedIssuesOnePremiumBoxAndTheBoostersOfASecond() {
        var firstWeek = new SealedLeagueProduct().getCollectionForSeries(SealedLeagueType.PREMIERE_ANH_SEALED.getSealedCode(), 0);

        assertEquals(1, firstWeek.getItemCount(ProductName.OFFICIAL_TOURNAMENT_SEALED_DECK));
        assertEquals(4, firstWeek.getItemCount(ProductName.PREMIERE_BOOSTER_PACK));
        assertEquals(1, firstWeek.getItemCount(ProductName.A_NEW_HOPE_BOOSTER_PACK));
    }

    @Test
    public void JabbasPalaceSealedIssuesOnePremiumBoxAndTheBoostersOfASecond() {
        var firstWeek = new SealedLeagueProduct().getCollectionForSeries(SealedLeagueType.JP_SEALED.getSealedCode(), 0);

        assertEquals(1, firstWeek.getItemCount(ProductName.JABBAS_PALACE_SEALED_DECK));
        assertEquals(6, firstWeek.getItemCount(ProductName.JABBAS_PALACE_BOOSTER_PACK));
    }
}
