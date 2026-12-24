package com.gempukku.swccgo.cards.set5.dark;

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

public class Card_5_122_Tests {

    private static final String INSERT = "Insert face up in your Reserve Deck";
    private static final String BETWEEN_SITES = "Deploy between two mobile sites";

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("opponentCharacter", "1_19");
                    put("secondCharacter", "1_28");
                    put("vehicle", "7_153");
                    put("liftTube", "1_148");
                    put("alter", "1_71");
                    put("opponentInsert", "1_42");
                    put("relocator", "4_52");
                    put("jungle", "4_86");
                    put("revolution", "1_62");
                }},
                new HashMap<>() {{
                    put("effect", "5_122");
                    put("secondEffect", "5_122");
                    put("ownCharacter", "1_168");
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
        scn.DSPlayCard(effect, BETWEEN_SITES);
        scn.DSChooseCard(site);
        scn.DSChooseCard(otherSite);
        scn.PassAllResponses();
        assertInZone(Zone.BETWEEN_SITES, effect);
    }

    /** Cards of the location row from left to right that lie between (and include) the given sites. */
    private List<PhysicalCard> RowBetween(VirtualTableScenario scn, PhysicalCard left, PhysicalCard right) {
        List<PhysicalCard> row = scn.gameState().getVisualRowCardsInOrder();
        return row.subList(row.indexOf(left), row.indexOf(right) + 1);
    }

    @Test
    public void RestrictedAccessStatsAndKeywordsAreCorrect() {
        /**
         * Title: Restricted Access
         * Uniqueness: Unrestricted
         * Side: Dark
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
        var card = scn.GetDSCard("effect").getBlueprint();

        assertEquals(Title.Restricted_Access, card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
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
    public void RestrictedAccessInsertsIntoYourReserveDeckAndMayNotBeAlteredThere() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var ownCharacter = scn.GetDSCard("ownCharacter");
        var opponentCharacter = scn.GetLSCard("opponentCharacter");
        var alter = scn.GetLSCard("alter");

        scn.StartGame();
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), opponentCharacter);

        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        int reserveDeck = scn.gameState().getReserveDeckSize(scn.DS);
        scn.DSPlayCard(effect, INSERT);
        scn.PassAllResponses();

        //test1: in own Reserve Deck, as an 'insert' card that is not a unit of Force, for free
        assertTrue(scn.gameState().getReserveDeck(scn.DS, false).contains(effect));
        assertTrue(effect.isInserted());
        assertEquals(reserveDeck, scn.gameState().getReserveDeckSize(scn.DS));
        assertEquals(force, scn.GetDSForcePileCount());
        //test2: nothing for Alter to target
        assertFalse(scn.LSCardPlayAvailable(alter));
    }

    @Test
    public void RestrictedAccessIsLostWithOpponentsInsertCardsWhenItReachesTopOfReserveDeck() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var ownOtherInsert = scn.GetDSCard("secondEffect");
        var opponentInsert = scn.GetLSCard("opponentInsert");
        var ordinaryCard = scn.GetDSCard("ownCharacter");

        scn.StartGame();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(ownOtherInsert, ordinaryCard, opponentInsert, effect);
        ownOtherInsert.setInserted(true);
        opponentInsert.setInserted(true);
        effect.setInserted(true);

        scn.SkipToPhase(Phase.BATTLE);

        //test1: the Effect and the opponent's 'insert' card are lost, each to its owner's Lost Pile
        assertInZone(Zone.LOST_PILE, effect);
        assertInZone(Zone.LOST_PILE, opponentInsert);
        assertTrue(scn.GetDSLostPile().contains(effect));
        assertTrue(scn.GetLSLostPile().contains(opponentInsert));
        //test2: your own 'insert' card and ordinary cards stay
        assertTrue(scn.gameState().getReserveDeck(scn.DS, false).contains(ownOtherInsert));
        assertTrue(ownOtherInsert.isInserted());
        assertTrue(scn.GetDSReserveDeck().contains(ordinaryCard));
    }

    @Test
    public void RestrictedAccessDeploysBetweenTheTwoChosenMobileSites() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom, conference);
        scn.MoveCardsToDSHand(effect);
        scn.SkipToDSTurn(Phase.DEPLOY);

        scn.DSPlayCard(effect, BETWEEN_SITES);
        //test1: only mobile sites may be chosen, and the second must be adjacent to the first
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(conference);
        assertTrue(scn.DSHasCardChoiceAvailable(warRoom));
        assertFalse(scn.DSHasCardChoiceAvailable(corridor));
        scn.DSChooseCard(warRoom);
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
    public void RestrictedAccessNeedsTwoAdjacentMobileSites() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var corridor = scn.GetDSCard("corridor");
        var jungle = scn.GetLSCard("jungle");
        var cave = scn.GetDSCard("cave");

        scn.StartGame();
        //one Death Star site, one Cloud City site (already on table) and two Dagobah sites
        PutLocationsOnTable(scn, corridor, jungle, cave);
        scn.MoveCardsToDSHand(effect);
        scn.SkipToDSTurn(Phase.DEPLOY);

        assertTrue(scn.DSCardPlayAvailable(effect, INSERT));
        assertFalse(scn.DSCardPlayAvailable(effect, BETWEEN_SITES));
    }

    @Test
    public void RestrictedAccessBetweenSitesMayBeAltered() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var opponentCharacter = scn.GetLSCard("opponentCharacter");
        var alter = scn.GetLSCard("alter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLSHand(alter);
        scn.MoveCardsToLocation(corridor, opponentCharacter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.PrepareLSDestiny(1);
        assertTrue(scn.LSCardPlayAvailable(alter));
        scn.LSPlayCard(alter);
        scn.LSChooseCard(effect);
        scn.LSChooseCard(opponentCharacter);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, effect);
        List<PhysicalCard> row = scn.gameState().getVisualRowCardsInOrder();
        assertFalse(row.contains(effect));
        assertEquals(1, Math.abs(row.indexOf(corridor) - row.indexOf(warRoom)));
    }

    @Test
    public void RestrictedAccessOpponentsCharacterUsesOneExtraForceToPassInEitherDirection() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var opponentCharacter = scn.GetLSCard("opponentCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom, conference);
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLocation(corridor, opponentCharacter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        //test1: passing costs 1 + 1
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(opponentCharacter, warRoom);
        scn.PassAllResponses();
        assertAtLocation(warRoom, opponentCharacter);
        assertEquals(force - 2, scn.GetLSForcePileCount());

        //test2: back again costs the same
        scn.SkipToLSTurn(Phase.MOVE);
        force = scn.GetLSForcePileCount();
        scn.LSMoveCard(opponentCharacter, corridor);
        scn.PassAllResponses();
        assertAtLocation(corridor, opponentCharacter);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void RestrictedAccessOpponentsCharacterMayNotPassWithoutTheExtraForce() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var opponentCharacter = scn.GetLSCard("opponentCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLocation(corridor, opponentCharacter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseForceCheat(scn.GetLSForcePileCount() - 1);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(opponentCharacter));
    }

    @Test
    public void RestrictedAccessDoesNotAffectMovesThatDoNotPassIt() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var opponentCharacter = scn.GetLSCard("opponentCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom, conference);
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLocation(warRoom, opponentCharacter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(opponentCharacter, conference);
        scn.PassAllResponses();
        assertAtLocation(conference, opponentCharacter);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void RestrictedAccessYourCharacterPassesForTheNormalCost() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var ownCharacter = scn.GetDSCard("ownCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLocation(corridor, ownCharacter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(ownCharacter, warRoom);
        scn.PassAllResponses();
        assertAtLocation(warRoom, ownCharacter);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void RestrictedAccessCharactersAboardLiftTubePassForTheNormalCost() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var opponentCharacter = scn.GetLSCard("opponentCharacter");
        var liftTube = scn.GetLSCard("liftTube");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLocation(corridor, liftTube);
        scn.BoardAsPassenger(liftTube, opponentCharacter);
        scn.SkipToLSTurn(Phase.MOVE);
        float normalCost = scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), liftTube, corridor, warRoom, false, 0);

        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(liftTube, warRoom);
        scn.PassAllResponses();
        assertAtLocation(warRoom, liftTube);
        assertTrue(scn.IsAboardAsPassenger(liftTube, opponentCharacter));
        assertEquals(force - normalCost, scn.GetLSForcePileCount(), scn.epsilon);
    }

    @Test
    public void RestrictedAccessEachOpponentsCharacterAboardAnotherVehicleUsesOneExtraForce() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var opponentCharacter = scn.GetLSCard("opponentCharacter");
        var secondCharacter = scn.GetLSCard("secondCharacter");
        var vehicle = scn.GetLSCard("vehicle");
        var casino = scn.GetDSCard("casino");
        var plaza = scn.GetDSCard("plaza");

        scn.StartGame();
        PutLocationsOnTable(scn, casino, plaza);
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLocation(casino, vehicle);
        scn.BoardAsPilot(vehicle, opponentCharacter);
        scn.BoardAsPassenger(vehicle, secondCharacter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, casino, plaza);

        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(vehicle, plaza);
        scn.PassAllResponses();
        assertAtLocation(plaza, vehicle);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void RestrictedAccessTwoCopiesOnTheSamePathAreNotCumulative() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var secondEffect = scn.GetDSCard("secondEffect");
        var opponentCharacter = scn.GetLSCard("opponentCharacter");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom, conference);
        scn.MoveCardsToDSHand(effect, secondEffect);
        scn.MoveCardsToLocation(corridor, opponentCharacter);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);
        scn.LSPass();
        DeployBetween(scn, secondEffect, warRoom, conference);
        assertEquals(2, scn.gameState().getBetweenSiteCardsCrossed(corridor, conference).size());

        //test1: one move past both copies: 1 + 1
        assertEquals(2, scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), opponentCharacter, corridor, conference, false, 0), scn.epsilon);
        //test2: the copy on the other side does not add to a move that passes only one
        assertEquals(2, scn.game().getModifiersQuerying().getMoveUsingLandspeedCost(scn.gameState(), opponentCharacter, warRoom, conference, false, 0), scn.epsilon);
    }

    @Test
    public void RestrictedAccessBetweenSitesMayNotBeRelocatedAsIfOnALocation() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var relocator = scn.GetLSCard("relocator");
        var revolution = scn.GetLSCard("revolution");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToDSHand(effect);
        scn.MoveCardsToLSHand(relocator);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(relocator));

        scn.AttachCardsTo(corridor, revolution);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(relocator));
        scn.LSPlayCard(relocator);
        assertFalse(scn.LSHasCardChoiceAvailable(effect));
    }

    @Test
    public void RestrictedAccessKeepsItsSideWhenSiteDeploysNextToIt() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var conference = scn.GetDSCard("conference");

        scn.StartGame();
        PutLocationsOnTable(scn, corridor, warRoom);
        scn.MoveCardsToDSHand(effect);
        scn.SkipToDSTurn(Phase.DEPLOY);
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
    public void RestrictedAccessIsLostWhenRelatedSystemIsBlownAway() {
        var scn = GetScenario();
        var effect = scn.GetDSCard("effect");
        var corridor = scn.GetDSCard("corridor");
        var warRoom = scn.GetDSCard("warRoom");
        var deathStar = scn.GetDSCard("deathStar");

        scn.StartGame();
        PutLocationsOnTable(scn, deathStar, corridor, warRoom);
        scn.MoveCardsToDSHand(effect);
        scn.SkipToDSTurn(Phase.DEPLOY);
        DeployBetween(scn, effect, corridor, warRoom);

        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(deathStar, new BlowAwayEffect(new TopLevelGameTextAction(deathStar, scn.DS, deathStar.getCardId()), deathStar));
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.PlayerDecided(scn.GetDecidingPlayer(), scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId").getFirst());
        scn.PassAllResponses();
        scn.PlayerDecided(scn.GetDecidingPlayer(), scn.GetADParamAsList(scn.GetDecidingPlayer(), "cardId").getFirst());
        scn.PassAllResponses();

        assertTrue(deathStar.isBlownAway());
        assertInZone(Zone.LOST_PILE, corridor, warRoom);
        assertInZone(Zone.LOST_PILE, effect);
        assertTrue(scn.GetDSLostPile().contains(effect));
    }
}
