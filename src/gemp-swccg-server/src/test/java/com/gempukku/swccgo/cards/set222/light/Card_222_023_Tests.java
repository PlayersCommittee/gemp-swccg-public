package com.gempukku.swccgo.cards.set222.light;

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

public class Card_222_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("irfa", "222_023");
                    put("luke", "1_019");
                    put("trooper2", "1_028");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("ig88", "4_101");
                    put("pulse", "225_021");
                    put("stormtrooper", "1_194");
                    put("blaster", "1_317");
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
    public void ImReadyForAnythingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("irfa").getBlueprint();

        assertEquals("I'm Ready For Anything", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_22);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** I'm Ready For Anything is played, then Light Side initiates battle at Cantina and passes the first weapons segment action. */
    private void StartBattleAtCantina(VirtualTableScenario scn) {
        var irfa = scn.GetLSCard("irfa");
        var ig88 = scn.GetDSCard("ig88");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();

        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLSHand(irfa);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("luke"), scn.GetLSCard("trooper2"), ig88, stormtrooper);
        scn.AttachCardsTo(ig88, scn.GetDSCard("pulse"));
        scn.AttachCardsTo(stormtrooper, scn.GetDSCard("blaster"));
        scn.DSActivateForceCheat(8);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSPlayUsedInterrupt(irfa);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSInitiateBattle(cantina);
        scn.LSPass();
    }

    @Test
    public void ImReadyForAnythingAllowsSameWeaponToFireRepeatedly() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var trooper2 = scn.GetLSCard("trooper2");
        var pulse = scn.GetDSCard("pulse");

        StartBattleAtCantina(scn);

        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(pulse, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();

        assertTrue(scn.DSDecisionAvailable("repeatedly fire"));
        scn.DSChooseYes();
        assertTrue(scn.DSHasCardChoiceAvailable(trooper2));
    }

    @Test
    public void ImReadyForAnythingPreventsSecondWeaponFromBeingFired() {
        //test1: either weapon may be fired first
        //test2: after one weapon is fired, the other may not be fired
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var pulse = scn.GetDSCard("pulse");
        var blaster = scn.GetDSCard("blaster");

        StartBattleAtCantina(scn);

        assertTrue(scn.DSCardActionAvailable(pulse, "Fire")); //test1
        assertTrue(scn.DSCardActionAvailable(blaster, "Fire")); //test1
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(pulse, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSChooseNo();

        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(blaster, "Fire")); //test2
    }
}
