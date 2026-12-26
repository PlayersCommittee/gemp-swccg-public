package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.common.Phase;
import java.util.ArrayList;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_112_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("platform327", "5_83");
                }},
                new HashMap<>() {{
                    put("pilot1", "112_13");
                    put("pilot2", "112_13");
                    put("tie1", "1_304");
                    put("tie2", "1_304");
                    put("crawler", "1_309");
                    put("crawler2", "1_309");
                    put("trooper1", "1_194");
                    put("trooper2", "1_194");
                    put("bespin", "5_164");
                    put("cloudCity", "5_165");
                    put("eastPlatform", "5_169");
                }},
                20,
                20,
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
    public void MercenaryPilotStatsAndKeywordsAreCorrect() {
        /**
         * Title: Mercenary Pilot
         * Uniqueness: Unrestricted
         * Side: Dark
         * Type: Alien
         * Destiny: 2 / Power: 2 / Ability: 1 / Deploy: 2 / Forfeit: 3
         * Icons: Pilot, Warrior (Jabba's Palace Sealed Deck)
         * Keywords: Mercenary, Smuggler
         * Set: JPSD
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("pilot1").getBlueprint();
        assertEquals("Mercenary Pilot", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
            add(Keyword.SMUGGLER);
        }});
        assertEquals(ExpansionSet.JPSD, card.getExpansionSet());
    }

    @Test
    public void MercenaryPilotPilotingAtCloudSectorIsOfferedOptionalBattleDestinyAtRelatedExteriorSite() {
        var scn = GetScenario();
        var board = PlaceCloudSectorPilotAndRelatedExteriorBattle(scn, false);

        scn.SkipToDSTurn(Phase.BATTLE);
        InitiateBattleKeepingStartResponses(scn, board.eastPlatform);

        assertTrue(scn.DSCardActionAvailable(board.pilot1, "Add one battle destiny"));
        scn.DSUseCardAction(board.pilot1, "Add one battle destiny");

        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertTrue(scn.DSDecisionAvailable("Do you want to draw 1 battle destiny?"));
    }

    @Test
    public void MercenaryPilotMayDeclineToAddCloudSectorBattleDestiny() {
        var scn = GetScenario();
        var board = PlaceCloudSectorPilotAndRelatedExteriorBattle(scn, false);

        scn.SkipToDSTurn(Phase.BATTLE);
        InitiateBattleKeepingStartResponses(scn, board.eastPlatform);
        assertTrue(scn.DSCardActionAvailable(board.pilot1, "Add one battle destiny"));
        scn.DSPass();

        scn.SkipToPowerSegment();
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void MercenaryPilotCannotAddCloudSectorBattleDestinyMoreThanOncePerTurn() {
        var scn = GetScenario();
        var board = PlaceCloudSectorPilotAndRelatedExteriorBattle(scn, true);

        scn.SkipToDSTurn(Phase.BATTLE);
        InitiateBattleKeepingStartResponses(scn, board.eastPlatform);
        assertTrue(scn.DSCardActionAvailable(board.pilot1, "Add one battle destiny"));
        scn.DSUseCardAction(board.pilot1, "Add one battle destiny");
        EndCurrentBattle(scn);

        assertTrue(scn.DSCanInitiateBattle(board.platform327));
        InitiateBattleKeepingStartResponses(scn, board.platform327);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(board.pilot1, "Add one battle destiny"));

        scn.SkipToPowerSegment();
        assertEquals(0, scn.GetDSBattleDestinyCount());
        assertFalse(scn.DSDecisionAvailable("Do you want to draw 1 battle destiny?"));
    }

    @Test
    public void MercenaryPilotOncePerTurnLimitIsPerCopy() {
        var scn = GetScenario();
        var board = PlaceCloudSectorPilotAndRelatedExteriorBattle(scn, true);

        scn.MoveCardsToLocation(board.cloudCity, board.tie2);
        scn.BoardAsPilot(board.tie2, board.pilot2);

        scn.SkipToDSTurn(Phase.BATTLE);
        InitiateBattleKeepingStartResponses(scn, board.eastPlatform);
        assertTrue(scn.DSCardActionAvailable(board.pilot1, "Add one battle destiny"));
        assertTrue(scn.DSCardActionAvailable(board.pilot2, "Add one battle destiny"));
        scn.DSUseCardAction(board.pilot1, "Add one battle destiny");
        EndCurrentBattle(scn);

        InitiateBattleKeepingStartResponses(scn, board.platform327);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(board.pilot1, "Add one battle destiny"));
        assertTrue(scn.DSCardActionAvailable(board.pilot2, "Add one battle destiny"));
        scn.DSUseCardAction(board.pilot2, "Add one battle destiny");

        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertTrue(scn.DSDecisionAvailable("Do you want to draw 1 battle destiny?"));
    }

    @Test
    public void MercenaryPilotDrivingTransportAutomaticallyAddsBattleDestinyWithoutPopup() {
        var scn = GetScenario();

        var pilot1 = scn.GetDSCard("pilot1");
        var crawler = scn.GetDSCard("crawler");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, crawler, luke);
        scn.BoardAsPilot(crawler, pilot1);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(pilot1, "Add one battle destiny"));
        scn.PassBattleStartResponses();

        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertTrue(scn.DSDecisionAvailable("Do you want to draw 1 battle destiny?"));
    }

    @Test
    public void MercenaryPilotDrivingBattleDestinyDoesNotStackFromTwoCopies() {
        var scn = GetScenario();

        var pilot1 = scn.GetDSCard("pilot1");
        var pilot2 = scn.GetDSCard("pilot2");
        var crawler = scn.GetDSCard("crawler");
        var crawler2 = scn.GetDSCard("crawler2");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, crawler, crawler2, luke);
        scn.BoardAsPilot(crawler, pilot1);
        scn.BoardAsPilot(crawler2, pilot2);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();

        assertTrue(scn.DSDecisionAvailable("Do you want to draw 1 battle destiny?"));
        assertFalse(scn.DSDecisionAvailable("Do you want to draw 2 battle destiny?"));
    }

    @Test
    public void MercenaryPilotDrivingAndCloudSectorTextsBothAddBattleDestiny() {
        var scn = GetScenario();

        var pilot1 = scn.GetDSCard("pilot1");
        var pilot2 = scn.GetDSCard("pilot2");
        var crawler = scn.GetDSCard("crawler");
        var tie = scn.GetDSCard("tie1");
        var cloudCity = scn.GetDSCard("cloudCity");
        var bespin = scn.GetDSCard("bespin");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSCard("platform327");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudCity);
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, crawler, luke);
        scn.BoardAsPilot(crawler, pilot1);
        scn.MoveCardsToLocation(cloudCity, tie);
        scn.BoardAsPilot(tie, pilot2);

        scn.SkipToDSTurn(Phase.BATTLE);
        InitiateBattleKeepingStartResponses(scn, site);
        assertTrue(scn.DSCardActionAvailable(pilot2, "Add one battle destiny"));
        scn.DSUseCardAction(pilot2, "Add one battle destiny");
        scn.SkipToPowerSegment();

        assertTrue(scn.DSDecisionAvailable("Do you want to draw 2 battle destiny?"));
    }

    private CloudBoard PlaceCloudSectorPilotAndRelatedExteriorBattle(VirtualTableScenario scn, boolean includeSecondSite) {
        var board = new CloudBoard();
        board.pilot1 = scn.GetDSCard("pilot1");
        board.pilot2 = scn.GetDSCard("pilot2");
        board.tie1 = scn.GetDSCard("tie1");
        board.tie2 = scn.GetDSCard("tie2");
        board.trooper1 = scn.GetDSCard("trooper1");
        board.trooper2 = scn.GetDSCard("trooper2");
        board.bespin = scn.GetDSCard("bespin");
        board.cloudCity = scn.GetDSCard("cloudCity");
        board.eastPlatform = scn.GetDSCard("eastPlatform");
        board.platform327 = scn.GetLSCard("platform327");
        board.luke = scn.GetLSCard("luke");
        board.leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveLocationToTable(board.bespin);
        scn.MoveLocationToTable(board.cloudCity);
        scn.MoveLocationToTable(board.eastPlatform);
        scn.MoveLocationToTable(board.platform327);

        scn.MoveCardsToLocation(board.cloudCity, board.tie1);
        scn.BoardAsPilot(board.tie1, board.pilot1);
        scn.MoveCardsToLocation(board.eastPlatform, board.trooper1, board.luke, scn.GetLSFiller(1));
        if (includeSecondSite) {
            scn.MoveCardsToLocation(board.platform327, board.trooper2, board.leia);
        }
        return board;
    }

    private void InitiateBattleKeepingStartResponses(VirtualTableScenario scn, PhysicalCardImpl location) {
        assertTrue(scn.DSCanInitiateBattle(location));
        scn.DSUseCardAction(location, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass(); //BATTLE_INITIATED - Optional responses
    }

    private void EndCurrentBattle(VirtualTableScenario scn) {
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        assertTrue(scn.AwaitingDSBattleDamagePayment());
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSBattlePhaseActions());
    }

    private static class CloudBoard {
        PhysicalCardImpl pilot1;
        PhysicalCardImpl pilot2;
        PhysicalCardImpl tie1;
        PhysicalCardImpl tie2;
        PhysicalCardImpl trooper1;
        PhysicalCardImpl trooper2;
        PhysicalCardImpl bespin;
        PhysicalCardImpl cloudCity;
        PhysicalCardImpl eastPlatform;
        PhysicalCardImpl platform327;
        PhysicalCardImpl luke;
        PhysicalCardImpl leia;
    }
}
