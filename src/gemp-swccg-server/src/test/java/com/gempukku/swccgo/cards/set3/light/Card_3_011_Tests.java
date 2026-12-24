package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("webb", "3_011"); // Jeroen Webb (spy pilot)
                    put("falcon", "1_143"); // Millennium Falcon (empty starfighter, no permanent pilot)
                }},
                new HashMap<>() {{
                    put("deathStar", "2_143"); // Death Star system (no Light Force icons)
                }},
                20,
                20,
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
    public void JeroenWebbMayDeployWithUnpilotedStarshipToSystemWithoutPresenceOrForceIcons() {
        // AR, Spy: a spy deploying simultaneously with another card lets both deploy without presence or Force icons.
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var webb = scn.GetLSCard("webb");
        var deathStar = scn.GetDSCard("deathStar");

        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveCardsToLSHand(falcon, webb);
        scn.LSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.LSDeployAvailable(falcon));
        scn.LSDeployCard(falcon);
        assertTrue(scn.LSDecisionAvailable("Do you want to simultaneously deploy a pilot"));
        scn.LSChooseYes();
        assertTrue(scn.LSHasCardChoiceAvailable(webb));
        scn.LSChooseCard(webb);
        assertTrue(scn.LSHasCardChoiceAvailable(deathStar));
        scn.LSChooseCard(deathStar);
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(deathStar, falcon));
        assertTrue(scn.IsAboardAsPilot(falcon, webb));
    }
}
