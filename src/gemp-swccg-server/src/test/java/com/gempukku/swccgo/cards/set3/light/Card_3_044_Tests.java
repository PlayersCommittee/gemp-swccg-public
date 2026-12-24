package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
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

public class Card_3_044_Tests {
	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>()
				{{
					put("itCanWait", "3_044");
				}},
				new HashMap<>()
				{{
					put("trooper1", "1_194");
					put("trooper2", "1_194");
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
	public void ItCanWaitStatsAndKeywordsAreCorrect() {
		/**
		 * Title: It Can Wait
		 * Uniqueness: Unique
		 * Side: Light
		 * Type: Interrupt
		 * Subtype: Lost
		 * Destiny: 2
		 * Icons: Hoth, Interrupt
		 * Game Text: Use 3 Force to place an opponent's just deployed character, starship, vehicle, weapon, or device in
		 *         opponent's hand. On opponent's next turn, that card (or one card of same title) may deploy for free.
		 * Set: Hoth
		 * Rarity: C2
		 */
		var scn = GetScenario();
		var card = scn.GetLSCard("itCanWait").getBlueprint();

		assertEquals("It Can Wait", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		assertEquals(CardSubtype.LOST, card.getCardSubtype());
		assertEquals(2, card.getDestiny(), scn.epsilon);
		scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.INTERRUPT);
			add(Icon.HOTH);
		}});
		assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
		assertEquals(Rarity.C2, card.getRarity());
	}

	@Test
	public void ItCanWaitUses3ForceToReturnAJustDeployedCardToHand() {
		var scn = GetScenario();
		var interrupt = scn.GetLSCard("itCanWait");
		var trooper = scn.GetDSCard("trooper1");

		DeployTrooper(scn, trooper);
		int forcePile = scn.GetLSForcePileCount();
		assertTrue(scn.LSCardPlayAvailable(interrupt));
		scn.LSPlayCard(interrupt);
		scn.PassAllResponses();

		assertEquals(forcePile - 3, scn.GetLSForcePileCount());
		assertInHand(trooper);
		assertInZone(Zone.LOST_PILE, interrupt);
	}

	@Test
	public void ItCanWaitLetsReturnedCardDeployForFreeOrAtNormalCostNextTurn() {
		var scn = GetScenario();
		var trooper = scn.GetDSCard("trooper1");

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToDSTurn(Phase.DEPLOY);

		assertEquals(2, DeployActionCount(scn, trooper));
		assertTrue(scn.DSCardActionAvailable(trooper, "Deploy for free"));
	}

	@Test
	public void ItCanWaitFreeRedeployUsesNoForce() {
		var scn = GetScenario();
		var trooper = scn.GetDSCard("trooper1");
		var site = scn.GetDSStartingLocation();

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToDSTurn(Phase.DEPLOY);
		int forcePile = scn.GetDSForcePileCount();
		scn.DSUseCardAction(trooper, "Deploy for free");
		scn.DSChooseCard(site);
		scn.PassAllResponses();

		assertAtLocation(site, trooper);
		assertEquals(forcePile, scn.GetDSForcePileCount());
	}

	@Test
	public void ItCanWaitNormalRedeployUsesPrintedForce() {
		var scn = GetScenario();
		var trooper = scn.GetDSCard("trooper1");
		var site = scn.GetDSStartingLocation();

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToDSTurn(Phase.DEPLOY);
		int forcePile = scn.GetDSForcePileCount();
		scn.DSDeployCard(trooper);
		scn.DSChooseCard(site);
		scn.PassAllResponses();

		assertAtLocation(site, trooper);
		assertEquals(forcePile - 1, scn.GetDSForcePileCount());
	}

	@Test
	public void ItCanWaitLetsOnlyOneCardOfSameTitleDeployForFree() {
		var scn = GetScenario();
		var trooper1 = scn.GetDSCard("trooper1");
		var trooper2 = scn.GetDSCard("trooper2");
		var site = scn.GetDSStartingLocation();

		ReturnTrooperToHand(scn, trooper1);
		scn.SkipToDSTurn(Phase.DEPLOY);
		assertTrue(scn.DSCardActionAvailable(trooper2, "Deploy for free"));
		scn.DSUseCardAction(trooper2, "Deploy for free");
		scn.DSChooseCard(site);
		scn.PassAllResponses();
		scn.LSPass();

		assertAtLocation(site, trooper2);
		assertTrue(scn.DSDeployAvailable(trooper1));
		assertFalse(scn.DSCardActionAvailable(trooper1, "Deploy for free"));
	}

	@Test
	public void ItCanWaitFreeDeployEndsAfterOpponentsNextTurn() {
		var scn = GetScenario();
		var trooper = scn.GetDSCard("trooper1");

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToDSTurn(Phase.DEPLOY);
		scn.SkipToDSTurn(Phase.DEPLOY);

		assertInHand(trooper);
		assertEquals(1, DeployActionCount(scn, trooper));
		assertFalse(scn.DSCardActionAvailable(trooper, "Deploy for free"));
	}

	@Test
	public void ItCanWaitOffersOnlyTheFreeDeployWhenNormalCostCannotBePaid() {
		var scn = GetScenario();
		var trooper = scn.GetDSCard("trooper1");

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSUseForceCheat(scn.GetDSForcePileCount());
		scn.SkipToPhase(Phase.DEPLOY);

		assertEquals(1, DeployActionCount(scn, trooper));
		assertTrue(scn.DSCardActionAvailable(trooper, "Deploy for free"));
	}

	private void DeployTrooper(VirtualTableScenario scn, PhysicalCardImpl trooper) {
		scn.StartGame();
		scn.MoveCardsToLSHand(scn.GetLSCard("itCanWait"));
		scn.MoveCardsToDSHand(scn.GetDSCard("trooper1"), scn.GetDSCard("trooper2"));
		scn.LSActivateForceCheat(5);
		scn.DSActivateForceCheat(5);

		scn.SkipToDSTurn(Phase.DEPLOY);
		scn.DSDeployCard(trooper);
		scn.DSChooseCard(scn.GetDSStartingLocation());
		scn.PassForceUseResponses();
	}

	private void ReturnTrooperToHand(VirtualTableScenario scn, PhysicalCardImpl trooper) {
		DeployTrooper(scn, trooper);
		scn.LSPlayCard(scn.GetLSCard("itCanWait"));
		scn.PassAllResponses();
	}

	private int DeployActionCount(VirtualTableScenario scn, PhysicalCardImpl card) {
		return scn.GetADParamEqualsCount(scn.DS, "cardId", String.valueOf(card.getCardId()));
	}
}
