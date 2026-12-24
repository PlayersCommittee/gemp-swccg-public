package com.gempukku.swccgo.cards.set110.dark;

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
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_110_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "108_003"); // Luke With Lightsaber
                }},
                new HashMap<>() {{
                    put("jodo", "110_009"); // Jodo Kast
                    put("blaster", "1_317"); // Imperial Blaster
                    put("blaster2", "1_317");
                    put("dfv", "200_118"); // Defensive Fire (V)
                    put("sniper", "2_139"); // Sniper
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
    public void JodoKastStatsAndKeywordsAreCorrect() {
        /**
         * Title: Jodo Kast
         * Uniqueness: Unique
         * Side: Dark
         * Type: Character
         * Subtype: Alien
         * Destiny: 2
         * Deploy: 4
         * Power: 3
         * Ability: 3
         * Forfeit: 3
         * Armor: 5
         * Icons: Premium, Warrior
         * Keywords: Bounty Hunter, Scout
         * Game Text: When in battle, if opponent draws more than one battle destiny, may cancel one.
         *             Once per turn, when firing a rifle or blaster, may target for free and add 2 to total weapon destiny.
         *             May be targeted by Hidden Weapons. May 'fly' (landspeed = 3).
         * Set: Enhanced Jabba's Palace
         * Rarity: PM
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("jodo").getBlueprint();

        assertEquals("Jodo Kast", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.SCOUT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PREMIUM);
            add(Icon.WARRIOR);
        }});
        assertEquals(ExpansionSet.ENHANCED_JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void JodoKastMayDeclineToFireForFreeAndAddTwoInBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var jodo = scn.GetDSCard("jodo");
        var blaster = scn.GetDSCard("blaster");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, jodo);
        scn.AttachCardsTo(jodo, blaster);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardActionAvailable(blaster, "Fire"));
        assertFalse(scn.GetDSAvailableActions().stream().anyMatch(a -> a.contains("for free and add 2")));

        scn.DSUseCardAction(blaster, "Fire");
        assertTrue(scn.DSDecisionAvailable("fire for free and add 2"));
        scn.DSChooseOption("No");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertNull(jodo.getWhileInPlayData());
    }

    @Test
    public void JodoKastMayFireForFreeInBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var jodo = scn.GetDSCard("jodo");
        var blaster = scn.GetDSCard("blaster");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, jodo);
        scn.AttachCardsTo(jodo, blaster);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        int forceAfterBattle = scn.GetDSForcePileCount();
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseOption("Yes");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertNotNull(jodo.getWhileInPlayData());
        assertEquals(forceAfterBattle, scn.GetDSForcePileCount());
    }

    @Test
    public void JodoKastMayFireForFreeWithSniper() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var jodo = scn.GetDSCard("jodo");
        var blaster = scn.GetDSCard("blaster");
        var sniper = scn.GetDSCard("sniper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, jodo);
        scn.AttachCardsTo(jodo, blaster);
        scn.MoveCardsToDSHand(sniper);
        scn.DSActivateForceCheat(6);

        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(sniper));
        scn.DSUseCardAction(sniper);
        scn.PassAllResponses();
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("fire for free and add 2"));
        scn.DSChooseOption("Yes");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertNotNull(jodo.getWhileInPlayData());
    }

    @Test
    public void JodoKastMayDeclineToAddTwoWithDefensiveFire() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var jodo = scn.GetDSCard("jodo");
        var blaster = scn.GetDSCard("blaster");
        var dfv = scn.GetDSCard("dfv");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, jodo);
        scn.AttachCardsTo(jodo, blaster);
        scn.MoveCardsToDSHand(dfv);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass(); //BATTLE_INITIATED - Optional responses
        assertTrue(scn.DSCardActionAvailable(dfv));
        scn.DSUseCardAction(dfv);
        scn.PassAllResponses();
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("fire for free and add 2"));
        scn.DSChooseOption("No");
        scn.PrepareDSDestiny(2);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertNull(jodo.getWhileInPlayData());
        assertFalse(luke.isHit()); //2 + 2 is not greater than defense value 5
    }

    @Test
    public void JodoKastBonusAddsToDefensiveFireBonus() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var jodo = scn.GetDSCard("jodo");
        var blaster = scn.GetDSCard("blaster");
        var dfv = scn.GetDSCard("dfv");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, jodo);
        scn.AttachCardsTo(jodo, blaster);
        scn.MoveCardsToDSHand(dfv);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass(); //BATTLE_INITIATED - Optional responses
        assertTrue(scn.DSCardActionAvailable(dfv));
        scn.DSUseCardAction(dfv);
        scn.PassAllResponses();
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("fire for free and add 2"));
        scn.DSChooseOption("Yes");
        scn.PrepareDSDestiny(2);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertNotNull(jodo.getWhileInPlayData());
        assertTrue(luke.isHit()); //2 + 2 + 2 is greater than defense value 5
    }

    @Test
    public void JodoKastMayFireForFreeWithoutForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var jodo = scn.GetDSCard("jodo");
        var blaster = scn.GetDSCard("blaster");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, jodo);
        scn.AttachCardsTo(jodo, blaster);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.DSUseForceCheat(scn.GetDSForcePileCount());
        assertEquals(0, scn.GetDSForcePileCount());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardActionAvailable(blaster, "Fire"));

        scn.DSUseCardAction(blaster, "Fire");
        assertTrue(scn.DSDecisionAvailable("fire for free and add 2"));
        scn.DSChooseOption("Yes");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertNotNull(jodo.getWhileInPlayData());
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void JodoKastMayFireForFreeAndAddTwoOnlyOncePerTurn() {
        var scn = GetScenario();

        var luke = scn.GetLSCard("luke");
        var jodo = scn.GetDSCard("jodo");
        var blaster = scn.GetDSCard("blaster");
        var blaster2 = scn.GetDSCard("blaster2");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, jodo);
        scn.AttachCardsTo(jodo, blaster, blaster2);

        scn.DSActivateMaxForceAndPass();
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(0);
        scn.DSInitiateBattle(site);
        scn.DSUseCardAction(blaster, "Fire");
        assertTrue(scn.DSDecisionAvailable("fire for free and add 2"));
        scn.DSChooseOption("Yes");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertFalse(luke.isHit());

        scn.LSPass();
        int forcePile = scn.GetDSForcePileCount();
        assertTrue(scn.DSCardActionAvailable(blaster2, "Fire"));
        scn.DSUseCardAction(blaster2, "Fire");
        assertFalse(scn.DSDecisionAvailable("fire for free and add 2"));
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(forcePile - 1, scn.GetDSForcePileCount());
    }
}
