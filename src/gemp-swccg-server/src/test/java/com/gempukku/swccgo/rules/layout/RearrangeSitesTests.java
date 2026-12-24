package com.gempukku.swccgo.rules.layout;

import com.gempukku.swccgo.common.LocationPlacementDirection;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.layout.LocationGroup;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.game.layout.RearrangeSites;
import com.gempukku.swccgo.logic.actions.SystemQueueAction;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.ChooseAndRearrangeRelatedSitesEffect;
import com.gempukku.swccgo.logic.effects.RearrangeRelatedSitesEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests the shared rearrange-sites helper. Later cards can call this; those
 * cards are not implemented here.
 */
public class RearrangeSitesTests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("trash", "1_125"); // Death Star: Trash Compactor
                    put("ls-db327", "1_124"); // Death Star: Docking Bay 327 (Light)
                    put("trench", "2_062"); // Death Star: Trench
                    put("ls-incinerator", "5_081"); // Cloud City: Incinerator (Light)
                    put("guest", "5_080"); // Cloud City: Guest Quarters
                    put("captive", "1_005"); // C-3PO
                }},
                new HashMap<>()
                {{
                    put("core", "1_283"); // Death Star: Central Core (Dark)
                    put("corridor", "1_284"); // Death Star: Detention Block Corridor
                    put("db327", "1_285"); // Death Star: Docking Bay 327 (Dark)
                    put("war-room", "1_287"); // Death Star: War Room
                    put("conference", "2_144"); // Death Star: Conference Room
                    put("ds-system", "2_143"); // Death Star system
                    put("expand", "1_215"); // Expand The Empire (deploys on a site)
                    put("presence", "1_227"); // Presence Of The Force (deploys on a site)
                    put("incinerator", "5_170"); // Cloud City: Incinerator (Dark)
                    put("cloud-car", "5_178"); // Cloud Car
                    put("escort", "1_166"); // Colonel Wullf Yularen
                    put("droid", "1_163"); // LIN-V8K (Mining Droid)
                    put("bolt", "1_205"); // Restraining Bolt
                    put("hallway", "14_112"); // Naboo: Theed Palace Hallway (Dark)
                    put("generator", "13_076"); // Naboo: Theed Palace Generator (Dark)
                    put("generator-core", "13_077"); // Naboo: Theed Palace Generator Core (Dark)
                    put("throne", "12_174"); // Naboo: Theed Palace Throne Room (Dark)
                    put("courtyard", "12_172"); // Naboo: Theed Palace Courtyard (Dark)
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

    /** Puts a location onto the table in the first legal layout slot. */
    private void putLocation(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.MoveLocationToTable(location);
    }

    /** Puts a character (or other card) at a site without paying deploy cost. */
    private void putAtSite(VirtualTableScenario scn, PhysicalCardImpl site, PhysicalCardImpl... cards) {
        scn.MoveCardsToLocation(site, cards);
    }

    /**
     * Attaches an Effect to a site. Access Denied and Restricted Access are not
     * implemented as cards, so tests use other "deploys on a site" Effects and
     * point EFFECT_TARGET_1 at the neighboring site. That is the same attach
     * plus target shape those between-sites cards use. Laser Gate is also
     * unimplemented and is not named in engine code.
     */
    private void attachEffectToSite(VirtualTableScenario scn, PhysicalCardImpl effect, PhysicalCardImpl site) {
        scn.AttachCardsTo(site, effect);
    }

    /**
     * Marks an attached Effect as sitting between two sites: it stays attached
     * to one site and targets the other.
     */
    private void placeBetweenSites(PhysicalCardImpl effect, PhysicalCardImpl otherSite) {
        effect.setTargetedCard(TargetId.EFFECT_TARGET_1, null, otherSite, Filters.sameCardId(otherSite));
    }

    /** Left-to-right top locations currently on the table. */
    private List<PhysicalCard> locationRow(VirtualTableScenario scn) {
        return scn.gameState().getLocationsInOrder();
    }

    /** Current interior-only tops for a system, left to right. */
    private List<PhysicalCard> interiorTops(VirtualTableScenario scn, String systemName) {
        LocationGroup group = scn.gameState().getLocationsLayout().findGroupForSystemMatching(
                scn.game(), systemName, RearrangeSites.interiorSitesOfSystem(systemName));
        assertNotNull(group);
        return new ArrayList<PhysicalCard>(group.getTopCardsInGroup());
    }

    /** Death Star top locations in table order (sites, docking bay, system, trench). */
    private List<PhysicalCard> deathStarRow(VirtualTableScenario scn) {
        List<PhysicalCard> result = new ArrayList<PhysicalCard>();
        for (PhysicalCard loc : locationRow(scn)) {
            if (Title.Death_Star.equals(loc.getPartOfSystem()) || Title.Death_Star.equals(loc.getTitle())) {
                result.add(loc);
            }
        }
        return result;
    }

    /** Copy of a list in reverse left-to-right order. */
    private List<PhysicalCard> reversed(List<PhysicalCard> list) {
        List<PhysicalCard> copy = new ArrayList<PhysicalCard>(list);
        Collections.reverse(copy);
        return copy;
    }

    /** After a rearrange, each top location's zone index matches left-to-right table order. */
    private void assertIndexesMatchRow(VirtualTableScenario scn) {
        List<PhysicalCard> row = locationRow(scn);
        for (int i = 0; i < row.size(); ++i) {
            assertEquals(i, row.get(i).getLocationZoneIndex());
            for (PhysicalCard converted : scn.gameState().getConvertedLocationsUnderTopLocation(row.get(i))) {
                assertEquals(i, converted.getLocationZoneIndex());
            }
        }
    }

    /** Visual location-row columns (sites and between-sites cards). */
    private List<PhysicalCard> visualRow(VirtualTableScenario scn) {
        return scn.gameState().getVisualRowCardsInOrder();
    }

    private void assertIndexesMatchVisualRow(VirtualTableScenario scn) {
        List<PhysicalCard> row = visualRow(scn);
        for (int i = 0; i < row.size(); ++i) {
            assertEquals(i, row.get(i).getLocationZoneIndex());
        }
    }

    private LocationPlacement placementRelative(VirtualTableScenario scn, PhysicalCardImpl loc,
                                                PhysicalCard other, LocationPlacementDirection direction) {
        for (LocationPlacement cand : scn.gameState().getLocationPlacement(scn.game(), loc, null, null)) {
            if (cand.getOtherCard() != null && cand.getOtherCard().getCardId() == other.getCardId()
                    && ((direction.isRightOf() && cand.getDirection().isRightOf())
                    || (direction.isLeftOf() && cand.getDirection().isLeftOf()))) {
                return new LocationPlacement(cand.getParentSystem(), cand.getParentStarshipOrVehiclePersona(),
                        cand.getParentStarshipOrVehicleCard(), cand.getOtherCard(), direction);
            }
        }
        return null;
    }


    /**
     * Starts the generic sequential click-to-order UI as a table action.
     * Skip to Control first so DSExecuteAdHocEffect is not stolen by Activate Force.
     */
    private void beginChooseInOrder(VirtualTableScenario scn, PhysicalCardImpl source, Filter siteFilter) {
        // DSExecuteAdHocEffect always picks action index 0 (Activate Force during
        // Activate). Control typically has 0 legal actions, so the injected effect runs.
        scn.SkipToPhase(Phase.CONTROL);
        var action = new TopLevelGameTextAction(source, source.getOwner(), source.getCardId());
        action.setText("Rearrange related sites");
        scn.DSExecuteAdHocEffect(source, new ChooseAndRearrangeRelatedSitesEffect(action, source.getOwner(), siteFilter));
    }

    @Test
    public void RearrangeSitesThreeInteriorDeathStarSitesReorderAndCharactersRide() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        putAtSite(scn, warRoom, trooper);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(3, interiors.size());
        assertTrue(scn.CardsAtLocation(warRoom, trooper));

        List<PhysicalCard> newOrder = reversed(interiors);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));

        assertEquals(newOrder, interiorTops(scn, Title.Death_Star));
        assertTrue(scn.CardsAtLocation(warRoom, trooper));
        assertEquals(warRoom, trooper.getAtLocation());
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesMixedSideThreeInteriorDeathStarSitesReorder() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var trash = scn.GetLSCard("trash");
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, trash);
        putAtSite(scn, trash, trooper);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(3, interiors.size());
        assertTrue(interiors.contains(corridor));
        assertTrue(interiors.contains(warRoom));
        assertTrue(interiors.contains(trash));

        List<PhysicalCard> newOrder = reversed(interiors);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));

        assertEquals(newOrder, interiorTops(scn, Title.Death_Star));
        assertTrue(scn.CardsAtLocation(trash, trooper));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesConvertedStackStaysUnderTheSameTop() {
        var scn = GetScenario();

        var chasm = scn.GetLSStartingLocation();
        var guest = scn.GetLSCard("guest");
        var incinerator = scn.GetDSCard("incinerator");
        var lsIncinerator = scn.GetLSCard("ls-incinerator");

        scn.StartGame();

        putLocation(scn, guest);
        putLocation(scn, incinerator);
        putLocation(scn, lsIncinerator);

        assertEquals(lsIncinerator, scn.gameState().getLocationAtTopOfConvertedLocation(incinerator));
        assertEquals(Arrays.asList(incinerator), scn.gameState().getConvertedLocationsUnderTopLocation(lsIncinerator));
        assertEquals(Zone.CONVERTED_LOCATIONS, incinerator.getZone());

        List<PhysicalCard> interiors = interiorTops(scn, Title.Bespin);
        assertTrue(interiors.contains(chasm));
        assertTrue(interiors.contains(guest));
        assertTrue(interiors.contains(lsIncinerator));
        assertFalse(interiors.contains(incinerator));

        List<PhysicalCard> newOrder = reversed(interiors);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Bespin, newOrder));

        assertEquals(newOrder, interiorTops(scn, Title.Bespin));
        assertEquals(lsIncinerator, scn.gameState().getLocationAtTopOfConvertedLocation(incinerator));
        assertEquals(Arrays.asList(incinerator), scn.gameState().getConvertedLocationsUnderTopLocation(lsIncinerator));
        assertEquals(lsIncinerator.getLocationZoneIndex(), incinerator.getLocationZoneIndex());
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesVehicleAndPilotStayEmbarked() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var cloudCar = scn.GetDSCard("cloud-car");
        var pilot = scn.GetDSFiller(1);

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        putAtSite(scn, corridor, cloudCar);
        scn.BoardAsPilot(cloudCar, pilot);

        assertTrue(scn.CardsAtLocation(corridor, cloudCar));
        assertTrue(scn.IsAboardAsPilot(cloudCar, pilot));

        List<PhysicalCard> newOrder = reversed(interiorTops(scn, Title.Death_Star));
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));

        assertTrue(scn.CardsAtLocation(corridor, cloudCar));
        assertTrue(scn.IsAboardAsPilot(cloudCar, pilot));
        assertEquals(corridor, cloudCar.getAtLocation());
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesBetweenSitesEffectsStayBetweenPairedSites() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var expand = scn.GetDSCard("expand");
        var presence = scn.GetDSCard("presence");

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(3, interiors.size());
        PhysicalCardImpl left = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl mid = (PhysicalCardImpl) interiors.get(1);
        PhysicalCardImpl right = (PhysicalCardImpl) interiors.get(2);

        // Between-sites stand-in: between the current left and middle sites.
        attachEffectToSite(scn, expand, left);
        placeBetweenSites(expand, mid);
        // Between-sites stand-in: between the current middle and right sites.
        attachEffectToSite(scn, presence, mid);
        placeBetweenSites(presence, right);

        assertTrue(scn.IsAttachedTo(left, expand));
        assertEquals(mid, expand.getTargetedCard(scn.gameState(), TargetId.EFFECT_TARGET_1));
        assertTrue(scn.IsAttachedTo(mid, presence));
        assertEquals(right, presence.getTargetedCard(scn.gameState(), TargetId.EFFECT_TARGET_1));

        List<PhysicalCard> newOrder = reversed(interiors);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));

        // Reverse puts the old left site at the right end. The first between-sites
        // stand-in reattaches to the left-er of its pair (old mid) instead of
        // riding to the end.
        assertTrue(scn.IsAttachedTo(mid, expand));
        assertEquals(left, expand.getTargetedCard(scn.gameState(), TargetId.EFFECT_TARGET_1));
        // Second between-sites stand-in reattaches to the old right site, now leftmost.
        assertTrue(scn.IsAttachedTo(right, presence));
        assertEquals(mid, presence.getTargetedCard(scn.gameState(), TargetId.EFFECT_TARGET_1));

        List<PhysicalCard> after = interiorTops(scn, Title.Death_Star);
        assertEquals(newOrder, after);
        assertEquals(right, after.get(0));
        assertEquals(mid, after.get(1));
        assertEquals(left, after.get(2));
        assertFalse(scn.IsAttachedTo(left, expand));
        assertFalse(scn.IsAttachedTo(left, presence));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesZeroTargetsIsNoOpAndCannotInitiate() {
        var scn = GetScenario();

        scn.StartGame();

        List<PhysicalCard> beforeEmpty = new ArrayList<PhysicalCard>(locationRow(scn));
        assertFalse(RearrangeSites.canRearrangeInteriorSites(scn.game(), Title.Death_Star));
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, Collections.emptyList()));
        assertTrue(RearrangeSites.rearrangeInteriorSitesByPermutation(scn.game(), Title.Death_Star, Collections.emptyList()));
        assertEquals(beforeEmpty, locationRow(scn));

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        putLocation(scn, corridor);
        putLocation(scn, warRoom);

        assertTrue(RearrangeSites.canRearrangeInteriorSites(scn.game(), Title.Death_Star));
        List<PhysicalCard> before = new ArrayList<PhysicalCard>(locationRow(scn));
        List<PhysicalCard> interiorsBefore = interiorTops(scn, Title.Death_Star);

        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, Collections.emptyList()));
        assertTrue(scn.gameState().reorderTopLocationsInGroup(RearrangeSites.interiorSitesOfSystem(Title.Death_Star), Collections.emptyList()));

        assertEquals(before, locationRow(scn));
        assertEquals(interiorsBefore, interiorTops(scn, Title.Death_Star));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesSameConfigurationIsAllowed() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, interiors));
        assertEquals(interiors, interiorTops(scn, Title.Death_Star));
        assertTrue(RearrangeSites.rearrangeInteriorSitesByPermutation(scn.game(), Title.Death_Star, Arrays.asList(0, 1, 2)));
        assertEquals(interiors, interiorTops(scn, Title.Death_Star));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesIndexPermutationReordersInteriorSites() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(3, interiors.size());
        List<PhysicalCard> expected = Arrays.asList(interiors.get(2), interiors.get(0), interiors.get(1));

        assertTrue(RearrangeSites.rearrangeInteriorSitesByPermutation(scn.game(), Title.Death_Star, Arrays.asList(2, 0, 1)));

        assertEquals(expected, interiorTops(scn, Title.Death_Star));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesCaptiveStaysEscorted() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var escort = scn.GetDSCard("escort");
        var captive = scn.GetLSCard("captive");

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        putAtSite(scn, corridor, escort, captive);
        scn.CaptureCardWith(escort, captive);

        assertTrue(captive.isCaptive());
        assertEquals(escort, captive.getAttachedTo());
        assertTrue(scn.CardsAtLocation(corridor, escort));

        List<PhysicalCard> newOrder = reversed(interiorTops(scn, Title.Death_Star));
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));

        assertTrue(captive.isCaptive());
        assertEquals(escort, captive.getAttachedTo());
        assertTrue(scn.CardsAtLocation(corridor, escort));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesIsNotMovementOrDeploymentAndCannotMoveUnaffected() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var droid = scn.GetDSCard("droid");
        var bolt = scn.GetDSCard("bolt");

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        putAtSite(scn, corridor, droid);
        scn.AttachCardsTo(droid, bolt);

        assertEquals(corridor, droid.getAtLocation());
        assertTrue(scn.IsAttachedTo(droid, bolt));
        int corridorId = corridor.getCardId();
        int droidId = droid.getCardId();

        List<PhysicalCard> newOrder = reversed(interiorTops(scn, Title.Death_Star));
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));

        // Same site card, same occupant, same bolt. This is not a move or a deploy.
        assertEquals(corridorId, corridor.getCardId());
        assertEquals(droidId, droid.getCardId());
        assertEquals(corridor, droid.getAtLocation());
        assertTrue(scn.CardsAtLocation(corridor, droid));
        assertTrue(scn.IsAttachedTo(droid, bolt));
        assertEquals(Zone.LOCATIONS, corridor.getZone());
        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), droid));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesTrenchSystemAndUnrelatedSitesAreUnchanged() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var db327 = scn.GetDSCard("db327");
        var dsSystem = scn.GetDSCard("ds-system");
        var trench = scn.GetLSCard("trench");
        var marketplace = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, db327);
        putLocation(scn, dsSystem);
        putLocation(scn, trench);

        int marketplaceIndex = marketplace.getLocationZoneIndex();
        int chasmIndex = chasm.getLocationZoneIndex();
        int db327Index = db327.getLocationZoneIndex();
        int systemIndex = dsSystem.getLocationZoneIndex();
        int trenchIndex = trench.getLocationZoneIndex();
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        List<PhysicalCard> newOrder = reversed(interiors);

        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));

        assertEquals(newOrder, interiorTops(scn, Title.Death_Star));
        List<PhysicalCard> interiorsAfter = interiorTops(scn, Title.Death_Star);
        assertFalse(interiorsAfter.contains(db327));
        assertFalse(interiorsAfter.contains(dsSystem));
        assertFalse(interiorsAfter.contains(trench));
        assertFalse(interiorsAfter.contains(marketplace));
        assertFalse(interiorsAfter.contains(chasm));
        assertEquals(Zone.LOCATIONS, trench.getZone());
        assertEquals(Zone.LOCATIONS, dsSystem.getZone());
        assertEquals(Zone.LOCATIONS, marketplace.getZone());
        assertEquals(Zone.LOCATIONS, chasm.getZone());
        assertEquals(db327Index, db327.getLocationZoneIndex());
        assertEquals(systemIndex, dsSystem.getLocationZoneIndex());
        assertEquals(trenchIndex, trench.getLocationZoneIndex());
        assertEquals(marketplaceIndex, marketplace.getLocationZoneIndex());
        assertEquals(chasmIndex, chasm.getLocationZoneIndex());
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesReordersBespinInteriorSites() {
        var scn = GetScenario();

        var chasm = scn.GetLSStartingLocation();
        var guest = scn.GetLSCard("guest");
        var incinerator = scn.GetDSCard("incinerator");
        var trooper = scn.GetDSFiller(2);

        scn.StartGame();

        putLocation(scn, guest);
        putLocation(scn, incinerator);
        putAtSite(scn, guest, trooper);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Bespin);
        assertTrue(interiors.contains(chasm));
        assertTrue(interiors.contains(guest));
        assertTrue(interiors.contains(incinerator));
        assertTrue(scn.CardsAtLocation(guest, trooper));

        List<PhysicalCard> newOrder = reversed(interiors);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Bespin, newOrder));

        assertEquals(newOrder, interiorTops(scn, Title.Bespin));
        assertTrue(scn.CardsAtLocation(guest, trooper));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesInvalidOrdersThatBreakLayoutRulesAreRejected() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var db327 = scn.GetDSCard("db327");
        var marketplace = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, db327);

        List<PhysicalCard> before = new ArrayList<PhysicalCard>(deathStarRow(scn));
        List<PhysicalCard> interiorsBefore = interiorTops(scn, Title.Death_Star);

        // Docking Bay 327 is not an interior-only site, so it cannot be shuffled into that group.
        assertFalse(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star,
                Arrays.asList(db327, corridor, warRoom)));
        assertEquals(before, deathStarRow(scn));
        assertEquals(interiorsBefore, interiorTops(scn, Title.Death_Star));

        // Unrelated systems cannot be mixed into the Death Star interior group.
        assertFalse(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star,
                Arrays.asList(warRoom, marketplace)));
        assertEquals(before, deathStarRow(scn));

        // Same-group helper also rejects mixing Tatooine / Bespin / Death Star.
        assertFalse(RearrangeSites.rearrange(scn.game(), Arrays.asList(corridor, chasm)));
        assertEquals(before, deathStarRow(scn));

        // Duplicates are rejected.
        assertFalse(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star,
                Arrays.asList(corridor, corridor)));
        assertEquals(before, deathStarRow(scn));
    }

    @Test
    public void RearrangeSitesReordersTheedPalaceInteriorSites() {
        var scn = GetScenario();

        var hallway = scn.GetDSCard("hallway");
        var generator = scn.GetDSCard("generator");
        var generatorCore = scn.GetDSCard("generator-core");
        var trooper = scn.GetDSFiller(1);
        var marketplace = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();

        scn.StartGame();

        putLocation(scn, hallway);
        putLocation(scn, generator);
        putLocation(scn, generatorCore);
        putAtSite(scn, hallway, trooper);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Naboo);
        assertEquals(3, interiors.size());
        assertTrue(interiors.contains(hallway));
        assertTrue(interiors.contains(generator));
        assertTrue(interiors.contains(generatorCore));
        assertFalse(interiors.contains(marketplace));
        assertFalse(interiors.contains(chasm));
        assertTrue(scn.CardsAtLocation(hallway, trooper));

        List<PhysicalCard> newOrder = reversed(interiors);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Naboo, newOrder));

        assertEquals(newOrder, interiorTops(scn, Title.Naboo));
        assertTrue(scn.CardsAtLocation(hallway, trooper));
        assertEquals(hallway, trooper.getAtLocation());
        assertIndexesMatchRow(scn);
    }
    @Test
    public void RearrangeSitesInvalidPermutationIsRejected() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);

        List<PhysicalCard> before = interiorTops(scn, Title.Death_Star);
        assertEquals(3, before.size());

        // Wrong length is not a permutation of the current interior stacks.
        assertFalse(RearrangeSites.rearrangeInteriorSitesByPermutation(scn.game(), Title.Death_Star,
                Arrays.asList(0, 1)));
        // Duplicates are rejected.
        assertFalse(RearrangeSites.rearrangeInteriorSitesByPermutation(scn.game(), Title.Death_Star,
                Arrays.asList(0, 0, 1)));
        // Out-of-range indexes are rejected.
        assertFalse(RearrangeSites.rearrangeInteriorSitesByPermutation(scn.game(), Title.Death_Star,
                Arrays.asList(0, 1, 3)));

        assertEquals(before, interiorTops(scn, Title.Death_Star));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesPartialOrderOnlySwapsTheOccupiedSlots() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(3, interiors.size());
        PhysicalCard left = interiors.get(0);
        PhysicalCard mid = interiors.get(1);
        PhysicalCard right = interiors.get(2);

        // Asking only for the two ends swaps those stacks; the middle site stays.
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star,
                Arrays.asList(right, left)));

        List<PhysicalCard> after = interiorTops(scn, Title.Death_Star);
        assertEquals(Arrays.asList(right, mid, left), after);
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesTheedThroneRoomAndCourtyardStayOutOfInteriorRow() {
        var scn = GetScenario();

        var throne = scn.GetDSCard("throne");
        var hallway = scn.GetDSCard("hallway");
        var generator = scn.GetDSCard("generator");
        var courtyard = scn.GetDSCard("courtyard");

        scn.StartGame();

        putLocation(scn, throne);
        putLocation(scn, hallway);
        putLocation(scn, generator);
        putLocation(scn, courtyard);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Naboo);
        assertTrue(interiors.contains(hallway));
        assertTrue(interiors.contains(generator));
        assertFalse(interiors.contains(throne));
        assertFalse(interiors.contains(courtyard));

        int throneIndex = throne.getLocationZoneIndex();
        int courtyardIndex = courtyard.getLocationZoneIndex();
        List<PhysicalCard> newOrder = reversed(interiors);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Naboo, newOrder));

        assertEquals(newOrder, interiorTops(scn, Title.Naboo));
        assertFalse(interiorTops(scn, Title.Naboo).contains(throne));
        assertFalse(interiorTops(scn, Title.Naboo).contains(courtyard));
        assertEquals(throneIndex, throne.getLocationZoneIndex());
        assertEquals(courtyardIndex, courtyard.getLocationZoneIndex());
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesRelatedSitesEffectReordersInteriorSites() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        List<PhysicalCard> newOrder = reversed(interiors);
        var action = new SystemQueueAction();
        new RearrangeRelatedSitesEffect(action, RearrangeSites.interiorSitesOfSystem(Title.Death_Star), newOrder)
                .playEffect(scn.game());

        assertEquals(newOrder, interiorTops(scn, Title.Death_Star));
        assertIndexesMatchRow(scn);

        List<PhysicalCard> expected = Arrays.asList(newOrder.get(2), newOrder.get(0), newOrder.get(1));
        new RearrangeRelatedSitesEffect(new SystemQueueAction(), Title.Death_Star,
                RearrangeSites.interiorSitesOfSystem(Title.Death_Star), Arrays.asList(2, 0, 1))
                .playEffect(scn.game());
        assertEquals(expected, interiorTops(scn, Title.Death_Star));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesPlayerChoosesSitesInOrderAThenCThenB() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(3, interiors.size());
        PhysicalCardImpl a = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) interiors.get(1);
        PhysicalCardImpl c = (PhysicalCardImpl) interiors.get(2);
        List<PhysicalCard> original = new ArrayList<PhysicalCard>(interiors);

        beginChooseInOrder(scn, corridor, RearrangeSites.interiorSitesOfSystem(Title.Death_Star));

        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.CHOICE_TEXT));
        assertTrue(scn.DSHasCardChoicesAvailable(a, b, c));
        scn.DSChooseCard(a);

        assertEquals(original, interiorTops(scn, Title.Death_Star));
        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.NEXT_CHOICE_TEXT));
        assertTrue(scn.DSHasCardChoiceNotAvailable(a));
        assertTrue(scn.DSHasCardChoicesAvailable(b, c));
        scn.DSChooseCard(c);

        if (scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.NEXT_CHOICE_TEXT)) {
            scn.DSChooseCard(b);
        }

        assertEquals(Arrays.asList(a, c, b), interiorTops(scn, Title.Death_Star));
        assertIndexesMatchRow(scn);
    }
    @Test
    public void RearrangeSitesPlayerClicksInteriorSitesInLeftToRightOrder() {
        var scn = GetScenario();

        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var db327 = scn.GetDSCard("db327");
        var marketplace = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();

        scn.StartGame();

        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        putLocation(scn, db327);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(3, interiors.size());
        PhysicalCardImpl left = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl mid = (PhysicalCardImpl) interiors.get(1);
        PhysicalCardImpl right = (PhysicalCardImpl) interiors.get(2);
        List<PhysicalCard> original = new ArrayList<PhysicalCard>(interiors);
        Filter dsInteriors = RearrangeSites.interiorSitesOfSystem(Title.Death_Star);
        int db327Index = db327.getLocationZoneIndex();

        beginChooseInOrder(scn, corridor, dsInteriors);

        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.CHOICE_TEXT));
        assertEquals(3, scn.DSGetCardChoiceCount());
        assertTrue(scn.DSHasCardChoiceAvailable(left));
        assertTrue(scn.DSHasCardChoiceAvailable(mid));
        assertTrue(scn.DSHasCardChoiceAvailable(right));
        assertTrue(scn.DSHasCardChoiceNotAvailable(db327));
        assertTrue(scn.DSHasCardChoiceNotAvailable(marketplace));
        assertTrue(scn.DSHasCardChoiceNotAvailable(chasm));

        scn.DSChooseCard(right);
        assertEquals(original, interiorTops(scn, Title.Death_Star));
        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.NEXT_CHOICE_TEXT));
        assertEquals(2, scn.DSGetCardChoiceCount());
        assertTrue(scn.DSHasCardChoiceNotAvailable(right));
        assertTrue(scn.DSHasCardChoiceAvailable(left));
        assertTrue(scn.DSHasCardChoiceAvailable(mid));

        scn.DSChooseCard(mid);

        assertEquals(Arrays.asList(right, mid, left), interiorTops(scn, Title.Death_Star));
        assertEquals(db327Index, db327.getLocationZoneIndex());
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesPlayerClicksBespinInteriorSitesInLeftToRightOrder() {
        var scn = GetScenario();

        var chasm = scn.GetLSStartingLocation();
        var guest = scn.GetLSCard("guest");
        var incinerator = scn.GetDSCard("incinerator");

        scn.StartGame();

        putLocation(scn, guest);
        putLocation(scn, incinerator);

        List<PhysicalCard> interiors = interiorTops(scn, Title.Bespin);
        assertEquals(3, interiors.size());
        assertTrue(interiors.contains(chasm));
        PhysicalCardImpl a = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) interiors.get(1);
        PhysicalCardImpl c = (PhysicalCardImpl) interiors.get(2);
        List<PhysicalCard> original = new ArrayList<PhysicalCard>(interiors);
        Filter bespinInteriors = RearrangeSites.interiorSitesOfSystem(Title.Bespin);

        beginChooseInOrder(scn, incinerator, bespinInteriors);

        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.CHOICE_TEXT));
        assertEquals(3, scn.DSGetCardChoiceCount());
        assertTrue(scn.DSHasCardChoicesAvailable(a, b, c));

        scn.DSChooseCard(c);
        assertEquals(original, interiorTops(scn, Title.Bespin));
        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.NEXT_CHOICE_TEXT));
        assertTrue(scn.DSHasCardChoiceNotAvailable(c));
        assertTrue(scn.DSHasCardChoicesAvailable(a, b));

        scn.DSChooseCard(a);

        assertEquals(Arrays.asList(c, a, b), interiorTops(scn, Title.Bespin));
        assertIndexesMatchRow(scn);
    }
    @Test
    public void RearrangeSitesCentralCoreParticipatesAndConvertedDockingBayStaysOut() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var core = scn.GetDSCard("core");
        var warRoom = scn.GetDSCard("war-room");
        var db327 = scn.GetDSCard("db327");
        var lsDb327 = scn.GetLSCard("ls-db327");
        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, core);
        putLocation(scn, warRoom);
        putLocation(scn, db327);
        putLocation(scn, lsDb327);
        assertEquals(lsDb327, scn.gameState().getLocationAtTopOfConvertedLocation(db327));
        assertEquals(Arrays.asList(db327), scn.gameState().getConvertedLocationsUnderTopLocation(lsDb327));
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertTrue(interiors.contains(corridor));
        assertTrue(interiors.contains(core));
        assertTrue(interiors.contains(warRoom));
        assertFalse(interiors.contains(db327));
        assertFalse(interiors.contains(lsDb327));
        int dbIndex = lsDb327.getLocationZoneIndex();
        List<PhysicalCard> newOrder = reversed(interiors);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));
        assertEquals(newOrder, interiorTops(scn, Title.Death_Star));
        assertFalse(interiorTops(scn, Title.Death_Star).contains(lsDb327));
        assertEquals(lsDb327, scn.gameState().getLocationAtTopOfConvertedLocation(db327));
        assertEquals(Arrays.asList(db327), scn.gameState().getConvertedLocationsUnderTopLocation(lsDb327));
        assertEquals(dbIndex, lsDb327.getLocationZoneIndex());
        assertEquals(lsDb327.getLocationZoneIndex(), db327.getLocationZoneIndex());
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesAdjacencyUpdatesAfterRotation() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(3, interiors.size());
        PhysicalCard a = interiors.get(0);
        PhysicalCard b = interiors.get(1);
        PhysicalCard c = interiors.get(2);
        assertTrue(Filters.adjacentSite(a).accepts(scn.game(), b));
        assertTrue(Filters.adjacentSite(b).accepts(scn.game(), c));
        assertFalse(Filters.adjacentSite(a).accepts(scn.game(), c));
        assertTrue(RearrangeSites.rearrangeInteriorSitesByPermutation(scn.game(), Title.Death_Star, Arrays.asList(1, 2, 0)));
        assertEquals(Arrays.asList(b, c, a), interiorTops(scn, Title.Death_Star));
        assertTrue(Filters.adjacentSite(b).accepts(scn.game(), c));
        assertTrue(Filters.adjacentSite(c).accepts(scn.game(), a));
        assertFalse(Filters.adjacentSite(a).accepts(scn.game(), b));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesOneInteriorSiteCanInitiateAndKeepsOrder() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        scn.StartGame();
        putLocation(scn, corridor);
        assertTrue(RearrangeSites.canRearrangeInteriorSites(scn.game(), Title.Death_Star));
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(1, interiors.size());
        assertEquals(corridor, interiors.get(0));
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, interiors));
        assertTrue(RearrangeSites.rearrangeInteriorSitesByPermutation(scn.game(), Title.Death_Star, Arrays.asList(0)));
        assertEquals(interiors, interiorTops(scn, Title.Death_Star));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesSiteAttachedEffectThatIsNotBetweenSitesStaysPut() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var expand = scn.GetDSCard("expand");
        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        attachEffectToSite(scn, expand, warRoom);
        assertTrue(scn.IsAttachedTo(warRoom, expand));
        assertNull(expand.getTargetedCard(scn.gameState(), TargetId.EFFECT_TARGET_1));
        List<PhysicalCard> newOrder = reversed(interiorTops(scn, Title.Death_Star));
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));
        assertTrue(scn.IsAttachedTo(warRoom, expand));
        assertEquals(newOrder, interiorTops(scn, Title.Death_Star));
        assertIndexesMatchRow(scn);
    }

    @Test
    public void RearrangeSitesBetweenSitesSlotSitsInTheVisualRow() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var expand = scn.GetDSCard("expand");
        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(2, interiors.size());
        PhysicalCardImpl left = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl right = (PhysicalCardImpl) interiors.get(1);
        scn.PlaceBetweenSites(left, right, expand);

        assertEquals(Zone.BETWEEN_SITES, expand.getZone());
        assertEquals(left, scn.gameState().getBetweenSiteLeft(expand));
        assertEquals(right, scn.gameState().getBetweenSiteRight(expand));
        assertEquals(1, scn.game().getModifiersQuerying().getDistanceBetweenSites(scn.gameState(), left, right).intValue());
        assertTrue(Filters.adjacentSite(left).accepts(scn.game(), right));
        List<PhysicalCard> visual = visualRow(scn);
        int leftIdx = visual.indexOf(left);
        int gateIdx = visual.indexOf(expand);
        int rightIdx = visual.indexOf(right);
        assertTrue(leftIdx >= 0 && gateIdx >= 0 && rightIdx >= 0);
        assertEquals(leftIdx + 1, gateIdx);
        assertEquals(gateIdx + 1, rightIdx);
        assertEquals(Arrays.asList(expand), scn.gameState().getBetweenSiteCardsCrossed(left, right));
        assertIndexesMatchVisualRow(scn);
    }

    @Test
    public void RearrangeSitesNewSiteRightOfLeftKeepsGateOnTheRight() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var expand = scn.GetDSCard("expand");
        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        PhysicalCardImpl left = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl right = (PhysicalCardImpl) interiors.get(1);
        scn.PlaceBetweenSites(left, right, expand);

        LocationPlacement placement = placementRelative(scn, conference, left, LocationPlacementDirection.RIGHT_OF);
        assertNotNull(placement);
        scn.MoveLocationToTable(conference, placement);

        List<PhysicalCard> after = interiorTops(scn, Title.Death_Star);
        assertEquals(Arrays.asList(left, conference, right), after);
        assertEquals(conference, scn.gameState().getBetweenSiteLeft(expand));
        assertEquals(right, scn.gameState().getBetweenSiteRight(expand));
        List<PhysicalCard> visual = visualRow(scn);
        assertTrue(visual.indexOf(left) < visual.indexOf(conference));
        assertTrue(visual.indexOf(conference) < visual.indexOf(expand));
        assertTrue(visual.indexOf(expand) < visual.indexOf(right));
        assertIndexesMatchVisualRow(scn);
    }

    @Test
    public void RearrangeSitesNewSiteLeftOfRightKeepsGateOnTheLeft() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var expand = scn.GetDSCard("expand");
        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        PhysicalCardImpl left = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl right = (PhysicalCardImpl) interiors.get(1);
        scn.PlaceBetweenSites(left, right, expand);

        LocationPlacement placement = placementRelative(scn, conference, right, LocationPlacementDirection.LEFT_OF);
        assertNotNull(placement);
        scn.MoveLocationToTable(conference, placement);

        List<PhysicalCard> after = interiorTops(scn, Title.Death_Star);
        assertEquals(Arrays.asList(left, conference, right), after);
        assertEquals(left, scn.gameState().getBetweenSiteLeft(expand));
        assertEquals(conference, scn.gameState().getBetweenSiteRight(expand));
        List<PhysicalCard> visual = visualRow(scn);
        assertTrue(visual.indexOf(left) < visual.indexOf(expand));
        assertTrue(visual.indexOf(expand) < visual.indexOf(conference));
        assertTrue(visual.indexOf(conference) < visual.indexOf(right));
        assertIndexesMatchVisualRow(scn);
    }

    @Test
    public void RearrangeSitesBetweenSitesSlotStaysBetweenTheSamePair() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var expand = scn.GetDSCard("expand");
        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        assertEquals(3, interiors.size());
        PhysicalCardImpl left = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl mid = (PhysicalCardImpl) interiors.get(1);
        PhysicalCardImpl right = (PhysicalCardImpl) interiors.get(2);
        scn.PlaceBetweenSites(left, mid, expand);

        List<PhysicalCard> newOrder = reversed(interiors);
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, newOrder));

        assertEquals(newOrder, interiorTops(scn, Title.Death_Star));
        PhysicalCard boundLeft = scn.gameState().getBetweenSiteLeft(expand);
        PhysicalCard boundRight = scn.gameState().getBetweenSiteRight(expand);
        assertTrue((boundLeft == left && boundRight == mid) || (boundLeft == mid && boundRight == left));
        List<PhysicalCard> visual = visualRow(scn);
        int gateIdx = visual.indexOf(expand);
        assertTrue(gateIdx > visual.indexOf(boundLeft));
        assertTrue(gateIdx < visual.indexOf(boundRight));
        assertEquals(Zone.BETWEEN_SITES, expand.getZone());
        assertIndexesMatchVisualRow(scn);
        assertEquals(right, interiors.get(2));
    }

    @Test
    public void RearrangeSitesTwoBetweenSitesCardsStackAsSeparateColumns() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var expand = scn.GetDSCard("expand");
        var presence = scn.GetDSCard("presence");
        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        PhysicalCardImpl left = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl right = (PhysicalCardImpl) interiors.get(1);
        scn.PlaceBetweenSites(left, right, expand);
        scn.PlaceBetweenSites(left, right, presence);

        List<PhysicalCard> visual = visualRow(scn);
        int leftIdx = visual.indexOf(left);
        int rightIdx = visual.indexOf(right);
        assertEquals(leftIdx + 3, rightIdx);
        assertTrue(visual.subList(leftIdx + 1, rightIdx).contains(expand));
        assertTrue(visual.subList(leftIdx + 1, rightIdx).contains(presence));
        List<PhysicalCard> crossed = scn.gameState().getBetweenSiteCardsCrossed(left, right);
        assertEquals(2, crossed.size());
        assertTrue(crossed.contains(expand));
        assertTrue(crossed.contains(presence));
        assertEquals(1, scn.game().getModifiersQuerying().getDistanceBetweenSites(scn.gameState(), left, right).intValue());
        assertIndexesMatchVisualRow(scn);
    }

    @Test
    public void RearrangeSitesBetweenSitesCardsAreCrossedOnALongerPath() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("war-room");
        var conference = scn.GetDSCard("conference");
        var expand = scn.GetDSCard("expand");
        scn.StartGame();
        putLocation(scn, corridor);
        putLocation(scn, warRoom);
        putLocation(scn, conference);
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        PhysicalCardImpl a = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) interiors.get(1);
        PhysicalCardImpl c = (PhysicalCardImpl) interiors.get(2);
        scn.PlaceBetweenSites(a, b, expand);

        assertEquals(Arrays.asList(expand), scn.gameState().getBetweenSiteCardsCrossed(a, c));
        assertEquals(Arrays.asList(expand), scn.gameState().getBetweenSiteCardsCrossed(c, a));
        assertTrue(scn.gameState().getBetweenSiteCardsCrossed(b, c).isEmpty());
        assertEquals(2, scn.game().getModifiersQuerying().getDistanceBetweenSites(scn.gameState(), a, c).intValue());
        assertIndexesMatchVisualRow(scn);
    }

    @Test
    public void RearrangeSitesBetweenSitesSlotNextToDockingBayStaysThere() {
        var scn = GetScenario();
        var db327 = scn.GetDSCard("db327");
        var conference = scn.GetDSCard("conference");
        var expand = scn.GetDSCard("expand");
        scn.StartGame();
        putLocation(scn, scn.GetDSCard("corridor"));
        putLocation(scn, scn.GetDSCard("war-room"));
        putLocation(scn, db327);
        List<PhysicalCard> interiors = interiorTops(scn, Title.Death_Star);
        PhysicalCard a = interiors.get(0);
        PhysicalCard b = interiors.get(1);
        List<PhysicalCard> locations = scn.gameState().getLocationsInOrder();
        PhysicalCard nextToBay = locations.indexOf(db327) > locations.indexOf(b) ? b : a;
        scn.PlaceBetweenSites((PhysicalCardImpl) nextToBay, db327, expand);

        //test1: the slot is its own column between two location groups
        assertTrue(Filters.betweenSitesIncluding(nextToBay).accepts(scn.game(), expand)); //test1
        assertTrue(Filters.betweenSitesIncluding(db327).accepts(scn.game(), expand)); //test1
        assertEquals(Arrays.asList(expand), scn.gameState().getBetweenSiteCardsCrossed(nextToBay, db327)); //test1
        assertIndexesMatchVisualRow(scn); //test1

        //test2: after a rearrange the slot is between Docking Bay 327 and the site now beside it
        assertTrue(RearrangeSites.rearrangeInteriorSites(scn.game(), Title.Death_Star, Arrays.asList(b, a)));
        PhysicalCard nowNextToBay = nextToBay == b ? a : b;
        assertTrue(Filters.betweenSitesIncluding(nowNextToBay).accepts(scn.game(), expand)); //test2
        assertTrue(Filters.betweenSitesIncluding(db327).accepts(scn.game(), expand)); //test2
        assertIndexesMatchVisualRow(scn); //test2

        //test3: a new site in the row does not push the slot off the table
        putLocation(scn, conference);
        assertEquals(Zone.BETWEEN_SITES, expand.getZone()); //test3
        assertTrue(visualRow(scn).contains(expand)); //test3
        assertIndexesMatchVisualRow(scn); //test3
    }
}
