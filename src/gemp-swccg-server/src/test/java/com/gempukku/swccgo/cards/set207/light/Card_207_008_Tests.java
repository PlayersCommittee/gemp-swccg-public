package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertTrue;

public class Card_207_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("brance", "207_008");
                }},
                new HashMap<>() {{
                    put("accelerate", "12_163"); //We Must Accelerate Our Plans
                    put("effect", "1_227"); //Presence Of The Force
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
    public void MajorTaslinBrancePeeksAtReserveDeckAfterItIsReshuffled() {
        var scn = GetScenario();

        var brance = scn.GetLSCard("brance");
        var accelerate = scn.GetDSCard("accelerate");
        var effect = scn.GetDSCard("effect");

        scn.StartGame();

        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), brance);
        scn.MoveCardsToDSHand(accelerate);
        scn.DSActivateForceCheat(3);

        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(effect);
        scn.DSPlayCard(accelerate, "Take Effect into hand from Reserve Deck");
        scn.PassAllResponses();
        scn.DSChooseCard(effect);

        assertInHand(effect);
        scn.PassResponses("SHUFFLE_CARD_PILE");
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(brance, "Peek at top card of opponent's Reserve Deck"));
    }
}
