package com.gempukku.swccgo.cards.set219.light;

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
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fenn", "219_35");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                15,
                15,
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
    public void FennRauStatsAndKeywordsAreCorrect() {
        /**
         * Title: Fenn Rau
         * Uniqueness: Unique
         * Side: Light
         * Type: Rebel / Alien
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Ability: 3
         * Forfeit: 5
         * Armor: 5
         * Icons: Pilot, Warrior, Virtual Set 19, Alien, Rebel
         * Keywords: Scout
         * Game Text: [Pilot] 3. During battle, if another Mandalorian here, opponent's total power is -2.
         *         Once per game, at the end of a battle here, may return Fenn Rau to hand to activate 2 Force
         *         (if Fenn Rau won a battle this turn, may also retrieve 1 Force).
         * Set: Set 19
         * Rarity: V
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("fenn").getBlueprint();

        assertEquals("Fenn Rau", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_19);
            add(Icon.ALIEN);
            add(Icon.REBEL);
        }});
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void FennRauMayNotReturnToHandWithOnlyOneCardInReserveDeck() {
        var scn = GetScenario();

        WinBattleWithFennRau(scn, 1);

        // The battle ends without a response being offered
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("fenn"));
    }

    @Test
    public void FennRauReturnsToHandActivates2ForceAndRetrievesAfterWinningBattle() {
        var scn = GetScenario();
        var fenn = scn.GetLSCard("fenn");

        WinBattleWithFennRau(scn, 2);
        scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSUsedPile());
        int forcePile = scn.GetLSForcePileCount();
        int lostPile = scn.GetLSLostPileCount();
        ActivateWithFennRau(scn);
        assertInHand(fenn);
        assertEquals(forcePile + 2, scn.GetLSForcePileCount());

        assertTrue(scn.LSDecisionAvailable("Retrieve 1 Force?"));
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertEquals(lostPile - 1, scn.GetLSLostPileCount());
    }

    @Test
    public void FennRauMayDeclineToRetrieve() {
        var scn = GetScenario();

        WinBattleWithFennRau(scn, 2);
        scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSUsedPile());
        int lostPile = scn.GetLSLostPileCount();
        ActivateWithFennRau(scn);
        scn.LSChooseNo();
        scn.PassAllResponses();

        assertEquals(lostPile, scn.GetLSLostPileCount());
    }

    @Test
    public void FennRauDoesNotRetrieveWithoutWinningBattle() {
        var scn = GetScenario();
        var fenn = scn.GetLSCard("fenn");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, fenn, scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.DSWonBattle());
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        int forcePile = scn.GetLSForcePileCount();
        ActivateWithFennRau(scn);

        assertInHand(fenn);
        assertEquals(forcePile + 2, scn.GetLSForcePileCount());
        assertFalse(scn.LSDecisionAvailable("Retrieve"));
    }

    /** Fenn Rau defeats a trooper; ends with Light responding to the battle about to end. */
    private void WinBattleWithFennRau(VirtualTableScenario scn, int cardsInReserveDeck) {
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("fenn"), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        while (scn.GetLSReserveDeckCount() > cardsInReserveDeck) {
            scn.MoveCardsToTopOfLSUsedPile(scn.GetTopOfLSReserveDeck());
        }
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
    }

    private void ActivateWithFennRau(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("fenn"), "Activate 2 Force");
        scn.PassAllResponses();
    }
}
