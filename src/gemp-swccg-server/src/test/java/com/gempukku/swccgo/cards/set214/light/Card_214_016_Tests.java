package com.gempukku.swccgo.cards.set214.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_214_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beaumont", "214_016");
                    put("yavin", "1_136"); // Yavin 4: Docking Bay
                }},
                new HashMap<>() {{
                    put("alert", "208_038"); // Alert My Star Destroyer! (V)
                    put("khurgee", "2_083"); // Captain Khurgee
                    put("thunderflare", "219_022");
                }},
                20,
                20,
                StartingSetup.LSStartingLocation("1_133"), // Tatooine: Mos Eisley
                StartingSetup.DSStartingLocation("1_289"), // Tatooine
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BeaumontKinStatsAndKeywordsAreCorrect() {
        /**
         * Title: Beaumont Kin
         * Uniqueness: Unique
         * Side: Light
         * Type: Resistance
         * Destiny: 3
         * Deploy: 2
         * Power: 3
         * Ability: 2
         * Forfeit: 4
         * Icons: Warrior, Virtual Set 14, Episode VII, Resistance
         * Game Text: At same and related locations, deploy cost of opponent's characters may not be modified. If you have
         *         ten or more cards in Lost Pile, Force drain +1 here. Once during battle, may add Beaumont's power to
         *         another character present; Beaumont is 'hit.'
         * Set: Set 14
         * Rarity: V
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("beaumont").getBlueprint();

        assertEquals("Beaumont Kin", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_14);
            add(Icon.EPISODE_VII);
            add(Icon.RESISTANCE);
        }});
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BeaumontKinPreventsReducingCostOfPilotDeployedSimultaneouslyAtRelatedSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("beaumont"));

        // Thunderflare 7 - 1, Captain Khurgee 3
        assertEquals(9, ForceUsedToDeployThunderflareAndKhurgee(scn));
    }

    @Test
    public void BeaumontKinDoesNotPreventReducingPilotCostWhenElsewhere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin"), scn.GetLSCard("beaumont"));

        // Thunderflare 7 - 1, Captain Khurgee 3 - 1
        assertEquals(8, ForceUsedToDeployThunderflareAndKhurgee(scn));
    }

    /** Uses Alert My Star Destroyer! (V) to deploy both cards simultaneously (each -1) to Tatooine. */
    private int ForceUsedToDeployThunderflareAndKhurgee(VirtualTableScenario scn) {
        var alert = scn.GetDSCard("alert");
        var khurgee = scn.GetDSCard("khurgee");
        var thunderflare = scn.GetDSCard("thunderflare");
        var tatooine = scn.GetDSStartingLocation();

        scn.MoveCardsToDSSideOfTable(alert);
        scn.MoveCardsToDSHand(khurgee);
        scn.DSActivateForceCheat(12);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(thunderflare);
        int forcePile = scn.GetDSForcePileCount();

        scn.DSUseCardAction(alert, "Reveal pilot or Star Destroyer from hand");
        scn.DSChooseCard(khurgee);
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.DSChooseCard(thunderflare);
        scn.DSChooseCard(tatooine);
        scn.PassAllResponses();

        assertAtLocation(tatooine, thunderflare);
        assertTrue(scn.IsAboardAsPilot(thunderflare, khurgee));
        return forcePile - scn.GetDSForcePileCount();
    }
}
