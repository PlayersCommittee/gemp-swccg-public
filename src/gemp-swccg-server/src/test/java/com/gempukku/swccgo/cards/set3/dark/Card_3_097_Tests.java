package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("han", "1_011"); // Han Solo
                }},
                new HashMap<>()
                {{
                    put("antennae", "3_097"); // Probe Antennae
                    put("droid", "1_192"); // R1-G4 (Arone-Geefour)
                    put("vader", "1_168"); // Darth Vader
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
    public void ProbeAntennaeStatsAndKeywordsAreCorrect() {
        /**
         * Title: Probe Antennae
         * Uniqueness: Unrestricted
         * Side: Dark
         * Type: Device
         * Destiny: 4
         * Icons: Hoth, Device
         * Game Text: Deploy on your Probe Droid. Adds 2 to X for that droid. OR Use 1 Force to deploy on one of
         *         your other droids. When at a site you control, once during each of your control phases, you may
         *         peek at one card randomly selected from opponent's hand.
         * Lore: A probe droid encodes and scrambles messages before using its telescoping antennae to transmit
         *         information through hyperspace.
         * Set: Hoth
         * Rarity: U2
         */

        var scn = GetScenario();

        var card = scn.GetDSCard("antennae").getBlueprint();

        assertEquals("Probe Antennae", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DEVICE);
        }});
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
    }

    @Test
    public void ProbeAntennaePeeksAtRandomCardInOpponentsHand() {
        var scn = GetScenario();

        var antennae = scn.GetDSCard("antennae");
        var droid = scn.GetDSCard("droid");
        var vader = scn.GetDSCard("vader");
        var han = scn.GetLSCard("han");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, droid, vader);
        scn.AttachCardsTo(droid, antennae);
        scn.MoveCardsToLSHand(han);

        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(1, scn.GetLSHandCount());
        assertTrue(scn.DSCardActionAvailable(antennae, "Peek at one random card in opponents hand"));
        scn.DSUseCardAction(antennae, "Peek at one random card in opponents hand");
        scn.PassAllResponses();

        // Dark Side is shown the card
        assertTrue(scn.DSDecisionAvailable("Random card from opponent's hand"));
        assertArrayEquals(new String[]{han.getBlueprintId(true)}, scn.GetCurrentDecision().getDecisionParameters().get("blueprintId"));
        scn.DSDismissRevealedCards();

        // The card stays in opponent's hand and the phase continues
        assertInHand(han);
        assertEquals(1, scn.GetLSHandCount());
        if (scn.LSAnyDecisionsAvailable()) {
            scn.LSPass();
        }
        assertTrue(scn.AwaitingDSControlPhaseActions());

        // Once during each of your control phases
        assertFalse(scn.DSCardActionAvailable(antennae, "Peek at one random card in opponents hand"));
    }

    @Test
    public void ProbeAntennaeMayNotPeekAtSiteYouDoNotControl() {
        var scn = GetScenario();

        var antennae = scn.GetDSCard("antennae");
        var droid = scn.GetDSCard("droid");
        var han = scn.GetLSCard("han");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        // A droid alone has no presence, so the site is not controlled
        scn.MoveCardsToLocation(site, droid);
        scn.AttachCardsTo(droid, antennae);
        scn.MoveCardsToLSHand(han);

        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(1, scn.GetLSHandCount());
        assertFalse(scn.DSCardActionAvailable(antennae, "Peek at one random card in opponents hand"));
    }
}
