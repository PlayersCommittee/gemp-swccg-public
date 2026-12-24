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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_65_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("squeeze", "4_65");
                    put("ywing", "1_147");
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                    put("asteroid", "4_81");
                    put("bespin", "5_76");
                    put("clouds", "5_77");
                    put("biggs", "1_3");
                    put("red2", "2_70");
                    put("torpedoes", "1_158");
                    put("deathStar", "7_117");
                    put("trench", "2_62");
                    put("attackRun", "2_42");
                }},
                new HashMap<>() {{
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("tie3", "1_304");
                }},
                10,
                10,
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
    public void TightSqueezeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("squeeze").getBlueprint();

        assertEquals("Tight Squeeze", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>() {{
        }});
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    /** Light Side starts a battle at the location with the given ships and has Tight Squeeze in hand. */
    private void StartBattle(VirtualTableScenario scn, PhysicalCardImpl location, PhysicalCardImpl... ships) {
        scn.MoveCardsToLSHand(scn.GetLSCard("squeeze"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(location, ships);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(location);
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void TightSqueezeOpponentForfeitsTwoOfTheirChoiceAtEndOfBattle() {
        var scn = GetScenario();
        var squeeze = scn.GetLSCard("squeeze");
        var ywing = scn.GetLSCard("ywing");
        var asteroid = scn.GetLSCard("asteroid");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(asteroid);
        StartBattle(scn, asteroid, ywing, tie1, tie2, tie3);

        //test1: costs 1 Force
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(squeeze);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, squeeze);
        assertAtLocation(asteroid, tie1, tie2, tie3);

        //test2: at the end of the battle the opponent must forfeit exactly two
        scn.SkipToDamageSegment(false);
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
        assertTrue(scn.DSDecisionAvailable("Choose vehicle or starfighter to forfeit"));
        assertEquals(2, scn.DSGetChoiceMin());
        assertEquals(2, scn.DSGetChoiceMax());
        assertFalse(scn.DSHasCardChoiceAvailable(ywing));
        scn.DSChooseCards(tie1, tie3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, tie1, tie3);
        assertAtLocation(asteroid, tie2, ywing);
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void TightSqueezePlayableInBattleAtCloudCity() {
        var scn = GetScenario();
        var squeeze = scn.GetLSCard("squeeze");
        var clouds = scn.GetLSCard("clouds");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(clouds);
        StartBattle(scn, clouds, scn.GetLSCard("ywing"), scn.GetDSCard("tie1"), scn.GetDSCard("tie2"));
        assertTrue(scn.LSCardPlayAvailable(squeeze));
    }

    @Test
    public void TightSqueezeNotPlayableInBattleAtOtherLocation() {
        var scn = GetScenario();
        var squeeze = scn.GetLSCard("squeeze");
        var bespin = scn.GetLSCard("bespin");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        StartBattle(scn, bespin, scn.GetLSCard("ywing"), scn.GetDSCard("tie1"), scn.GetDSCard("tie2"));
        assertFalse(scn.LSCardPlayAvailable(squeeze));
    }

    @Test
    public void TightSqueezeNotPlayableWithOnlyOneOpposingStarfighter() {
        var scn = GetScenario();
        var squeeze = scn.GetLSCard("squeeze");
        var asteroid = scn.GetLSCard("asteroid");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(asteroid);
        StartBattle(scn, asteroid, scn.GetLSCard("ywing"), scn.GetDSCard("tie1"));
        assertFalse(scn.LSCardPlayAvailable(squeeze));
    }

    @Test
    public void TightSqueezeNotPlayableWhenYourStarfighterIsNotAlone() {
        var scn = GetScenario();
        var squeeze = scn.GetLSCard("squeeze");
        var asteroid = scn.GetLSCard("asteroid");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveLocationToTable(asteroid);
        StartBattle(scn, asteroid, scn.GetLSCard("ywing"), scn.GetLSCard("xwing"), scn.GetDSCard("tie1"), scn.GetDSCard("tie2"));
        assertFalse(scn.LSCardPlayAvailable(squeeze));
    }

    @Test
    public void TightSqueezeOpponentForfeitsTwoOfTheirChoiceAtEndOfAttackRun() {
        var scn = GetScenario();
        var squeeze = scn.GetLSCard("squeeze");
        var red2 = scn.GetLSCard("red2");
        var deathStar = scn.GetLSCard("deathStar");
        var trench = scn.GetLSCard("trench");
        var tie1 = scn.GetDSCard("tie1");
        var tie2 = scn.GetDSCard("tie2");
        var tie3 = scn.GetDSCard("tie3");

        scn.StartGame();
        scn.MoveCardsToLSHand(squeeze);
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(trench, scn.GetLSCard("attackRun"));
        scn.MoveCardsToLocation(deathStar, red2, tie1, tie2, tie3);
        scn.BoardAsPilot(red2, scn.GetLSCard("biggs"));
        scn.AttachCardsTo(red2, scn.GetLSCard("torpedoes"));

        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(1);
        scn.LSChooseAction("Attempt to 'blow away' Death Star");
        scn.PassAllResponses();
        for (PhysicalCardImpl tie : new PhysicalCardImpl[] {tie1, tie2, tie3}) {
            scn.DSChooseCard(tie);
            scn.PassAllResponses();
        }
        assertAtLocation(trench, red2, tie1, tie2, tie3);

        scn.LSPlayCard(squeeze);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, squeeze);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();

        //test1: the opponent chooses two while the TIEs are still in the trench
        assertTrue(scn.DSDecisionAvailable("Choose vehicle or starfighter to forfeit"));
        assertEquals(2, scn.DSGetChoiceMin());
        scn.DSChooseCards(tie1, tie2);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, tie1, tie2);

        //test2: only once; the last TIE pulls up
        assertAtLocation(deathStar, red2, tie3);
    }
}
