package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_210_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leader", "210_008");
                    put("clone1", "210_009");
                    put("clone2", "210_009");
                    put("clone3", "210_009");
                    put("valdez", "3_019"); //Shawn Valdez
                    put("site1", "3_058"); //Hoth: Echo Corridor
                    put("site2", "3_059"); //Hoth: Echo Docking Bay
                }},
                new HashMap<>() {{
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
    public void CloneSquadLeaderMovesWithSquadDuringMovePhase() {
        var scn = GetScenario();

        var leader = scn.GetLSCard("leader");
        var from = scn.GetLSCard("site1");
        var to = scn.GetLSCard("site2");
        var trooper1 = scn.GetLSCard("clone1");
        var trooper2 = scn.GetLSCard("clone2");
        var trooper3 = scn.GetLSCard("clone3");

        scn.StartGame();

        scn.MoveLocationToTable(from);
        scn.MoveLocationToTable(to);
        scn.MoveCardsToLocation(from, leader, trooper1, trooper2, trooper3);

        scn.SkipToLSTurn(Phase.MOVE);
        int forcePile = scn.GetLSForcePileCount();
        scn.LSMoveCard(leader, to);
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSUseCardAction(leader, "Move with 'squad'");
        scn.LSChooseCards(trooper1, trooper2, trooper3);
        scn.PassAllResponses();

        assertAtLocation(to, leader, trooper1, trooper2, trooper3);
        assertEquals(forcePile - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void CloneSquadLeaderMovesWithSquadWhenMovedByShawnValdez() {
        var scn = GetScenario();

        var leader = scn.GetLSCard("leader");
        var valdez = scn.GetLSCard("valdez");
        var from = scn.GetLSCard("site1");
        var to = scn.GetLSCard("site2");
        var trooper1 = scn.GetLSCard("clone1");
        var trooper2 = scn.GetLSCard("clone2");
        var trooper3 = scn.GetLSCard("clone3");
        var stormtrooper = scn.GetDSFiller(1);

        scn.StartGame();

        scn.MoveLocationToTable(from);
        scn.MoveLocationToTable(to);
        scn.MoveCardsToLocation(from, leader, trooper1, trooper2, trooper3);
        scn.MoveCardsToLocation(to, valdez, stormtrooper);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(to, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        int forcePile = scn.GetLSForcePileCount();
        scn.LSUseCardAction(valdez, "Move adjacent trooper here");
        scn.LSChooseCard(leader);
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSUseCardAction(leader, "Move with 'squad'");
        scn.LSChooseCards(trooper1, trooper2, trooper3);
        scn.PassAllResponses();

        assertAtLocation(to, leader, trooper1, trooper2, trooper3);
        assertEquals(forcePile - 1, scn.GetLSForcePileCount());
        assertTrue(scn.IsParticipatingInBattle(leader, trooper1, trooper2, trooper3));
    }
}
