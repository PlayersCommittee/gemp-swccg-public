package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("attark", "6_004");
                    put("mottiSeeker", "2_080");
                    put("farm", "1_132");
                }},
                new HashMap<>()
                {{
                    put("pilot", "1_185");
                    put("pilot2", "1_180"); // Imperial Pilot ability 2, unrestricted
                    put("pilot3", "1_180");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("hanSeeker", "1_316");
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
    public void AttarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("attark").getBlueprint();

        assertEquals("Attark", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            //null
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
        }});
        assertEquals(Species.HOOVER, card.getSpecies());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void AttarkAllowsSeekersToDeployFreeAtControlledSite() {
        var scn = GetScenario();

        var attark = scn.GetLSCard("attark");
        var seeker = scn.GetLSCard("mottiSeeker");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, attark);
        scn.MoveCardsToLSHand(seeker);

        float freeCost = scn.game().getModifiersQuerying().getDeployCost(
                scn.game().getGameState(), seeker, seeker, site, false, null, false, 0, null, false);
        assertEquals(0f, freeCost, scn.epsilon);

        scn.SkipToLSTurn(Phase.DEPLOY);
        int forceBefore = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardPlayAvailable(seeker));
        scn.LSPlayCard(seeker);
        assertTrue(scn.LSHasCardChoiceAvailable(site));
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, seeker);
        assertEquals(forceBefore, scn.GetLSForcePileCount());
    }

    @Test
    public void AttarkDoesNotAllowSeekerDeployFreeAtSiteNotControlled() {
        var scn = GetScenario();

        var attark = scn.GetLSCard("attark");
        var seeker = scn.GetLSCard("mottiSeeker");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, attark, trooper);

        float cost = scn.game().getModifiersQuerying().getDeployCost(
                scn.game().getGameState(), seeker, seeker, dsSite, false, null, false, 0, null, false);
        assertEquals(1f, cost, scn.epsilon);
    }

    @Test
    public void AttarkAllowsSeekersToMoveForFreeWhileInPlay() {
        var scn = GetScenario();

        var attark = scn.GetLSCard("attark");
        var seeker = scn.GetLSCard("mottiSeeker");
        var trooper = scn.GetDSCard("trooper");
        var farm = scn.GetLSCard("farm");
        var dsSite = scn.GetDSStartingLocation();
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        // DS controls the site Attark occupies; move-for-free is not tied to that control clause
        scn.MoveCardsToLocation(dsSite, attark, trooper);
        scn.MoveCardsToLocation(farm, seeker);

        float cost = scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(
                scn.game().getGameState(), seeker, farm, lsSite, false, 0);
        assertEquals(0f, cost, scn.epsilon);
    }

    @Test
    public void AttarkAllowsSeekerToIgnoreTargetsOwnerScoped() {
        var scn = GetScenario();

        var attark = scn.GetLSCard("attark");
        var seeker = scn.GetLSCard("mottiSeeker");
        var pilot = scn.GetDSCard("pilot");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, attark, seeker, pilot);

        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(
                scn.game().getGameState(), ModifierFlag.SEEKERS_MAY_IGNORE_TARGETS, scn.LS));
        assertFalse(scn.game().getModifiersQuerying().hasFlagActive(
                scn.game().getGameState(), ModifierFlag.SEEKERS_MAY_IGNORE_TARGETS, scn.DS));
    }

    @Test
    public void AttarkLeavesTableStopsSeekerIgnoring() {
        var scn = GetScenario();

        var attark = scn.GetLSCard("attark");
        var seeker = scn.GetLSCard("mottiSeeker");
        var pilot = scn.GetDSCard("pilot");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, attark, seeker, pilot);

        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(
                scn.game().getGameState(), ModifierFlag.SEEKERS_MAY_IGNORE_TARGETS, scn.LS));

        scn.MoveCardsToTopOfLSLostPile(attark);
        assertFalse(scn.IsCardActive(attark));
        assertFalse(scn.game().getModifiersQuerying().hasFlagActive(
                scn.game().getGameState(), ModifierFlag.SEEKERS_MAY_IGNORE_TARGETS, scn.LS));
    }

    /**
     * A Seeker moves like an undercover spy (during opponent's move phase). Attark is at another site and the
     * Seeker moves onto a site holding two pilots.
     */
    private void MoveSeekerOntoPilots(VirtualTableScenario scn) {
        var seeker = scn.GetLSCard("mottiSeeker");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("attark"));
        scn.MoveCardsToLocation(marketplace, seeker);
        scn.MoveCardsToOpponentLocation(marketplace, seeker);
        scn.MoveCardsToLocation(farm, scn.GetDSCard("pilot"), scn.GetDSCard("pilot2"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        scn.LSMoveCard(seeker, farm);
        scn.PassAllResponses();
    }

    private void MoveSeekerOntoPilotsAndIgnoreThem(VirtualTableScenario scn) {
        MoveSeekerOntoPilots(scn);
        scn.LSChooseYes();
        scn.PassAllResponses();
    }

    @Test
    public void AttarkSeekerMovesForFreeOntoTargetsAndMayIgnoreAllOfThem() {
        var scn = GetScenario();

        var seeker = scn.GetLSCard("mottiSeeker");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoPilots(scn);
        assertAtLocation(farm, seeker);
        assertEquals(0, scn.GetLSUsedPileCount());
        assertTrue(scn.LSDecisionAvailable("ignore all potential targets?"));
        assertFalse(scn.DSAnyDecisionsAvailable());

        scn.LSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(farm, seeker, pilot, pilot2);
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void AttarkSeekerIsNotAskedAgainAboutIgnoredTargets() {
        var scn = GetScenario();

        var seeker = scn.GetLSCard("mottiSeeker");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");
        var trooper = scn.GetDSCard("trooper");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoPilotsAndIgnoreThem(scn);

        // a non-pilot arriving on Dark Side's turn is not a potential target
        scn.MoveCardsToDSHand(trooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(trooper, farm);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertAtLocation(farm, seeker, pilot, pilot2, trooper);
    }

    @Test
    public void AttarkSeekerMayStillMakeATargetLost() {
        var scn = GetScenario();

        var seeker = scn.GetLSCard("mottiSeeker");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoPilots(scn);
        scn.LSChooseNo();
        assertTrue(scn.LSHasCardChoicesAvailable(pilot, pilot2));
        scn.LSChooseCard(pilot2);
        scn.DSChooseCard(pilot2);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, pilot2, seeker);
        assertAtLocation(farm, pilot);
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void AttarkSeekerMayStopIgnoringDuringOpponentsTurn() {
        var scn = GetScenario();

        var seeker = scn.GetLSCard("mottiSeeker");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoPilotsAndIgnoreThem(scn);

        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSActionAvailable("Stop ignoring"));
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        scn.LSUseCardAction(seeker, "Stop ignoring potential targets");
        assertTrue(scn.LSHasCardChoicesAvailable(pilot, pilot2));
        scn.LSChooseCard(pilot);
        scn.LSChooseCard(pilot);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, pilot, seeker);
        assertAtLocation(farm, pilot2);
    }

    @Test
    public void AttarkSeekerIsAskedAboutANewTargetOnly() {
        var scn = GetScenario();

        var seeker = scn.GetLSCard("mottiSeeker");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");
        var pilot3 = scn.GetDSCard("pilot3");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoPilotsAndIgnoreThem(scn);

        scn.MoveCardsToDSHand(pilot3);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(pilot3, farm);
        assertTrue(scn.LSDecisionAvailable("ignore all potential targets?"));
        scn.LSChooseNo();
        scn.DSChooseCard(pilot3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, pilot3, seeker);
        assertAtLocation(farm, pilot, pilot2);
    }

    @Test
    public void AttarkLostInBattleMakesIgnoringSeekerTakeATarget() {
        var scn = GetScenario();

        var attark = scn.GetLSCard("attark");
        var seeker = scn.GetLSCard("mottiSeeker");
        var pilot = scn.GetDSCard("pilot");
        var pilot2 = scn.GetDSCard("pilot2");
        var trooper = scn.GetDSCard("trooper");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        MoveSeekerOntoPilotsAndIgnoreThem(scn);

        scn.MoveCardsToLocation(marketplace, trooper, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(attark);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, attark);
        assertTrue(scn.LSHasCardChoicesAvailable(pilot, pilot2));
        scn.LSChooseCard(pilot);
        scn.DSChooseCard(pilot);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, pilot, seeker);
        assertAtLocation(farm, pilot2);
    }

    @Test
    public void AttarkDoesNotAffectOpponentsSeekers() {
        var scn = GetScenario();

        var attark = scn.GetLSCard("attark");
        var hanSeeker = scn.GetDSCard("hanSeeker");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, attark);
        scn.MoveCardsToLocation(marketplace, hanSeeker);
        scn.MoveCardsToOpponentLocation(marketplace, hanSeeker);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        assertEquals(0, scn.GetDSUsedPileCount());
        scn.DSMoveCard(hanSeeker, farm);
        scn.PassAllResponses();
        scn.LSChooseCard(attark);
        scn.PassAllResponses();

        assertEquals(1, scn.GetDSUsedPileCount());
        assertInZone(Zone.LOST_PILE, attark, hanSeeker);
    }

    @Test
    public void AttarkSeekerForgetsIgnoredTargetsOnceItMovesAway() {
        var scn = GetScenario();

        var seeker = scn.GetLSCard("mottiSeeker");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        MoveSeekerOntoPilotsAndIgnoreThem(scn);

        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        scn.LSMoveCard(seeker, marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, seeker);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(seeker, "Stop ignoring"));

        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        scn.LSMoveCard(seeker, farm);
        scn.PassAllResponses();
        assertTrue(scn.LSDecisionAvailable("ignore all potential targets?"));
    }
}
