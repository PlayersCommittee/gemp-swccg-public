package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_7_150_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("squadron", "7_150");
                    put("xwing1", "1_146");
                    put("xwing2", "1_146");
                    put("xwing3", "1_146");
                    put("cannon1", "7_162"); //X-wing Laser Cannon
                    put("cannon2", "7_162");
                }},
                new HashMap<>() {{
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void ReplaceXwings(VirtualTableScenario scn) {
        var system = scn.GetLSStartingLocation();
        var xwing1 = scn.GetLSCard("xwing1");
        var xwing2 = scn.GetLSCard("xwing2");
        var xwing3 = scn.GetLSCard("xwing3");
        var squadron = scn.GetLSCard("squadron");

        scn.StartGame();

        scn.MoveCardsToLSHand(squadron);
        scn.MoveCardsToLocation(system, xwing1, xwing2, xwing3);
        scn.AttachCardsTo(xwing1, scn.GetLSCard("cannon1"));
        scn.AttachCardsTo(xwing2, scn.GetLSCard("cannon2"));

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(squadron);
        scn.LSChooseCard(system);
        scn.LSChooseCards(xwing1, xwing2, xwing3);
        assertTrue(scn.LSDecisionAvailable("Choose cards to transfer to"));
    }

    @Test
    public void XwingAssaultSquadronMayReplaceXwingsWithoutTransferringCards() {
        var scn = GetScenario();

        var squadron = scn.GetLSCard("squadron");
        ReplaceXwings(scn);

        scn.LSPass();

        assertAtLocation(scn.GetLSStartingLocation(), squadron);
        assertTrue(scn.GetAttachedCards(squadron).isEmpty());
        //all X-wings and X-wing Laser Cannons go to Used Pile
        assertTrue(scn.LSDecisionAvailable("Choose card to put on Used Pile"));
        assertEquals(5, scn.LSGetCardChoiceCount());
    }

    @Test
    public void XwingAssaultSquadronMayTransferOnlySomeCardsWhenReplacingXwings() {
        var scn = GetScenario();

        var squadron = scn.GetLSCard("squadron");
        ReplaceXwings(scn);

        scn.LSChooseCard(scn.GetLSCard("cannon1"));
        assertTrue(scn.LSDecisionAvailable("Choose cards to transfer to"));
        scn.LSPass();

        assertAtLocation(scn.GetLSStartingLocation(), squadron);
        assertTrue(scn.IsAttachedTo(squadron, scn.GetLSCard("cannon1")));
        //X-wings and other X-wing Laser Cannon go to Used Pile
        assertTrue(scn.LSDecisionAvailable("Choose card to put on Used Pile"));
        assertEquals(4, scn.LSGetCardChoiceCount());
    }
}
