package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;

public class Card_4_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jediTest", "4_077"); // Great Warrior (Jedi Test #1)
                    put("yoda", "4_002");
                    put("luke", "1_019");
                }},
                new HashMap<>() {{
                    put("cave", "4_158"); // Dagobah: Cave (no Light Side Force icon)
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
    public void GreatWarriorDeploysApprenticeWithMentorAtSiteWithoutForceIcons() {
        var scn = GetScenario();
        var jediTest = scn.GetLSCard("jediTest");
        var yoda = scn.GetLSCard("yoda");
        var luke = scn.GetLSCard("luke");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveCardsToLocation(cave, yoda);
        scn.MoveCardsToLSHand(jediTest, luke);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSDeployCard(jediTest);
        scn.LSChooseCard(cave);
        scn.LSChooseCard(yoda);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertAtLocation(cave, yoda, luke);
    }
}
