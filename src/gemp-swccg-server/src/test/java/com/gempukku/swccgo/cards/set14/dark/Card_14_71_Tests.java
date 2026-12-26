package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_14_71_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("hallway", "14_51");
                }},
                new HashMap<>() {{
                    put("threeb3", "14_71");
                    put("bd1", "14_70");
                    put("bd2", "14_72");
                    put("barrier", "1_249");
                    put("vader", "1_168");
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
    public void ThreeB3TwentyOneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("threeb3").getBlueprint();

        assertEquals("3B3-21", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFANTRY_BATTLE_DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.PRESENCE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BATTLE);
        }});
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    /**
     * Light Side battles 3B3-21 at Naboo: Theed Palace Hallway while Dark Side has the given Force available and the
     * given cards on top of Reserve Deck (last is topmost).
     */
    private void BattleAtHallway(VirtualTableScenario scn, int force, PhysicalCardImpl... reserve) {
        var hallway = scn.GetLSCard("hallway");
        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, scn.GetLSCard("luke"), scn.GetDSCard("threeb3"));
        scn.SkipToLSTurn(Phase.BATTLE);
        // keep the given cards out of the Force Pile
        scn.MoveCardsToBottomOfOwnReserveDeck(reserve);
        scn.DSUseForceCheat(scn.GetDSForcePileCount());
        scn.DSActivateForceCheat(force);
        scn.MoveCardsToTopOfOwnReserveDeck(reserve);
        scn.LSInitiateBattle(hallway);
    }

    @Test
    public void ThreeB3TwentyOneDeploysRevealedBattleDroidsForFreeAndLosesTheRest() {
        var scn = GetScenario();

        var threeb3 = scn.GetDSCard("threeb3");
        var bd1 = scn.GetDSCard("bd1");
        var bd2 = scn.GetDSCard("bd2");
        var barrier = scn.GetDSCard("barrier");
        var vader = scn.GetDSCard("vader");
        var hallway = scn.GetLSCard("hallway");

        BattleAtHallway(scn, 8, vader, bd2, barrier, bd1);
        int forcePile = scn.GetDSForcePileCount();

        scn.DSUseCardAction(threeb3, "Reveal cards from Reserve Deck");
        assertEquals(1, scn.DSGetChoiceMin());
        assertEquals(4, scn.DSGetChoiceMax());
        scn.DSDecided(4);
        scn.PassAllResponses();
        assertEquals(forcePile - 4, scn.GetDSForcePileCount());
        // both players see the revealed cards
        assertTrue(scn.DSDecisionAvailable("Reserve Deck"));
        scn.DSPass();
        assertTrue(scn.LSDecisionAvailable("Reserve Deck"));
        scn.LSPass();

        assertTrue(scn.DSHasCardChoicesAvailable(bd1, bd2));
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(bd1);
        scn.PassAllResponses();
        scn.DSChooseCard(hallway);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(threeb3, bd1));

        scn.DSChooseCard(bd2);
        scn.PassAllResponses();
        scn.DSChooseCard(hallway);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(threeb3, bd1, bd2));

        assertEquals(forcePile - 4, scn.GetDSForcePileCount());
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, vader, barrier);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void ThreeB3TwentyOneMayDeclineToDeployAndLosesEveryRevealedCard() {
        var scn = GetScenario();

        var threeb3 = scn.GetDSCard("threeb3");
        var bd1 = scn.GetDSCard("bd1");
        var bd2 = scn.GetDSCard("bd2");
        var vader = scn.GetDSCard("vader");

        BattleAtHallway(scn, 5, vader, bd2, bd1);
        int forcePile = scn.GetDSForcePileCount();
        scn.DSUseCardAction(threeb3, "Reveal cards from Reserve Deck");
        scn.DSDecided(2);
        scn.PassAllResponses();
        assertEquals(forcePile - 2, scn.GetDSForcePileCount());
        scn.DSPass();
        scn.LSPass();
        assertTrue(scn.DSHasCardChoicesAvailable(bd1, bd2));
        scn.DSPass();
        scn.DSChooseCard(bd1);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, bd1, bd2);
        assertInZone(Zone.RESERVE_DECK, vader);
        assertEquals(vader, scn.GetTopOfDSReserveDeck());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void ThreeB3TwentyOneXIsLimitedByForceAvailable() {
        var scn = GetScenario();
        BattleAtHallway(scn, 2, scn.GetDSCard("vader"), scn.GetDSCard("bd2"), scn.GetDSCard("bd1"));
        scn.DSUseCardAction(scn.GetDSCard("threeb3"), "Reveal cards from Reserve Deck");
        assertEquals(1, scn.DSGetChoiceMin());
        assertEquals(2, scn.DSGetChoiceMax());
    }

    @Test
    public void ThreeB3TwentyOneXIsLimitedByReserveDeck() {
        var scn = GetScenario();
        var bd1 = scn.GetDSCard("bd1");
        var bd2 = scn.GetDSCard("bd2");

        BattleAtHallwayWithReserve(scn, bd2, bd1);
        assertEquals(2, scn.GetDSReserveDeckCount());
        assertTrue(scn.GetDSForcePileCount() >= 4);
        scn.DSUseCardAction(scn.GetDSCard("threeb3"), "Reveal cards from Reserve Deck");
        assertEquals(2, scn.DSGetChoiceMax());
    }

    private void BattleAtHallwayWithReserve(VirtualTableScenario scn, PhysicalCardImpl... reserve) {
        var hallway = scn.GetLSCard("hallway");
        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, scn.GetLSCard("luke"), scn.GetDSCard("threeb3"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        scn.MoveCardsToTopOfOwnReserveDeck(reserve);
        scn.LSInitiateBattle(hallway);
    }

    @Test
    public void ThreeB3TwentyOneNotAvailableWithoutForce() {
        var scn = GetScenario();
        BattleAtHallway(scn, 0, scn.GetDSCard("bd1"));
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void ThreeB3TwentyOneNotAvailableIfYouInitiateBattle() {
        var scn = GetScenario();
        var hallway = scn.GetLSCard("hallway");

        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, scn.GetLSCard("luke"), scn.GetDSCard("threeb3"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.GetDSForcePileCount() > 1);
        scn.DSInitiateBattle(hallway);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("threeb3"), "Reveal"));
    }

    @Test
    public void ThreeB3TwentyOneNotAvailableForBattleAtAnotherSite() {
        var scn = GetScenario();
        var hallway = scn.GetLSCard("hallway");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveCardsToLocation(hallway, scn.GetDSCard("threeb3"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.GetDSForcePileCount() > 0);
        scn.LSInitiateBattle(marketplace);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }
}
