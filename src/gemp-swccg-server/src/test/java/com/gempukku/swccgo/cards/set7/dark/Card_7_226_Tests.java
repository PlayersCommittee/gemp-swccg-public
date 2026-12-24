package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_226_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                }},
                new HashMap<>() {{
                    put("homestead", "7_226");
                    put("farm", "1_294");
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
    public void DestroyedHomesteadStatsAndKeywordsAreCorrect() {
        /**
         * Title: Destroyed Homestead
         * Uniqueness: Unique
         * Side: Dark
         * Type: Effect
         * Subtype: Utinni
         * Destiny: 5
         * Game Text: Deploy on Lars' Moisture Farm. Target Obi-Wan or Luke. Target may not apply ability toward
         *         drawing destiny for Sense, Alter or battle destiny. Opponent loses 1 Force during each of your
         *         control phases. Utinni Effect canceled when reached by target.
         * Set: Special Edition
         * Rarity: R
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("homestead").getBlueprint();

        assertEquals("Destroyed Homestead", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void DeployDestroyedHomesteadTargetingLuke(VirtualTableScenario scn) {
        var homestead = scn.GetDSCard("homestead");
        var farm = scn.GetDSCard("farm");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToDSHand(homestead);

        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(homestead);
        scn.DSChooseCard(farm);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(farm, homestead));
    }

    private void PayForceLossFromForcePile(VirtualTableScenario scn) {
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        scn.LSPayForceLossFromForcePile();
        scn.PassAllResponses();
    }

    @Test
    public void DestroyedHomesteadMakesOpponentLoseOneForceDuringYourControlPhase() {
        var scn = GetScenario();
        var homestead = scn.GetDSCard("homestead");

        DeployDestroyedHomesteadTargetingLuke(scn);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        int forcePile = scn.GetLSForcePileCount();
        int lostPile = scn.GetLSLostPileCount();

        assertTrue(scn.DSCardActionAvailable(homestead, "lose 1 Force"));
        scn.DSUseCardAction(homestead, "lose 1 Force");
        PayForceLossFromForcePile(scn);

        assertEquals(forcePile - 1, scn.GetLSForcePileCount());
        assertEquals(lostPile + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void DestroyedHomesteadMakesOpponentLoseOneForceAtEndOfYourControlPhaseIfNotUsed() {
        var scn = GetScenario();
        var homestead = scn.GetDSCard("homestead");

        DeployDestroyedHomesteadTargetingLuke(scn);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        int forcePile = scn.GetLSForcePileCount();
        int lostPile = scn.GetLSLostPileCount();

        assertTrue(scn.DSCardActionAvailable(homestead, "lose 1 Force"));
        scn.PassControlActions();
        PayForceLossFromForcePile(scn);

        assertEquals(Phase.DEPLOY, scn.GetCurrentPhase());
        assertEquals(forcePile - 1, scn.GetLSForcePileCount());
        assertEquals(lostPile + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void DestroyedHomesteadMakesOpponentLoseForceOnlyOncePerControlPhase() {
        var scn = GetScenario();
        var homestead = scn.GetDSCard("homestead");

        DeployDestroyedHomesteadTargetingLuke(scn);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        int lostPile = scn.GetLSLostPileCount();

        scn.DSUseCardAction(homestead, "lose 1 Force");
        PayForceLossFromForcePile(scn);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(homestead, "lose 1 Force"));

        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lostPile + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void DestroyedHomesteadDoesNotCauseForceLossDuringOpponentsControlPhase() {
        var scn = GetScenario();

        DeployDestroyedHomesteadTargetingLuke(scn);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lightLostPile = scn.GetLSLostPileCount();
        int darkLostPile = scn.GetDSLostPileCount();

        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(lightLostPile, scn.GetLSLostPileCount());
        assertEquals(darkLostPile, scn.GetDSLostPileCount());
    }
}
