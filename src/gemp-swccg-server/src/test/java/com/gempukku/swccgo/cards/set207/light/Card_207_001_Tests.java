package com.gempukku.swccgo.cards.set207.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_207_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("baze", "207_1");
                }},
                new HashMap<>() {{
                    put("sniper", "2_139");
                    put("eppVader", "108_006");
                    put("trooper", "1_194");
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
    public void BazeMalbusWithCannonStatsAndKeywordsAreCorrect() {
        /**
         * Title: Baze Malbus With Cannon
         * Uniqueness: Unique
         * Side: Light
         * Type: Character
         * Subtype: Rebel
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Ability: 3
         * Forfeit: 5
         * Armor: 5
         * Persona: Baze
         * Icons: Warrior, Permanent Weapon, Virtual Set 7
         * Game Text: If about to be lost, may fire Baze's Cannon. Permanent weapon is •Baze's Cannon
         *             (may target a character for free; draw destiny; add 1 if targeting a character of ability < 3;
         *             target hit, and its forfeit = 0, if total destiny + 1 > defense value).
         * Set: Set 7
         * Rarity: V
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("baze").getBlueprint();

        assertEquals("Baze Malbus With Cannon", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.BAZE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.VIRTUAL_SET_7);
        }});
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BazeMalbusWithCannonFiresOnlyOnceWhenAboutToBeLostFromSniper() {
        var scn = GetScenario();
        var baze = scn.GetLSCard("baze");
        var eppVader = scn.GetDSCard("eppVader");
        var trooper = scn.GetDSCard("trooper");

        HitBazeWithSniper(scn);
        assertTrue(scn.LSCardActionAvailable(baze, "Fire Baze's Cannon"));
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(baze, "Fire Baze's Cannon");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        assertTrue(trooper.isHit());

        // Trooper is about to be lost, but Baze is not about to be lost again
        while (scn.GetCurrentDecision().getText().contains("ptional responses")) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(baze));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }

        assertInZone(Zone.LOST_PILE, baze, trooper);
        assertAtLocation(scn.GetLSStartingLocation(), eppVader);
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void BazeMalbusWithCannonIsLostWithoutFiringWhenResponseDeclined() {
        var scn = GetScenario();
        var baze = scn.GetLSCard("baze");
        var eppVader = scn.GetDSCard("eppVader");
        var trooper = scn.GetDSCard("trooper");

        HitBazeWithSniper(scn);
        assertTrue(scn.LSCardActionAvailable(baze, "Fire Baze's Cannon"));
        scn.LSPass();
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, baze);
        assertAtLocation(scn.GetLSStartingLocation(), eppVader, trooper);
    }

    @Test
    public void BazeMalbusWithCannonHitCharacterIsStillLostWhenBattleEnds() {
        var scn = GetScenario();
        var baze = scn.GetLSCard("baze");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, baze, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(baze, "Fire");
        scn.LSChooseCard(trooper);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
        assertTrue(trooper.isHit());
        assertAtLocation(site, trooper);

        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.PassDamageSegmentActions();
        scn.PassAllResponses();

        assertFalse(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, trooper);
        assertAtLocation(site, baze);
    }

    /** Vader fires his lightsaber at Baze with Sniper; ends with Light deciding whether Baze responds to being about to be lost. */
    private void HitBazeWithSniper(VirtualTableScenario scn) {
        var sniper = scn.GetDSCard("sniper");
        var eppVader = scn.GetDSCard("eppVader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("baze"), eppVader, scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(sniper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(7);

        scn.DSPlayCard(sniper);
        scn.DSChooseCard(eppVader);
        scn.PassCardPlayResponses();
        scn.PassWeaponFireWithDestinyDraw(2);
        assertTrue(scn.GetLSCard("baze").isHit());
        scn.PassResponses("FORFEIT_REDUCED_TO_ZERO");
        scn.DSPass();
    }
}
