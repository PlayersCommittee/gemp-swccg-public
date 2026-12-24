package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_082_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rs4", "9_82");
                    put("hobbie", "3_5");
                    put("xwlc", "7_162");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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

    @Test
    public void RedSquadron4MayUseTwoForceToMakeXwingLaserCannonXEqualThree() {
        var scn = GetScenario();

        var rs4 = scn.GetLSCard("rs4");
        var hobbie = scn.GetLSCard("hobbie");
        var xwlc = scn.GetLSCard("xwlc");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(system, rs4, tie);
        scn.BoardAsPilot(rs4, hobbie);
        scn.AttachCardsTo(rs4, xwlc);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.PrepareLSDestiny(1);
        int forcePile = scn.GetLSForcePileCount();

        scn.LSUseCardAction(xwlc, "Fire");
        scn.LSChooseCard(tie);
        scn.LSDecided(0); //X = 0
        scn.PassForceUseResponses();
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(rs4, "Make X = 3"));
        scn.LSUseCardAction(rs4, "Make X = 3");
        scn.PassAllResponses();

        assertEquals(forcePile - 2, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, tie); //destiny 1 + 3 > maneuver of 3, and lost instead of hit since X = 3
    }

    @Test
    public void RedSquadron4DoesNotHaveToMakeXwingLaserCannonXEqualThree() {
        var scn = GetScenario();

        var rs4 = scn.GetLSCard("rs4");
        var hobbie = scn.GetLSCard("hobbie");
        var xwlc = scn.GetLSCard("xwlc");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(system, rs4, tie);
        scn.BoardAsPilot(rs4, hobbie);
        scn.AttachCardsTo(rs4, xwlc);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.PrepareLSDestiny(1);
        int forcePile = scn.GetLSForcePileCount();

        scn.LSUseCardAction(xwlc, "Fire");
        scn.LSChooseCard(tie);
        scn.LSDecided(0); //X = 0
        scn.PassAllResponses();

        assertEquals(forcePile, scn.GetLSForcePileCount());
        assertAtLocation(system, tie);
        assertFalse(tie.isHit());
    }
}
