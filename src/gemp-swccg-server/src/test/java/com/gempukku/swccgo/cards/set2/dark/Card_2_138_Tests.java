package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.layout.LocationGroup;
import com.gempukku.swccgo.game.layout.RearrangeSites;
import com.gempukku.swccgo.logic.effects.ChooseAndRearrangeRelatedSitesEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for Retract The Bridge (2_138).
 */
public class Card_2_138_Tests {

    private static final String REARRANGE_TEXT = "Rearrange interior Death Star sites";

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("trash", "1_125"); // Death Star: Trash Compactor
                    put("on-the-edge", "1_101"); // On The Edge
                    put("skywalkers", "1_110"); // Skywalkers
                    put("luke", "1_019"); // Luke Skywalker
                }},
                new HashMap<>()
                {{
                    put("retract", "2_138"); // Retract The Bridge
                    put("core", "1_283"); // Death Star: Central Core
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("db327", "1_285"); // Death Star: Docking Bay 327
                    put("war-room", "1_287"); // Death Star: War Room
                    put("conference", "2_144"); // Death Star: Conference Room
                    put("ds-system", "2_143"); // Death Star system
                    put("expand", "1_215"); // Expand The Empire (BETWEEN_SITES dummy)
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

    private void putLocation(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.MoveLocationToTable(location);
    }

    private List<PhysicalCard> interiorTops(VirtualTableScenario scn) {
        LocationGroup group = scn.gameState().getLocationsLayout().findGroupForSystemMatching(
                scn.game(), Title.Death_Star, RearrangeSites.interiorSitesOfSystem(Title.Death_Star));
        assertNotNull(group);
        return new ArrayList<PhysicalCard>(group.getTopCardsInGroup());
    }

    private void prepareDeployWithForce(VirtualTableScenario scn, PhysicalCardImpl retract) {
        scn.MoveCardsToDSHand(retract);
        scn.SkipToDSTurn(Phase.DEPLOY);
    }

    private void assertInLostPile(PhysicalCardImpl card) {
        assertTrue(card.getZone() == Zone.LOST_PILE || card.getZone() == Zone.TOP_OF_LOST_PILE);
    }

    /**
     * With two interior sites, choosing the new leftmost one settles the order.
     */
    private void playRearrangeWithTwoSites(VirtualTableScenario scn, PhysicalCardImpl retract, PhysicalCardImpl first) {
        assertTrue(scn.DSCardPlayAvailable(retract, REARRANGE_TEXT));
        scn.DSPlayCard(retract, REARRANGE_TEXT);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.CHOICE_TEXT));
        scn.DSChooseCard(first);
        scn.PassAllResponses();
    }

    @Test
    public void RetractTheBridgeStatsAndKeywordsAreCorrect() {
        /**
         * Title: Retract The Bridge
         * Uniqueness: UNRESTRICTED
         * Side: Dark
         * Type: Interrupt
         * Subtype: Lost
         * Destiny: 3
         * Icons: A New Hope
         * Set: A New Hope
         * Rarity: R1
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("retract").getBlueprint();

        assertEquals("Retract The Bridge", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertTrue(Filters.Retract_The_Bridge.accepts(scn.game(), scn.GetDSCard("retract")));
    }

    @Test
    public void RetractTheBridgeCostsOneForceWithOneInteriorDeathStarSite() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        putLocation(scn, corridor);
        prepareDeployWithForce(scn, retract);

        int forceBefore = scn.GetDSForcePileCount();
        assertTrue(forceBefore >= 1);
        assertTrue(scn.DSCardPlayAvailable(retract, REARRANGE_TEXT));
        scn.DSPlayCard(retract, REARRANGE_TEXT);
        scn.PassAllResponses();
        scn.PassAllResponses();

        assertEquals(forceBefore - 1, scn.GetDSForcePileCount());
        assertInLostPile(retract);
    }

    @Test
    public void RetractTheBridgeCostsTwoForceWithTwoInteriorDeathStarSitesAndRearranges() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");

        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        prepareDeployWithForce(scn, retract);

        List<PhysicalCard> interiors = interiorTops(scn);
        assertEquals(2, interiors.size());
        PhysicalCardImpl a = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) interiors.get(1);

        int forceBefore = scn.GetDSForcePileCount();
        assertTrue(forceBefore >= 2);
        playRearrangeWithTwoSites(scn, retract, b);

        assertEquals(forceBefore - 2, scn.GetDSForcePileCount());
        assertEquals(Arrays.asList(b, a), interiorTops(scn));
        assertInLostPile(retract);
    }

    @Test
    public void RetractTheBridgeCostsOneForceForEachInteriorSiteDockingBay327IncludedCardsRideAndUnrelatedStay() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var db327 = scn.GetDSCard("db327");
        var chasm = scn.GetLSStartingLocation();
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        putLocation(scn, db327);
        scn.MoveCardsToLocation(warRoom, trooper);

        prepareDeployWithForce(scn, retract);

        List<PhysicalCard> interiors = interiorTops(scn);
        assertEquals(3, interiors.size());
        PhysicalCardImpl left = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl mid = (PhysicalCardImpl) interiors.get(1);
        PhysicalCardImpl right = (PhysicalCardImpl) interiors.get(2);
        int db327Index = db327.getLocationZoneIndex();
        int chasmIndex = chasm.getLocationZoneIndex();
        int marketIndex = marketplace.getLocationZoneIndex();

        int forceBefore = scn.GetDSForcePileCount();
        assertTrue(forceBefore >= 3);
        assertTrue(scn.DSCardPlayAvailable(retract, REARRANGE_TEXT));
        scn.DSPlayCard(retract, REARRANGE_TEXT);
        scn.PassAllResponses();

        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.CHOICE_TEXT));
        assertTrue(scn.DSHasCardChoicesAvailable(left, mid, right));
        assertTrue(scn.DSHasCardChoiceNotAvailable(db327));
        assertTrue(scn.DSHasCardChoiceNotAvailable(chasm));
        assertTrue(scn.DSHasCardChoiceNotAvailable(marketplace));

        scn.DSChooseCard(right);
        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.NEXT_CHOICE_TEXT));
        scn.DSChooseCard(mid);
        scn.PassAllResponses();

        // X = 4: Docking Bay 327 is an interior site too, although it has to stay at the end
        assertEquals(forceBefore - 4, scn.GetDSForcePileCount());
        assertEquals(Arrays.asList(right, mid, left), interiorTops(scn));
        assertTrue(scn.CardsAtLocation(warRoom, trooper));
        assertEquals(warRoom, trooper.getAtLocation());
        assertEquals(db327Index, db327.getLocationZoneIndex());
        assertEquals(chasmIndex, chasm.getLocationZoneIndex());
        assertEquals(marketIndex, marketplace.getLocationZoneIndex());
        assertInLostPile(retract);
    }

    @Test
    public void RetractTheBridgeCannotPlayRearrangeWithZeroInteriorDeathStarSites() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var db327 = scn.GetDSCard("db327");

        scn.StartGame();
        putLocation(scn, db327);
        prepareDeployWithForce(scn, retract);

        assertEquals(0, Filters.countTopLocationsOnTable(scn.game(), RearrangeSites.interiorSitesOfSystem(Title.Death_Star)));
        assertFalse(scn.DSCardPlayAvailable(retract, REARRANGE_TEXT));
    }

    @Test
    public void RetractTheBridgeCannotPlayRearrangeOutsideDeployPhase() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");

        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        scn.MoveCardsToDSHand(retract);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertTrue(scn.GetDSForcePileCount() >= 2);
        assertFalse(scn.DSCardPlayAvailable(retract, REARRANGE_TEXT));
    }

    @Test
    public void RetractTheBridgeCancelsOnTheEdge() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var onTheEdge = scn.GetLSCard("on-the-edge");

        scn.StartGame();
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToDSHand(retract);
        scn.MoveCardsToLSHand(onTheEdge);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(onTheEdge);
        scn.LSChooseCard(luke);
        scn.LSDecided(6);
        passUntilDSMayPlay(scn, retract);
        assertTrue(scn.DSCardPlayAvailable(retract));
        scn.DSPlayCard(retract);
        scn.PassAllResponses();

        //test1: canceled before the destiny draw, so Luke is not lost
        assertInLostPile(onTheEdge); //test1
        assertInLostPile(retract); //test1
        assertTrue(scn.CardsAtLocation(scn.GetLSStartingLocation(), luke)); //test1
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    private void passUntilDSMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(card)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    private void passUntilLSMayPlay(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(card)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    @Test
    public void RetractTheBridgeCanceledBySkywalkersLeavesSitesInPlaceAndStaysPaid() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var skywalkers = scn.GetLSCard("skywalkers");

        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        scn.MoveCardsToLSHand(skywalkers);
        prepareDeployWithForce(scn, retract);
        List<PhysicalCard> before = interiorTops(scn);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(retract, REARRANGE_TEXT);
        passUntilLSMayPlay(scn, skywalkers);
        scn.LSPlayCard(skywalkers);
        scn.PassAllResponses();
        assertEquals(before, interiorTops(scn));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertInLostPile(retract);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void RetractTheBridgeMayRelocateBetweenSitesCardBetweenAnyTwoInteriorSites() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var gate = scn.GetDSCard("expand");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        putLocation(scn, scn.GetDSCard("corridor"));
        putLocation(scn, scn.GetDSCard("war-room"));
        putLocation(scn, scn.GetDSCard("conference"));
        List<PhysicalCard> old = interiorTops(scn);
        PhysicalCardImpl a = (PhysicalCardImpl) old.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) old.get(1);
        PhysicalCardImpl c = (PhysicalCardImpl) old.get(2);
        scn.PlaceBetweenSites(a, b, gate);
        scn.MoveCardsToLocation(c, trooper);

        prepareDeployWithForce(scn, retract);
        scn.DSPlayCard(retract, REARRANGE_TEXT);
        scn.PassAllResponses();
        scn.DSChooseCard(c);
        scn.DSChooseCard(b);

        //test1: after the sites move, Dark chooses the gap for the gate
        assertTrue(scn.DSDecisionAvailable("relocate"));
        assertEquals(Arrays.asList(c, b, a), interiorTops(scn));
        assertTrue(scn.DSHasCardChoicesAvailable(c, b)); //test1
        scn.DSChooseCard(c);
        scn.PassAllResponses();

        //test2: the row reads site, gate, site and the trooper rode along
        List<PhysicalCard> visual = scn.gameState().getVisualRowCardsInOrder();
        assertEquals(visual.indexOf(c) + 1, visual.indexOf(gate)); //test2
        assertEquals(visual.indexOf(c) + 2, visual.indexOf(b)); //test2
        assertEquals(Zone.BETWEEN_SITES, gate.getZone()); //test2
        assertInLostPile(retract);
        for (int i = 0; i < visual.size(); i++) {
            assertEquals(i, visual.get(i).getLocationZoneIndex());
        }
        assertTrue(scn.CardsAtLocation(c, trooper)); //test2
    }

    @Test
    public void RetractTheBridgeMayLeaveBetweenSitesCardWhereItIs() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var gate = scn.GetDSCard("expand");

        scn.StartGame();
        putLocation(scn, scn.GetDSCard("corridor"));
        putLocation(scn, scn.GetDSCard("war-room"));
        putLocation(scn, scn.GetDSCard("conference"));
        List<PhysicalCard> old = interiorTops(scn);
        PhysicalCardImpl a = (PhysicalCardImpl) old.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) old.get(1);
        PhysicalCardImpl c = (PhysicalCardImpl) old.get(2);
        scn.PlaceBetweenSites(a, b, gate);

        prepareDeployWithForce(scn, retract);
        scn.DSPlayCard(retract, REARRANGE_TEXT);
        scn.PassAllResponses();
        scn.DSChooseCard(c);
        scn.DSChooseCard(b);
        assertTrue(scn.DSDecisionAvailable("relocate"));
        scn.DSPass();
        scn.PassAllResponses();

        assertEquals(b, scn.gameState().getBetweenSiteLeft(gate));
        assertEquals(a, scn.gameState().getBetweenSiteRight(gate));
        assertInLostPile(retract);
    }

    @Test
    public void RetractTheBridgeMayRelocateBetweenSitesCardNextToDockingBay327() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var gate = scn.GetDSCard("expand");
        var db327 = scn.GetDSCard("db327");

        scn.StartGame();
        putLocation(scn, scn.GetDSCard("corridor"));
        putLocation(scn, scn.GetDSCard("war-room"));
        putLocation(scn, db327);
        List<PhysicalCard> old = interiorTops(scn);
        PhysicalCardImpl a = (PhysicalCardImpl) old.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) old.get(1);
        scn.PlaceBetweenSites(a, b, gate);

        prepareDeployWithForce(scn, retract);
        playRearrangeWithTwoSites(scn, retract, b);
        assertTrue(scn.DSDecisionAvailable("relocate"));
        List<PhysicalCard> sites = scn.gameState().getLocationsInOrder();
        PhysicalCardImpl left = sites.indexOf(db327) > sites.indexOf(a) ? a : db327;
        scn.DSChooseCard(left);
        scn.PassAllResponses();
        assertTrue(Filters.betweenSitesIncluding(db327).accepts(scn.game(), gate));
    }

    @Test
    public void RetractTheBridgeKeepsBetweenSitesSlotInTheVisualRow() {
        var scn = GetScenario();
        var retract = scn.GetDSCard("retract");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var expand = scn.GetDSCard("expand");

        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        scn.PlaceBetweenSites(corridor, warRoom, expand);

        assertEquals(Zone.BETWEEN_SITES, expand.getZone());
        prepareDeployWithForce(scn, retract);

        List<PhysicalCard> interiors = interiorTops(scn);
        assertEquals(2, interiors.size());
        PhysicalCardImpl a = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) interiors.get(1);
        playRearrangeWithTwoSites(scn, retract, b);

        assertEquals(Arrays.asList(b, a), interiorTops(scn));
        assertEquals(Zone.BETWEEN_SITES, expand.getZone());
        PhysicalCard left = scn.gameState().getBetweenSiteLeft(expand);
        PhysicalCard right = scn.gameState().getBetweenSiteRight(expand);
        assertTrue((left == a && right == b) || (left == b && right == a));
        List<PhysicalCard> visual = scn.gameState().getVisualRowCardsInOrder();
        int gateIdx = visual.indexOf(expand);
        assertTrue(gateIdx > visual.indexOf(left));
        assertTrue(gateIdx < visual.indexOf(right));
        assertInLostPile(retract);
    }
}
