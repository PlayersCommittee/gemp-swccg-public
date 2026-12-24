package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.LocationPlacementDirection;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_8_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
            new HashMap<>() {{
                put("rescue", "8_49");
                put("sentry", "8_11"); // Ewok Sentry (scout)
                put("spearman", "8_12"); // Ewok Spearman (not scout)
                put("tribesman", "8_13"); // Ewok Tribesman
                put("paploo", "8_24"); // Paploo (scout)
                put("romba", "8_26"); // Romba (scout)
                put("rebel", "1_28"); // Rebel Trooper (captive / presence)
                put("luke", "1_19");
                put("farm", "1_132");
                put("landspeeder", "1_149");
            }},
            new HashMap<>() {{
                put("escort", "1_194"); // Stormtrooper
                put("tarkin", "1_179");
                put("sense", "1_267"); // Sense
                put("vader", "1_168"); // Darth Vader (high ability for Sense)
                put("cantina", "1_290"); // Tatooine: Cantina (adjacent to Marketplace)
                put("dockingBay", "1_291"); // Tatooine: Docking Bay 94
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
    public void EwokRescueStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rescue").getBlueprint();

        assertEquals("Ewok Rescue", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAN_RELEASE_CAPTIVES);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    /**
     * Light Side's control phase with an escorted Rebel Trooper at Marketplace and the given Ewoks present.
     */
    private void SetupCaptive(VirtualTableScenario scn, PhysicalCardImpl escort, PhysicalCardImpl... ewoks) {
        var marketplace = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.MoveCardsToLocation(marketplace, escort, scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(marketplace, ewoks);
        scn.CaptureCardWith(escort, scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);
    }

    private void PlayRescueForCaptive(VirtualTableScenario scn, PhysicalCardImpl ewok, int destiny) {
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        scn.LSChooseCard(ewok);
        scn.LSChooseCard(scn.GetLSCard("rebel"));
        scn.PrepareLSDestiny(destiny);
        scn.PassAllResponses();
    }

    @Test
    public void EwokRescueReleasesCaptiveWhenDestinyExceedsEscortsDefenseValue() {
        var scn = GetScenario();
        var spearman = scn.GetLSCard("spearman");
        var rebel = scn.GetLSCard("rebel");
        var escort = scn.GetDSCard("escort");

        SetupCaptive(scn, escort, spearman);
        assertEquals(1, scn.GetDefense(escort));
        PlayRescueForCaptive(scn, spearman, 2);
        scn.LSChooseRally();
        scn.PassAllResponses();

        assertFalse(rebel.isCaptive());
        assertAtLocation(scn.GetDSStartingLocation(), rebel, escort, spearman);
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("rescue")));
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void EwokRescueDoesNotReleaseCaptiveWhenDestinyEqualsEscortsDefenseValue() {
        var scn = GetScenario();
        var spearman = scn.GetLSCard("spearman");
        var rebel = scn.GetLSCard("rebel");
        var escort = scn.GetDSCard("escort");

        SetupCaptive(scn, escort, spearman);
        PlayRescueForCaptive(scn, spearman, 1);

        assertTrue(rebel.isCaptive());
        assertEquals(escort, rebel.getEscort());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("rescue"));
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void EwokRescueAddsTwoToDestinyForScout() {
        var scn = GetScenario();
        var sentry = scn.GetLSCard("sentry");
        var rebel = scn.GetLSCard("rebel");
        var tarkin = scn.GetDSCard("tarkin");

        SetupCaptive(scn, tarkin, sentry);
        assertEquals(3, scn.GetDefense(tarkin));
        PlayRescueForCaptive(scn, sentry, 2);
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertFalse(rebel.isCaptive());
    }

    @Test
    public void EwokRescueAddsOnlyTwoToDestinyForScout() {
        var scn = GetScenario();
        var sentry = scn.GetLSCard("sentry");
        var rebel = scn.GetLSCard("rebel");

        SetupCaptive(scn, scn.GetDSCard("tarkin"), sentry);
        PlayRescueForCaptive(scn, sentry, 1);
        assertTrue(rebel.isCaptive());
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void EwokRescueLetsYouChooseWhichEwokAttemptsTheRescue() {
        var scn = GetScenario();
        var spearman = scn.GetLSCard("spearman");
        var sentry = scn.GetLSCard("sentry");
        var rebel = scn.GetLSCard("rebel");

        SetupCaptive(scn, scn.GetDSCard("tarkin"), spearman, sentry);
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        assertTrue(scn.LSHasCardChoicesAvailable(spearman, sentry));
        scn.LSChooseCard(spearman);
        scn.LSChooseCard(rebel);
        scn.PrepareLSDestiny(2);
        scn.PassAllResponses();

        // the chosen Ewok is not a scout, so 2 does not exceed 3
        assertTrue(rebel.isCaptive());
    }

    @Test
    public void EwokRescueNotPlayableWithoutEwokPresentWithCaptive() {
        var scn = GetScenario();
        SetupCaptive(scn, scn.GetDSCard("escort"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("spearman"));
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("rescue")));
    }

    @Test
    public void EwokRescuePlayableDuringOpponentsTurn() {
        var scn = GetScenario();
        SetupCaptive(scn, scn.GetDSCard("escort"), scn.GetLSCard("spearman"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("rescue")));
    }

    @Test
    public void EwokRescueSensedLeavesCaptiveWithEscort() {
        var scn = GetScenario();
        var sense = scn.GetDSCard("sense");
        var vader = scn.GetDSCard("vader");
        var rebel = scn.GetLSCard("rebel");
        var spearman = scn.GetLSCard("spearman");

        SetupCaptive(scn, scn.GetDSCard("escort"), spearman);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.MoveCardsToDSHand(sense);
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        scn.LSChooseCard(spearman);
        scn.LSChooseCard(rebel);
        scn.PrepareLSDestiny(7);
        scn.PrepareDSDestiny(3);
        scn.DSPlayCard(sense);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();

        assertTrue(rebel.isCaptive());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("rescue"));
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    /**
     * Dark Side is about to battle Romba and a Rebel Trooper at Marketplace; Tatooine: Docking Bay 94 is next door.
     */
    private void SetupDefendedBattle(VirtualTableScenario scn, PhysicalCardImpl... atDockingBay) {
        var marketplace = scn.GetDSStartingLocation();
        var dockingBay = scn.GetDSCard("dockingBay");
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.MoveLocationToTable(dockingBay);
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("romba"), scn.GetLSCard("rebel"), scn.GetDSCard("escort"));
        scn.MoveCardsToLocation(dockingBay, atDockingBay);
        scn.SkipToPhase(Phase.BATTLE);
    }

    @Test
    public void EwokRescueMovesThreeEwoksFromOneExteriorSiteForFreeAndNoFourth() {
        var scn = GetScenario();
        var spearman = scn.GetLSCard("spearman");
        var tribesman = scn.GetLSCard("tribesman");
        var paploo = scn.GetLSCard("paploo");
        var sentry = scn.GetLSCard("sentry");
        var romba = scn.GetLSCard("romba");
        var luke = scn.GetLSCard("luke");
        var marketplace = scn.GetDSStartingLocation();
        var dockingBay = scn.GetDSCard("dockingBay");

        SetupDefendedBattle(scn, spearman, tribesman, paploo, sentry, luke);
        scn.LSActivateForceCheat(3);
        int forcePile = scn.GetLSForcePileCount();
        scn.DSInitiateBattle(marketplace);

        scn.LSPlayCard(scn.GetLSCard("rescue"));
        assertTrue(scn.LSHasCardChoicesAvailable(spearman, tribesman, paploo, sentry));
        assertTrue(scn.LSHasCardChoicesNotAvailable(romba, luke));
        scn.LSChooseCard(spearman);
        scn.PassAllResponses();
        assertAtLocation(marketplace, spearman);

        assertTrue(scn.LSHasCardChoicesAvailable(tribesman, paploo, sentry));
        scn.LSChooseCard(tribesman);
        scn.PassAllResponses();
        scn.LSChooseCard(paploo);
        scn.PassAllResponses();

        assertTrue(scn.IsParticipatingInBattle(romba, spearman, tribesman, paploo));
        assertAtLocation(dockingBay, sentry, luke);
        assertEquals(forcePile, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("rescue"));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void EwokRescueMayMoveFewerThanThreeEwoks() {
        var scn = GetScenario();
        var spearman = scn.GetLSCard("spearman");
        var tribesman = scn.GetLSCard("tribesman");
        var marketplace = scn.GetDSStartingLocation();
        var dockingBay = scn.GetDSCard("dockingBay");

        SetupDefendedBattle(scn, spearman, tribesman);
        scn.DSInitiateBattle(marketplace);
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        scn.LSChooseCard(spearman);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(tribesman));
        scn.LSPass();
        scn.PassAllResponses();

        assertTrue(scn.IsParticipatingInBattle(spearman));
        assertAtLocation(dockingBay, tribesman);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void EwokRescueEwoksMustAllComeFromTheSameSite() {
        var scn = GetScenario();
        var spearman = scn.GetLSCard("spearman");
        var tribesman = scn.GetLSCard("tribesman");
        var marketplace = scn.GetDSStartingLocation();
        var farm = scn.GetLSCard("farm");

        SetupDefendedBattle(scn, spearman);
        // the farm goes on the other side of Marketplace
        scn.RemoveCardZone(farm);
        var placement = scn.gameState().getLocationPlacement(scn.game(), farm, null, null).getFirst();
        placement.setDirection(LocationPlacementDirection.RIGHT_OF);
        scn.gameState().addLocationToTable(scn.game(), farm, placement);
        assertTrue(scn.IsAdjacentTo(farm, marketplace));
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("dockingBay"), marketplace));
        scn.MoveCardsToLocation(farm, tribesman);
        scn.DSInitiateBattle(marketplace);

        scn.LSPlayCard(scn.GetLSCard("rescue"));
        assertTrue(scn.LSHasCardChoicesAvailable(spearman, tribesman));
        scn.LSChooseCard(tribesman);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(tribesman));
        assertAtLocation(scn.GetDSCard("dockingBay"), spearman);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void EwokRescueDoesNotMoveEwoksFromInteriorSite() {
        var scn = GetScenario();
        var marketplace = scn.GetDSStartingLocation();
        var cantina = scn.GetDSCard("cantina");

        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("rescue"));
        scn.MoveLocationToTable(cantina);
        assertTrue(scn.IsAdjacentTo(cantina, marketplace));
        scn.MoveCardsToLocation(marketplace, scn.GetLSCard("romba"), scn.GetLSCard("rebel"), scn.GetDSCard("escort"));
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("spearman"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void EwokRescueNotPlayableToReactWithoutDefendingEwok() {
        var scn = GetScenario();
        var marketplace = scn.GetDSStartingLocation();
        SetupDefendedBattle(scn, scn.GetLSCard("spearman"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("romba"));
        scn.DSInitiateBattle(marketplace);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void EwokRescueNotPlayableToReactToBattleYouInitiated() {
        var scn = GetScenario();
        var marketplace = scn.GetDSStartingLocation();
        SetupDefendedBattle(scn, scn.GetLSCard("spearman"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(marketplace);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("rescue")));
    }

    @Test
    public void EwokRescueEwokMayDisembarkThenReact() {
        var scn = GetScenario();
        var spearman = scn.GetLSCard("spearman");
        var luke = scn.GetLSCard("luke");
        var landspeeder = scn.GetLSCard("landspeeder");
        var marketplace = scn.GetDSStartingLocation();
        var dockingBay = scn.GetDSCard("dockingBay");

        SetupDefendedBattle(scn, landspeeder);
        scn.BoardAsPilot(landspeeder, luke);
        scn.BoardAsPassenger(landspeeder, spearman);
        scn.DSInitiateBattle(marketplace);
        scn.LSPlayCard(scn.GetLSCard("rescue"));
        scn.LSChooseCard(spearman);
        scn.PassAllResponses();
        scn.LSChooseAction("Disembark");
        scn.PassAllResponses();

        assertTrue(scn.IsParticipatingInBattle(spearman));
        assertTrue(scn.IsAboardAsPilot(landspeeder, luke));
        assertAtLocation(dockingBay, landspeeder);
    }
}
