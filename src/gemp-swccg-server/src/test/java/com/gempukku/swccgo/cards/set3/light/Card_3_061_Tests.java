package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_3_061_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mpg", "3_061");
                    put("trench", "3_063"); //Hoth: Snow Trench (2nd Marker)
                    put("honor", "9_033"); //Honor Of The Jedi
                }},
                new HashMap<>() {{
                    put("target", "3_115"); //Target The Main Generator
                    put("walker", "3_155"); //Blizzard 2
                    put("cannon", "3_158"); //AT-AT Cannon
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

    private void BlowAwayMainPowerGenerators(VirtualTableScenario scn) {
        var mpg = scn.GetLSCard("mpg");
        var trench = scn.GetLSCard("trench");
        var target = scn.GetDSCard("target");
        var walker = scn.GetDSCard("walker");

        scn.MoveLocationToTable(mpg);
        scn.MoveLocationToTable(trench);
        scn.MoveCardsToLocation(trench, walker);
        scn.AttachCardsTo(walker, scn.GetDSCard("cannon"));
        scn.MoveCardsToDSHand(target);

        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(7); //7 + 2 (pilot ability) + 1 (Hoth site controlled) > 8
        scn.DSPlayCard(target);
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        scn.DSChooseCard(walker); //permanent pilot
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void HothMainPowerGenerators1stMarkerLightSideLoses8ForceWhenBlownAway() {
        var scn = GetScenario();

        scn.StartGame();

        int lostPile = scn.GetLSLostPileCount();
        BlowAwayMainPowerGenerators(scn);
        scn.LSPayRemainingForceLossFromReserveDeck();

        assertEquals(lostPile + 8, scn.GetLSLostPileCount());
    }

    @Test
    public void HothMainPowerGenerators1stMarkerForceLossIsNotReducedByHonorOfTheJedi() {
        //Honor Of The Jedi does not reduce Force loss from your own card, and the source of this Force loss is Light Side's site
        var scn = GetScenario();

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("honor"));
        int lostPile = scn.GetLSLostPileCount();
        BlowAwayMainPowerGenerators(scn);
        scn.LSPayRemainingForceLossFromReserveDeck();

        assertEquals(lostPile + 8, scn.GetLSLostPileCount());
    }
}
