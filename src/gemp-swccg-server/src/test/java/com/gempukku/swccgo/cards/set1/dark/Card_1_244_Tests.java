package com.gempukku.swccgo.cards.set1.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for Premiere 1_244 Emergency Deployment (shared reveal/deploy/lose path with Panic).
 */
public class Card_1_244_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("han", "1_011");
                    put("ls_cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("blaster", "1_317");
                    put("emergency", "1_244");
                    put("st1", "1_194");
                    put("vader", "1_168");
                    put("barrier", "1_249");
                    put("chall", "106_011");
                    put("jawa", "1_182");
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
    public void EmergencyDeploymentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("emergency").getBlueprint();

        assertEquals(Title.Emergency_Deployment, card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
    }

    @Test
    public void EmergencyDeploymentRevealsDeploysMatchingAndLosesRest() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var lsCantina = scn.GetLSCard("ls_cantina");

        var emergency = scn.GetDSCard("emergency");
        var st1 = scn.GetDSCard("st1");
        var vader = scn.GetDSCard("vader");
        var barrier = scn.GetDSCard("barrier");

        scn.StartGame();
        scn.MoveCardsToDSHand(emergency);
        scn.MoveLocationToTable(lsCantina);
        scn.MoveCardsToLocation(lsCantina, luke, han, st1);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(barrier, vader);
        scn.LSInitiateBattle(lsCantina);

        assertTrue(scn.DSCardPlayAvailable(emergency));
        scn.DSPlayCard(emergency);
        scn.PassAllResponses();

        assertTrue(scn.DSDecisionAvailable("Choose number of cards to reveal"));
        scn.DSDecided(2);

        assertTrue(scn.DSDecisionAvailable("Top card") || scn.DSDecisionAvailable("Reserve Deck"));
        scn.DSPass();
        scn.LSPass();

        assertTrue(scn.DSDecisionAvailable("Choose card to deploy"));
        scn.DSChooseCard(vader);
        resolveUntilIdle(scn, 40);

        assertTrue(emergency.getZone() == Zone.TOP_OF_USED_PILE || emergency.getZone() == Zone.USED_PILE);
        assertFalse(barrier.getZone() == Zone.RESERVE_DECK || barrier.getZone() == Zone.TOP_OF_RESERVE_DECK);
        assertFalse(vader.getZone() == Zone.HAND);
    }

    @Test
    public void EmergencyDeploymentNotAvailableIfNotMoreThanDoublePower() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var lsCantina = scn.GetLSCard("ls_cantina");

        var emergency = scn.GetDSCard("emergency");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSHand(emergency);
        scn.MoveLocationToTable(lsCantina);
        scn.MoveCardsToLocation(lsCantina, luke, vader);

        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.LSAnyDecisionsAvailable());
        scn.LSInitiateBattle(lsCantina);

        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(emergency));
    }

    @Test
    public void EmergencyDeploymentShuffleOfRevealedCardsEndsRemainingDeploysAndDoesNotLoseThem() {
        // AR: shuffling a revealed card ends the reveal. Remaining cards stay in Reserve
        // (not leftover-lost) and must not be offered to deploy.
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var lsCantina = scn.GetLSCard("ls_cantina");

        var emergency = scn.GetDSCard("emergency");
        var st1 = scn.GetDSCard("st1");
        var vader = scn.GetDSCard("vader");
        var barrier = scn.GetDSCard("barrier");

        scn.StartGame();
        scn.MoveCardsToDSHand(emergency);
        scn.MoveLocationToTable(lsCantina);
        scn.MoveCardsToLocation(lsCantina, luke, han, st1);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(barrier, vader);
        scn.LSInitiateBattle(lsCantina);

        assertTrue(scn.DSCardPlayAvailable(emergency));
        scn.DSPlayCard(emergency);
        scn.PassAllResponses();
        scn.DSDecided(2);
        scn.DSPass();
        scn.LSPass();

        assertTrue(scn.DSDecisionAvailable("Choose card to deploy"));
        assertTrue(scn.game().getGameState().isCardRevealedFromPile(vader));
        assertTrue(scn.game().getGameState().isCardRevealedFromPile(barrier));
        // The act of shuffling ends the reveal even if remaining cards happen to stay in
        // the same order. Decline leftover deploys after the shuffle.
        scn.game().getGameState().shufflePile(scn.DS, Zone.RESERVE_DECK);
        assertFalse(scn.game().getGameState().isCardRevealedFromPile(vader));
        assertFalse(scn.game().getGameState().isCardRevealedFromPile(barrier));
        scn.DSDecided("");
        // Pass only optional responses so ED can finish. Do not play out the rest of the
        // battle — Force loss from Reserve would take these cards for an unrelated reason.
        scn.PassAllResponses();

        assertTrue(vader.getZone() == Zone.RESERVE_DECK || vader.getZone() == Zone.TOP_OF_RESERVE_DECK);
        assertTrue(barrier.getZone() == Zone.RESERVE_DECK || barrier.getZone() == Zone.TOP_OF_RESERVE_DECK);
        assertTrue(emergency.getZone() == Zone.TOP_OF_USED_PILE || emergency.getZone() == Zone.USED_PILE);
    }


    private void challShuffleEndsReveal(boolean successfulSearch) {
        var scn = GetScenario();
        var emergency = scn.GetDSCard("emergency");
        var chall = scn.GetDSCard("chall");
        var vader = scn.GetDSCard("vader");
        var barrier = scn.GetDSCard("barrier");
        var jawa = scn.GetDSCard("jawa");
        var site = scn.GetLSCard("ls_cantina");
        scn.StartGame();
        scn.MoveCardsToDSHand(emergency, jawa);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        if (successfulSearch) scn.MoveCardsToBottomOfOwnReserveDeck(jawa);
        scn.MoveCardsToTopOfDSReserveDeck(barrier, vader, chall);
        scn.LSInitiateBattle(site);
        scn.DSPlayCard(emergency);
        scn.PassAllResponses();
        scn.DSDecided(3);
        scn.DSPass();
        scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("Choose card to deploy"));
        scn.DSChooseCard(chall);
        for (int j = 0; j < 20 && !(scn.DSGetDecision() != null && scn.GetADParam(scn.DS, "actionId") != null && scn.DSCardActionAvailable(chall, "Take card into hand")); j++) {
            if (scn.DSGetDecision() != null && scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation())) scn.DSChooseCard(scn.GetDSStartingLocation());
            else scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.DSCardActionAvailable(chall, "Take card into hand"));
        scn.DSUseCardAction(chall, "Take card into hand");
        scn.PassAllResponses();
        if (successfulSearch) scn.DSChooseCard(jawa); else scn.DSDecided("");
        for (int j = 0; j < 25; j++) {
            if (scn.DSDecisionAvailable("optional response")) scn.DSPass();
            else if (scn.LSDecisionAvailable("optional response")) scn.LSPass();
            else if (scn.LSDecisionAvailable("Verify")) scn.LSPass();
            else if (scn.DSDecisionAvailable("Verify")) scn.DSPass();
            else break;
        }
        assertFalse(scn.gameState().isCardRevealedFromPile(vader));
        assertFalse(scn.gameState().isCardRevealedFromPile(barrier));
        assertTrue(vader.getZone() == Zone.RESERVE_DECK || vader.getZone() == Zone.TOP_OF_RESERVE_DECK);
        assertTrue(barrier.getZone() == Zone.RESERVE_DECK || barrier.getZone() == Zone.TOP_OF_RESERVE_DECK);
        assertTrue(emergency.getZone() == Zone.USED_PILE || emergency.getZone() == Zone.TOP_OF_USED_PILE);
        if (successfulSearch) assertEquals(Zone.HAND, jawa.getZone());
    }

    @Test public void EmergencyDeploymentChallSuccessfulSearchEndsRevealedDeployments() { challShuffleEndsReveal(true); }
    @Test public void EmergencyDeploymentChallFailedSearchStillEndsRevealedDeployments() { challShuffleEndsReveal(false); }

    @Test
    public void EmergencyDeploymentNestedRevealCleanupPreservesContainingReveal() {
        var scn = GetScenario();
        scn.StartGame();
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToTopOfDSReserveDeck(vader);
        int outer = scn.gameState().markCardsRevealedFromPile(java.util.List.of(vader));
        int inner = scn.gameState().markCardsRevealedFromPile(java.util.List.of(vader));
        scn.gameState().endPileReveal(inner);
        assertTrue(scn.gameState().isCardRevealedFromPile(vader));
        scn.gameState().endPileReveal(outer);
        assertFalse(scn.gameState().isCardRevealedFromPile(vader));
    }

    /**
     * Opponent battles one trooper (power 1) at Tatooine: Cantina with the given cards.
     */
    private void OpponentBattlesTrooper(VirtualTableScenario scn, PhysicalCardImpl... opponents) {
        var cantina = scn.GetLSCard("ls_cantina");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("emergency"));
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(cantina, opponents);
        scn.SkipToLSTurn(Phase.BATTLE);
    }

    @Test
    public void EmergencyDeploymentNotPlayableWhenOpponentHasExactlyDoublePower() {
        var scn = GetScenario();
        OpponentBattlesTrooper(scn, scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.LSInitiateBattle(scn.GetLSCard("ls_cantina"));
        assertEquals(1, scn.GetDSTotalPower());
        assertEquals(2, scn.GetLSTotalPower());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void EmergencyDeploymentPlayableWhenOpponentHasMoreThanDoublePower() {
        var scn = GetScenario();
        OpponentBattlesTrooper(scn, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.LSInitiateBattle(scn.GetLSCard("ls_cantina"));
        assertEquals(3, scn.GetLSTotalPower());
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("emergency")));
    }

    @Test
    public void EmergencyDeploymentDeploysRevealedCardsAnywhereForFree() {
        var scn = GetScenario();
        var hero = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");
        var trooper = scn.GetDSCard("st1");
        var elsewhere = scn.GetLSStartingLocation();
        OpponentBattlesTrooper(scn, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.MoveCardsToTopOfOwnReserveDeck(blaster, hero);
        int forcePile = scn.GetDSForcePileCount();
        scn.LSInitiateBattle(scn.GetLSCard("ls_cantina"));

        scn.DSPlayCard(scn.GetDSCard("emergency"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetChoiceMin());
        assertEquals(3, scn.DSGetChoiceMax());
        scn.DSDecided(2);
        scn.DSPass();
        scn.LSPass();
        scn.DSChooseCard(hero);
        scn.PassAllResponses();
        // not only to the battle
        assertTrue(scn.DSHasCardChoicesAvailable(elsewhere, scn.GetLSCard("ls_cantina")));
        scn.DSChooseCard(elsewhere);
        scn.PassAllResponses();
        assertAtLocation(elsewhere, hero);

        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(hero, trooper));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, blaster));
        assertEquals(forcePile, scn.GetDSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("emergency"));
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void EmergencyDeploymentNotPlayableIfYouInitiatedBattle() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("ls_cantina");
        OpponentBattlesTrooper(scn, scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("emergency")));
    }

    private static void resolveUntilIdle(VirtualTableScenario scn, int maxSteps) {
        for (int i = 0; i < maxSteps; i++) {
            if (!scn.DSAnyDecisionsAvailable() && !scn.LSAnyDecisionsAvailable()) {
                break;
            }
            String player = scn.GetDecidingPlayer();
            var decision = scn.GetAwaitingDecision(player);
            if (decision == null) {
                break;
            }
            String text = decision.getText() == null ? "" : decision.getText().toLowerCase();

            if (text.contains("optional response")) {
                scn.PlayerPass(player);
                continue;
            }

            String[] cardIds = scn.GetADParam(player, "cardId");
            String[] selectable = scn.GetADParam(player, "selectable");
            // Action menus also expose cardId; answer with actionId (or pass), never a bare cardId.
            String[] actionIds = scn.GetADParam(player, "actionId");
            if (actionIds != null && actionIds.length > 0) {
                String[] actionTexts = scn.GetADParam(player, "actionText");
                if (actionTexts != null) {
                    boolean passed = false;
                    for (int a = 0; a < actionTexts.length; a++) {
                        if (actionTexts[a] != null && actionTexts[a].toLowerCase().contains("pass")) {
                            scn.PlayerDecided(player, actionIds[a]);
                            passed = true;
                            break;
                        }
                    }
                    if (!passed) {
                        scn.PlayerPass(player);
                    }
                } else {
                    scn.PlayerPass(player);
                }
                continue;
            }

            if (cardIds != null && cardIds.length > 0) {
                String pick = null;
                if (selectable != null && selectable.length == cardIds.length) {
                    for (int c = 0; c < cardIds.length; c++) {
                        if ("true".equalsIgnoreCase(selectable[c])) {
                            pick = cardIds[c];
                            break;
                        }
                    }
                    // All unselectable + min 0 (e.g. acknowledge-only / decline deploy): empty OK
                    scn.PlayerDecided(player, pick == null ? "" : pick);
                } else {
                    // Target selection without selectable flags: pick first cardId
                    scn.PlayerDecided(player, cardIds[0]);
                }
                continue;
            }

            String[] results = scn.GetADParam(player, "results");
            if (results != null && results.length > 0) {
                scn.PlayerDecided(player, "0");
                continue;
            }

            String[] max = scn.GetADParam(player, "max");
            if (max != null && max.length > 0) {
                scn.PlayerDecided(player, max[0]);
                continue;
            }

            scn.PlayerPass(player);
        }
    }


}
