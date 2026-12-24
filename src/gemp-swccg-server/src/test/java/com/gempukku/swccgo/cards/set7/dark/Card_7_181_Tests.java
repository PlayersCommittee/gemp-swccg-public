package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for Special Edition 7_181 IM4-099 (Eyeemmfour).
 */
public class Card_7_181_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wolfman", "1_30");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("im4", "7_181");
                    put("t1", "1_194");
                    put("t2", "1_194");
                    put("t3", "1_194");
                    put("t4", "1_194");
                    put("t5", "1_194");
                    put("vader", "1_168");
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
    public void EyeemmfourStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("im4").getBlueprint();

        assertEquals("IM4-099 (Eyeemmfour)", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(0, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.PATROL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DROID);
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.F, card.getRarity());
    }

    @Test
    public void EyeemmfourMayDeployTroopersAsReactToOpponentForceDrainAtSameSite() {
        var scn = GetScenario();
        var wolfman = scn.GetLSCard("wolfman");
        var im4 = scn.GetDSCard("im4");
        var t1 = scn.GetDSCard("t1");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, wolfman, im4);
        scn.MoveCardsToDSHand(t1);
        scn.DSActivateForceCheat(2);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSForceDrainAvailable(site));
        scn.LSForceDrainAt(site);

        scn.DSUseCardAction(im4, "Deploy up to four troopers");
        scn.PassAllResponses();

        assertTrue(scn.CardsAtLocation(site, wolfman, im4, t1));
    }

    @Test
    public void EyeemmfourMayNotDeployAsReactOutsideForceDrain() {
        var scn = GetScenario();
        var wolfman = scn.GetLSCard("wolfman");
        var im4 = scn.GetDSCard("im4");
        var t1 = scn.GetDSCard("t1");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, wolfman, im4);
        scn.MoveCardsToDSHand(t1);
        scn.DSActivateForceCheat(2);

        // Deploy phase is not a Force drain — react deploy must be unavailable.
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(im4, "Deploy up to four"));
    }


    /**
     * Light Side Force drains at Tatooine: Lars' Moisture Farm; IM4-099 is at the adjacent Marketplace.
     */
    private void DrainAdjacentToIm4(VirtualTableScenario scn, int force, PhysicalCardImpl... hand) {
        var farm = scn.GetLSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("wolfman"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("im4"));
        scn.MoveCardsToDSHand(hand);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DSUseForceCheat(scn.GetDSForcePileCount());
        scn.DSActivateForceCheat(force);
        scn.LSForceDrainAt(farm);
    }

    @Test
    public void EyeemmfourMayDeployFourTroopersInOneReactAndNoFifth() {
        var scn = GetScenario();
        var im4 = scn.GetDSCard("im4");
        var t1 = scn.GetDSCard("t1");
        var t2 = scn.GetDSCard("t2");
        var t3 = scn.GetDSCard("t3");
        var t4 = scn.GetDSCard("t4");
        var t5 = scn.GetDSCard("t5");
        var vader = scn.GetDSCard("vader");
        var farm = scn.GetLSCard("farm");

        DrainAdjacentToIm4(scn, 6, t1, t2, t3, t4, t5, vader);
        int lostPile = scn.GetDSLostPileCount();

        scn.DSUseCardAction(im4, "Deploy up to four troopers");
        assertTrue(scn.DSHasCardChoicesAvailable(t1, t2, t3, t4, t5));
        assertTrue(scn.DSHasCardChoiceNotAvailable(vader));
        scn.DSChooseCard(t1);
        scn.PassAllResponses();
        assertAtLocation(farm, t1);

        assertTrue(scn.DSHasCardChoicesAvailable(t2, t3, t4, t5));
        assertTrue(scn.DSHasCardChoiceNotAvailable(vader));
        scn.DSChooseCard(t2);
        scn.PassAllResponses();
        scn.DSChooseCard(t3);
        scn.PassAllResponses();
        scn.DSChooseCard(t4);
        scn.PassAllResponses();

        assertAtLocation(farm, t1, t2, t3, t4);
        assertInHand(t5, vader);
        assertEquals(2, scn.GetDSForcePileCount());
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lostPile, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void EyeemmfourMayStopAfterFewerThanFourTroopers() {
        var scn = GetScenario();
        var im4 = scn.GetDSCard("im4");
        var t1 = scn.GetDSCard("t1");
        var t2 = scn.GetDSCard("t2");
        var t3 = scn.GetDSCard("t3");
        var farm = scn.GetLSCard("farm");

        DrainAdjacentToIm4(scn, 6, t1, t2, t3);
        scn.DSUseCardAction(im4, "Deploy up to four troopers");
        scn.DSChooseCard(t1);
        scn.PassAllResponses();
        scn.DSChooseCard(t2);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(t3));
        scn.DSPass();
        scn.PassAllResponses();

        assertAtLocation(farm, t1, t2);
        assertInHand(t3);
        assertEquals(4, scn.GetDSForcePileCount());
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void EyeemmfourOffersOnlyTroopersThatCanBePaidFor() {
        var scn = GetScenario();
        var im4 = scn.GetDSCard("im4");
        var t1 = scn.GetDSCard("t1");
        var t2 = scn.GetDSCard("t2");
        var t3 = scn.GetDSCard("t3");
        var farm = scn.GetLSCard("farm");

        DrainAdjacentToIm4(scn, 2, t1, t2, t3);
        scn.DSUseCardAction(im4, "Deploy up to four troopers");
        scn.DSChooseCard(t1);
        scn.PassAllResponses();
        scn.DSChooseCard(t2);
        scn.PassAllResponses();

        assertAtLocation(farm, t1, t2);
        assertInHand(t3);
        assertEquals(0, scn.GetDSForcePileCount());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void EyeemmfourReactMayBeDeclined() {
        var scn = GetScenario();
        var im4 = scn.GetDSCard("im4");
        var t1 = scn.GetDSCard("t1");

        DrainAdjacentToIm4(scn, 6, t1);
        assertTrue(scn.DSCardActionAvailable(im4, "Deploy up to four troopers"));
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertInHand(t1);
    }

    @Test
    public void EyeemmfourDoesNotReactToForceDrainAtDistantSite() {
        var scn = GetScenario();
        var im4 = scn.GetDSCard("im4");
        var walkway = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("wolfman"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), im4);
        scn.MoveCardsToDSHand(scn.GetDSCard("t1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(walkway);
        assertFalse(scn.DSCardActionAvailable(im4, "Deploy up to four troopers"));
    }

    @Test
    public void EyeemmfourDoesNotReactToBattle() {
        var scn = GetScenario();
        var im4 = scn.GetDSCard("im4");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), im4, scn.GetDSCard("t2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("t1"));
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.DSActionAvailable("Deploy up to four troopers"));
    }

    @Test
    public void EyeemmfourRebelsAreNotDeployPlusTwoWithOnlyOpponentsTrooper() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("im4"), rebel);
        assertEquals(3, scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), null, scn.GetLSCard("luke"), site, false, null, false, 0, null, false), scn.epsilon);
    }

    /**
     * Dark Side battles Luke at Marketplace while a character who may 'react' to an adjacent site waits next door.
     */
    private void BattleNextToReactor(VirtualTableScenario scn, PhysicalCardImpl... extra) {
        var marketplace = scn.GetDSStartingLocation();
        var farm = scn.GetLSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(marketplace, extra);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("wolfman"));
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(marketplace, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
    }

    @Test
    public void EyeemmfourPresentWithYourTrooperStopsOpponentReactingToSameSite() {
        var scn = GetScenario();
        BattleNextToReactor(scn, scn.GetDSCard("im4"), scn.GetDSCard("t1"));
        assertFalse(scn.LSActionAvailable("react"));
    }

    @Test
    public void EyeemmfourWithoutTrooperLetsOpponentReactToSameSite() {
        var scn = GetScenario();
        BattleNextToReactor(scn, scn.GetDSCard("im4"));
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("wolfman"), "react"));
    }

    /**
     * Dark Side battles Luke next door to IM4-099's site, where a character who may 'react' to an adjacent site waits.
     */
    private void BattleNextToIm4(VirtualTableScenario scn, PhysicalCardImpl... withIm4) {
        var marketplace = scn.GetDSStartingLocation();
        var farm = scn.GetLSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("wolfman"), scn.GetDSCard("im4"));
        scn.MoveCardsToLocation(marketplace, withIm4);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(farm, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
    }

    @Test
    public void EyeemmfourPresentWithYourTrooperStopsOpponentReactingFromSameSite() {
        var scn = GetScenario();
        BattleNextToIm4(scn, scn.GetDSCard("t1"));
        assertFalse(scn.LSActionAvailable("react"));
    }

    @Test
    public void EyeemmfourWithoutTrooperLetsOpponentReactFromSameSite() {
        var scn = GetScenario();
        BattleNextToIm4(scn);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("wolfman"), "react"));
    }

    @Test
    public void EyeemmfourRebelsDeployPlusTwoToSameSiteWhenPresentWithTrooper() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var im4 = scn.GetDSCard("im4");
        var storm = scn.GetDSFiller(1);
        var site = scn.GetLSStartingLocation();
        var other = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, im4, storm);
        scn.MoveCardsToLSHand(rebel);

        float base = rebel.getBlueprint().getDeployCost();
        float atSite = scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), null, rebel, site, false, null, false, 0, null, false);
        float atOther = scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), null, rebel, other, false, null, false, 0, null, false);

        assertEquals(base + 2, atSite, scn.epsilon);
        assertEquals(base, atOther, scn.epsilon);
    }

    @Test
    public void EyeemmfourPassivesRequirePresentWithYourTrooper() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var im4 = scn.GetDSCard("im4");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        // IM4 alone — Rebel deploy +2 off
        scn.MoveCardsToLocation(site, im4);
        scn.MoveCardsToLSHand(rebel);

        float base = rebel.getBlueprint().getDeployCost();
        float atSite = scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), null, rebel, site, false, null, false, 0, null, false);
        assertEquals(base, atSite, scn.epsilon);
    }
}
