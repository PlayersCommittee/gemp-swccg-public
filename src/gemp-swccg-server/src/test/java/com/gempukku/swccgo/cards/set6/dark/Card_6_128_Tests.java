package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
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

public class Card_6_128_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("alien", "1_012");
                    put("alien2", "1_012");
                    put("alien3", "1_012");
                    put("trooper", "1_028");
                    put("luke", "1_019");
                    put("taggeSeeker", "1_160");
                    put("farm", "1_132");
                }},
                new HashMap<>()
                {{
                    put("velken", "6_128");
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
    public void VelkenTezeriStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("velken").getBlueprint();

        assertEquals("Velken Tezeri", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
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
            add(Icon.WARRIOR);
        }});
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void VelkenTezeriAllowsSeekersToDeployFreeAtControlledSite() {
        var scn = GetScenario();

        var velken = scn.GetDSCard("velken");
        var seeker = scn.GetDSCard("hanSeeker");
        var site = scn.GetDSStartingLocation();
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, velken);
        scn.MoveCardsToDSHand(seeker);

        float freeCost = scn.game().getModifiersQuerying().getDeployCost(
                scn.game().getGameState(), seeker, seeker, site, false, null, false, 0, null, false);
        assertEquals(0f, freeCost, scn.epsilon);

        float otherCost = scn.game().getModifiersQuerying().getDeployCost(
                scn.game().getGameState(), seeker, seeker, lsSite, false, null, false, 0, null, false);
        assertEquals(1f, otherCost, scn.epsilon);
    }

    @Test
    public void VelkenTezeriAllowsSeekersToMoveForFreeWhileInPlay() {
        var scn = GetScenario();

        var velken = scn.GetDSCard("velken");
        var seeker = scn.GetDSCard("hanSeeker");
        var alien = scn.GetLSCard("alien");
        var farm = scn.GetLSCard("farm");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        // LS controls the site Velken occupies; move-for-free is not tied to that control clause
        scn.MoveCardsToLocation(lsSite, velken, alien);
        scn.MoveCardsToLocation(farm, seeker);

        float cost = scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(
                scn.game().getGameState(), seeker, farm, dsSite, false, 0);
        assertEquals(0f, cost, scn.epsilon);
    }

    @Test
    public void VelkenTezeriAllowsSeekerToIgnoreTargets() {
        var scn = GetScenario();

        var velken = scn.GetDSCard("velken");
        var seeker = scn.GetDSCard("hanSeeker");
        var alien = scn.GetLSCard("alien");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        // Keep Velken (alien ability < 3) off the seeker site so Han Seeker does not auto-target him
        scn.MoveCardsToLocation(site, velken);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), seeker, alien);

        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(
                scn.game().getGameState(), ModifierFlag.SEEKERS_MAY_IGNORE_TARGETS, scn.DS));
        assertFalse(scn.game().getModifiersQuerying().hasFlagActive(
                scn.game().getGameState(), ModifierFlag.SEEKERS_MAY_IGNORE_TARGETS, scn.LS));
    }

    @Test
    public void VelkenTezeriLeavesTableStopsSeekerIgnoring() {
        var scn = GetScenario();

        var velken = scn.GetDSCard("velken");
        var seeker = scn.GetDSCard("hanSeeker");
        var alien = scn.GetLSCard("alien");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, velken);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), seeker, alien);

        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(
                scn.game().getGameState(), ModifierFlag.SEEKERS_MAY_IGNORE_TARGETS, scn.DS));

        scn.MoveCardsToTopOfDSLostPile(velken);
        assertFalse(scn.IsCardActive(velken));
        assertFalse(scn.game().getModifiersQuerying().hasFlagActive(
                scn.game().getGameState(), ModifierFlag.SEEKERS_MAY_IGNORE_TARGETS, scn.DS));
    }

    /**
     * A Seeker moves like an undercover spy (during opponent's move phase). Velken Tezeri is at a distant site (he is
     * himself an alien of ability < 3) and the Seeker moves onto a site holding two aliens.
     */
    private void MoveSeekerOntoAliens(VirtualTableScenario scn) {
        var seeker = scn.GetDSCard("hanSeeker");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("velken"));
        scn.MoveCardsToLocation(marketplace, seeker);
        scn.MoveCardsToOpponentLocation(marketplace, seeker);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("alien"), scn.GetLSCard("alien2"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSPass();
        scn.DSMoveCard(seeker, farm);
        scn.PassAllResponses();
    }

    /**
     * Dark Side has no Force to activate, so its Activate phase is passed by hand.
     */
    private void PlayDarkSideTurnThenSkipToLSTurn(VirtualTableScenario scn, Phase phase) {
        scn.SkipToDSTurn();
        scn.DSPass();
        scn.DSChooseYes();
        scn.LSPass();
        scn.SkipToLSTurn(phase);
    }

    private void MoveSeekerOntoAliensAndIgnoreThem(VirtualTableScenario scn) {
        MoveSeekerOntoAliens(scn);
        scn.DSChooseYes();
        scn.PassAllResponses();
    }

    @Test
    public void VelkenTezeriSeekerMovesForFreeOntoTargetsAndMayIgnoreAllOfThem() {
        var scn = GetScenario();

        var seeker = scn.GetDSCard("hanSeeker");
        var alien = scn.GetLSCard("alien");
        var alien2 = scn.GetLSCard("alien2");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoAliens(scn);
        assertAtLocation(farm, seeker);
        assertEquals(0, scn.GetDSUsedPileCount());
        assertTrue(scn.DSDecisionAvailable("ignore all potential targets?"));
        assertFalse(scn.LSAnyDecisionsAvailable());

        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(farm, seeker, alien, alien2);
        assertTrue(scn.AwaitingLSMovePhaseActions());
    }

    @Test
    public void VelkenTezeriSeekerIsNotAskedAgainAboutIgnoredTargets() {
        var scn = GetScenario();

        var seeker = scn.GetDSCard("hanSeeker");
        var alien = scn.GetLSCard("alien");
        var alien2 = scn.GetLSCard("alien2");
        var trooper = scn.GetLSCard("trooper");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoAliensAndIgnoreThem(scn);

        // a non-alien arriving on Light Side's turn is not a potential target
        scn.MoveCardsToLSHand(trooper);
        PlayDarkSideTurnThenSkipToLSTurn(scn, Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(trooper, farm);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertAtLocation(farm, seeker, alien, alien2, trooper);
    }

    @Test
    public void VelkenTezeriSeekerMayStillMakeATargetLost() {
        var scn = GetScenario();

        var seeker = scn.GetDSCard("hanSeeker");
        var alien = scn.GetLSCard("alien");
        var alien2 = scn.GetLSCard("alien2");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoAliens(scn);
        scn.DSChooseNo();
        assertTrue(scn.DSHasCardChoicesAvailable(alien, alien2));
        scn.DSChooseCard(alien2);
        scn.LSChooseCard(alien2);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, alien2, seeker);
        assertAtLocation(farm, alien);
        assertTrue(scn.AwaitingLSMovePhaseActions());
    }

    @Test
    public void VelkenTezeriSeekerMayStopIgnoringDuringOpponentsTurn() {
        var scn = GetScenario();

        var seeker = scn.GetDSCard("hanSeeker");
        var alien = scn.GetLSCard("alien");
        var alien2 = scn.GetLSCard("alien2");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoAliensAndIgnoreThem(scn);

        PlayDarkSideTurnThenSkipToLSTurn(scn, Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSActionAvailable("Stop ignoring"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        scn.DSUseCardAction(seeker, "Stop ignoring potential targets");
        assertTrue(scn.DSHasCardChoicesAvailable(alien, alien2));
        scn.DSChooseCard(alien);
        scn.DSChooseCard(alien);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, alien, seeker);
        assertAtLocation(farm, alien2);
    }

    @Test
    public void VelkenTezeriSeekerIsAskedAboutANewTargetOnly() {
        var scn = GetScenario();

        var seeker = scn.GetDSCard("hanSeeker");
        var alien = scn.GetLSCard("alien");
        var alien2 = scn.GetLSCard("alien2");
        var alien3 = scn.GetLSCard("alien3");
        var farm = scn.GetLSCard("farm");

        MoveSeekerOntoAliensAndIgnoreThem(scn);

        scn.MoveCardsToLSHand(alien3);
        PlayDarkSideTurnThenSkipToLSTurn(scn, Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(alien3, farm);
        assertTrue(scn.DSDecisionAvailable("ignore all potential targets?"));
        scn.DSChooseNo();
        scn.LSChooseCard(alien3);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, alien3, seeker);
        assertAtLocation(farm, alien, alien2);
    }

    @Test
    public void VelkenTezeriLostInBattleMakesIgnoringSeekerTakeATarget() {
        var scn = GetScenario();

        var velken = scn.GetDSCard("velken");
        var seeker = scn.GetDSCard("hanSeeker");
        var alien = scn.GetLSCard("alien");
        var alien2 = scn.GetLSCard("alien2");
        var trooper = scn.GetLSCard("trooper");
        var farm = scn.GetLSCard("farm");
        var walkway = scn.GetLSStartingLocation();

        MoveSeekerOntoAliensAndIgnoreThem(scn);

        scn.MoveCardsToLocation(walkway, trooper, scn.GetLSCard("luke"));
        PlayDarkSideTurnThenSkipToLSTurn(scn, Phase.BATTLE);
        scn.LSInitiateBattle(walkway);
        scn.SkipToDamageSegment(false);
        scn.DSPayBattleDamageFromCardInPlay(velken);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, velken);
        assertTrue(scn.DSHasCardChoicesAvailable(alien, alien2));
        scn.DSChooseCard(alien);
        scn.LSChooseCard(alien);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, alien, seeker);
        assertAtLocation(farm, alien2);
    }

    @Test
    public void VelkenTezeriDoesNotAffectOpponentsSeekers() {
        var scn = GetScenario();

        var velken = scn.GetDSCard("velken");
        var taggeSeeker = scn.GetLSCard("taggeSeeker");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, velken);
        scn.MoveCardsToLocation(marketplace, taggeSeeker);
        scn.MoveCardsToOpponentLocation(marketplace, taggeSeeker);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        assertEquals(0, scn.GetLSUsedPileCount());
        scn.LSMoveCard(taggeSeeker, farm);
        scn.PassAllResponses();
        scn.DSChooseCard(velken);
        scn.PassAllResponses();

        assertEquals(1, scn.GetLSUsedPileCount());
        assertInZone(Zone.LOST_PILE, velken, taggeSeeker);
    }

    @Test
    public void VelkenTezeriSeekerForgetsIgnoredTargetsOnceItMovesAway() {
        var scn = GetScenario();

        var seeker = scn.GetDSCard("hanSeeker");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSStartingLocation();

        MoveSeekerOntoAliensAndIgnoreThem(scn);

        PlayDarkSideTurnThenSkipToLSTurn(scn, Phase.MOVE);
        scn.LSPass();
        scn.DSMoveCard(seeker, marketplace);
        scn.PassAllResponses();
        assertAtLocation(marketplace, seeker);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(seeker, "Stop ignoring"));

        PlayDarkSideTurnThenSkipToLSTurn(scn, Phase.MOVE);
        scn.LSPass();
        scn.DSMoveCard(seeker, farm);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("ignore all potential targets?"));
    }
}
