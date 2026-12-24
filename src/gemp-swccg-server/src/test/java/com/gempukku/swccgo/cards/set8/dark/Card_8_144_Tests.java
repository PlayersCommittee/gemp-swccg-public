package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for Endor 8_144 Go For Help! (shared reveal helper with LEAVE_ON_TOP leftovers).
 */
public class Card_8_144_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_019");
                }},
                new HashMap<>()
                {{
                    put("goforhelp", "8_144");
                    put("bikerscout", "8_092");
                    put("speederbike", "8_169");
                    put("devastator", "1_301");
                    put("vader", "1_168");
                    put("blaster", "1_317");
                    put("icePlains", "3_148");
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
    public void GoForHelpStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();

        var card = scn.GetDSCard("goforhelp").getBlueprint();

        assertEquals("Go For Help!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    /**
     * Light Side battles at Hoth: Ice Plains with Luke and a Rebel Trooper (total power 4) against the given Dark Side cards,
     * with the given cards on top of Dark Side's Reserve Deck (last is topmost).
     */
    private void BattleAtIcePlains(VirtualTableScenario scn, PhysicalCardImpl[] darkSide, PhysicalCardImpl... reserve) {
        var icePlains = scn.GetDSCard("icePlains");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("goforhelp"));
        scn.MoveLocationToTable(icePlains);
        scn.MoveCardsToLocation(icePlains, scn.GetLSCard("luke"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(icePlains, darkSide);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(reserve);
        scn.LSInitiateBattle(icePlains);
    }

    @Test
    public void GoForHelpDeploysRevealedScoutsAndSpeederBikesToBattleForFree() {
        var scn = GetScenario();

        var goforhelp = scn.GetDSCard("goforhelp");
        var bikerscout = scn.GetDSCard("bikerscout");
        var speederbike = scn.GetDSCard("speederbike");
        var devastator = scn.GetDSCard("devastator");
        var icePlains = scn.GetDSCard("icePlains");

        BattleAtIcePlains(scn, new PhysicalCardImpl[]{scn.GetDSFiller(1)}, speederbike, devastator, bikerscout);
        int forcePile = scn.GetDSForcePileCount();

        scn.DSPlayCard(goforhelp);
        scn.PassAllResponses();
        // both players see the revealed cards
        assertTrue(scn.DSDecisionAvailable("Reserve Deck"));
        scn.DSPass();
        assertTrue(scn.LSDecisionAvailable("Reserve Deck"));
        scn.LSPass();

        // "deploy them" is not optional
        assertTrue(scn.DSDecisionAvailable("Choose card to deploy"));
        assertEquals(1, scn.DSGetChoiceMin());
        assertTrue(scn.DSHasCardChoicesAvailable(bikerscout, speederbike));
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(bikerscout);
        scn.PassAllResponses();
        assertAtLocation(icePlains, bikerscout);
        // the only card left to deploy follows by itself
        assertTrue(scn.IsParticipatingInBattle(bikerscout, speederbike));

        assertEquals(forcePile, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, goforhelp);
        assertInZone(Zone.RESERVE_DECK, devastator);
        assertEquals(devastator, scn.GetTopOfDSReserveDeck());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void GoForHelpLeavesOtherRevealedCardsOnTopInSameOrder() {
        var scn = GetScenario();

        var goforhelp = scn.GetDSCard("goforhelp");
        var devastator = scn.GetDSCard("devastator");
        var vader = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");

        BattleAtIcePlains(scn, new PhysicalCardImpl[]{scn.GetDSFiller(1)}, devastator, vader, blaster);
        int lostPile = scn.GetDSLostPileCount();

        scn.DSPlayCard(goforhelp);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertInZone(Zone.USED_PILE, goforhelp);
        assertEquals(lostPile, scn.GetDSLostPileCount());
        assertEquals(blaster, scn.GetDSReserveDeck().get(0));
        assertEquals(vader, scn.GetDSReserveDeck().get(1));
        assertEquals(devastator, scn.GetDSReserveDeck().get(2));
    }

    @Test
    public void GoForHelpPlayableWhenOpponentHasExactlyDoublePower() {
        var scn = GetScenario();
        BattleAtIcePlains(scn, new PhysicalCardImpl[]{scn.GetDSFiller(1), scn.GetDSFiller(2)}, scn.GetDSCard("bikerscout"));
        assertEquals(2, scn.GetDSTotalPower());
        assertEquals(4, scn.GetLSTotalPower());
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("goforhelp")));
    }

    @Test
    public void GoForHelpNotPlayableWhenOpponentHasLessThanDoublePower() {
        var scn = GetScenario();
        BattleAtIcePlains(scn, new PhysicalCardImpl[]{scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3)}, scn.GetDSCard("bikerscout"));
        assertEquals(3, scn.GetDSTotalPower());
        assertEquals(4, scn.GetLSTotalPower());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void GoForHelpNotPlayableAtInteriorSite() {
        var scn = GetScenario();
        var walkway = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("goforhelp"));
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("luke"), scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(walkway);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void GoForHelpNotPlayableIfYouInitiatedBattle() {
        var scn = GetScenario();
        var icePlains = scn.GetDSCard("icePlains");

        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("goforhelp"));
        scn.MoveLocationToTable(icePlains);
        scn.MoveCardsToLocation(icePlains, scn.GetLSCard("luke"), scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(icePlains);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("goforhelp")));
    }
}
