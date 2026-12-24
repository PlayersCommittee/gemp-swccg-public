package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.LocationPlacementDirection;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.BlowAwayEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_015_Tests {

    private static final String INSERT = "Insert face up in your Reserve Deck";
    private static final String BETWEEN_SITES = "Deploy between two mobile sites";

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "5_15");
                    put("secondEffect", "5_15");
                    put("ownCharacter", "1_19");
                    put("jungle", "4_86");
                    put("revolution", "1_62");
                }},
                new HashMap<>() {{
                    put("opponentCharacter", "1_168");
                    put("secondCharacter", "1_194");
                    put("vehicle", "1_310");
                    put("liftTube", "1_308");
                    put("alter", "1_234");
                    put("opponentInsert", "1_208");
                    put("relocator", "5_156");
                    put("corridor", "1_284");
                    put("warRoom", "1_287");
                    put("conference", "2_144");
                    put("deathStar", "2_143");
                    put("casino", "7_269");
                    put("plaza", "7_270");
                    put("cave", "4_158");
                }},
                30,
                30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void PutLocationsOnTable(VirtualTableScenario scn, PhysicalCardImpl... locations) {
        for (PhysicalCardImpl location : locations) {
            scn.MoveLocationToTable(location);
        }
    }

    private void DeployBetween(VirtualTableScenario scn, PhysicalCardImpl effect, PhysicalCardImpl site, PhysicalCardImpl otherSite) {
        scn.LSPlayCard(effect, BETWEEN_SITES);
        scn.LSChooseCard(site);
        scn.LSChooseCard(otherSite);
        scn.PassAllResponses();
        assertInZone(Zone.BETWEEN_SITES, effect);
    }

    /** Cards of the location row from left to right that lie between (and include) the given sites. */
    private List<PhysicalCard> RowBetween(VirtualTableScenario scn, PhysicalCard left, PhysicalCard right) {
        List<PhysicalCard> row = scn.gameState().getVisualRowCardsInOrder();
        return row.subList(row.indexOf(left), row.indexOf(right) + 1);
    }

    @Test
    public void AccessDeniedStatsAndKeywordsAreCorrect() {
        /**
         * Title: Access Denied
         * Uniqueness: Unrestricted
         * Side: Light
         * Type: Effect
         * Destiny: 4
         * Icons: Cloud City, Effect
         * Game Text: Insert face up in your Reserve Deck. When Effect reaches top it is lost, along with all opponent's
         *            'insert' cards there. Reshuffle. (Immune to Alter.) OR Deploy between two mobile sites. Opponent's
         *            characters may pass only if aboard a Lift Tube or opponent uses +1 Force each.
         * Set: Cloud City
         * Rarity: C
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals(Title.Access_Denied, card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void AccessDeniedInsertsIntoYourReserveDeckAndMayNotBeAlteredThere() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var ownCharacter = scn.GetLSCard("ownCharacter");
        var opponentCharacter = scn.GetDSCard("opponentCharacter");
        var alter = scn.GetDSCard("alter");

        scn.StartGame();
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), opponentCharacter);

        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        int reserveDeck = scn.gameState().getReserveDeckSize(scn.LS);
        scn.LSPlayCard(effect, INSERT);
        scn.PassAllResponses();

        //test1: in own Reserve Deck, as an 'insert' card that is not a unit of Force, for free
        assertTrue(scn.gameState().getReserveDeck(scn.LS, false).contains(effect));
        assertTrue(effect.isInserted());
        assertEquals(reserveDeck, scn.gameState().getReserveDeckSize(scn.LS));
        assertEquals(force, scn.GetLSForcePileCount());
        //test2: nothing for Alter to target
        assertFalse(scn.DSCardPlayAvailable(alter));
    }

    @Test
    public void AccessDeniedIsLostWithOpponentsInsertCardsWhenItReachesTopOfReserveDeck() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var ownOtherInsert = scn.GetLSCard("secondEffect");
        var opponentInsert = scn.GetDSCard("opponentInsert");
        var ordinaryCard = scn.GetLSCard("ownCharacter");

        scn.StartGame();
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(ownOtherInsert, ordinaryCard, opponentInsert, effect);
        ownOtherInsert.setInserted(true);
        opponentInsert.setInserted(true);
        effect.setInserted(true);

        scn.SkipToPhase(Phase.BATTLE);

        //test1: the Effect and the opponent's 'insert' card are lost, each to its owner's Lost Pile
        assertInZone(Zone.LOST_PILE, effect);
        assertInZone(Zone.LOST_PILE, opponentInsert);
        assertTrue(scn.GetLSLostPile().contains(effect));
        assertTrue(scn.GetDSLostPile().contains(opponentInsert));
        //test2: your own 'insert' card and ordinary cards stay
        assertTrue(scn.gameState().getReserveDeck(scn.LS, false).contains(ownOtherInsert));
        assertTrue(ownOtherInsert.isInserted());
        assertTrue(scn.GetLSReserveDeck().contains(ordinaryCard));
    }

    @Test
    public void AccessDeniedDeploysBetweenTheTwoChosenMobileSites() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom, conference);
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSPlayCard(effect, BETWEEN_SITES);
        //test1: only mobile sites may be chosen, and the second must be adjacent to the first
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.LSChooseCard(conference);
        assertTrue(scn.LSHasCardChoiceAvailable(warRoom));
        assertFalse(scn.LSHasCardChoiceAvailable(corridor));
        scn.LSChooseCard(warRoom);
        scn.PassAllResponses();

        //test2: it takes its own slot between those sites, which stay adjacent
        assertInZone(Zone.BETWEEN_SITES, effect);
        assertEquals(3, RowBetween(scn, scn.gameState().getBetweenSiteLeft(effect), scn.gameState().getBetweenSiteRight(effect)).size());
        assertTrue(Arrays.asList(warRoom, conference).contains(scn.gameState().getBetweenSiteLeft(effect)));
        assertTrue(Arrays.asList(warRoom, conference).contains(scn.gameState().getBetweenSiteRight(effect)));
        assertTrue(scn.IsAdjacentTo(warRoom, conference));
        //test3: it is on neither site
        assertFalse(scn.GetCardsAtLocation(warRoom).contains(effect));
        assertFalse(scn.GetCardsAtLocation(conference).contains(effect));
    }

    @Test
    public void AccessDeniedNeedsTwoAdjacentMobileSites() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var corridor = scn.GetDSCard("corridor");
        var jungle = scn.GetLSCard("jungle");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        //one Death Star site, one Cloud City site (already on table) and two Dagobah sites
        PutLocationsOnTable(scn, corridor, jungle, cave);
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.LSCardPlayAvailable(effect, INSERT));
        assertFalse(scn.LSCardPlayAvailable(effect, BETWEEN_SITES));
    }

    @Test
    public void AccessDeniedBetweenSitesMayBeAltered() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var opponentCharacter = scn.GetDSCard("opponentCharacter");
        var alter = scn.GetDSCard("alter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToDSHand(alter);
        scn.MoveCardsToLocation(corridor, opponentCharacter);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.PrepareDSDestiny(1);
        assertTrue(scn.DSCardPlayAvailable(alter));
        scn.DSPlayCard(alter);
        scn.DSChooseCard(effect);
        scn.DSChooseCard(opponentCharacter);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, effect);
        List<PhysicalCard> row = scn.gameState().getVisualRowCardsInOrder();
        assertFalse(row.contains(effect));
        assertEquals(1, Math.abs(row.indexOf(corridor) - row.indexOf(warRoom)));
    }

    @Test
    public void AccessDeniedOpponentsCharacterUsesOneExtraForceToPassInEitherDirection() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var opponentCharacter = scn.GetDSCard("opponentCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom, conference);
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToLocation(corridor, opponentCharacter);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        //test1: passing costs 1 + 1
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(opponentCharacter, warRoom);
        scn.PassAllResponses();
        assertAtLocation(warRoom, opponentCharacter);
        assertEquals(force - 2, scn.GetDSForcePileCount());

        //test2: back again costs the same
        scn.SkipToDSTurn(Phase.MOVE);
        force = scn.GetDSForcePileCount();
        scn.DSMoveCard(opponentCharacter, corridor);
        scn.PassAllResponses();
        assertAtLocation(corridor, opponentCharacter);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void AccessDeniedOpponentsCharacterMayNotPassWithoutTheExtraForce() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var opponentCharacter = scn.GetDSCard("opponentCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToLocation(corridor, opponentCharacter);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseForceCheat(scn.GetDSForcePileCount() - 1);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSMoveAvailable(opponentCharacter));
    }

    @Test
    public void AccessDeniedDoesNotAffectMovesThatDoNotPassIt() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var opponentCharacter = scn.GetDSCard("opponentCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom, conference);
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToLocation(warRoom, opponentCharacter);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(opponentCharacter, conference);
        scn.PassAllResponses();
        assertAtLocation(conference, opponentCharacter);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void AccessDeniedYourCharacterPassesForTheNormalCost() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var ownCharacter = scn.GetLSCard("ownCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToLocation(corridor, ownCharacter);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(ownCharacter, warRoom);
        scn.PassAllResponses();
        assertAtLocation(warRoom, ownCharacter);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void AccessDeniedCharactersAboardLiftTubePassForTheNormalCost() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var opponentCharacter = scn.GetDSCard("opponentCharacter");
        var liftTube = scn.GetDSCard("liftTube");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToLocation(corridor, liftTube);
        scn.BoardAsPassenger(liftTube, opponentCharacter);
        scn.SkipToDSTurn(Phase.MOVE);
        float normalCost = scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), liftTube, corridor, warRoom, false, 0);

        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(liftTube, warRoom);
        scn.PassAllResponses();
        assertAtLocation(warRoom, liftTube);
        assertTrue(scn.IsAboardAsPassenger(liftTube, opponentCharacter));
        assertEquals(force - normalCost, scn.GetDSForcePileCount(), scn.epsilon);
    }

    @Test
    public void AccessDeniedEachOpponentsCharacterAboardAnotherVehicleUsesOneExtraForce() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var opponentCharacter = scn.GetDSCard("opponentCharacter");
        var secondCharacter = scn.GetDSCard("secondCharacter");
        var vehicle = scn.GetDSCard("vehicle");
        var casino = scn.GetDSCard("casino");
        var plaza = scn.GetDSCard("plaza");

        scn.StartGame();
        PutLocationsOnTable(scn, casino, plaza);
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToLocation(casino, vehicle);
        scn.BoardAsPilot(vehicle, opponentCharacter);
        scn.BoardAsPassenger(vehicle, secondCharacter);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, casino, plaza);

        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(vehicle, plaza);
        scn.PassAllResponses();
        assertAtLocation(plaza, vehicle);
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void AccessDeniedTwoCopiesOnTheSamePathAreNotCumulative() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var secondEffect = scn.GetLSCard("secondEffect");
        var opponentCharacter = scn.GetDSCard("opponentCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom, conference);
        scn.MoveCardsToLSHand(effect, secondEffect);
        scn.MoveCardsToLocation(corridor, opponentCharacter);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);
        scn.DSPass();
        DeployBetween(scn, secondEffect, warRoom, conference);
        assertEquals(2, scn.gameState().getBetweenSiteCardsCrossed(corridor, conference).size());

        //test1: one move past both copies: 1 + 1
        assertEquals(2, scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), opponentCharacter, corridor, conference, false, 0), scn.epsilon);
        //test2: the copy on the other side does not add to a move that passes only one
        assertEquals(2, scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), opponentCharacter, warRoom, conference, false, 0), scn.epsilon);
    }

    @Test
    public void AccessDeniedBetweenSitesMayNotBeRelocatedAsIfOnALocation() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var relocator = scn.GetDSCard("relocator");
        var revolution = scn.GetLSCard("revolution");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToLSHand(effect);
        scn.MoveCardsToDSHand(relocator);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(relocator));

        scn.AttachCardsTo(corridor, revolution);
        scn.DSPass();
        scn.LSPass();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(relocator));
        scn.DSPlayCard(relocator);
        assertFalse(scn.DSHasCardChoiceAvailable(effect));
    }

    @Test
    public void AccessDeniedKeepsItsSideWhenSiteDeploysNextToIt() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);
        PhysicalCard left = scn.gameState().getBetweenSiteLeft(effect);
        PhysicalCard right = scn.gameState().getBetweenSiteRight(effect);

        scn.MoveLocationToTable(conference, PlacementLeftOf(scn, conference, right));

        assertEquals(Arrays.asList(left, effect, conference, right), RowBetween(scn, left, right));
        assertEquals(conference, scn.gameState().getBetweenSiteRight(effect));
        assertInZone(Zone.BETWEEN_SITES, effect);
    }

    private LocationPlacement PlacementLeftOf(VirtualTableScenario scn, PhysicalCardImpl location, PhysicalCard other) {
        LocationPlacement found = null;
        for (LocationPlacement placement : scn.gameState().getLocationPlacement(scn.game(), location, null, null)) {
            if (placement.getOtherCard() == other && placement.getDirection().isLeftOf()) {
                found = new LocationPlacement(placement.getParentSystem(), placement.getParentStarshipOrVehiclePersona(),
                        placement.getParentStarshipOrVehicleCard(), other, LocationPlacementDirection.LEFT_OF);
            }
        }
        return found;
    }

    @Test
    public void AccessDeniedIsLostWhenRelatedSystemIsBlownAway() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("effect");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var deathStar = scn.GetDSCard("deathStar");

        scn.StartGame();
        PutLocationsOnTable(scn, deathStar, corridor, warRoom);
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(deathStar, new BlowAwayEffect(new TopLevelGameTextAction(deathStar, scn.DS, deathStar.getCardId()), deathStar));
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.PlayerDecided(scn.GetDecidingPlayer(), scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId").getFirst());
        scn.PassAllResponses();

        assertTrue(deathStar.isBlownAway());
        assertInZone(Zone.LOST_PILE, corridor, warRoom);
        assertInZone(Zone.LOST_PILE, effect);
        assertTrue(scn.GetLSLostPile().contains(effect));
    }
}
