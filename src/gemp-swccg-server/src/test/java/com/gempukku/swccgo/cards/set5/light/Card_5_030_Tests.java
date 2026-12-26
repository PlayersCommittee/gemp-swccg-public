package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

public class Card_5_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vane", "5_030");
                    put("lefty1", "5_054"); //Into The Ventilation Shaft, Lefty
                    put("lefty2", "5_054");
                    put("rifle", "1_153"); //Blaster Rifle
                }},
                new HashMap<>() {{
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
    public void WeatherVaneStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("vane").getBlueprint();
        assertEquals("Weather Vane", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    @Test
    public void WeatherVaneLosesCharacterAndItsWeaponWhenNewCharacterArrives() {
        //test1: first character to arrive stays on Weather Vane
        //test2: when another character arrives, the first character is lost
        //test3: weapon carried by the first character is lost too
        //test4: the new character stays on Weather Vane
        var scn = GetScenario();

        var vane = scn.GetLSCard("vane");
        var lefty1 = scn.GetLSCard("lefty1");
        var lefty2 = scn.GetLSCard("lefty2");
        var rifle = scn.GetLSCard("rifle");
        var trooper1 = scn.GetLSFiller(1);
        var trooper2 = scn.GetLSFiller(2);
        var chasmWalkway = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.MoveCardsToLSHand(lefty1, lefty2);
        scn.MoveCardsToLocation(chasmWalkway, trooper1, trooper2);
        scn.AttachCardsTo(trooper1, rifle);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(lefty1);
        scn.LSChooseCard(trooper1);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, trooper1)); //test1

        scn.DSPass();
        scn.LSPlayCard(lefty2);
        scn.LSChooseCard(trooper2);
        scn.PassAllResponses();

        assertTrue(scn.LSDecisionAvailable("Choose card to put on Lost Pile"));
        scn.LSChooseCard(trooper1);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, trooper1); //test2
        assertInZone(Zone.LOST_PILE, rifle); //test3
        assertTrue(scn.IsStackedOn(vane, trooper2)); //test4
    }
}
