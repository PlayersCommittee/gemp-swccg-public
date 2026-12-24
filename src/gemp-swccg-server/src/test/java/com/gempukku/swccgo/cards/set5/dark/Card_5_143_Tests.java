package com.gempukku.swccgo.cards.set5.dark;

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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.*;

public class Card_5_143_Tests {

    private static final String REARRANGE_TEXT = "Rearrange Cloud City sites";
    private static final String UPLOAD_TEXT = "Take card into hand from Reserve Deck";

    private HashMap<String, String> lsCards() {
        return new HashMap<>() {{
            put("off-the-edge", "5_59");
                    put("luke", "1_19");
            put("platform-327", "5_83");
        }};
    }

    private HashMap<String, String> dsCards() {
        return new HashMap<>() {{
            put("heart", "5_143");
            put("chamber", "5_166");
            put("dining", "5_168");
            put("corridor", "5_171");
            put("plaza", "5_173");
            put("east-platform", "5_169");
            put("bespin", "5_164");
            put("weather-vane", "5_127");
            put("bewil", "5_92");
            put("ds-corridor", "1_284");
            put("expand", "1_215");
            put("exterior", "7_269");
        }};
    }

    /** Default LS start is Chasm Walkway (interior CC). */
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                lsCards(), dsCards(), 10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** LS start is Tibrin system - no interior Cloud City sites until we place them. */
    protected VirtualTableScenario GetScenarioNoCloudCityStart() {
        return new VirtualTableScenario(
                lsCards(), dsCards(), 10, 10,
                StartingSetup.DefaultLSSpaceSystem,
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
                scn.game(), Title.Bespin, RearrangeSites.interiorSitesOfSystem(Title.Bespin));
        assertNotNull(group);
        return new ArrayList<PhysicalCard>(group.getTopCardsInGroup());
    }

    private void prepareDeployWithForce(VirtualTableScenario scn, PhysicalCardImpl heart) {
        scn.MoveCardsToDSHand(heart);
        scn.SkipToDSTurn(Phase.DEPLOY);
    }

    private void assertInLostPile(PhysicalCardImpl card) {
        assertTrue(card.getZone() == Zone.LOST_PILE || card.getZone() == Zone.TOP_OF_LOST_PILE);
    }

