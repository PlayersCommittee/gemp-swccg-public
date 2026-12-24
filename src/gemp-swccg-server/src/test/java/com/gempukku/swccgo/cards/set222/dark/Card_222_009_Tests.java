package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_222_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trench", "3_063"); //Hoth: Snow Trench (2nd Marker)
                    put("honor", "9_033"); //Honor Of The Jedi
                }},
                new HashMap<>() {{
                    put("mpg", "222_009");
                    put("target", "3_115"); //Target The Main Generator
                    put("walker", "3_155"); //Blizzard 2
                    put("cannon", "3_158"); //AT-AT Cannon
                    put("noEscape", "112_016");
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
        var mpg = scn.GetDSCard("mpg");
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
    public void HothMainPowerGenerators1stMarkerVLightSideLoses5ForceWhenBlownAway() {
        var scn = GetScenario();

        scn.StartGame();

        int lostPile = scn.GetLSLostPileCount();
        BlowAwayMainPowerGenerators(scn);
        scn.LSPayRemainingForceLossFromReserveDeck();

        assertEquals(lostPile + 5, scn.GetLSLostPileCount());
    }

    @Test
    public void HothMainPowerGenerators1stMarkerVForceLossIsReducedByHonorOfTheJediDespiteNoEscape() {
        //No Escape makes Epic Events immune to Honor Of The Jedi, but the source of this Force loss is a location
        var scn = GetScenario();

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("honor"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("noEscape"));
        int lostPile = scn.GetLSLostPileCount();
        BlowAwayMainPowerGenerators(scn);
        scn.LSPayRemainingForceLossFromReserveDeck();

        assertEquals(lostPile + 3, scn.GetLSLostPileCount());
    }
}
