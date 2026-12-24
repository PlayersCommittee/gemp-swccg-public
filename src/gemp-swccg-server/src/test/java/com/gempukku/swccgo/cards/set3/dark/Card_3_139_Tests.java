package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardSubtype;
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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_139_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("toolkit", "4_010");
                    put("crash", "1_045");
                    put("han", "1_011");
                    put("chewie", "2_003");
                    put("c3p0", "1_005");
                    put("wed", "3_024");
                    put("speeder", "1_149");
                    put("rebel", "1_028");
                }},
                new HashMap<>() {{
                    put("tio", "3_139");
                    put("tio2", "3_139");
                    put("eppVader", "108_006");
                    put("db94", "1_291");
                    put("vader", "1_168");
                    put("blaster", "1_317");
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
    public void TurnItOffTurnItOffStatsAndKeywordsAreCorrect() {
        /**
         * Title: Turn It Off! Turn It Off!
         * Uniqueness: Unrestricted
         * Side: Dark
         * Type: Interrupt
         * Subtype: Used Or Lost
         * Destiny: 5
         * Icons: Hoth
         * Game Text: USED: Cancel any attempt to place a 'hit' starship, vehicle or droid in the Used Pile rather than
         *         the Lost Pile. OR Cancel Han's Toolkit. LOST: Cancel Crash Site Memorial.
         * Lore: 'Turn it off! Turn it off! Off! TURN IT OFF!'
         * Set: Hoth
         * Rarity: C1
         */

        var scn = GetScenario();

        var card = scn.GetDSCard("tio").getBlueprint();

        assertEquals("Turn It Off! Turn It Off!", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
    }

    @Test
    public void TurnItOffTurnItOffCancelsHansToolkitOnTable() {
        var scn = GetScenario();

        var tio = scn.GetDSCard("tio");
        var toolkit = scn.GetLSCard("toolkit");
        var han = scn.GetLSCard("han");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToDSHand(tio);
        scn.MoveCardsToLocation(site, han);
        scn.AttachCardsTo(han, toolkit);

        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(scn.DSCardPlayAvailable(tio));
        scn.DSPlayCard(tio);
        assertTrue(scn.DSHasCardChoiceAvailable(toolkit));
        scn.DSChooseCard(toolkit);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, toolkit.getZone());
    }

    @Test
    public void TurnItOffTurnItOffCancelsCrashSiteMemorialOnTable() {
        var scn = GetScenario();

        var tio = scn.GetDSCard("tio");
        var crash = scn.GetLSCard("crash");

        scn.StartGame();

        scn.MoveCardsToDSHand(tio);
        scn.MoveCardsToLSSideOfTable(crash);

        scn.SkipToPhase(Phase.CONTROL);

        assertTrue(scn.DSCardPlayAvailable(tio));
        scn.DSPlayCard(tio);
        assertTrue(scn.DSHasCardChoiceAvailable(crash));
        scn.DSChooseCard(crash);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, crash.getZone());
    }

    @Test
    public void TurnItOffTurnItOffCanPlayMultipleCopiesSameTurn() {
        var scn = GetScenario();

        var tio = scn.GetDSCard("tio");
        var tio2 = scn.GetDSCard("tio2");
        var toolkit = scn.GetLSCard("toolkit");
        var crash = scn.GetLSCard("crash");
        var han = scn.GetLSCard("han");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToDSHand(tio, tio2);
        scn.MoveCardsToLocation(site, han);
        scn.AttachCardsTo(han, toolkit);
        scn.MoveCardsToLSSideOfTable(crash);

        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());

        // Both copies offer both cancel modes in the same turn.
        assertTrue(scn.DSCardPlayAvailable(tio, "Cancel Han's Toolkit"));
        assertTrue(scn.DSCardPlayAvailable(tio, "Cancel Crash Site Memorial"));
        assertTrue(scn.DSCardPlayAvailable(tio2, "Cancel Han's Toolkit"));
        assertTrue(scn.DSCardPlayAvailable(tio2, "Cancel Crash Site Memorial"));

        scn.DSPlayCard(tio, "Cancel Han's Toolkit");
        scn.DSChooseCard(toolkit);
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, toolkit.getZone());

        // Second copy can still cancel Crash Site Memorial after the first resolve.
        if (!scn.AwaitingDSControlPhaseActions()) {
            scn.LSPass();
        }
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertTrue(scn.DSCardPlayAvailable(tio2));
        scn.DSPlayCard(tio2);
        assertTrue(scn.DSHasCardChoiceAvailable(crash));
        scn.DSChooseCard(crash);
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, crash.getZone());
    }

    @Test
    public void TurnItOffTurnItOffCancelsChewieHitDroidToUsedPile() {
        var scn = GetScenario();

        var tio = scn.GetDSCard("tio");
        var eppVader = scn.GetDSCard("eppVader");
        var chewie = scn.GetLSCard("chewie");
        var c3p0 = scn.GetLSCard("c3p0");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToDSHand(tio);
        scn.MoveCardsToLocation(site, eppVader, chewie, c3p0);

        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(6); // for hit
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(5); // for destiny so dark wins

        scn.DSInitiateBattle(site);
        scn.PassAllResponses();

        scn.DSUseCardAction(eppVader);
        scn.DSChooseCard(c3p0);
        scn.PassAllResponses();
        assertTrue(c3p0.isHit());

        scn.SkipToEndOfPowerSegment(true);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(c3p0);

        // Chewie targets C-3PO to go to Used instead of Lost - Turn It Off cancels that targeting
        assertTrue(scn.DSCardPlayAvailable(tio));
        scn.DSPlayCard(tio);
        assertTrue(scn.DSHasCardChoiceAvailable(c3p0));
        scn.DSChooseCard(c3p0);
        scn.PassAllResponses();

        // With Used placement canceled, the hit droid is forfeited to Lost Pile
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, c3p0.getZone());
    }

    /**
     * Dark hits the speeder at Docking Bay 94 and wins the battle; Light forfeits the hit speeder.
     */
    private void hitSpeederAndForfeitIt(VirtualTableScenario scn) {
        var vader = scn.GetDSCard("vader");
        var blaster = scn.GetDSCard("blaster");
        var speeder = scn.GetLSCard("speeder");
        var db94 = scn.GetDSCard("db94");

        scn.StartGame();
        scn.MoveLocationToTable(db94);
        scn.MoveCardsToDSHand(scn.GetDSCard("tio"));
        scn.MoveCardsToLocation(db94, vader, speeder, scn.GetLSCard("wed"), scn.GetLSCard("rebel"));

        scn.AttachCardsTo(vader, blaster);
        scn.LSActivateForceCheat(3);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(5);
        scn.DSInitiateBattle(db94);
        scn.PassAllResponses();
        scn.DSUseCardAction(blaster);
        scn.DSChooseCard(speeder);
        scn.PassAllResponses();
        assertTrue(speeder.isHit());

        scn.SkipToEndOfPowerSegment(true);
        scn.PassAllResponses();
        scn.LSChooseCard(speeder);
    }

    @Test
    public void TurnItOffTurnItOffCancelsTechieDroidHitVehicleToUsedPile() {
        var scn = GetScenario();
        hitSpeederAndForfeitIt(scn);
        var tio = scn.GetDSCard("tio");
        var wed = scn.GetLSCard("wed");
        var speeder = scn.GetLSCard("speeder");

        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(tio));
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(wed)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(wed);
        scn.LSChooseCard(speeder);
        for (int i = 0; i < 8 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(tio)); i++) {
            if (scn.AwaitingLSForceLossPayment()) {
                scn.LSPayForceLossFromReserveDeck();
            }
            else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        scn.DSPlayCard(tio);
        scn.DSChooseCard(speeder);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, speeder.getZone());
    }

    @Test
    public void TurnItOffTurnItOffNotPlayedLetsTechieDroidPlaceHitVehicleInUsedPile() {
        var scn = GetScenario();
        hitSpeederAndForfeitIt(scn);
        var wed = scn.GetLSCard("wed");
        var speeder = scn.GetLSCard("speeder");

        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(wed)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSUseCardAction(wed);
        scn.LSChooseCard(speeder);
        for (int i = 0; i < 12 && speeder.getZone().isInPlay(); i++) {
            if (scn.AwaitingLSForceLossPayment()) {
                scn.LSPayForceLossFromReserveDeck();
            }
            else {
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
        assertEquals(Zone.TOP_OF_USED_PILE, speeder.getZone());
    }
}
