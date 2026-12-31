package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_6_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shasa", "6_039");
                }},
                new HashMap<>() {{
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ShasaTielChoosesOrderOfOpponentsForcePileDuringOpponentsTurn() {
        var scn = GetScenario();

        var shasa = scn.GetLSCard("shasa");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), shasa);
        scn.LSActivateForceCheat(3);

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseForceCheat(scn.GetDSForcePileCount());
        var card1 = scn.GetDSDestiny(1);
        var card2 = scn.GetDSDestiny(2);
        scn.MoveCardsToTopOfDSForcePile(card1, card2);
        scn.DSPass();
        scn.LSUseCardAction(shasa, "Examine and reorder");
        scn.PassAllResponses();

        assertTrue(scn.LSDecisionAvailable("Choose next card to put on"));
        scn.LSChooseCard(card2);
        scn.PassAllResponses();

        assertEquals(card1, scn.GetTopOfDSForcePile());
    }
}
