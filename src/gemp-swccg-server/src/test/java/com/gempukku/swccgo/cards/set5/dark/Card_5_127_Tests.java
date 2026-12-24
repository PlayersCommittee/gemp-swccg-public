package com.gempukku.swccgo.cards.set5.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_5_127_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("vane", "5_127");
                    put("lefty1", "5_154"); //Slip Sliding Away
                    put("lefty2", "5_154");
                    put("rifle", "1_312"); //Blaster Rifle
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
        var card = scn.GetDSCard("vane").getBlueprint();
        assertEquals("Weather Vane", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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

        var vane = scn.GetDSCard("vane");
        var lefty1 = scn.GetDSCard("lefty1");
        var lefty2 = scn.GetDSCard("lefty2");
        var rifle = scn.GetDSCard("rifle");
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSFiller(2);
        var chasmWalkway = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(vane);
        scn.MoveCardsToDSHand(lefty1, lefty2);
        scn.MoveCardsToLocation(chasmWalkway, trooper1, trooper2);
        scn.AttachCardsTo(trooper1, rifle);

        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPlayCard(lefty1);
        scn.DSChooseCard(trooper1);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(vane, trooper1)); //test1

        scn.LSPass();
        scn.DSPlayCard(lefty2);
        scn.DSChooseCard(trooper2);
        scn.PassAllResponses();

        assertTrue(scn.DSDecisionAvailable("Choose card to put on Lost Pile"));
        scn.DSChooseCard(trooper1);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, trooper1); //test2
        assertInZone(Zone.LOST_PILE, rifle); //test3
        assertTrue(scn.IsStackedOn(vane, trooper2)); //test4
    }
}
