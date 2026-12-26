package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * None Shall Pass and persona turn-play limits.
 */
public class Card_6_157_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("lukeJedi", "9_024");
                }},
                new HashMap<>() {{
                    put("nsp", "6_157");
                }},
                40,
                40,
                StartingSetup.LSStartingLocation("6_082"), //Jabba's Palace: Entrance Cavern
                StartingSetup.DSStartingLocation("5_166"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void DeployRebelAndReturnToHand(VirtualTableScenario scn, PhysicalCardImpl rebel) {
        var nsp = scn.GetDSCard("nsp");

        assertTrue(scn.LSDeployAvailable(rebel));
        scn.LSDeployCard(rebel);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        assertTrue(scn.DSCardActionAvailable(nsp));
        scn.DSUseCardAction(nsp);
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, rebel.getZone());

        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void NoneShallPassStatsAndKeywordsAreCorrect() {
        /**
         * Title: None Shall Pass
         * Uniqueness: Unrestricted
         * Side: Dark
         * Type: Interrupt
         * Subtype: Used
         * Destiny: 5
         * Set: Jabba's Palace
         * Rarity: C
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("nsp").getBlueprint();

        assertEquals(Title.None_Shall_Pass, card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void NoneShallPassReturnsRebelAndBlocksSameTitleRedeploy() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var nsp = scn.GetDSCard("nsp");

        scn.MoveCardsToLSHand(luke);
        scn.MoveCardsToDSHand(nsp);
        scn.StartGame();

        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);

        DeployRebelAndReturnToHand(scn, luke);

        assertFalse(scn.LSDeployAvailable(luke));
    }

    @Test
    public void NoneShallPassBlocksNonUniqueRebelTitleAfterBounce() {
        // Printed NSP clause: that Rebel title may not deploy this turn, even if non-unique.
        var scn = GetScenario();
        var trooper1 = scn.GetLSFiller(1);
        var trooper2 = scn.GetLSFiller(2);
        var nsp = scn.GetDSCard("nsp");

        scn.MoveCardsToLSHand(trooper1, trooper2);
        scn.MoveCardsToDSHand(nsp);
        scn.StartGame();

        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);

        DeployRebelAndReturnToHand(scn, trooper1);

        assertFalse(scn.LSDeployAvailable(trooper1));
        assertFalse(scn.LSDeployAvailable(trooper2));
    }

    @Test
    public void NoneShallPassReturnedRebelMayNotBeFollowedByOtherVersionOfThatPersona() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var lukeJedi = scn.GetLSCard("lukeJedi");
        var nsp = scn.GetDSCard("nsp");

        scn.MoveCardsToLSHand(luke, lukeJedi);
        scn.MoveCardsToDSHand(nsp);
        scn.StartGame();

        scn.LSActivateForceCheat(20);
        scn.SkipToLSTurn(Phase.DEPLOY);

        DeployRebelAndReturnToHand(scn, luke);

        assertFalse(scn.LSDeployAvailable(lukeJedi));
        assertFalse(scn.LSDeployAvailable(luke));
    }

}
