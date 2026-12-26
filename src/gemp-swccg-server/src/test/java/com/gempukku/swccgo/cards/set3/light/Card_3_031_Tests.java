package com.gempukku.swccgo.cards.set3.light;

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
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sensor", "3_31"); // R2 Sensor Array
                    put("sensor2", "3_31"); // second copy for stacking
                    put("r2", "2_014"); // R2-D2 (Artoo-Detoo) R-unit
                    put("r2x2", "1_024"); // R2-X2 R-unit
                    put("c3po", "1_005"); // C-3PO protocol (non-R-unit)
                    put("cantina", "1_128"); // Tatooine: Cantina (adjacent to Marketplace)
                    put("scanner", "7_053"); // Portable Scanner (+2 search party where present)
                }},
                new HashMap<>() {{
                    put("womprat", "7_215"); // Womp Rat
                    put("r1", "1_192"); // R1-G4 Dark R-unit
                    put("trooper", "1_194"); // DS character for battle presence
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

    /**
     * Passes every response from here to the weapons segment and tells whether the player was offered to 'react' away.
     */
    private boolean reactAwayOffered(VirtualTableScenario scn, String player) {
        boolean offered = false;
        for (int i = 0; i < 10 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            String decider = scn.GetDecidingPlayer();
            offered |= decider.equals(player) && scn.GetAvailableActions(player).contains("Move character away as a 'react'");
            scn.PlayerPass(decider);
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return offered;
    }

    private void emptyLsForcePile(VirtualTableScenario scn) {
        for (var card : List.copyOf(scn.GetLSForcePile())) {
            if (scn.GetLSForcePileCount() <= 0) {
                break;
            }
            scn.MoveCardsToTopOfOwnReserveDeck((com.gempukku.swccgo.game.PhysicalCardImpl) card);
        }
    }

    @Test
    public void R2SensorArrayStatsAndKeywordsAreCorrect() {
        /**
         * Title: R2 Sensor Array
         * Uniqueness: Unrestricted
         * Side: Light
         * Type: Device
         * Destiny: 6
         * Icons: Device, Hoth
         * Game Text: Deploy on any R-unit droid. Your character present may move as a 'react' from a creature attack.
         *      Also, adds 3 to search party destiny draws at same and adjacent sites.
         * Lore: Popular R2 astromech accessory manufactured by Industrial Automaton. Can monitor radiation levels and detect nearby lifeforms.
         * Set: Hoth
         * Rarity: C2
         * GEMP id: 3_31 (CardImages confirmed)
         */

        var scn = GetScenario();
        var card = scn.GetLSCard("sensor").getBlueprint();

        assertEquals("R2 Sensor Array", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEVICE_THAT_DEPLOYS_ON_DROIDS);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.HOTH);
        }});
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
    }

    @Test
    public void R2SensorArrayCanDeployOnYourRUnitDroid() {
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, r2);
        scn.MoveCardsToLSHand(sensor);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(sensor));
        scn.LSDeployCard(sensor);
        assertTrue(scn.LSHasCardChoiceAvailable(r2));
        scn.LSChooseCard(r2);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(r2, sensor));
    }

    @Test
    public void R2SensorArrayCanDeployOnOpponentsRUnitDroid() {
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r1 = scn.GetDSCard("r1");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, r1);
        scn.MoveCardsToLSHand(sensor);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(sensor));
        scn.LSDeployCard(sensor);
        assertTrue(scn.LSHasCardChoiceAvailable(r1));
        scn.LSChooseCard(r1);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(r1, sensor));
    }

    @Test
    public void R2SensorArrayCannotDeployOnNonRUnitDroid() {
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var c3po = scn.GetLSCard("c3po");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, r2, c3po);
        scn.MoveCardsToLSHand(sensor);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(sensor));
        scn.LSDeployCard(sensor);
        assertTrue(scn.LSHasCardChoiceAvailable(r2));
        assertFalse(scn.LSHasCardChoiceAvailable(c3po));
    }

    @Test
    public void R2SensorArrayAdds3ToYourSearchPartyDestinyAtSameSite() {
        // Without +3: destiny 2 + 1 member = 3 fails; with +3 total 6 succeeds
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var site = scn.GetLSStartingLocation();
        var missing = scn.GetLSFiller(1);
        var searcher = scn.GetLSFiller(2);

        scn.StartGame();
        scn.MoveCardsToLocation(site, r2, missing, searcher);
        scn.AttachCardsTo(r2, sensor);
        scn.MakeCardGoMissing(missing);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(site, "Form search party"));
        scn.LSUseCardAction(site, "Form search party");
        scn.PrepareLSDestiny(2);
        assertTrue(scn.LSHasCardChoicesAvailable(searcher));
        scn.LSChooseCard(searcher);
        // 2 + 1 member + 3 from R2 Sensor Array = 6 > 5
        scn.PassAllResponses();
        assertFalse(missing.isMissing());
    }

    @Test
    public void R2SensorArrayAdds3ToYourSearchPartyDestinyAtAdjacentSite() {
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var cantina = scn.GetLSCard("cantina");
        var site = scn.GetDSStartingLocation(); // Tatooine: Marketplace, adjacent to cantina
        var missing = scn.GetLSFiller(1);
        var searcher = scn.GetLSFiller(2);

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, r2);
        scn.AttachCardsTo(r2, sensor);
        scn.MoveCardsToLocation(site, missing, searcher);
        scn.MakeCardGoMissing(missing);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(site, "Form search party"));
        scn.LSUseCardAction(site, "Form search party");
        scn.PrepareLSDestiny(2);
        scn.LSChooseCard(searcher);
        // adjacent-site +3 applies
        scn.PassAllResponses();
        assertFalse(missing.isMissing());
    }

    @Test
    public void R2SensorArrayDoesNotAdd3AtNonAdjacentSite() {
        // Sensor at Tatooine cantina; search party at Cloud City starting site (not adjacent)
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var cantina = scn.GetLSCard("cantina");
        var farSite = scn.GetLSStartingLocation();
        var missing = scn.GetLSFiller(1);
        var searcher = scn.GetLSFiller(2);

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, r2);
        scn.AttachCardsTo(r2, sensor);
        scn.MoveCardsToLocation(farSite, missing, searcher);
        scn.MakeCardGoMissing(missing);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(farSite, "Form search party"));
        scn.LSUseCardAction(farSite, "Form search party");
        scn.PrepareLSDestiny(2);
        scn.LSChooseCard(searcher);
        // 2 + 1 = 3 without non-adjacent +3 -> still missing
        scn.PassAllResponses();
        assertTrue(missing.isMissing());
    }

    @Test
    public void R2SensorArrayDoesNotAdd3ToOpponentSearchPartyDestiny() {
        // Gergall informal: adder is for your search parties only (Doc checklist line conflicts; follow ruling)
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var site = scn.GetDSStartingLocation();
        var missing = scn.GetDSFiller(1);
        var searcher = scn.GetDSFiller(2);

        scn.StartGame();
        scn.MoveCardsToLocation(site, r2, missing, searcher);
        scn.AttachCardsTo(r2, sensor);
        scn.MakeCardGoMissing(missing);

        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(site, "Form search party"));
        scn.DSUseCardAction(site, "Form search party");
        scn.PrepareDSDestiny(2);
        scn.DSChooseCard(searcher);
        // 2 + 1 = 3 without LS +3 -> still missing
        scn.PassAllResponses();
        assertTrue(missing.isMissing());
    }

    @Test
    public void R2SensorArrayStacksWithPortableScannerSearchPartyDestiny() {
        // destiny 1 + 1 member: R2 alone = 5 fails; R2(+3)+Portable Scanner(+2) = 7 succeeds
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var scanner = scn.GetLSCard("scanner");
        var r2 = scn.GetLSCard("r2");
        var site = scn.GetLSStartingLocation();
        var missing = scn.GetLSFiller(1);
        var searcher = scn.GetLSFiller(2); // Rebel Trooper filler

        scn.StartGame();
        scn.MoveCardsToLocation(site, r2, missing, searcher);
        scn.AttachCardsTo(r2, sensor);
        scn.AttachCardsTo(searcher, scanner);
        scn.MakeCardGoMissing(missing);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(site, "Form search party"));
        scn.LSUseCardAction(site, "Form search party");
        scn.PrepareLSDestiny(1);
        scn.LSChooseCard(searcher);
        scn.PassAllResponses();
        assertFalse(missing.isMissing());
    }

    @Test
    public void R2SensorArrayTwoCopiesDoNotStackSearchPartyDestiny() {
        // EachSearchPartyDestinyModifier is non-cumulative: two copies still only +3
        // destiny 1 + 1 + 3 = 5 fails (would succeed at 7 if stacked)
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var sensor2 = scn.GetLSCard("sensor2");
        var r2 = scn.GetLSCard("r2");
        var r2x2 = scn.GetLSCard("r2x2");
        var site = scn.GetLSStartingLocation();
        var missing = scn.GetLSFiller(1);
        var searcher = scn.GetLSFiller(2);

        scn.StartGame();
        scn.MoveCardsToLocation(site, r2, r2x2, missing, searcher);
        scn.AttachCardsTo(r2, sensor);
        scn.AttachCardsTo(r2x2, sensor2);
        scn.MakeCardGoMissing(missing);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(site, "Form search party"));
        scn.LSUseCardAction(site, "Form search party");
        scn.PrepareLSDestiny(1);
        scn.LSChooseCard(searcher);
        scn.PassAllResponses();
        assertTrue(missing.isMissing());
    }

    @Test
    public void R2SensorArraySingleCopyDoesNotReachThresholdAloneAtDestiny1() {
        // Control for stacking tests: destiny 1 + 1 + 3 = 5 does not beat threshold
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var site = scn.GetLSStartingLocation();
        var missing = scn.GetLSFiller(1);
        var searcher = scn.GetLSFiller(2);

        scn.StartGame();
        scn.MoveCardsToLocation(site, r2, missing, searcher);
        scn.AttachCardsTo(r2, sensor);
        scn.MakeCardGoMissing(missing);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(site, "Form search party");
        scn.PrepareLSDestiny(1);
        scn.LSChooseCard(searcher);
        scn.PassAllResponses();
        assertTrue(missing.isMissing());
    }

    @Test
    public void R2SensorArrayOpponentDoesNotOwnReactActionFromLSDevice() {
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var womprat = scn.GetDSCard("womprat");
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(site, r2, trooper, womprat);
        scn.AttachCardsTo(r2, sensor);
        scn.DSActivateForceCheat(2);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardActionAvailable(womprat, "Initiate attack"));
        scn.DSUseCardAction(womprat, "Initiate attack");
        assertFalse(reactAwayOffered(scn, scn.DS));
    }

    @Test
    public void R2SensorArrayDoesNotOfferReactWhenYourCharacterNotPresent() {
        // Sensor on opponent R-unit; DS trooper provides attack target; LS character is far (not present)
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r1 = scn.GetDSCard("r1");
        var dsTrooper = scn.GetDSCard("trooper");
        var womprat = scn.GetDSCard("womprat");
        var attackSite = scn.GetDSStartingLocation();
        var farSite = scn.GetLSStartingLocation();
        var trooper = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(attackSite, r1, dsTrooper, womprat);
        scn.AttachCardsTo(r1, sensor);
        scn.MoveCardsToLocation(farSite, trooper);
        scn.DSActivateForceCheat(2);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardActionAvailable(womprat, "Initiate attack"));
        scn.DSUseCardAction(womprat, "Initiate attack");
        assertFalse(reactAwayOffered(scn, scn.LS));
    }

    @Test
    public void R2SensorArrayDoesNotOfferReactDuringBattleNotCreatureAttack() {
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var dsTrooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(site, r2, trooper, dsTrooper);
        scn.AttachCardsTo(r2, sensor);
        scn.DSActivateForceCheat(2);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(site));
        scn.LSActivateForceCheat(2);
        scn.DSUseCardAction(site, "Initiate battle");
        assertFalse(reactAwayOffered(scn, scn.LS));
    }

    @Test
    public void R2SensorArrayReactOnlyYourCharactersEvenOnOpponentsRUnit() {
        // Device on DS R-unit; the Light character present may react, Dark may not use the device
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r1 = scn.GetDSCard("r1");
        var womprat = scn.GetDSCard("womprat");
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(site, r1, trooper, womprat);
        scn.AttachCardsTo(r1, sensor);
        scn.DSActivateForceCheat(2);
        scn.LSActivateForceCheat(2);

        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCardActionAvailable(womprat, "Initiate attack"));
        scn.DSUseCardAction(womprat, "Initiate attack");
        assertTrue(reactAwayOffered(scn, scn.LS));
    }

    @Test
    public void R2SensorArrayDoesNotOfferReactWithInsufficientForceToMove() {
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var womprat = scn.GetDSCard("womprat");
        var site = scn.GetDSStartingLocation();
        var trooper = scn.GetLSFiller(1);

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(site, r2, trooper, womprat);
        scn.AttachCardsTo(r2, sensor);
        scn.DSActivateForceCheat(2);

        scn.SkipToPhase(Phase.BATTLE);
        emptyLsForcePile(scn);
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(scn.DSCardActionAvailable(womprat, "Initiate attack"));
        scn.DSUseCardAction(womprat, "Initiate attack");
        assertFalse(reactAwayOffered(scn, scn.LS));
    }

    private void initiateWompRatAttackOnTrooper(VirtualTableScenario scn) {
        var womprat = scn.GetDSCard("womprat");
        var r2 = scn.GetLSCard("r2");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        // A selective creature does not attack droids, so the trooper is the target
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), r2, scn.GetLSFiller(1), womprat);
        scn.AttachCardsTo(r2, scn.GetLSCard("sensor"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSActivateForceCheat(3);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(womprat, "Initiate attack");
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("react")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void R2SensorArrayReactMovesAttackedCharacterAwayAndEndsAttack() {
        var scn = GetScenario();
        var sensor = scn.GetLSCard("sensor");
        var r2 = scn.GetLSCard("r2");
        var womprat = scn.GetDSCard("womprat");
        var trooper = scn.GetLSFiller(1);

        initiateWompRatAttackOnTrooper(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(sensor, "react");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();

        //test1: the trooper moved to the adjacent site for the usual 1 Force
        assertAtLocation(scn.GetLSCard("cantina"), trooper); //test1
        assertEquals(force - 1, scn.GetLSForcePileCount()); //test1
        //test2: with its target gone the attack ends without weapons or destiny
        assertFalse(scn.gameState().isDuringAttack()); //test2
        assertTrue(scn.AwaitingLSBattlePhaseActions()); //test2
        assertAtLocation(scn.GetDSStartingLocation(), r2, womprat); //test2
    }

    @Test
    public void R2SensorArrayReactDeclinedLetsAttackContinue() {
        var scn = GetScenario();
        var trooper = scn.GetLSFiller(1);

        initiateWompRatAttackOnTrooper(scn);
        scn.LSPass();
        scn.PassResponses("Choose weapons segment action to play or Pass");
        scn.PassAllResponses();

        assertFalse(scn.gameState().isDuringAttack());
        assertEquals(Zone.TOP_OF_LOST_PILE, trooper.getZone());
    }
}
