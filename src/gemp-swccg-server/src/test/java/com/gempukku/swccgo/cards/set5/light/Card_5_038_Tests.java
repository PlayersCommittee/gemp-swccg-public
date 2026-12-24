package com.gempukku.swccgo.cards.set5.light;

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

public class Card_5_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("clash", "5_38"); // Clash Of Sabers
                    put("quigon", "14_27"); // Qui-Gon Jinn With Lightsaber (Theed Palace)
                }},
                new HashMap<>() {{
                    put("maul", "14_77"); // Darth Maul With Lightsaber (Theed Palace)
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
    public void ClashOfSabersStatsAndKeywordsAreCorrect() {
        /**
         * Title: Clash Of Sabers
         * Uniqueness: Unique
         * Side: Light
         * Type: Interrupt
         * Subtype: Lost
         * Destiny: 3
         * Icons: Cloud City
         * Game Text: Use 2 Force to target a character present with your warrior with a lightsaber.
         *             Target cannot move or battle until end of your next turn. OR Use 1 Force to search your
         *             Reserve Deck, take one Uncontrollable Fury into hand and reshuffle. OR Cancel Presence Of The Force.
         * Set: Cloud City
         * Rarity: U
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("clash").getBlueprint();

        assertEquals("Clash Of Sabers", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    private void InitiateBattleWithQuiGonAndMaul(VirtualTableScenario scn, boolean clash) {
        var clashOfSabers = scn.GetLSCard("clash");
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");
        var stormtrooper = scn.GetDSFiller(1);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(clashOfSabers);
        scn.MoveCardsToLocation(site, quigon, scn.GetLSFiller(1), maul, stormtrooper);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(clashOfSabers));
        if (clash) {
            scn.LSPlayCard(clashOfSabers);
            scn.LSChooseCard(maul);
            scn.PassAllResponses();
        }

        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void ClashOfSabersTargetCannotFireWeaponInBattle() {
        var scn = GetScenario();
        InitiateBattleWithQuiGonAndMaul(scn, true);

        var maul = scn.GetDSCard("maul");
        assertFalse(scn.IsCardActive(maul));
        assertFalse(scn.DSCardActionAvailable(maul));
    }

    @Test
    public void ClashOfSabersNotPlayedLeavesCharacterAbleToFireWeaponInBattle() {
        var scn = GetScenario();
        InitiateBattleWithQuiGonAndMaul(scn, false);

        var maul = scn.GetDSCard("maul");
        assertTrue(scn.IsCardActive(maul));
        assertTrue(scn.DSCardActionAvailable(maul));
    }

    @Test
    public void ClashOfSabersTargetDoesNotAddPowerInBattleButOthersDo() {
        var scn = GetScenario();
        InitiateBattleWithQuiGonAndMaul(scn, true);

        var maul = scn.GetDSCard("maul");
        var stormtrooper = scn.GetDSFiller(1);
        assertFalse(scn.IsParticipatingInBattle(maul));
        assertTrue(scn.IsParticipatingInBattle(stormtrooper, scn.GetLSCard("quigon")));
        assertEquals(scn.GetPower(stormtrooper), scn.GetDSTotalPower());
    }
}
