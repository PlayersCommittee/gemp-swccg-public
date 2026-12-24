package com.gempukku.swccgo.cards.set5.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_53_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("scoundrel", "5_53");
					put("han", "1_11");
					put("lando", "5_5");
					put("luke", "1_19");
					put("proficiency", "1_54");
					put("saber", "1_155");
					put("rycar", "1_63");
				}},
				new HashMap<>() {{
					put("dining", "5_168");
					put("vader", "1_168");
					put("dsBlaster", "1_312");
					put("dsLando", "5_99");
					put("platform", "5_169");
					put("boba", "5_091");
					put("bobasRifle", "205_022");
					put("stormtrooper", "1_194");
					put("blasterRifle", "200_141");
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
	public void InnocentScoundrelStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("scoundrel").getBlueprint();
		assertEquals(Title.Innocent_Scoundrel, card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
		assertEquals(3, card.getDestiny(), scn.epsilon);
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.CLOUD_CITY);
			add(Icon.INTERRUPT);
		}});
		assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
		assertEquals(Rarity.U, card.getRarity());
	}

	@Test
	public void InnocentScoundrelCancelsEffectOnHan() {
		var scn = GetScenario();
		var scoundrel = scn.GetLSCard("scoundrel");
		var holder = scn.GetLSCard("han");
		var effect = scn.GetLSCard("proficiency");
		var dining = scn.GetDSCard("dining");

		scn.StartGame();
		scn.MoveCardsToLSHand(scoundrel);
		scn.MoveLocationToTable(dining);
		scn.MoveCardsToLocation(dining, holder);
		scn.AttachCardsTo(holder, scn.GetLSCard("saber"), effect);

		scn.SkipToLSTurn(Phase.CONTROL);
		scn.LSPlayLostInterrupt(scoundrel);
		scn.LSChooseCard(effect);
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, effect);
		assertInZone(Zone.LOST_PILE, scoundrel);
	}

	@Test
	public void InnocentScoundrelCancelsEffectOnYourLando() {
		var scn = GetScenario();
		var scoundrel = scn.GetLSCard("scoundrel");
		var holder = scn.GetLSCard("lando");
		var effect = scn.GetLSCard("proficiency");
		var dining = scn.GetDSCard("dining");

		scn.StartGame();
		scn.MoveCardsToLSHand(scoundrel);
		scn.MoveLocationToTable(dining);
		scn.MoveCardsToLocation(dining, holder);
		scn.AttachCardsTo(holder, scn.GetLSCard("saber"), effect);

		scn.SkipToLSTurn(Phase.CONTROL);
		scn.LSPlayLostInterrupt(scoundrel);
		scn.LSChooseCard(effect);
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, effect);
		assertInZone(Zone.LOST_PILE, scoundrel);
	}

	@Test
	public void InnocentScoundrelCannotCancelEffectImmuneToAlter() {
		var scn = GetScenario();
		var scoundrel = scn.GetLSCard("scoundrel");
		var holder = scn.GetLSCard("han");
		var effect = scn.GetLSCard("rycar");
		var dining = scn.GetDSCard("dining");

		scn.StartGame();
		scn.MoveCardsToLSHand(scoundrel);
		scn.MoveLocationToTable(dining);
		scn.MoveCardsToLocation(dining, holder);
		scn.AttachCardsTo(holder, scn.GetLSCard("saber"), effect);

		scn.SkipToLSTurn(Phase.CONTROL);
		assertFalse(scn.LSPlayLostInterruptAvailable(scoundrel));
	}

	@Test
	public void InnocentScoundrelCannotCancelEffectOnOpponentsLando() {
		var scn = GetScenario();
		var scoundrel = scn.GetLSCard("scoundrel");
		var holder = scn.GetDSCard("dsLando");
		var effect = scn.GetLSCard("proficiency");
		var dining = scn.GetDSCard("dining");

		scn.StartGame();
		scn.MoveCardsToLSHand(scoundrel);
		scn.MoveLocationToTable(dining);
		scn.MoveCardsToLocation(dining, holder);
		scn.AttachCardsTo(holder, scn.GetLSCard("saber"), effect);

		scn.SkipToLSTurn(Phase.CONTROL);
		assertFalse(scn.LSPlayLostInterruptAvailable(scoundrel));
	}

	@Test
	public void InnocentScoundrelCannotCancelEffectOnOtherCharacter() {
		var scn = GetScenario();
		var scoundrel = scn.GetLSCard("scoundrel");
		var holder = scn.GetLSCard("luke");
		var effect = scn.GetLSCard("proficiency");
		var dining = scn.GetDSCard("dining");

		scn.StartGame();
		scn.MoveCardsToLSHand(scoundrel);
		scn.MoveLocationToTable(dining);
		scn.MoveCardsToLocation(dining, holder);
		scn.AttachCardsTo(holder, scn.GetLSCard("saber"), effect);

		scn.SkipToLSTurn(Phase.CONTROL);
		assertFalse(scn.LSPlayLostInterruptAvailable(scoundrel));
	}

	/** Dark Side starts a battle at a site and fires the weapon at the target. */
	private void FireAt(VirtualTableScenario scn, PhysicalCardImpl shooter, PhysicalCardImpl weapon, PhysicalCardImpl target, PhysicalCardImpl... others) {
		var dining = scn.GetDSCard("dining");

		scn.StartGame();
		scn.MoveCardsToLSHand(scn.GetLSCard("scoundrel"));
		scn.MoveLocationToTable(dining);
		scn.MoveCardsToLocation(dining, shooter, target);
		scn.MoveCardsToLocation(dining, others);
		scn.AttachCardsTo(shooter, weapon);

		scn.SkipToPhase(Phase.BATTLE);
		scn.DSActivateForceCheat(5);
		scn.DSInitiateBattle(dining);
		scn.PassBattleStartResponses();
		scn.DSUseCardAction(weapon);
		scn.DSChooseCard(target);
	}

	/** Passes responses until Light Side is asked to respond to the weapon targeting. */
	private void PassUntilTargetingResponse(VirtualTableScenario scn) {
		scn.PassResponses("Use ");
		if (scn.GetDecidingPlayer().equals(scn.DS)) {
			scn.DSPass();
		}
	}

	@Test
	public void InnocentScoundrelMakesOpponentLoseTwoForceWhenThereIsNoOtherTarget() {
		var scn = GetScenario();
		var scoundrel = scn.GetLSCard("scoundrel");
		var han = scn.GetLSCard("han");
		var blaster = scn.GetDSCard("dsBlaster");

		FireAt(scn, scn.GetDSCard("vader"), blaster, han);
		PassUntilTargetingResponse(scn);
		assertTrue(scn.LSPlayUsedInterruptAvailable(scoundrel));
		scn.PrepareDSDestiny(7);
		int lifeForce = scn.GetDSLifeForceRemaining();
		int lostPile = scn.GetDSLostPileCount();
		scn.LSPlayUsedInterrupt(scoundrel);
		scn.PassAllResponses();

		//test1: no choice is offered; 2 Force must be lost
		assertTrue(scn.AwaitingDSForceLossPayment());
		scn.DSPayForceLossFromForcePile();
		scn.DSPayForceLossFromForcePile();
		scn.PassAllResponses();
		assertEquals(lifeForce - 2, scn.GetDSLifeForceRemaining());
		assertEquals(lostPile + 2, scn.GetDSLostPileCount());
		assertInZone(Zone.USED_PILE, scoundrel);
		//test2: the weapon still fires at the gambler
		assertTrue(han.isHit());
	}

	@Test
	public void InnocentScoundrelLetsOpponentSelectNewTarget() {
		var scn = GetScenario();
		var scoundrel = scn.GetLSCard("scoundrel");
		var han = scn.GetLSCard("han");
		var luke = scn.GetLSCard("luke");
		var rifle = scn.GetDSCard("bobasRifle");

		FireAt(scn, scn.GetDSCard("boba"), rifle, han, luke, scn.GetLSCard("lando"));
		PassUntilTargetingResponse(scn);
		scn.PrepareDSDestiny(7);
		int lifeForce = scn.GetDSLifeForceRemaining();
		scn.LSPlayUsedInterrupt(scoundrel);
		scn.PassAllResponses();

		//test1: the opponent chooses, from the characters the weapon could fire at, except the gambler
		assertTrue(scn.DSChoiceAvailable("Lose 2 Force"));
		scn.DSChooseOption("Select a new target");
		assertTrue(scn.DSHasCardChoicesAvailable(luke, scn.GetLSCard("lando")));
		assertFalse(scn.DSHasCardChoiceAvailable(han));
		assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("boba")));
		scn.DSChooseCard(luke);
		scn.PassAllResponses();

		//test2: the new target is hit instead and no Force is lost
		assertTrue(luke.isHit());
		assertFalse(han.isHit());
		assertEquals(lifeForce, scn.GetDSLifeForceRemaining());
		assertInZone(Zone.USED_PILE, scoundrel);
	}

	@Test
	public void InnocentScoundrelLetsOpponentLoseTwoForceInsteadOfSelectingNewTarget() {
		var scn = GetScenario();
		var scoundrel = scn.GetLSCard("scoundrel");
		var han = scn.GetLSCard("han");
		var luke = scn.GetLSCard("luke");
		var rifle = scn.GetDSCard("blasterRifle");

		FireAt(scn, scn.GetDSCard("stormtrooper"), rifle, han, luke);
		PassUntilTargetingResponse(scn);
		scn.PrepareDSDestiny(7);
		int lifeForce = scn.GetDSLifeForceRemaining();
		scn.LSPlayUsedInterrupt(scoundrel);
		scn.PassAllResponses();

		scn.DSChooseOption("Lose 2 Force");
		scn.PassAllResponses();
		scn.DSPayForceLossFromForcePile();
		scn.DSPayForceLossFromForcePile();
		scn.PassAllResponses();

		assertEquals(lifeForce - 2, scn.GetDSLifeForceRemaining());
		assertTrue(han.isHit());
		assertFalse(luke.isHit());
		assertInZone(Zone.USED_PILE, scoundrel);
	}

	@Test
	public void InnocentScoundrelNotPlayableWhenOtherCharacterIsTargeted() {
		var scn = GetScenario();
		var scoundrel = scn.GetLSCard("scoundrel");
		var luke = scn.GetLSCard("luke");
		var han = scn.GetLSCard("han");

		FireAt(scn, scn.GetDSCard("vader"), scn.GetDSCard("dsBlaster"), luke, han);
		PassUntilTargetingResponse(scn);
		assertFalse(scn.LSPlayUsedInterruptAvailable(scoundrel));
	}
}
