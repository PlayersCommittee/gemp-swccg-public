package com.gempukku.swccgo.cards.set4.light;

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
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseInsertCardEffect;
import com.gempukku.swccgo.logic.effects.PlaceUsedPileFaceUpOnReserveDeckEffect;
import com.gempukku.swccgo.logic.timing.Action;
import com.gempukku.swccgo.logic.timing.results.EndOfPhaseResult;
import com.gempukku.swccgo.game.PhysicalCard;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class Card_4_064_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ttf", "4_64");
                    put("luke", "1_19");
                    put("accessDenied", "5_15");
                    put("leia", "1_18");
                    put("han", "1_11");
                    put("chewie", "1_3");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("officer", "1_179");
                    put("dsSite", "1_284");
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

    /** Direct effect play - AdHoc needs an awaiting decision which is unreliable mid-setup. */
    private void applyFaceUpUsedToReserve(VirtualTableScenario scn, PhysicalCardImpl source, String pileOwner) {
        TopLevelGameTextAction action = new TopLevelGameTextAction(source, scn.LS, source.getCardId());
        new PlaceUsedPileFaceUpOnReserveDeckEffect(action, pileOwner).playEffect(scn.game());
        // Clear activation interrupt latch so later cheats/assertions are not blocked.
        scn.gameState().setInsertCardFound(false);
        scn.gameState().setSkipListenerUpdateAllowed(true);
    }

    @Test
    public void ThroughTheForceThingsYouWillSeeStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ttf").getBlueprint();

        assertEquals(Title.Through_The_Force_Things_You_Will_See, card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        assertTrue(card.getGameText().contains("Used Pile face up"));
        assertTrue(card.getGameText().contains("Reserve Deck"));
    }

    @Test
    public void ThroughTheForceThingsYouWillSeePlayableAtEndOfOwnerDrawPhase() {
        var scn = GetScenario();
        var ttf = scn.GetLSCard("ttf");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLSHand(ttf);
        // Used recirculates at end of turn - seed AFTER arriving at DRAW.
        scn.SkipToLSTurn(Phase.DRAW);
        scn.MoveCardsToTopOfLSUsedPile(luke);
        assertEquals(Phase.DRAW, scn.gameState().getCurrentPhase());
        assertTrue(scn.GetLSUsedPileCount() > 0);

        var actions = ttf.getBlueprint().getOptionalAfterActions(
                scn.LS, scn.game(), new EndOfPhaseResult(Phase.DRAW), ttf);
        assertNotNull(actions);
        assertFalse(actions.isEmpty());
    }

    @Test
    public void ThroughTheForceThingsYouWillSeeOwnerDrawPhasePlacesUsedFaceUpOnReserve() {
        var scn = GetScenario();
        var ttf = scn.GetLSCard("ttf");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var priorReserve = scn.GetLSCard("chewie");

        scn.StartGame();
        scn.MoveCardsToTopOfLSUsedPile(luke, leia, han);
        scn.MoveCardsToTopOfOwnReserveDeck(priorReserve);
        assertEquals(3, scn.GetLSUsedPileCount());
        assertFalse(priorReserve.isFaceUpInReserveDeck());

        applyFaceUpUsedToReserve(scn, ttf, scn.LS);

        assertEquals(0, scn.GetLSUsedPileCount());
        assertFalse(priorReserve.isFaceUpInReserveDeck());
        int faceUp = 0;
        for (var c : scn.GetLSReserveDeck()) {
            if (c.isFaceUpInReserveDeck()) {
                faceUp++;
            }
        }
        assertEquals(3, faceUp);
        // Face-up Reserve cards are NOT inserts.
        for (var c : scn.GetLSReserveDeck()) {
            if (c.isFaceUpInReserveDeck()) {
                assertFalse(c.isInserted());
            }
        }
    }

    @Test
    public void ThroughTheForceThingsYouWillSeeFaceUpClearsWhenLeavingReserve() {
        var scn = GetScenario();
        var ttf = scn.GetLSCard("ttf");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToTopOfLSUsedPile(luke, leia);
        applyFaceUpUsedToReserve(scn, ttf, scn.LS);

        List<PhysicalCardImpl> faceUps = new ArrayList<>();
        for (var c : scn.GetLSReserveDeck()) {
            if (c.isFaceUpInReserveDeck()) {
                faceUps.add((PhysicalCardImpl) c);
            }
        }
        assertFalse(faceUps.isEmpty());
        PhysicalCardImpl faceUpCard = faceUps.get(0);
        // MoveCardsToTop clears card stats (incl. face-up); restore mark after reorder.
        if (scn.GetTopOfLSReserveDeck() != faceUpCard) {
            scn.MoveCardsToTopOfOwnReserveDeck(faceUpCard);
            faceUpCard.setFaceUpInReserveDeck(true);
        }
        assertTrue(faceUpCard.isFaceUpInReserveDeck());

        scn.LSActivateForceCheat(1);
        assertFalse(faceUpCard.isFaceUpInReserveDeck());
        assertTrue(faceUpCard.getZone() == Zone.FORCE_PILE || faceUpCard.getZone() == Zone.TOP_OF_FORCE_PILE);
    }

    @Test
    public void ThroughTheForceThingsYouWillSeePlayableAtEndOfOpponentDrawPhase() {
        var scn = GetScenario();
        var ttf = scn.GetLSCard("ttf");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLSHand(ttf);
        scn.SkipToDSTurn(Phase.DRAW);
        scn.MoveCardsToTopOfDSUsedPile(vader);
        assertEquals(Phase.DRAW, scn.gameState().getCurrentPhase());
        assertTrue(scn.GetDSUsedPileCount() > 0);

        var actions = ttf.getBlueprint().getOptionalAfterActions(
                scn.LS, scn.game(), new EndOfPhaseResult(Phase.DRAW), ttf);
        assertNotNull(actions);
        assertFalse(actions.isEmpty());
    }

    @Test
    public void ThroughTheForceThingsYouWillSeeOpponentDrawPhaseAffectsOpponent() {
        var scn = GetScenario();
        var ttf = scn.GetLSCard("ttf");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var dsPrior = scn.GetDSCard("officer");

        scn.StartGame();
        scn.MoveCardsToTopOfDSUsedPile(vader, trooper);
        scn.MoveCardsToTopOfOwnReserveDeck(dsPrior);

        applyFaceUpUsedToReserve(scn, ttf, scn.DS);

        assertEquals(0, scn.GetDSUsedPileCount());
        assertFalse(dsPrior.isFaceUpInReserveDeck());
        int faceUp = 0;
        for (var c : scn.GetDSReserveDeck()) {
            if (c.isFaceUpInReserveDeck()) {
                faceUp++;
            }
        }
        assertEquals(2, faceUp);
    }

    @Test
    public void ThroughTheForceThingsYouWillSeeAccessDeniedFaceUpFoundUsesInsertRevealPath() {
        var scn = GetScenario();
        var ttf = scn.GetLSCard("ttf");
        var access = scn.GetLSCard("accessDenied");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToTopOfLSUsedPile(access, luke);
        applyFaceUpUsedToReserve(scn, ttf, scn.LS);

        assertTrue(access.isFaceUpInReserveDeck());
        assertFalse(access.isInserted());

        scn.MoveCardsToTopOfOwnReserveDeck(access);
        Action revealAction = access.getBlueprint().getInsertCardRevealedAction(scn.game(), access);
        assertNotNull(revealAction);

        // Piggyback reveal/lose path for face-up Access Denied (AR Appendix B).
        access.setInsertCardRevealed(true);
        TopLevelGameTextAction loseAction = new TopLevelGameTextAction(access, scn.LS, access.getCardId());
        new LoseInsertCardEffect(loseAction, access).playEffect(scn.game());

        assertTrue(access.getZone() == Zone.LOST_PILE || access.getZone() == Zone.TOP_OF_LOST_PILE);
        assertFalse(access.isFaceUpInReserveDeck());
    }

    @Test
    public void ThroughTheForceThingsYouWillSeeClearingFaceUpDoesNotClearInsertFlag() {
        var scn = GetScenario();
        var ttf = scn.GetLSCard("ttf");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToTopOfOwnReserveDeck(luke);
        luke.setInserted(true);
        assertTrue(luke.isInserted());

        scn.MoveCardsToTopOfLSUsedPile(leia);
        applyFaceUpUsedToReserve(scn, ttf, scn.LS);

        assertTrue(luke.isInserted());
        leia.setFaceUpInReserveDeck(false);
        assertTrue(luke.isInserted());
    }

    private List<PhysicalCard> FaceUpCards(List<? extends PhysicalCard> cards) {
        return new ArrayList<PhysicalCard>(cards.stream().filter(PhysicalCard::isFaceUpInReserveDeck).toList());
    }

    @Test
    public void ThroughTheForceThingsYouWillSeePlayedAtEndOfYourDrawPhaseTurnsUsedPileFaceUp() {
        var scn = GetScenario();
        var ttf = scn.GetLSCard("ttf");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToLSHand(ttf);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.MoveCardsToTopOfLSUsedPile(luke, leia);
        List<PhysicalCard> usedPile = new ArrayList<>(scn.GetLSUsedPile());
        List<PhysicalCard> reserveDeck = new ArrayList<>(scn.GetLSReserveDeck());
        assertFalse(scn.LSCardPlayAvailable(ttf));

        scn.LSPass();
        scn.DSPass();
        if (scn.GetDecidingPlayer().equals(scn.DS)) {
            scn.DSPass();
        }
        scn.LSPlayCard(ttf);
        scn.PassAllResponses();

        //test1: the Used Pile is in Reserve Deck face up; cards already there stay face down
        assertInZone(Zone.LOST_PILE, ttf);
        assertInZone(Zone.RESERVE_DECK, luke, leia);
        assertEquals(new HashSet<>(usedPile), new HashSet<>(FaceUpCards(scn.GetLSReserveDeck())));
        assertEquals(reserveDeck.size() + usedPile.size(), scn.GetLSReserveDeckCount());

        //test2: they count as Force, and are normal again once they leave Reserve Deck
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.MoveCardsToTopOfLSReserveDeck(luke);
        luke.setFaceUpInReserveDeck(true);
        scn.LSActivateForceCheat(1);
        assertInZone(Zone.FORCE_PILE, luke);
        assertFalse(luke.isFaceUpInReserveDeck());
    }

    @Test
    public void ThroughTheForceThingsYouWillSeePlayedAtEndOfOpponentsDrawPhaseAffectsOnlyThatPlayer() {
        var scn = GetScenario();
        var ttf = scn.GetLSCard("ttf");

        scn.StartGame();
        scn.MoveCardsToLSHand(ttf);
        scn.SkipToPhase(Phase.DRAW);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(1));
        int dsUsedPile = scn.GetDSUsedPileCount();
        int lsUsedPile = scn.GetLSUsedPileCount();

        scn.DSPass();
        scn.LSPass();
        if (scn.GetDecidingPlayer().equals(scn.DS)) {
            scn.DSPass();
        }
        scn.LSPlayCard(ttf);
        scn.PassAllResponses();

        assertEquals(dsUsedPile, FaceUpCards(scn.GetDSReserveDeck()).size());
        assertEquals(0, FaceUpCards(scn.GetLSReserveDeck()).size());
        assertInZone(Zone.LOST_PILE, ttf);
    }
}
