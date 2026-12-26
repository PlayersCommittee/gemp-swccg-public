package com.gempukku.swccgo.cards.set3.dark;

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
import static org.junit.Assert.assertTrue;

public class Card_3_127_Tests {
	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>()
				{{
					put("trooper1", "1_028");
					put("trooper2", "1_028");
				}},
				new HashMap<>()
				{{
					put("kissWookiee", "3_127");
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
	public void IdJustAsSoonKissAWookieeStatsAndKeywordsAreCorrect() {
		/**
		 * Title: I'd Just As Soon Kiss A Wookiee
		 * Uniqueness: Unique
		 * Side: Dark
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
		var card = scn.GetDSCard("kissWookiee").getBlueprint();

		assertEquals("I'd Just As Soon Kiss A Wookiee", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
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
	public void IdJustAsSoonKissAWookieeUses3ForceToReturnAJustDeployedCardToHand() {
		var scn = GetScenario();
		var interrupt = scn.GetDSCard("kissWookiee");
		var trooper = scn.GetLSCard("trooper1");

		DeployTrooper(scn, trooper);
		int forcePile = scn.GetDSForcePileCount();
		assertTrue(scn.DSCardPlayAvailable(interrupt));
		scn.DSPlayCard(interrupt);
		scn.PassAllResponses();

		assertEquals(forcePile - 3, scn.GetDSForcePileCount());
		assertInHand(trooper);
		assertInZone(Zone.LOST_PILE, interrupt);
	}

	@Test
	public void IdJustAsSoonKissAWookieeLetsReturnedCardDeployForFreeOrAtNormalCostNextTurn() {
		var scn = GetScenario();
		var trooper = scn.GetLSCard("trooper1");

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToLSTurn(Phase.DEPLOY);

		assertEquals(2, DeployActionCount(scn, trooper));
		assertTrue(scn.LSCardActionAvailable(trooper, "Deploy for free"));
	}

	@Test
	public void IdJustAsSoonKissAWookieeFreeRedeployUsesNoForce() {
		var scn = GetScenario();
		var trooper = scn.GetLSCard("trooper1");
		var site = scn.GetLSStartingLocation();

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int forcePile = scn.GetLSForcePileCount();
		scn.LSUseCardAction(trooper, "Deploy for free");
		scn.LSChooseCard(site);
		scn.PassAllResponses();

		assertAtLocation(site, trooper);
		assertEquals(forcePile, scn.GetLSForcePileCount());
	}

	@Test
	public void IdJustAsSoonKissAWookieeNormalRedeployUsesPrintedForce() {
		var scn = GetScenario();
		var trooper = scn.GetLSCard("trooper1");
		var site = scn.GetLSStartingLocation();

		ReturnTrooperToHand(scn, trooper);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int forcePile = scn.GetLSForcePileCount();
		scn.LSDeployCard(trooper);
		scn.LSChooseCard(site);
		scn.PassAllResponses();

		assertAtLocation(site, trooper);
		assertEquals(forcePile - 1, scn.GetLSForcePileCount());
	}

	private void DeployTrooper(VirtualTableScenario scn, PhysicalCardImpl trooper) {
		scn.StartGame();
		scn.MoveCardsToDSHand(scn.GetDSCard("kissWookiee"));
		scn.MoveCardsToLSHand(scn.GetLSCard("trooper1"), scn.GetLSCard("trooper2"));
		scn.LSActivateForceCheat(5);
		scn.DSActivateForceCheat(5);

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSDeployCard(trooper);
		scn.LSChooseCard(scn.GetLSStartingLocation());
		scn.PassForceUseResponses();
	}

	private void ReturnTrooperToHand(VirtualTableScenario scn, PhysicalCardImpl trooper) {
		DeployTrooper(scn, trooper);
		scn.DSPlayCard(scn.GetDSCard("kissWookiee"));
		scn.PassAllResponses();
	}

	private int DeployActionCount(VirtualTableScenario scn, PhysicalCardImpl card) {
		return scn.GetADParamEqualsCount(scn.LS, "cardId", String.valueOf(card.getCardId()));
	}
}
