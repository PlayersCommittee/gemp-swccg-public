package com.gempukku.swccgo.cards.set11.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_021");
                    put("icbhg", "11_019");
                    put("hs", "7_063");
                    put("skull", "6_074");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void ICantBelieveHesGoneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("icbhg").getBlueprint();

        assertEquals("I Can't Believe He's Gone", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void ICantBelieveHesGoneDeploysWhenHeroicSacrificePlacesObiWanOutOfPlay() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var icbhg = scn.GetLSCard("icbhg");

        ForfeitObiWanAndDeployHeroicSacrifice(scn);

        assertEquals(Zone.OUT_OF_PLAY, obi.getZone());
        assertTrue(scn.LSCardPlayAvailable(icbhg));
        int forcePile = scn.GetLSForcePileCount();
        scn.LSPlayCard(icbhg);
        scn.PassAllResponses();

        assertEquals(Zone.SIDE_OF_TABLE, icbhg.getZone());
        assertEquals(forcePile - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void ICantBelieveHesGoneMayBeDeclinedWhenObiWanPlacedOutOfPlay() {
        var scn = GetScenario();
        var icbhg = scn.GetLSCard("icbhg");

        ForfeitObiWanAndDeployHeroicSacrifice(scn);

        assertTrue(scn.LSCardPlayAvailable(icbhg));
        scn.LSPass();
        scn.PassAllResponses();

        assertInHand(icbhg);
    }

    @Test
    public void ICantBelieveHesGoneDoesNotDeployWhenObiWanPlacedOutOfPlayAsGenericLostPileCard() {
        var scn = GetScenario();
        var obi = scn.GetLSCard("obi");
        var icbhg = scn.GetLSCard("icbhg");
        var skull = scn.GetLSCard("skull");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(icbhg, skull);
        scn.MoveCardsToTopOfLSLostPile(obi);
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetDSCard("vader"));
        scn.LSActivateForceCheat(2);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.DSPass();
        scn.LSPlayCard(skull);
        scn.LSChooseCard(obi);

        while (scn.GetCurrentDecision().getText().contains("ptional responses")) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(icbhg));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(Zone.OUT_OF_PLAY, obi.getZone());
        assertInHand(icbhg);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    private void ForfeitObiWanAndDeployHeroicSacrifice(VirtualTableScenario scn) {
        var obi = scn.GetLSCard("obi");
        var hs = scn.GetLSCard("hs");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("icbhg"), hs);
        scn.MoveCardsToLocation(site, obi, scn.GetDSCard("vader"));
        scn.LSActivateForceCheat(2);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(obi); // forfeit
        PassUntilLSMayPlay(scn, hs);
        scn.LSPlayCard(hs);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        scn.DSChooseAction("Place Rebel out of play");
        scn.LSChooseCard(obi);
        PassUntilLSMayPlay(scn, scn.GetLSCard("icbhg"));
    }

    /** Passes optional responses until Light may play the card; fails if the responses end first. */
    private void PassUntilLSMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        while (!scn.LSAnyActionsAvailable() || !scn.LSCardPlayAvailable(card)) {
            assertTrue(scn.GetCurrentDecision().getText().contains("ptional responses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
