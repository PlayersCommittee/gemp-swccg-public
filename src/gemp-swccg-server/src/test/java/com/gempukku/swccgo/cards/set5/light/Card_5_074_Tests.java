package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertTrue;

public class Card_5_074_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("findHan", "5_074"); // We'll Find Han
                    put("han", "1_011");
                    put("chewie", "2_003"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("warRoom", "1_287"); // Death Star: War Room (no Light Side Force icon)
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
    public void WellFindHanDeploysHanWithChewieAtSiteWithoutForceIcons() {
        var scn = GetScenario();
        var findHan = scn.GetLSCard("findHan");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        scn.MoveLocationToTable(warRoom);
        scn.MoveCardsToLocation(warRoom, chewie);
        scn.MoveCardsToLSHand(findHan, han);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.LSCardPlayAvailable(findHan, "Deploy Han"));
        scn.LSPlayCard(findHan, "Deploy Han");
        scn.PassAllResponses();

        assertAtLocation(warRoom, han, chewie);
    }
}
