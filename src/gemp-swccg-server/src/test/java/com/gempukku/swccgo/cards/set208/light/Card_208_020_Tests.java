package com.gempukku.swccgo.cards.set208.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mishap", "208_020"); // Mandalorian Mishap (V)
                    put("mishap2", "208_020");
                }},
                new HashMap<>() {{
                    put("emperor", "9_109"); // Emperor Palpatine: ability 7
                    put("simAloo", "9_120"); // Sim Aloo: when with Emperor, adds one battle destiny
                    put("myn", "9_118"); // Myn Kyneugh: when armed with a Force pike, adds one battle destiny
                    put("pike", "9_179"); // Force Pike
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
    public void MandalorianMishapVStatsAndKeywordsAreCorrect() {
        /**
         * Title: Mandalorian Mishap (V)
         * Uniqueness: Unique
         * Side: Light
         * Type: Interrupt
         * Subtype: Used
         * Destiny: 5
         * Icons: Jabba's Palace, Virtual Set 8, Interrupt
         * Game Text: Cancel the game text of Jodo or any Fett for remainder of turn. OR Take Sabine, Under Attack, or a
         *         blaster into hand from Reserve Deck; reshuffle. OR During a battle, if opponent just drew more than two
         *         battle destiny, cancel one of those destiny draws (your choice).
         * Set: Set 8
         * Rarity: V
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("mishap").getBlueprint();

        assertEquals("Mandalorian Mishap", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_8);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void MandalorianMishapVCancelsOneDestinyAfterOpponentDrawsThree() {
        var scn = GetScenario();
        var mishap = scn.GetLSCard("mishap");

        DrawDarkBattleDestinies(scn, 3);

        assertTrue(scn.LSCardPlayAvailable(mishap));
        scn.LSPlayCard(mishap);
        scn.PassCardPlayResponses();
        assertTrue(scn.LSDecisionAvailable("Choose 1 battle destiny draw to cancel"));
        assertEquals(3, scn.LSGetCardChoiceCount());
        scn.LSChooseCard(scn.GetDSDestiny(6));
        assertEquals(1 + 2, scn.gameState().getBattleState().getTotalBattleDestinyFromDrawsOnly(scn.game(), scn.DS), scn.epsilon);
        scn.PassAllResponses();

        assertInZone(Zone.USED_PILE, mishap);
    }

    @Test
    public void MandalorianMishapVIsNotOfferedAgainWhileItIsBeingPlayed() {
        var scn = GetScenario();
        var mishap2 = scn.GetLSCard("mishap2");

        DrawDarkBattleDestinies(scn, 3);

        assertTrue(scn.LSCardPlayAvailable(mishap2));
        scn.LSPlayCard(scn.GetLSCard("mishap"));
        while (!scn.LSDecisionAvailable("battle destiny draw to cancel")) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(mishap2));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void MandalorianMishapVIsNotOfferedAfterTheDrawingWindowPasses() {
        var scn = GetScenario();
        var mishap = scn.GetLSCard("mishap");

        DrawDarkBattleDestinies(scn, 3);
        assertTrue(scn.LSCardPlayAvailable(mishap));
        scn.LSPass();

        while (scn.GetCurrentDecision().getText().contains("ptional responses")) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(mishap));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void MandalorianMishapVIsNotOfferedAfterOpponentDrawsTwo() {
        var scn = GetScenario();

        DrawDarkBattleDestinies(scn, 2);

        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("mishap")));
    }

    /** Dark initiates and draws 2 or 3 battle destinies; ends with Light responding to the completed drawing. */
    private void DrawDarkBattleDestinies(VirtualTableScenario scn, int count) {
        var site = scn.GetDSStartingLocation();
        var myn = scn.GetDSCard("myn");

        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("mishap"), scn.GetLSCard("mishap2"));
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), scn.GetDSCard("emperor"), scn.GetDSCard("simAloo"), myn);
        if (count == 3) {
            scn.AttachCardsTo(myn, scn.GetDSCard("pike"));
        }
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(6);
        assertEquals(count, scn.GetDSBattleDestinyCount());
        scn.DSChooseYes();
        for (int i = 0; i < count; i++) {
            scn.PassDestinyDrawResponses();
        }
        scn.DSPass();
    }
}
