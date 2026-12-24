package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_2_096_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alien", "1_015"); //Kal'Falnl C'ndros
                    put("wookiee", "2_003"); //Chewbacca
                }},
                new HashMap<>() {{
                    put("childsen", "2_096");
                    put("detentionBlock", "1_284"); //Death Star: Detention Block Corridor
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
    public void LtShannChildsenStatsAndKeywordsAreCorrect() {
        /**
         * Title: Lt. Shann Childsen
         * Uniqueness: Unique
         * Side: Dark
         * Type: Character
         * Subtype: Imperial
         * Destiny: 2
         * Deploy: 2
         * Power: 1
         * Ability: 1
         * Forfeit: 3
         * Icons: Warrior, A New Hope
         * Game Text: Power +2 when at Detention Block Corridor or Detention Block Control Room. Also, power +2 when an
         *         opponent's alien is present (+3 if alien is a Wookiee, Talz or Ewok).
         * Set: A New Hope
         * Rarity: U1
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("childsen").getBlueprint();

        assertEquals("Lt. Shann Childsen", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
    }

    @Test
    public void LtShannChildsenPowerBonusesFromBothSentencesAddTogether() {
        //test1: no bonus at another site without an alien
        //test2: power +2 at Detention Block Corridor
        //test3: power +2 more with opponent's alien present
        //test4: power +3 instead of +2 if that alien is a Wookiee
        var scn = GetScenario();

        var childsen = scn.GetDSCard("childsen");
        var detentionBlock = scn.GetDSCard("detentionBlock");
        var alien = scn.GetLSCard("alien");
        var wookiee = scn.GetLSCard("wookiee");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), childsen);
        assertEquals(1, scn.GetPower(childsen)); //test1

        scn.MoveLocationToTable(detentionBlock);
        scn.MoveCardsToLocation(detentionBlock, childsen);
        assertEquals(3, scn.GetPower(childsen)); //test2

        scn.MoveCardsToLocation(detentionBlock, alien);
        assertEquals(5, scn.GetPower(childsen)); //test3

        scn.MoveCardsToLocation(detentionBlock, wookiee);
        assertEquals(6, scn.GetPower(childsen)); //test4
    }
}
