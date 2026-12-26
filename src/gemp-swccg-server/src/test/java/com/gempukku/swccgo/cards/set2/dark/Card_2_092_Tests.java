package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_2_092_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("leader", "2_092");
                    put("site1", "3_146"); //Hoth: Echo Corridor
                    put("site2", "3_147"); //Hoth: Echo Docking Bay
                }},
                10,
                10,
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
    public void ImperialSquadLeaderMovesWithSquadDuringMovePhase() {
        var scn = GetScenario();

        var leader = scn.GetDSCard("leader");
        var from = scn.GetDSCard("site1");
        var to = scn.GetDSCard("site2");
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSFiller(2);
        var trooper3 = scn.GetDSFiller(3);

        scn.StartGame();

        scn.MoveLocationToTable(from);
        scn.MoveLocationToTable(to);
        scn.MoveCardsToLocation(from, leader, trooper1, trooper2, trooper3);

        scn.SkipToDSTurn(Phase.MOVE);
        int forcePile = scn.GetDSForcePileCount();
        scn.DSMoveCard(leader, to);
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSUseCardAction(leader, "Move with 'squad'");
        scn.DSChooseCards(trooper1, trooper2, trooper3);
        scn.PassAllResponses();

        assertAtLocation(to, leader, trooper1, trooper2, trooper3);
        assertEquals(forcePile - 1, scn.GetDSForcePileCount());
    }
}
