package com.gempukku.swccgo.cards.set218.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("walkway", "218_018");
                    put("slug", "200_042"); // K'lor'slug (V)
                    put("luke", "1_019");
                    put("leia", "1_017");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("ngok", "201_032"); // Ng'ok War Beast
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
    public void DeathStarIITurboliftWalkwayStatsAndKeywordsAreCorrect() {
        /**
         * Title: Death Star II: Turbolift Walkway
         * Uniqueness: Unique
         * Side: Light
         * Type: Location
         * Subtype: Site
         * Destiny: 0
         * Light Force Icons: 2
         * Dark Force Icons: 1
         * Icons: Death Star II, Virtual Set 18, Interior Site, Mobile, Scomp Link
         * Game Text: Dark: If you have more than two characters here, you must target one to be lost (cannot be prevented).
         *          Light: If you have more than one character here, you must target one to be lost (cannot be prevented).
         * Set: Set 18
         * Rarity: V
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("walkway").getBlueprint();

        assertEquals("Death Star II: Turbolift Walkway", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_18);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DeathStarIITurboliftWalkwayLightMustLoseOneOfTwoCharactersHere() {
        var scn = GetScenario();
        var walkway = scn.GetLSCard("walkway");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(walkway);
        scn.MoveCardsToLocation(walkway, luke, vader);
        scn.MoveCardsToLSHand(leia);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertAtLocation(walkway, luke, vader);

        scn.LSDeployCard(leia);
        scn.LSChooseCard(walkway);
        scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("Choose a character to be lost"));
        assertTrue(scn.LSHasCardChoicesAvailable(luke, leia));
        assertFalse(scn.LSHasCardChoiceAvailable(vader));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, luke);
        assertAtLocation(walkway, leia, vader);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
    }

    @Test
    public void DeathStarIITurboliftWalkwayDarkMustLoseOneOfThreeCharactersHere() {
        var scn = GetScenario();
        var walkway = scn.GetLSCard("walkway");
        var vader = scn.GetDSCard("vader");
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSFiller(2);

        scn.StartGame();
        scn.MoveLocationToTable(walkway);
        scn.MoveCardsToLocation(walkway, trooper1, trooper2);
        scn.MoveCardsToDSHand(vader);
        scn.DSActivateForceCheat(8);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertAtLocation(walkway, trooper1, trooper2);

        scn.DSDeployCard(vader);
        scn.DSChooseCard(walkway);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("Choose a character to be lost"));
        scn.DSChooseCard(trooper1);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, trooper1);
        assertAtLocation(walkway, vader, trooper2);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void DeathStarIITurboliftWalkwayLightLossCannotBeDelayedByKlorslugDuringBattle() {
        var scn = GetScenario();
        var walkway = scn.GetLSCard("walkway");
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(walkway);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("slug"));
        scn.MoveCardsToLocation(walkway, leia, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(walkway, luke);

        scn.LSUseCardAction(walkway, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.LSDecisionAvailable("Choose a character to be lost"));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();

        assertTrue(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, luke);
        assertAtLocation(walkway, leia, vader);
        assertFalse(scn.LSDecisionAvailable("Choose a character to be lost"));
    }

    @Test
    public void DeathStarIITurboliftWalkwayDarkLossCannotBeDelayedByNgokWarBeastDuringBattle() {
        var scn = GetScenario();
        var walkway = scn.GetLSCard("walkway");
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSFiller(2);

        scn.StartGame();
        scn.MoveLocationToTable(walkway);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ngok"));
        scn.MoveCardsToLocation(walkway, leia, vader, trooper1);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.MoveCardsToLocation(walkway, trooper2);

        scn.DSUseCardAction(walkway, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.DSDecisionAvailable("Choose a character to be lost"));
        scn.DSChooseCard(trooper1);
        scn.PassAllResponses();

        assertTrue(scn.IsActiveBattle());
        assertInZone(Zone.LOST_PILE, trooper1);
        assertAtLocation(walkway, leia, vader, trooper2);
        assertFalse(scn.DSDecisionAvailable("Choose a character to be lost"));
    }
}
