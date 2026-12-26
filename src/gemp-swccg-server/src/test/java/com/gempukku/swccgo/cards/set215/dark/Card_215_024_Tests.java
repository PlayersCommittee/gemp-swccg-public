package com.gempukku.swccgo.cards.set215.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_019");
                    put("tooonebee", "3_001");
                    put("stepBackward", "11_030");
                }},
                new HashMap<>() {{
                    put("dannik", "215_024");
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
    public void DannikJerrikoVStatsAndKeywordsAreCorrect() {
        /**
         * Title: Dannik Jerriko (V)
         * Uniqueness: Unique
         * Side: Dark
         * Type: Character
         * Subtype: Alien
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Warrior, A New Hope, Virtual Set 15
         * Persona: Dannik
         * Keyword: Assassin
         * Game Text: Opponent's characters just lost from here may not be removed from Lost Pile (except to be placed
         *         out of play). While present at a site and armed with a blaster, adds one battle destiny. Cards hit by
         *         Dannik are power and forfeit -2.
         * Set: Set 15
         * Rarity: V
         */

        var scn = GetScenario();

        var card = scn.GetDSCard("dannik").getBlueprint();

        assertEquals("Dannik Jerriko", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ASSASSIN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DANNIK);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_15);
        }});
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DannikJerrikoVJustLostCharacterMayNotBeRemovedFromLostPile() {
        var scn = GetScenario();

        var tooonebee = scn.GetLSCard("tooonebee");
        var trooper = scn.GetLSFiller(1);
        var dannik = scn.GetDSCard("dannik");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, tooonebee, trooper, dannik);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment();
        scn.LSChooseCard(trooper);
        scn.DSPass();

        assertInZone(Zone.LOST_PILE, trooper);
        scn.LSUseCardAction(tooonebee, "Place");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper);
    }

    @Test
    public void DannikJerrikoVDoesNotProtectLostPileFromOtherSite() {
        var scn = GetScenario();

        var tooonebee = scn.GetLSCard("tooonebee");
        var trooper = scn.GetLSFiller(1);
        var dannik = scn.GetDSCard("dannik");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, tooonebee, trooper);
        scn.MoveCardsToLocation(site, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), dannik);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment();
        scn.LSChooseCard(trooper);
        scn.DSPass();

        scn.LSUseCardAction(tooonebee, "Place");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, trooper);
    }

    @Test
    public void DannikJerrikoVAllowsRemovalFromLostPileLaterInSameTurn() {
        var scn = GetScenario();

        var stepBackward = scn.GetLSCard("stepBackward");
        var luke = scn.GetLSCard("luke");
        var dannik = scn.GetDSCard("dannik");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(stepBackward);
        scn.MoveCardsToLSHand(scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4));
        scn.MoveCardsToLocation(site, luke, dannik, scn.GetDSFiller(1));

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment();
        scn.LSPayBattleDamageFromCardInPlay(luke);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, luke);

        assertEquals(Phase.BATTLE, scn.GetCurrentPhase());
        scn.DSPass();
        scn.LSPlayCard(stepBackward);
        scn.PassAllResponses();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInHand(luke);
    }
}
