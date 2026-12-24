package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.MayBeBattledModifier;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_117_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("han", "1_011");
                    put("c3po", "1_5");
                    put("blaster", "1_154");
                    put("ooc", "2_054");
                    put("artoo_threepio", "10_002");
                    put("caldera", "11_001");
                    put("gimer", "4_043");
                    put("luke", "1_019");
                    put("order", "4_030");
                    put("kfc", "1_015");
                    put("solo", "8_015");
                    put("scout", "8_010");
                }},
                new HashMap<>() {{
                    put("besieged", "2_117");
                    put("vcsd", "2_155");
                    put("launchbay", "4_165");
                    put("tractor", "2_115");
                    put("cecius", "5_100");
                    put("tie", "1_304");
                    put("speeder", "1_310");
                    put("gragra", "11_058");
                    put("kkk", "1_183");
                    put("djas", "1_171");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void captureStarship(VirtualTableScenario scn, PhysicalCardImpl starship, PhysicalCardImpl destination) {
        scn.gameState().captureStarship(scn.game(), starship, destination);
    }

    private boolean inLostPile(PhysicalCardImpl card) {
        return "Lost Pile".equals(card.getZone().getHumanReadable());
    }

    private void passIfOptional(VirtualTableScenario scn) {
        if (scn.GetCurrentDecision() != null) {
            scn.PassAllResponses();
        }
    }

    /**
     * Deploys Star Destroyer: Launch Bay on VCSD (with a Tractor Beam so capture is legal)
     * and captures Falcon with occupant aboard.
     */
    private PhysicalCardImpl setupLaunchBayCapture(VirtualTableScenario scn, PhysicalCardImpl falcon, PhysicalCardImpl occupant,
                                                   PhysicalCardImpl vcsd, PhysicalCardImpl launchBay, PhysicalCardImpl tractor) {
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, vcsd, falcon);
        scn.BoardAsPassenger(falcon, occupant);
        scn.AttachCardsTo(vcsd, tractor);
        scn.MoveCardsToDSHand(launchBay);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(6);
        assertTrue(scn.DSDeployAvailable(launchBay));
        scn.DSDeployCard(launchBay);
        scn.PassAllResponses();
        assertTrue(occupant.getAttachedTo() == falcon);
        captureStarship(scn, falcon, launchBay);
        if (occupant.getAttachedTo() != falcon) {
            scn.BoardAsPassenger(falcon, occupant);
        }
        passIfOptional(scn);
        assertTrue(falcon.isCapturedStarship());
        assertEquals(launchBay, falcon.getAttachedTo());
        assertTrue(occupant.getAttachedTo() == falcon);
        return launchBay;
    }

    private void initiateBesiegedBattle(VirtualTableScenario scn, PhysicalCardImpl besieged, PhysicalCardImpl... dsCharacters) {
        assertTrue(scn.DSCardActionAvailable(besieged, "Initiate Besieged battle"));
        scn.DSUseCardAction(besieged, "Initiate Besieged battle");
        scn.DSChooseCards(dsCharacters);
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();
    }

    @Test
    public void BesiegedStatsAndKeywordsAreCorrect() {
        /**
         * Title: Besieged
         * Uniqueness: Unrestricted
         * Side: Dark
         * Type: Effect
         * Destiny: 5
         * Game Text: Deploy on a captured starship. Your characters present with captured starship may battle
         *         opponent's characters aboard it (as if present together at a site). Effect canceled if starship
         *         escapes or is stolen.
         * Set: A New Hope
         * Rarity: R2
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("besieged").getBlueprint();

        assertEquals(Title.Besieged, card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertTrue(card.isCardType(CardType.EFFECT));
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void BesiegedDeploysOnCapturedStarshipNotUncaptured() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");

        scn.StartGame();
        scn.MoveCardsToHand(besieged);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vcsd, falcon);
        scn.BoardAsPassenger(falcon, han);
        scn.AttachCardsTo(vcsd, tractor);
        scn.MoveCardsToDSHand(launchBay);

        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSActivateForceCheat(6);
        assertFalse(scn.DSDeployAvailable(besieged));

        scn.DSDeployCard(launchBay);
        passIfOptional(scn);
        captureStarship(scn, falcon, launchBay);
        if (han.getAttachedTo() != falcon) {
            scn.BoardAsPassenger(falcon, han);
        }
        passIfOptional(scn);
        assertTrue(falcon.isCapturedStarship());

        // Capture is a cheat; refresh the Deploy action list on the next DS Deploy phase.
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(besieged));
        scn.DSDeployCard(besieged);
        if (scn.DSGetDecision() != null && scn.DSHasCardChoiceAvailable(falcon)) {
            scn.DSChooseCard(falcon);
        }
        passIfOptional(scn);
        assertTrue(scn.IsAttachedTo(falcon, besieged));
    }

    @Test
    public void BesiegedCannotBattleCapturedStarshipWithOnlyADroidAboard() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var c3po = scn.GetLSCard("c3po");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, c3po, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, trooper);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardActionAvailable(besieged, "Initiate Besieged battle"));
    }

    @Test
    public void BesiegedAllowsPresentCharactersToInitiateBattleAtSiteCost() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, trooper);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        int forceBefore = scn.GetDSForcePileCount();
        initiateBesiegedBattle(scn, besieged, trooper);

        assertTrue(scn.gameState().isDuringBesiegedBattle());
        assertEquals(launchBay, scn.GetBattleLocation());
        assertTrue(scn.IsParticipatingInBattle(trooper, han));
        assertEquals(forceBefore - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void BesiegedAllowsChoosingParticipatingCharactersExcludesStarshipsVehicles() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSFiller(2);
        var tie = scn.GetDSCard("tie");
        var speeder = scn.GetDSCard("speeder");

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, trooper1, trooper2, tie, speeder);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        initiateBesiegedBattle(scn, besieged, trooper1);

        assertTrue(scn.IsParticipatingInBattle(trooper1, han));
        assertFalse(scn.IsParticipatingInBattle(trooper2));
        assertFalse(scn.IsParticipatingInBattle(tie));
        assertFalse(scn.IsParticipatingInBattle(speeder));
        assertFalse(scn.IsParticipatingInBattle(vcsd));
        assertFalse(scn.IsParticipatingInBattle(falcon));
    }

    @Test
    public void BesiegedMakesCharactersAboardCapturedShipActiveDuringBattle() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var blaster = scn.GetLSCard("blaster");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.AttachCardsTo(han, blaster);
        scn.MoveCardsToLocation(launchBay, trooper);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.IsCardActive(han));
        initiateBesiegedBattle(scn, besieged, trooper);

        assertTrue(scn.IsCardActive(han));
        assertTrue(scn.gameState().isDuringBesiegedBattle());
    }

    @Test
    public void BesiegedPreventsTrappedCharactersFromNormalBattles() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSFiller(1);
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, trooper, rebel);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(launchBay));
        scn.DSInitiateBattle(launchBay);
        assertTrue(scn.IsParticipatingInBattle(trooper, rebel));
        assertFalse(scn.IsParticipatingInBattle(han));
        assertFalse(scn.gameState().isDuringBesiegedBattle());
    }

    @Test
    public void BesiegedPreventsBattlingBothTrappedAndSiteGroupsSameTurn() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSFiller(1);
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, trooper, rebel);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        initiateBesiegedBattle(scn, besieged, trooper);
        assertTrue(scn.gameState().isDuringBesiegedBattle());
        assertTrue(scn.game().getModifiersQuerying().isBattleOccurredAtLocationThisTurn(launchBay));
    }

    @Test
    public void BesiegedCausesStealWhenAllTrappedCharactersEliminated() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSFiller(2);
        var trooper3 = scn.GetDSFiller(3);
        var trooper4 = scn.GetDSFiller(4);
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        // Four troopers beat Han on power without destiny draws.
        scn.MoveCardsToLocation(launchBay, trooper1, trooper2, trooper3, trooper4);
        scn.AttachCardsTo(falcon, besieged);

        // Empty the ship through a real Besieged battle forfeit so table-changed fires
        // and StealCapturedStarshipWithNoCharactersRule can run.
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(1);
        scn.PrepareLSDestiny(1);
        initiateBesiegedBattle(scn, besieged, trooper1, trooper2, trooper3, trooper4);
        assertTrue(scn.IsParticipatingInBattle(trooper1, han));

        scn.SkipToDamageSegment(false);
        assertEquals(1, scn.GetUnpaidLSBattleDamage());
        scn.LSPayBattleDamageFromCardInPlay(han);
        scn.PassAllResponses();

        assertTrue(inLostPile(han));
        assertFalse(falcon.isCapturedStarship());
        assertEquals(scn.DS, falcon.getOwner());
        assertTrue(inLostPile(besieged));
        assertEquals(scn.DS, besieged.getZoneOwner());
    }

    @Test
    public void BesiegedRemainsAfterReleasePlusLaunch() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var ooc = scn.GetLSCard("ooc");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, trooper);
        scn.AttachCardsTo(falcon, besieged);
        scn.MoveCardsToHand(ooc);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(ooc, "Release"));
        scn.LSPlayCard(ooc, "Release");
        scn.LSChooseCard(falcon);
        passIfOptional(scn);
        if (scn.LSGetDecision() != null && scn.LSChoiceAvailable("Launch")) {
            scn.LSChoose("Launch");
        }
        if (scn.LSGetDecision() != null && scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation())) {
            scn.LSChooseCard(scn.GetDSStartingLocation());
        }
        passIfOptional(scn);

        assertFalse(falcon.isCapturedStarship());
        assertTrue(scn.IsAttachedTo(falcon, besieged));
        assertEquals(Zone.ATTACHED, besieged.getZone());
    }

    @Test
    public void BesiegedGoesToLostPileAfterReleasePlusEscape() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var ooc = scn.GetLSCard("ooc");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, trooper);
        scn.AttachCardsTo(falcon, besieged);
        scn.MoveCardsToHand(ooc);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(ooc, "Release");
        scn.LSChooseCard(falcon);
        passIfOptional(scn);
        if (scn.LSGetDecision() != null && scn.LSChoiceAvailable("Escape")) {
            scn.LSChoose("Escape");
        }
        passIfOptional(scn);

        assertTrue(inLostPile(besieged));
        assertEquals(scn.DS, besieged.getZoneOwner());
    }

    @Test
    public void BesiegedCanBeTakenIntoHandByLieutenantCecius() {
        var scn = GetScenario();

        var cecius = scn.GetDSCard("cecius");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, vcsd, cecius);
        // Activate first so Besieged is not eaten off the top of Reserve.
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfReserveDeck(scn.DS, besieged);
        assertTrue(scn.DSCardActionAvailable(cecius, "Take card into hand from Reserve Deck"));
        scn.DSUseCardAction(cecius, "Take card into hand from Reserve Deck");
        scn.PassForceUseResponses();
        if (scn.DSGetDecision() != null && scn.DSHasCardChoiceAvailable(besieged)) {
            scn.DSChooseCards(besieged);
        }
        passIfOptional(scn);

        assertTrue(scn.GetDSHand().contains(besieged));
    }

    @Test
    public void BesiegedGivesLieutenantCeciusPowerPlus3InBattle() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSFiller(1);
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var cecius = scn.GetDSCard("cecius");

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, cecius, rebel);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        assertEquals(1, scn.GetPower(cecius));
        assertTrue(scn.DSCanInitiateBattle(launchBay));
        scn.DSInitiateBattle(launchBay);
        assertTrue(scn.IsParticipatingInBattle(cecius, rebel));
        assertFalse(scn.gameState().isDuringBesiegedBattle());
        assertEquals(1, scn.GetPower(cecius));

        scn.SkipToDSTurn(Phase.BATTLE);
        assertEquals(1, scn.GetPower(cecius));
        initiateBesiegedBattle(scn, besieged, cecius);
        assertTrue(scn.IsParticipatingInBattle(cecius, han));
        assertTrue(scn.gameState().isDuringBesiegedBattle());
        assertEquals(4, scn.GetPower(cecius));
    }

    @Test
    public void BesiegedCanBattleArtooAndThreepioAboardBecauseMayBeBattled() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var artooThreepio = scn.GetLSCard("artoo_threepio");
        var han = scn.GetLSCard("han");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        // Presence from Han enables initiation; A&T participates once Besieged makes trapped cards active.
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.BoardAsPassenger(falcon, artooThreepio);
        scn.MoveCardsToLocation(launchBay, trooper);
        scn.AttachCardsTo(falcon, besieged);
        // Active-source ad-hoc may-be-battled also proves the initiation filter accepts that path alone.
        scn.ApplyAdHocModifier(new MayBeBattledModifier(trooper, artooThreepio));

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardActionAvailable(besieged, "Initiate Besieged battle"));
        initiateBesiegedBattle(scn, besieged, trooper);
        assertTrue(scn.gameState().isDuringBesiegedBattle());
        assertTrue(scn.IsParticipatingInBattle(trooper, han, artooThreepio));
    }

    @Test
    public void BesiegedCannotInitiateWhenCalderaAtSiteBlocksSiteBattle() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var caldera = scn.GetLSCard("caldera");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        // Ability total >= 8 at the site so Caldera blocks initiation.
        var t1 = scn.GetDSFiller(1);
        var t2 = scn.GetDSFiller(2);
        var t3 = scn.GetDSFiller(3);
        var t4 = scn.GetDSFiller(4);
        var t5 = scn.GetDSFiller(5);
        var t6 = scn.GetDSFiller(6);
        var t7 = scn.GetDSFiller(7);
        var t8 = scn.GetDSFiller(8);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, caldera, t1, t2, t3, t4, t5, t6, t7, t8);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCanInitiateBattle(launchBay));
        assertFalse(scn.DSCardActionAvailable(besieged, "Initiate Besieged battle"));
    }

    @Test
    public void BesiegedCannotInitiateWhenGimerStickBlocksSiteBattle() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var gimer = scn.GetLSCard("gimer");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1); // ability 1, not > 3

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, luke, trooper);
        scn.AttachCardsTo(luke, gimer);
        gimer.setPlayCardOptionId(PlayCardOptionId.PLAY_CARD_OPTION_2);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCanInitiateBattle(launchBay));
        assertFalse(scn.DSCardActionAvailable(besieged, "Initiate Besieged battle"));
    }

    @Test
    public void BesiegedUsesSiteForceIconsForDjasPower() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var djas = scn.GetDSCard("djas");

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, djas);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        // Printed power 1; Launch Bay Dark Force icon already counts as present (+1 => 2).
        assertEquals(1f, djas.getBlueprint().getPower(), 0.001f);
        assertEquals(2, scn.GetPower(djas));
        initiateBesiegedBattle(scn, besieged, djas);
        assertTrue(scn.gameState().isDuringBesiegedBattle());
        // Besieged still uses the site Force icons for Djas power.
        assertEquals(2, scn.GetPower(djas));
    }

    @Test
    public void BesiegedAllowsGeneralSoloToCancelDestinyWithScoutAtExteriorSite() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var solo = scn.GetLSCard("solo");
        var scout = scn.GetLSCard("scout");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper1 = scn.GetDSFiller(1);
        var trooper2 = scn.GetDSFiller(2);
        var trooper3 = scn.GetDSFiller(3);
        var trooper4 = scn.GetDSFiller(4);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, solo, vcsd, launchBay, tractor);
        scn.BoardAsPassenger(falcon, scout);
        scn.MoveCardsToLocation(launchBay, trooper1, trooper2, trooper3, trooper4);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        initiateBesiegedBattle(scn, besieged, trooper1, trooper2, trooper3, trooper4);
        assertTrue(scn.IsParticipatingInBattle(solo, scout));

        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        assertTrue(scn.DSDecisionAvailable("battle destiny?"));
        scn.DSChooseYes();
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(solo)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(solo);
        scn.PassAllResponses();
        //test1: the destiny of 5 was canceled, so only the troopers' own power counts
        assertEquals(4, scn.GetDSTotalPower());
    }

    @Test
    public void BesiegedTreatsKalFalnlAndKitikAsSameSiteSoKitikIsLost() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var kfc = scn.GetLSCard("kfc");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var kkk = scn.GetDSCard("kkk");

        scn.StartGame();
        // Cheat boarding past starfighter restriction so Besieged can treat them as same site.
        setupLaunchBayCapture(scn, falcon, kfc, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, kkk);
        scn.AttachCardsTo(falcon, besieged);

        scn.SkipToPhase(Phase.BATTLE);
        initiateBesiegedBattle(scn, besieged, kkk);
        assertTrue(scn.gameState().isDuringBesiegedBattle());
        passIfOptional(scn);
        assertTrue(inLostPile(kkk));
        assertFalse(scn.IsParticipatingInBattle(kkk));
    }

    @Test
    public void BesiegedSatisfiesOrderToEngageAtTheSite() {
        var scn = GetScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSFiller(1);
        var order = scn.GetLSCard("order");
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var tractor = scn.GetDSCard("tractor");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, tractor);
        scn.MoveCardsToLocation(launchBay, trooper);
        scn.MoveCardsToLocation(launchBay, rebel);
        scn.AttachCardsTo(falcon, besieged);
        // LS-owned Order To Engage sits on DS side of table.
        scn.MoveCardsToDSSideOfTable(order);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(order.getZone().isInPlay());
        initiateBesiegedBattle(scn, besieged, trooper);
        assertTrue(scn.game().getModifiersQuerying().isBattleOccurredAtLocationThisTurn(launchBay));
        // Without a recorded battle, Order To Engage would force a 3-Force loss at end of battle phase.
        assertFalse(Filters.battleNotOccurredAtLocation.accepts(scn.game(), launchBay));
    }

    protected VirtualTableScenario GetDeathStarScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143");
                    put("han", "1_011");
                    put("rebel", "1_028");
                    put("cancel", "2_044");
                    put("comlink", "7_054");
                    put("gun", "1_152");
                    put("solo", "8_015");
                    put("scout", "8_010");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("besieged", "2_117");
                    put("vcsd", "2_155");
                    put("isd", "1_302");
                    put("launchbay", "4_165");
                    put("tractor", "2_115");
                    put("dstractor", "2_111");
                    put("db327", "1_285");
                    put("corridor", "1_286");
                    put("tie", "1_304");
                    put("crawler", "1_309");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("trooper3", "1_194");
                    put("pilot", "1_165");
                    put("droid", "1_186");
                    put("spy", "1_177");
                    put("rifle", "1_317");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /**
     * Falcon with Han aboard is held under the Star Destroyer card itself (no Launch Bay on table), Besieged on it.
     */
    private void setupCapturedUnderStarDestroyer(VirtualTableScenario scn) {
        var falcon = scn.GetLSCard("falcon");
        var vcsd = scn.GetDSCard("vcsd");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vcsd, falcon);
        scn.BoardAsPassenger(falcon, scn.GetLSCard("han"));
        scn.AttachCardsTo(vcsd, scn.GetDSCard("tractor"));
        captureStarship(scn, falcon, vcsd);
        scn.AttachCardsTo(falcon, scn.GetDSCard("besieged"));
    }

    /**
     * Falcon with Han aboard is held at Docking Bay 327 by the Death Star Tractor Beam, Besieged on it.
     */
    private void setupCapturedAtDockingBay327(VirtualTableScenario scn) {
        var falcon = scn.GetLSCard("falcon");
        var db327 = scn.GetDSCard("db327");
        scn.MoveLocationToTable(db327);
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.AttachCardsTo(db327, scn.GetDSCard("dstractor"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), falcon);
        scn.BoardAsPassenger(falcon, scn.GetLSCard("han"));
        captureStarship(scn, falcon, db327);
        scn.AttachCardsTo(falcon, scn.GetDSCard("besieged"));
    }

    @Test
    public void BesiegedOnlyCharactersAboardTheCapturingStarDestroyerMayBattle() {
        var scn = GetDeathStarScenario();

        var vcsd = scn.GetDSCard("vcsd");
        var isd = scn.GetDSCard("isd");
        var besieged = scn.GetDSCard("besieged");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var pilot = scn.GetDSCard("pilot");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        setupCapturedUnderStarDestroyer(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), isd, tie);
        scn.BoardAsPassenger(vcsd, trooper, trooper2);
        scn.BoardAsPassenger(isd, trooper3);
        scn.BoardAsPilot(tie, pilot);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(besieged, "Initiate Besieged battle");

        //test1: characters aboard the ship holding the Falcon may be chosen
        assertTrue(scn.DSHasCardChoicesAvailable(trooper, trooper2)); //test1
        //test2: characters aboard other starships at the same system may not
        assertTrue(scn.DSHasCardChoicesNotAvailable(trooper3, pilot)); //test2
    }

    @Test
    public void BesiegedAtLaunchBayExcludesCharactersElsewhereOnTheStarDestroyer() {
        var scn = GetDeathStarScenario();

        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var vcsd = scn.GetDSCard("vcsd");
        var launchBay = scn.GetDSCard("launchbay");
        var besieged = scn.GetDSCard("besieged");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var crawler = scn.GetDSCard("crawler");

        scn.StartGame();
        setupLaunchBayCapture(scn, falcon, han, vcsd, launchBay, scn.GetDSCard("tractor"));
        scn.AttachCardsTo(falcon, besieged);
        scn.MoveCardsToLocation(launchBay, trooper, crawler);
        scn.BoardAsPassenger(vcsd, trooper2);
        scn.BoardAsPassenger(crawler, trooper3);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(besieged, "Initiate Besieged battle");

        assertTrue(scn.DSHasCardChoiceAvailable(trooper));
        //test1: aboard the Star Destroyer card is not present with the Falcon in the bay
        assertTrue(scn.DSHasCardChoiceNotAvailable(trooper2)); //test1
        //test2: inside an enclosed vehicle in the bay is not present
        assertTrue(scn.DSHasCardChoiceNotAvailable(trooper3)); //test2
    }

    @Test
    public void BesiegedCannotInitiateWithoutPresence() {
        var scn = GetDeathStarScenario();
        var besieged = scn.GetDSCard("besieged");
        var droid = scn.GetDSCard("droid");

        scn.StartGame();
        setupCapturedAtDockingBay327(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("db327"), droid);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardActionAvailable(besieged));
    }

    @Test
    public void BesiegedCannotInitiateWithoutForceToPay() {
        var scn = GetDeathStarScenario();
        var besieged = scn.GetDSCard("besieged");

        scn.StartGame();
        setupCapturedAtDockingBay327(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("db327"), scn.GetDSCard("trooper"));

        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseForceCheat(scn.GetDSForcePileCount());
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardActionAvailable(besieged));
    }

    @Test
    public void BesiegedCannotBeUsedDuringOpponentsBattlePhase() {
        var scn = GetDeathStarScenario();
        var besieged = scn.GetDSCard("besieged");

        scn.StartGame();
        setupCapturedAtDockingBay327(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("db327"), scn.GetDSCard("trooper"));

        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.AwaitingLSBattlePhaseActions());
        assertFalse(scn.LSCardActionAvailable(besieged));
        assertFalse(scn.LSCanInitiateBattle());
        scn.LSPass();
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCardActionAvailable(besieged));
    }

    @Test
    public void BesiegedBattleBlocksNormalBattleAtSameSiteThatTurn() {
        var scn = GetDeathStarScenario();
        var besieged = scn.GetDSCard("besieged");
        var db327 = scn.GetDSCard("db327");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var rebel = scn.GetLSCard("rebel");
        var han = scn.GetLSCard("han");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        setupCapturedAtDockingBay327(scn);
        scn.MoveCardsToLocation(db327, trooper, trooper2, trooper3, rebel);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(db327));
        initiateBesiegedBattle(scn, besieged, trooper, trooper2);
        //test1: the free Rebel in the docking bay does not join the trapped group
        assertTrue(scn.IsParticipatingInBattle(trooper, trooper2, han)); //test1
        assertFalse(scn.IsParticipatingInBattle(rebel)); //test1
        assertFalse(scn.IsParticipatingInBattle(trooper3));

        // Han 3 power against two Stormtroopers' 2: Dark loses by 1.
        assertEquals(2, scn.GetDSTotalPower());
        assertEquals(3, scn.GetLSTotalPower());
        scn.SkipToDamageSegment(false);
        assertEquals(1, scn.GetUnpaidDSBattleDamage());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
        scn.PassAllResponses();

        //test2: everyone is back where they were
        assertFalse(scn.gameState().isDuringBattle()); //test2
        assertTrue(scn.IsAttachedTo(falcon, han)); //test2
        assertFalse(scn.IsCardActive(han)); //test2
        assertTrue(scn.IsAttachedTo(falcon, besieged)); //test2
        assertTrue(scn.IsCardActive(trooper3)); //test2
        assertTrue(scn.IsCardActive(rebel)); //test2
        //test3: neither group may be battled again this turn
        if (scn.AwaitingLSBattlePhaseActions()) scn.LSPass();
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(scn.DSCanInitiateBattle(db327)); //test3
        assertFalse(scn.DSCardActionAvailable(besieged)); //test3
        //test4: both choices are open again next turn
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(db327)); //test4
        assertTrue(scn.DSCardActionAvailable(besieged)); //test4
    }

    @Test
    public void BesiegedCharactersAboardStarDestroyerFightAsIfPresentTogether() {
        var scn = GetDeathStarScenario();
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var falcon = scn.GetLSCard("falcon");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var trooper3 = scn.GetDSCard("trooper3");
        var pilot = scn.GetDSCard("pilot");
        var rifle = scn.GetDSCard("rifle");
        var han = scn.GetLSCard("han");
        var gun = scn.GetLSCard("gun");

        scn.StartGame();
        setupCapturedUnderStarDestroyer(scn);
        scn.BoardAsPassenger(vcsd, trooper, trooper2, trooper3, pilot);
        scn.AttachCardsTo(trooper, rifle);
        scn.AttachCardsTo(han, gun);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(6);
        scn.LSActivateForceCheat(6);
        initiateBesiegedBattle(scn, besieged, trooper, trooper2, trooper3, pilot);

        //test1: only the chosen characters' own power counts, not the Star Destroyer's or the Falcon's
        assertEquals(5, scn.GetDSTotalPower()); //test1
        assertEquals(3, scn.GetLSTotalPower()); //test1

        //test2: each side may shoot the other
        assertTrue(scn.DSCardActionAvailable(rifle, "Fire")); //test2
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(gun, "Fire")); //test2
        scn.LSUseCardAction(gun, "Fire");
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, trooper2, trooper3, pilot)); //test2
        assertTrue(scn.LSHasCardChoiceNotAvailable(vcsd));
        scn.LSChooseCard(trooper);
        scn.PrepareLSDestiny(7);
        scn.PassAllResponses();
        assertTrue(trooper.isHit()); //test2

        //test3: Dark has ability 6 and draws battle destiny; Han alone may not
        scn.PrepareDSDestiny(4);
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        assertTrue(scn.DSDecisionAvailable("battle destiny?")); //test3
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        assertFalse(scn.LSDecisionAvailable("battle destiny?")); //test3
        scn.PassAllResponses();

        //test4: 5 power + 4 destiny against 3 leaves Light with 4 attrition and 6 battle damage; Han covers them
        assertEquals(4, scn.GetUnpaidLSAttrition()); //test4
        assertEquals(6, scn.GetUnpaidLSBattleDamage()); //test4
        //test5: the hit Stormtrooper is forfeited first, then Light forfeits Han from aboard the Falcon
        scn.DSChooseCard(trooper); //test5
        scn.PassAllResponses();
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(han)); //test5
    }

    @Test
    public void BesiegedUnderAStarDestroyerDoesNotUseUpTheBattleAtTheSystem() {
        var scn = GetDeathStarScenario();
        var besieged = scn.GetDSCard("besieged");
        var vcsd = scn.GetDSCard("vcsd");
        var isd = scn.GetDSCard("isd");
        var trooper = scn.GetDSCard("trooper");
        var pilot = scn.GetDSCard("pilot");
        var xwing = scn.GetLSCard("xwing");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        setupCapturedUnderStarDestroyer(scn);
        scn.MoveCardsToLocation(system, isd, xwing);
        scn.BoardAsPassenger(vcsd, trooper);
        scn.BoardAsPilot(vcsd, pilot);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(system));
        initiateBesiegedBattle(scn, besieged, trooper, pilot);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.PassAllResponses();
        if (scn.AwaitingLSBattlePhaseActions()) scn.LSPass();
        assertTrue(scn.AwaitingDSBattlePhaseActions());

        //test1: only one Besieged battle per turn, but the system may still be battled at
        assertFalse(scn.DSCardActionAvailable(besieged)); //test1
        assertTrue(scn.DSCanInitiateBattle(system)); //test1
        //test2: those who fought aboard are not in the battle at the system
        scn.DSActivateForceCheat(3);
        scn.DSInitiateBattle(system);
        assertTrue(scn.IsParticipatingInBattle(isd, xwing)); //test2
        assertFalse(scn.IsParticipatingInBattle(pilot)); //test2
        assertFalse(scn.IsParticipatingInBattle(trooper)); //test2
    }
}
