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
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_137_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("han", "1_011");
					put("nabrun", "1_097");
					put("lsLando", "5_5");
					put("hanBlaster", "1_154");
				}},
				new HashMap<>() {{
					put("swindler", "5_137");
					put("lando", "5_099");
					put("trooper", "1_194");
					put("trooper2", "1_194");
					put("dining", "5_168");
					put("platform", "5_169");
					put("denOfThieves", "6_143");
					put("ugnaught", "5_105");
					put("vader", "1_168");
					put("disarmed", "1_214");
					put("potf", "1_227");
					put("blasterRifle", "1_312");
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
	public void DoubleCrossingNoGoodSwindlerStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("swindler").getBlueprint();
		assertEquals(Title.Double_Crossing_No_Good_Swindler, card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		assertEquals(CardSubtype.LOST, card.getCardSubtype());
		assertEquals(3, card.getDestiny(), scn.epsilon);
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.CLOUD_CITY);
			add(Icon.INTERRUPT);
		}});
		assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
		assertEquals(Rarity.C, card.getRarity());
	}

	@Test
	public void DoubleCrossingNoGoodSwindlerOpponentLosesThreeForceWhenHanAndYourLandoAreAtSameSite() {
		var scn = GetScenario();
		var swindler = scn.GetDSCard("swindler");
		var dining = scn.GetDSCard("dining");

		scn.StartGame();
		scn.MoveCardsToDSHand(swindler);
		scn.MoveLocationToTable(dining);
		scn.MoveCardsToLocation(dining, scn.GetLSCard("han"), scn.GetDSCard("lando"));
		scn.SkipToPhase(Phase.CONTROL);

		int lifeForce = scn.GetLSLifeForceRemaining();
		scn.DSPlayCard(swindler);
		scn.PassAllResponses();
		scn.LSPayRemainingForceLossFromReserveDeck();
		scn.PassAllResponses();
		assertEquals(lifeForce - 3, scn.GetLSLifeForceRemaining());
		assertInZone(Zone.LOST_PILE, swindler);
	}

	@Test
	public void DoubleCrossingNoGoodSwindlerNotPlayableWithOpponentsLando() {
		var scn = GetScenario();
		var swindler = scn.GetDSCard("swindler");
		var dining = scn.GetDSCard("dining");

		scn.StartGame();
		scn.MoveCardsToDSHand(swindler);
		scn.MoveLocationToTable(dining);
		scn.MoveCardsToLocation(dining, scn.GetLSCard("han"), scn.GetLSCard("lsLando"));
		scn.SkipToPhase(Phase.CONTROL);
		assertFalse(scn.DSCardPlayAvailable(swindler));
	}

	@Test
	public void DoubleCrossingNoGoodSwindlerNotPlayableWhenHanAndLandoAreAtDifferentSites() {
		var scn = GetScenario();
		var swindler = scn.GetDSCard("swindler");
		var dining = scn.GetDSCard("dining");
		var platform = scn.GetDSCard("platform");

		scn.StartGame();
		scn.MoveCardsToDSHand(swindler);
		scn.MoveLocationToTable(dining);
		scn.MoveLocationToTable(platform);
		scn.MoveCardsToLocation(dining, scn.GetLSCard("han"));
		scn.MoveCardsToLocation(platform, scn.GetDSCard("lando"));
		scn.SkipToPhase(Phase.CONTROL);
		assertFalse(scn.DSCardPlayAvailable(swindler));
	}

	/** Nabrun Leids transports Han from the dining room to the platform and Dark Side may respond. */
	private void CompleteTransport(VirtualTableScenario scn, PhysicalCardImpl... dsHand) {
		var nabrun = scn.GetLSCard("nabrun");
		var han = scn.GetLSCard("han");
		var dining = scn.GetDSCard("dining");
		var platform = scn.GetDSCard("platform");

		scn.MoveCardsToDSHand(scn.GetDSCard("swindler"));
		scn.MoveCardsToDSHand(dsHand);
		scn.MoveCardsToLSHand(nabrun);
		if (dining.getZone() != Zone.LOCATIONS) {
			scn.MoveLocationToTable(dining);
			scn.MoveCardsToLocation(dining, han);
		}
		if (platform.getZone() != Zone.LOCATIONS) {
			scn.MoveLocationToTable(platform);
		}
		scn.SkipToLSTurn(Phase.MOVE);
		scn.DSActivateForceCheat(5);
		scn.PrepareLSDestiny(0);
		scn.LSPlayCard(nabrun);
		scn.LSChooseCard(dining);
		scn.LSChooseCard(platform);
		scn.LSChooseCard(han);
		scn.PassDestinyDrawResponses();
		scn.LSChooseYes();
		for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("swindler"))); i++) {
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		assertAtLocation(platform, han);
	}

	@Test
	public void DoubleCrossingNoGoodSwindlerDeploysCardsToSiteAfterTransport() {
		var scn = GetScenario();
		var swindler = scn.GetDSCard("swindler");
		var nabrun = scn.GetLSCard("nabrun");
		var platform = scn.GetDSCard("platform");
		var trooper = scn.GetDSCard("trooper");
		var trooper2 = scn.GetDSCard("trooper2");
		var vader = scn.GetDSCard("vader");
		var denOfThieves = scn.GetDSCard("denOfThieves");
		var potf = scn.GetDSCard("potf");

		scn.StartGame();
		CompleteTransport(scn, trooper, trooper2, vader, denOfThieves, potf);
		int force = scn.GetDSForcePileCount();
		scn.DSPlayCard(swindler);
		scn.PassAllResponses();

		//test1: Nabrun is lost before anything is deployed
		assertInZone(Zone.LOST_PILE, nabrun);
		//test2: cards that deploy to that site are offered; Effects on table or on the location are not
		assertTrue(scn.DSHasCardChoicesAvailable(trooper, trooper2, vader));
		assertFalse(scn.DSHasCardChoiceAvailable(denOfThieves));
		assertFalse(scn.DSHasCardChoiceAvailable(potf));

		//test3: a trooper deploys free, then others use Force as normal
		scn.DSChooseCard(trooper);
		scn.PassAllResponses();
		assertAtLocation(platform, trooper);
		assertEquals(force, scn.GetDSForcePileCount());
		scn.DSChooseCard(vader);
		scn.PassAllResponses();
		assertAtLocation(platform, vader);
		assertEquals(force - 6, scn.GetDSForcePileCount());

		//test4: may stop with a card that could still deploy
		assertTrue(scn.DSHasCardChoiceAvailable(trooper2));
		scn.DSPass();
		scn.PassAllResponses();
		assertInHand(trooper2);
		assertInZone(Zone.LOST_PILE, swindler);
	}

	@Test
	public void DoubleCrossingNoGoodSwindlerNabrunGoesToUsedPileWhenNotPlayed() {
		var scn = GetScenario();
		var swindler = scn.GetDSCard("swindler");

		scn.StartGame();
		CompleteTransport(scn);
		assertTrue(scn.DSCardPlayAvailable(swindler));
		scn.PassAllResponses();
		assertInZone(Zone.USED_PILE, scn.GetLSCard("nabrun"));
		assertInHand(swindler);
	}

	@Test
	public void DoubleCrossingNoGoodSwindlerDeploysAlienStackedOnDenOfThieves() {
		var scn = GetScenario();
		var denOfThieves = scn.GetDSCard("denOfThieves");
		var ugnaught = scn.GetDSCard("ugnaught");
		var platform = scn.GetDSCard("platform");

		scn.StartGame();
		scn.MoveCardsToDSSideOfTable(denOfThieves);
		scn.StackCardsOn(denOfThieves, ugnaught);
		CompleteTransport(scn);
		scn.DSPlayCard(scn.GetDSCard("swindler"));
		scn.PassAllResponses();
		scn.DSChooseCard(ugnaught);
		scn.PassAllResponses();
		assertAtLocation(platform, ugnaught);
	}

	@Test
	public void DoubleCrossingNoGoodSwindlerDeploysEffectOnCharacterThereOutsideItsUsualPhase() {
		var scn = GetScenario();
		var disarmed = scn.GetDSCard("disarmed");
		var trooper = scn.GetDSCard("trooper");
		var han = scn.GetLSCard("han");

		scn.StartGame();
		scn.MoveLocationToTable(scn.GetDSCard("platform"));
		scn.MoveCardsToLocation(scn.GetDSCard("platform"), trooper);
		scn.AttachCardsTo(trooper, scn.GetDSCard("blasterRifle"));
		scn.MoveLocationToTable(scn.GetDSCard("dining"));
		scn.MoveCardsToLocation(scn.GetDSCard("dining"), han);
		scn.AttachCardsTo(han, scn.GetLSCard("hanBlaster"));
		CompleteTransport(scn, disarmed);
		scn.DSPlayCard(scn.GetDSCard("swindler"));
		scn.PassAllResponses();
		scn.DSChooseCard(disarmed);
		scn.PassAllResponses();
		assertTrue(scn.IsAttachedTo(han, disarmed));
	}
}
