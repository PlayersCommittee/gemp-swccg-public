package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertTrue;

public class Card_7_138_Tests {
    private static final StartingSetup MwyhlObjective = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("mwyhl", "7_138");
                put("dagobah", "4_084");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yoda", "4_002");
                    put("jungle", "4_086"); // Dagobah: Jungle (1 Light Side Force icon)
                    put("luke", "1_019");
                }},
                new HashMap<>() {{
                    put("cave", "4_158"); // Dagobah: Cave (no Light Side Force icon)
                }},
                15,
                15,
                MwyhlObjective,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void MindWhatYouHaveLearnedDoesNotDeployYodaToDagobahCaveWithoutPresenceOrForceIcons() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var jungle = scn.GetLSCard("jungle");

        ChooseYodaFromReserveDeck(scn);
        // Dagobah: Cave has no Light Side Force icon, so Dagobah: Jungle is the only place he can deploy
        scn.PassAllResponses();

        assertAtLocation(jungle, yoda);
    }

    @Test
    public void MindWhatYouHaveLearnedMayDeployYodaToDagobahCaveWithPresence() {
        var scn = GetScenario();
        var yoda = scn.GetLSCard("yoda");
        var jungle = scn.GetLSCard("jungle");
        var cave = scn.GetDSCard("cave");

        ChooseYodaFromReserveDeck(scn, scn.GetLSCard("luke"));
        assertTrue(scn.LSHasCardChoicesAvailable(cave, jungle));
        scn.LSChooseCard(cave);
        scn.PassAllResponses();

        assertAtLocation(cave, yoda);
    }

    /** Uses the Objective to take Yoda from Reserve Deck, with the given Light Side characters already at Dagobah: Cave. */
    private void ChooseYodaFromReserveDeck(VirtualTableScenario scn, PhysicalCardImpl... charactersAtCave) {
        var mwyhl = scn.GetLSCard("mwyhl");
        var yoda = scn.GetLSCard("yoda");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        scn.MoveLocationToTable(cave);
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveCardsToLocation(cave, charactersAtCave);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(yoda);

        scn.LSUseCardAction(mwyhl, "Deploy card to Dagobah from Reserve Deck");
        scn.LSChooseCard(yoda);
        scn.PassResponses("LOOKED_AT_CARDS_IN_CARD_PILE");
    }
}
