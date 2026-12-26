package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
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

public class Card_207_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sabine", "207_009"); // Sabine Wren
                    put("blaster", "1_152"); // Blaster
                    put("blaster2", "1_152");
                    put("satm", "2_057"); // Sorry About The Mess
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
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
    public void SabineWrenStatsAndKeywordsAreCorrect() {
        /**
         * Title: Sabine Wren
         * Uniqueness: Unique
         * Side: Light
         * Type: Character
         * Subtype: Rebel
         * Destiny: 2
         * Deploy: 3
         * Power: 4
         * Ability: 2
         * Forfeit: 6
         * Armor: 5
         * Persona: Sabine
         * Species: Mandalorian
         * Icons: Pilot, Warrior x2, Virtual Set 7
         * Keywords: Female, Scout
         * Game Text: Once per turn, when firing a rifle or blaster, may target for free and add 2 to total weapon destiny.
         *             While with an Imperial (or two Rebels), whenever you win a battle here, opponent loses 2 Force.
         *             Immune to Hidden Weapons.
         * Set: Set 7
         * Rarity: V
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("sabine").getBlueprint();

        assertEquals("Sabine Wren", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(Species.MANDALORIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.SABINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.SCOUT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_7);
        }});
        assertEquals(2, card.getIconCount(Icon.WARRIOR));
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void SabineWrenMayDeclineToFireForFreeAndAddTwoInBattle() {
        var scn = GetScenario();
        var sabine = scn.GetLSCard("sabine");
        var blaster = scn.GetLSCard("blaster");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, sabine, trooper);
        scn.AttachCardsTo(sabine, blaster);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(blaster, "Fire"));
        assertFalse(scn.GetLSAvailableActions().stream().anyMatch(a -> a.contains("for free and add 2")));

        scn.LSUseCardAction(blaster, "Fire");
        assertTrue(scn.LSDecisionAvailable("fire for free and add 2"));
        scn.LSChooseOption("No");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertNull(sabine.getWhileInPlayData());
    }

    @Test
    public void SabineWrenMayFireForFreeWithSorryAboutTheMess() {
        var scn = GetScenario();
        var sabine = scn.GetLSCard("sabine");
        var blaster = scn.GetLSCard("blaster");
        var satm = scn.GetLSCard("satm");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, sabine, trooper);
        scn.AttachCardsTo(sabine, blaster);
        scn.MoveCardsToLSHand(satm);
        scn.LSActivateForceCheat(6);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(satm));
        scn.LSUseCardAction(satm);
        scn.PassAllResponses();
        scn.LSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("fire for free and add 2"));
        scn.LSChooseOption("Yes");
        scn.PassAllResponses();
        assertNotNull(sabine.getWhileInPlayData());
    }

    @Test
    public void SabineWrenMayFireForFreeWithoutForce() {
        var scn = GetScenario();
        var sabine = scn.GetLSCard("sabine");
        var blaster = scn.GetLSCard("blaster");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, sabine, trooper);
        scn.AttachCardsTo(sabine, blaster);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.LSUseForceCheat(scn.GetLSForcePileCount());
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertTrue(scn.LSCardActionAvailable(blaster, "Fire"));

        scn.LSUseCardAction(blaster, "Fire");
        assertTrue(scn.LSDecisionAvailable("fire for free and add 2"));
        scn.LSChooseOption("Yes");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertNotNull(sabine.getWhileInPlayData());
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void SabineWrenMayFireForFreeAndAddTwoOnlyOncePerTurn() {
        //has two warrior icons, so may fire two weapons in one battle
        var scn = GetScenario();

        var sabine = scn.GetLSCard("sabine");
        var blaster = scn.GetLSCard("blaster");
        var blaster2 = scn.GetLSCard("blaster2");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, sabine, trooper);
        scn.AttachCardsTo(sabine, blaster, blaster2);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(0);
        scn.LSInitiateBattle(site);
        scn.LSUseCardAction(blaster, "Fire");
        assertTrue(scn.LSDecisionAvailable("fire for free and add 2"));
        scn.LSChooseOption("Yes");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();

        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(blaster2, "Fire"));
        scn.LSUseCardAction(blaster2, "Fire");
        assertFalse(scn.LSDecisionAvailable("fire for free and add 2"));
    }
}
