package com.gempukku.swccgo.cards.set102.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_102_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("falcon", "1_143");
                    put("hyperEscape", "1_088");
                }},
                new HashMap<>() {{
                    put("shadow", "102_8");
                    put("tie", "1_304");
                    put("kessel", "1_288");
                    put("barrier", "1_249"); // Imperial Barrier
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
    public void GravityShadowStatsAndKeywordsAreCorrect() {
        /**
         * Title: Gravity Shadow
         * Uniqueness: Unique
         * Side: Dark
         * Type: Interrupt
         * Subtype: Lost
         * Destiny: 4
         * Icons: Premium
         * Game Text: If opponent's starship is about to move through hyperspace, target that starship and its highest-ability pilot.
         *         Draw destiny. If destiny > pilot's ability, starship may not move this turn. If destiny = pilot's ability, starship is lost.
         * Set: Jedi Pack
         * Rarity: PM
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("shadow").getBlueprint();

        assertEquals(Title.Gravity_Shadow, card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.JEDI_PACK, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void GravityShadowTargetsHighestAbilityPilotNotExcludedFromBattle() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var falcon = scn.GetLSCard("falcon");

        HyperEscapeFromBattle(scn, true);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(scn.GetDSCard("shadow"));
        assertTrue(scn.DSHasCardChoiceAvailable(han));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        scn.DSChooseCard(han);
        scn.PassAllResponses();

        // Destiny 4 > Han's ability 3: Falcon may not move
        assertAtLocation(scn.GetDSCard("kessel"), falcon);
    }

    @Test
    public void GravityShadowTargetsHighestAbilityPilotWhenNoneExcluded() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        HyperEscapeFromBattle(scn, false);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(scn.GetDSCard("shadow"));
        assertTrue(scn.DSHasCardChoiceAvailable(luke));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();

        // Destiny 4 = Luke's ability 4: Falcon is lost with everyone aboard
        assertTrue(scn.LSDecisionAvailable("Choose card to put on Lost Pile"));
        assertNotAtLocation(scn.GetDSCard("kessel"), scn.GetLSCard("falcon"));
    }

    /**
     * Luke deploys aboard Falcon (Han already piloting), Dark may play Imperial Barrier on him, Light battles and plays
     * Hyper Escape. Ends with Dark responding to Falcon moving away.
     */
    private void HyperEscapeFromBattle(VirtualTableScenario scn, boolean lukeExcluded) {
        var luke = scn.GetLSCard("luke");
        var falcon = scn.GetLSCard("falcon");
        var hyperEscape = scn.GetLSCard("hyperEscape");
        var kessel = scn.GetDSCard("kessel");
        var barrier = scn.GetDSCard("barrier");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, falcon, scn.GetDSCard("tie"));
        scn.BoardAsPilot(falcon, scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(luke, hyperEscape);
        scn.MoveCardsToDSHand(scn.GetDSCard("shadow"), barrier);
        scn.LSActivateForceCheat(12);
        scn.DSActivateForceCheat(5);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(falcon);
        scn.LSChoose("Pilot");
        scn.PassForceUseResponses();
        if (lukeExcluded) {
            scn.DSPlayCard(barrier);
        }
        scn.PassAllResponses();

        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(kessel, "Initiate battle");
        scn.PassForceUseResponses();
        scn.PassResponses("ABOUT_TO_BE_EXCLUDED_FROM_BATTLE");
        scn.PassResponses("EXCLUDED_FROM_BATTLE");
        scn.DSPass();
        scn.LSPlayCard(hyperEscape);
        scn.PassCardPlayResponses();
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassForceUseResponses();
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("shadow")));
    }
}
