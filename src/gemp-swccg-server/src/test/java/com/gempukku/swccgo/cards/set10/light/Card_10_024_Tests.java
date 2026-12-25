package com.gempukku.swccgo.cards.set10.light;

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

public class Card_10_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("karrde", "10_024"); // Talon Karrde
                }},
                new HashMap<>()
                {{
                    put("trooper", "1_194"); // Stormtrooper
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
    public void TalonKarrdeStatsAndKeywordsAreCorrect() {
        /**
         * Title: Talon Karrde
         * Uniqueness: Unique
         * Side: Light
         * Type: Character
         * Subtype: Alien
         * Destiny: 3
         * Deploy: 3
         * Power: 2
         * Ability: 3
         * Forfeit: 4
         * Icons: Reflections II, Pilot
         * Game Text: Adds 2 to power of anything he pilots. Once during each of your control phases, may peek at
         *         one card from opponent's hand or top card of opponent's Reserve Deck. At same location, your
         *         smugglers are each forfeit +2 and defense value +2.
         * Lore: Smuggler and information broker. Operates intelligence network. Pragmatic businessman. Strong
         *         sense of personal honor. Bounty placed on his head by Grand Admiral Thrawn.
         * Set: Reflections II
         * Rarity: PM
         */

        var scn = GetScenario();

        var card = scn.GetLSCard("karrde").getBlueprint();

        assertEquals("Talon Karrde", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.INFORMATION_BROKER);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void TalonKarrdePeeksAtRandomCardInOpponentsHand() {
        var scn = GetScenario();

        var karrde = scn.GetLSCard("karrde");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, karrde);
        scn.MoveCardsToDSHand(trooper);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(1, scn.GetDSHandCount());
        assertTrue(scn.LSCardActionAvailable(karrde, "Peek at card in opponent's hand"));
        scn.LSUseCardAction(karrde, "Peek at card in opponent's hand");
        scn.PassAllResponses();

        // Light Side is shown the card
        assertTrue(scn.LSDecisionAvailable("Random card from opponent's hand"));
        assertArrayEquals(new String[]{trooper.getBlueprintId(true)}, scn.GetCurrentDecision().getDecisionParameters().get("blueprintId"));
        scn.LSDismissRevealedCards();

        // The card stays in opponent's hand and the phase continues
        assertInHand(trooper);
        assertEquals(1, scn.GetDSHandCount());
        if (scn.DSAnyDecisionsAvailable()) {
            scn.DSPass();
        }
        assertTrue(scn.AwaitingLSControlPhaseActions());

        // Once during each of your control phases
        assertFalse(scn.LSCardActionAvailable(karrde, "Peek at card in opponent's hand"));
        assertFalse(scn.LSCardActionAvailable(karrde, "Peek at top of opponent's Reserve Deck"));
    }
}