    private void playRearrangeAndChooseOrder(VirtualTableScenario scn, PhysicalCardImpl heart,
                                             PhysicalCardImpl first, PhysicalCardImpl second) {
        assertTrue(scn.DSCardPlayAvailable(heart, REARRANGE_TEXT));
        scn.DSPlayCard(heart, REARRANGE_TEXT);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.CHOICE_TEXT));
        scn.DSChooseCard(first);
        if (scn.DSDecisionAvailable(ChooseAndRearrangeRelatedSitesEffect.NEXT_CHOICE_TEXT)) {
            scn.DSChooseCard(second);
        }
        scn.PassAllResponses();
    }

    @Test
    public void HeartOfTheChasmStatsAndKeywordsAreCorrect() {
        /**
         * Title: Heart Of The Chasm
         * Uniqueness: UNRESTRICTED
         * Side: Dark
         * Type: Interrupt
         * Subtype: Lost
         * Destiny: 3
         * Icons: Cloud City
         * Set: Cloud City
         * Rarity: U
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("heart").getBlueprint();

        assertEquals("Heart Of The Chasm", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertTrue(Filters.Heart_Of_The_Chasm.accepts(scn.game(), scn.GetDSCard("heart")));
    }

    @Test
    public void HeartOfTheChasmCostsOneForceWithOneInteriorCloudCitySite() {
        var scn = GetScenarioNoCloudCityStart();
        var heart = scn.GetDSCard("heart");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        putLocation(scn, chamber);
        prepareDeployWithForce(scn, heart);

        int forceBefore = scn.GetDSForcePileCount();
        assertTrue(forceBefore >= 1);
        assertTrue(scn.DSCardPlayAvailable(heart, REARRANGE_TEXT));
        scn.DSPlayCard(heart, REARRANGE_TEXT);
        scn.PassAllResponses();
        scn.PassAllResponses();

        assertEquals(forceBefore - 1, scn.GetDSForcePileCount());
        assertInLostPile(heart);
    }

    @Test
    public void HeartOfTheChasmCostsTwoForceWithTwoInteriorSitesAndRearranges() {
        var scn = GetScenarioNoCloudCityStart();
        var heart = scn.GetDSCard("heart");
        var chamber = scn.GetDSCard("chamber");
        var dining = scn.GetDSCard("dining");

        scn.StartGame();
        putLocation(scn, chamber);
        putLocation(scn, dining);
        prepareDeployWithForce(scn, heart);

        List<PhysicalCard> interiors = interiorTops(scn);
        assertEquals(2, interiors.size());
        PhysicalCardImpl a = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) interiors.get(1);

        int forceBefore = scn.GetDSForcePileCount();
        assertTrue(forceBefore >= 2);
        playRearrangeAndChooseOrder(scn, heart, b, a);

        assertEquals(forceBefore - 2, scn.GetDSForcePileCount());
        assertEquals(Arrays.asList(b, a), interiorTops(scn));
        assertInLostPile(heart);
    }

    private List<PhysicalCard> cloudCityTops(VirtualTableScenario scn) {
        List<PhysicalCard> tops = new ArrayList<PhysicalCard>();
        for (PhysicalCard location : scn.gameState().getTopLocations()) {
            if (Filters.Cloud_City_site.accepts(scn.game(), location)) tops.add(location);
        }
        tops.sort(Comparator.comparingInt(PhysicalCard::getLocationZoneIndex));
        return tops;
    }

    private void rearrange(VirtualTableScenario scn, PhysicalCardImpl heart, PhysicalCardImpl... order) {
        scn.DSPlayCard(heart, REARRANGE_TEXT);
        scn.PassAllResponses();
        for (int i = 0; i < order.length - 1; i++) {
            scn.DSChooseCard(order[i]);
        }
        scn.PassAllResponses();
    }

    @Test
    public void HeartOfTheChasmRearrangesDockingBaysAndInteriorSitesInAnyOrder() {
        var scn = GetScenarioNoCloudCityStart();
        var heart = scn.GetDSCard("heart");
        var chamber = scn.GetDSCard("chamber");
        var dining = scn.GetDSCard("dining");
        var corridor = scn.GetDSCard("corridor");
        var eastPlatform = scn.GetDSCard("east-platform");
        var platform327 = scn.GetLSCard("platform-327");
        var dsCorridor = scn.GetDSCard("ds-corridor");
        var marketplace = scn.GetDSStartingLocation();
        var trooper = scn.GetDSFiller(1);

        scn.StartGame();
        putLocation(scn, chamber);
        putLocation(scn, dining);
        putLocation(scn, eastPlatform);
        putLocation(scn, platform327);
        putLocation(scn, dsCorridor);
        scn.MoveCardsToLocation(eastPlatform, trooper);
        prepareDeployWithForce(scn, heart);
        assertEquals(4, cloudCityTops(scn).size());

        int forceBefore = scn.GetDSForcePileCount();
        scn.DSPlayCard(heart, REARRANGE_TEXT);
        scn.PassAllResponses();
        //test1: every Cloud City site may be chosen, and no other site
        assertTrue(scn.DSHasCardChoicesAvailable(chamber, dining, eastPlatform, platform327)); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(dsCorridor, marketplace)); //test1
        //test2: both docking bays may even go between interior sites
        scn.DSChooseCard(dining);
        scn.DSChooseCard(eastPlatform);
        scn.DSChooseCard(platform327);
        scn.PassAllResponses();
        assertEquals(Arrays.<PhysicalCard>asList(dining, eastPlatform, platform327, chamber), cloudCityTops(scn)); //test2
        //test3: X = 4, and cards move along
        assertEquals(forceBefore - 4, scn.GetDSForcePileCount()); //test3
        assertAtLocation(eastPlatform, trooper); //test3
        assertInLostPile(heart);

        //test4: a site deployed later may go anywhere in the new row
        scn.MoveCardsToDSHand(corridor);
        if (scn.LSDecisionAvailable("Choose Deploy action or Pass")) scn.LSPass();
        assertTrue(scn.DSDeployAvailable(corridor)); //test4
        scn.DSDeployCard(corridor);
        assertTrue(scn.DSHasCardChoicesAvailable(dining, eastPlatform, platform327, chamber)); //test4
    }

    @Test
    public void HeartOfTheChasmWithDockingBayAndExteriorSiteLeavesRoomForMoreSites() {
        var scn = GetScenarioNoCloudCityStart();
        var heart = scn.GetDSCard("heart");
        var eastPlatform = scn.GetDSCard("east-platform");
        var vane = scn.GetDSCard("exterior");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        putLocation(scn, eastPlatform);
        putLocation(scn, vane);
        prepareDeployWithForce(scn, heart);
        var tops = cloudCityTops(scn);
        assertEquals(2, tops.size());
        rearrange(scn, heart, (PhysicalCardImpl) tops.get(1), (PhysicalCardImpl) tops.get(0));
        assertEquals(Arrays.asList(tops.get(1), tops.get(0)), cloudCityTops(scn));

        scn.MoveCardsToDSHand(chamber);
        if (scn.LSDecisionAvailable("Choose Deploy action or Pass")) scn.LSPass();
        assertTrue(scn.DSDeployAvailable(chamber));
    }

    @Test
    public void HeartOfTheChasmCannotPlayRearrangeWithoutCloudCitySites() {
        var scn = GetScenarioNoCloudCityStart();
        var heart = scn.GetDSCard("heart");

        scn.StartGame();
        putLocation(scn, scn.GetDSCard("ds-corridor"));
        prepareDeployWithForce(scn, heart);
        assertFalse(scn.DSCardPlayAvailable(heart, REARRANGE_TEXT));
    }

    @Test
    public void HeartOfTheChasmCannotPlayRearrangeOutsideDeployPhase() {
        var scn = GetScenarioNoCloudCityStart();
        var heart = scn.GetDSCard("heart");
        var chamber = scn.GetDSCard("chamber");
        var dining = scn.GetDSCard("dining");

        scn.StartGame();
        putLocation(scn, chamber);
        putLocation(scn, dining);
        scn.MoveCardsToDSHand(heart);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertTrue(scn.GetDSForcePileCount() >= 2);
        assertFalse(scn.DSCardPlayAvailable(heart, REARRANGE_TEXT));
    }

    @Test
    public void HeartOfTheChasmCancelsOffTheEdgeBeingPlayed() {
        var scn = GetScenario();
        var heart = scn.GetDSCard("heart");
        var offTheEdge = scn.GetLSCard("off-the-edge");
        var luke = scn.GetLSCard("luke");
        var dining = scn.GetDSCard("dining");

        scn.StartGame();
        scn.MoveLocationToTable(dining);
        scn.MoveCardsToLocation(dining, luke);
        scn.MoveCardsToDSHand(heart);
        scn.MoveCardsToLSHand(offTheEdge);
        scn.SkipToLSTurn(Phase.CONTROL);

        int lifeForce = scn.GetLSLifeForceRemaining();
        scn.LSPlayCard(offTheEdge);
        scn.LSChooseCard(luke);
        assertTrue(scn.DSCardPlayAvailable(heart));
        scn.DSPlayCard(heart);
        scn.PassAllResponses();

        assertInLostPile(offTheEdge);
        assertInLostPile(heart);
        assertEquals(lifeForce, scn.GetLSLifeForceRemaining());
        assertTrue(scn.CardsAtLocation(dining, luke));
    }

    @Test
    public void HeartOfTheChasmUploadsWeatherVaneFromReserveDeck() {
        var scn = GetScenarioNoCloudCityStart();
        var heart = scn.GetDSCard("heart");
        var weatherVane = scn.GetDSCard("weather-vane");

        scn.StartGame();
        scn.MoveCardsToDSHand(heart);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(weatherVane);

        assertTrue(scn.DSCardPlayAvailable(heart, UPLOAD_TEXT));
        scn.DSPlayCard(heart, UPLOAD_TEXT);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(weatherVane));
        scn.DSChooseCard(weatherVane);
        scn.PassAllResponses();

        assertInHand(weatherVane);
        assertInLostPile(heart);
    }

    @Test
    public void HeartOfTheChasmMayBeTakenIntoHandByCaptainBewil() {
        var scn = GetScenario();
        var heart = scn.GetDSCard("heart");
        var bewil = scn.GetDSCard("bewil");
        var dining = scn.GetDSCard("dining");

        scn.StartGame();
        scn.MoveLocationToTable(dining);
        scn.MoveCardsToLocation(dining, bewil);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(heart);
        scn.DSUseCardAction(bewil, "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(heart));
        scn.DSChooseCard(heart);
        scn.PassAllResponses();
        assertInHand(heart);
    }

    @Test
    public void HeartOfTheChasmKeepsBetweenSitesSlotInTheVisualRow() {
        var scn = GetScenarioNoCloudCityStart();
        var heart = scn.GetDSCard("heart");
        var chamber = scn.GetDSCard("chamber");
        var dining = scn.GetDSCard("dining");
        var expand = scn.GetDSCard("expand");

        scn.StartGame();
        putLocation(scn, chamber);
        putLocation(scn, dining);
        List<PhysicalCard> interiors = interiorTops(scn);
        assertEquals(2, interiors.size());
        PhysicalCardImpl a = (PhysicalCardImpl) interiors.get(0);
        PhysicalCardImpl b = (PhysicalCardImpl) interiors.get(1);
        scn.PlaceBetweenSites(a, b, expand);
        assertEquals(Zone.BETWEEN_SITES, expand.getZone());

        prepareDeployWithForce(scn, heart);
        playRearrangeAndChooseOrder(scn, heart, b, a);

        assertEquals(Zone.BETWEEN_SITES, expand.getZone());
        PhysicalCard left = scn.gameState().getBetweenSiteLeft(expand);
        PhysicalCard right = scn.gameState().getBetweenSiteRight(expand);
        assertTrue((left == a && right == b) || (left == b && right == a));
        List<PhysicalCard> visual = scn.gameState().getVisualRowCardsInOrder();
        int gateIdx = visual.indexOf(expand);
        assertTrue(gateIdx > visual.indexOf(left));
        assertTrue(gateIdx < visual.indexOf(right));
        assertInLostPile(heart);
    }
}
