package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_20_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("descent", "4_20");
                    put("luke", "1_019");
                    put("leia", "1_017");
                }},
                new HashMap<>() {{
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
    public void DescentIntoTheDarkStatsAndKeywordsAreCorrect() {
        /**
         * Title: Descent Into The Dark
         * Uniqueness: Unique
         * Side: Light
         * Type: Effect
         * Subtype: Immediate
         * Destiny: 4
         * Icons: Dagobah, Effect
         * Game Text: During your turn, if either player just placed a card in a Used Pile, deploy on table.
         *         All Used Piles are immediately re-circulated. When any player places one or more cards in a
         *         Used Pile, Immediate Effect canceled.
         * Lore: Jedi training is a journey into the depths of an apprentice's subconscious, where one must learn
         *         to use the Force wisely. "A Jedi's strength flows from the Force."
         * Set: Dagobah
         * Rarity: R
         */

        var scn = GetScenario();

        var card = scn.GetLSCard("descent").getBlueprint();

        assertEquals("Descent Into The Dark", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>() {{
        }});
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private boolean DescentIntoTheDarkAvailable(VirtualTableScenario scn) {
        return scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(scn.GetLSCard("descent"));
    }

    /** Light Side deploys Luke for 3 Force and is asked to respond to a card being placed in Used Pile. */
    private void DeployLukeUsingForce(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("descent"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(5);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSReserveDeck());
        assertFalse(DescentIntoTheDarkAvailable(scn));
        scn.LSDeployCard(scn.GetLSCard("luke"));
        scn.LSChooseCard(scn.GetLSStartingLocation());
        for (int i = 0; i < 10 && !DescentIntoTheDarkAvailable(scn); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void DescentIntoTheDarkRecirculatesBothUsedPilesInOrder() {
        var scn = GetScenario();
        var descent = scn.GetLSCard("descent");
        var luke = scn.GetLSCard("luke");

        DeployLukeUsingForce(scn);
        List<PhysicalCard> lsUsedPile = new ArrayList<>(scn.GetLSUsedPile());
        List<PhysicalCard> dsUsedPile = new ArrayList<>(scn.GetDSUsedPile());
        assertFalse(lsUsedPile.isEmpty());
        assertFalse(dsUsedPile.isEmpty());
        scn.LSPlayCard(descent);
        scn.PassAllResponses();

        //test1: on table, with both Used Piles now at the bottom of the Reserve Decks
        assertInZone(Zone.SIDE_OF_TABLE, descent);
        assertEquals(0, scn.GetLSUsedPileCount());
        assertEquals(0, scn.GetDSUsedPileCount());
        List<PhysicalCard> lsReserveDeck = new ArrayList<>(scn.GetLSReserveDeck());
        List<PhysicalCard> dsReserveDeck = new ArrayList<>(scn.GetDSReserveDeck());
        assertEquals(lsUsedPile, lsReserveDeck.subList(lsReserveDeck.size() - lsUsedPile.size(), lsReserveDeck.size()));
        assertEquals(dsUsedPile, dsReserveDeck.subList(dsReserveDeck.size() - dsUsedPile.size(), dsReserveDeck.size()));
        //test2: the deployment that was being paid for goes on
        assertAtLocation(scn.GetLSStartingLocation(), luke);
    }

    @Test
    public void DescentIntoTheDarkIsCanceledWhenCardIsNextPlacedInUsedPile() {
        var scn = GetScenario();
        var descent = scn.GetLSCard("descent");
        var leia = scn.GetLSCard("leia");

        DeployLukeUsingForce(scn);
        scn.LSPlayCard(descent);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, descent);
        scn.DSPass();

        scn.LSDeployCardAndPassResponses(leia, scn.GetLSStartingLocation());
        assertInZone(Zone.LOST_PILE, descent);
        assertTrue(scn.GetLSUsedPileCount() > 0);
    }

    @Test
    public void DescentIntoTheDarkIsCanceledWhenOpponentPlacesCardInUsedPile() {
        var scn = GetScenario();
        var descent = scn.GetLSCard("descent");
        var vader = scn.GetDSCard("vader");

        DeployLukeUsingForce(scn);
        scn.LSPlayCard(descent);
        scn.PassAllResponses();
        scn.MoveCardsToDSHand(vader);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertInZone(Zone.SIDE_OF_TABLE, descent);
        scn.DSDeployCardAndPassResponses(vader, scn.GetDSStartingLocation());
        assertInZone(Zone.LOST_PILE, descent);
    }

    @Test
    public void DescentIntoTheDarkIsOptional() {
        var scn = GetScenario();
        var descent = scn.GetLSCard("descent");

        DeployLukeUsingForce(scn);
        int usedPile = scn.GetLSUsedPileCount();
        scn.PassAllResponses();
        assertInHand(descent);
        assertEquals(usedPile, scn.GetLSUsedPileCount());
    }

    @Test
    public void DescentIntoTheDarkMayDeployAfterOpponentsDestinyGoesToUsedPile() {
        var scn = GetScenario();
        var descent = scn.GetLSCard("descent");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(descent);
        scn.MoveCardsToLocation(site, luke, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        for (int i = 0; i < 40 && !DescentIntoTheDarkAvailable(scn); i++) {
            if (scn.LSDecisionAvailable("Do you want to draw")) {
                scn.LSChooseNo();
            }
            else if (scn.DSDecisionAvailable("Do you want to draw")) {
                scn.DSChooseYes();
            }
            else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.GetDSUsedPileCount() > 0);
        assertTrue(DescentIntoTheDarkAvailable(scn));
    }

    @Test
    public void DescentIntoTheDarkNotPlayableDuringOpponentsTurn() {
        var scn = GetScenario();
        var descent = scn.GetLSCard("descent");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSHand(descent);
        scn.MoveCardsToDSHand(vader);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(vader);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        for (int i = 0; i < 20 && vader.getZone() != Zone.AT_LOCATION; i++) {
            assertFalse(DescentIntoTheDarkAvailable(scn));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.GetDSUsedPileCount() > 0);
    }
}
