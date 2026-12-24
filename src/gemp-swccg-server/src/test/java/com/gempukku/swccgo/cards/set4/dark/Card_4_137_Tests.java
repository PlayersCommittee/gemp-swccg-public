package com.gempukku.swccgo.cards.set4.dark;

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
import com.gempukku.swccgo.logic.modifiers.ResetAbilityModifier;
import com.gempukku.swccgo.logic.modifiers.ResetForfeitModifier;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_4_137_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("luke", "1_19");
					put("han", "1_11");
					put("cantina", "1_128");
					put("badFeeling", "4_52");
					put("sense", "1_109");
				}},
				new HashMap<>() {{
					put("apology", "4_137");
					put("trooper", "1_194");
					put("trooper2", "1_194");
					put("tarkin", "1_179");
					put("vader", "1_168");
					put("evazan", "1_172");
				}},
				20,
				20,
				StartingSetup.DefaultLSSpaceSystem,
				StartingSetup.DefaultDSSpaceSystem,
				StartingSetup.NoLSStartingInterrupts,
				StartingSetup.NoDSStartingInterrupts,
				StartingSetup.NoLSShields,
				StartingSetup.NoDSShields,
				VirtualTableScenario.Open
		);
	}

	@Test
	public void ApologyAcceptedStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetDSCard("apology").getBlueprint();
		assertEquals(Title.Apology_Accepted, card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		assertEquals(CardSubtype.USED, card.getCardSubtype());
		assertEquals(6, card.getDestiny(), scn.epsilon);
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.DAGOBAH);
			add(Icon.INTERRUPT);
		}});
		assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
		assertEquals(Rarity.C, card.getRarity());
	}

	/** The current player starts and finishes a battle at Cantina against or with Luke; any battle damage is paid from Reserve Deck. */
	private void FinishBattle(VirtualTableScenario scn, PhysicalCardImpl... characters) {
		var cantina = scn.GetLSCard("cantina");

		scn.MoveCardsToLocation(cantina, characters);
		scn.SkipToPhase(Phase.BATTLE);
		scn.InitiateBattle(scn.GetCurrentPlayer(), cantina);
		scn.PassBattleStartResponses();
		scn.SkipToDamageSegment(false);
		scn.DSPayRemainingBattleDamageFromReserveDeck();
		scn.PassAllResponses();
		assertFalse(scn.IsActiveBattle());
	}

	private void StartBattlePhase(VirtualTableScenario scn) {
		scn.StartGame();
		scn.MoveCardsToDSHand(scn.GetDSCard("apology"));
		scn.MoveLocationToTable(scn.GetLSCard("cantina"));
		scn.SkipToDSTurn(Phase.DEPLOY);
	}

	/** Both players pass, so that the responses to the end of the battle phase are next. */
	private void EndBattlePhase(VirtualTableScenario scn) {
		scn.PlayerPass(scn.GetDecidingPlayer());
		scn.PlayerPass(scn.GetDecidingPlayer());
		if (scn.GetDecidingPlayer().equals(scn.LS)) {
			scn.LSPass();
		}
	}

	private boolean ApologyAcceptedAvailable(VirtualTableScenario scn) {
		return scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("apology"));
	}

	@Test
	public void ApologyAcceptedActivatesUpToForfeitValueWhenThatIsHigher() {
		var scn = GetScenario();
		var apology = scn.GetDSCard("apology");
		var tarkin = scn.GetDSCard("tarkin");

		StartBattlePhase(scn);
		//power 4 against 6: battle damage 2, forfeit 6
		FinishBattle(scn, scn.GetLSCard("luke"), scn.GetLSCard("han"), tarkin);
		assertFalse(ApologyAcceptedAvailable(scn));
		EndBattlePhase(scn);

		scn.DSPlayCard(apology);
		scn.DSChooseCard(tarkin);
		scn.PassAllResponses();
		assertInZone(Zone.LOST_PILE, tarkin);
		assertTrue(scn.DSDecisionAvailable("Choose amount of Force to activate"));
		assertEquals(1, scn.DSGetChoiceMin());
		assertEquals(6, scn.DSGetChoiceMax());
		int force = scn.GetDSForcePileCount();
		int reserveDeck = scn.GetDSReserveDeckCount();
		scn.DSDecided(6);
		scn.PassAllResponses();
		assertEquals(force + 6, scn.GetDSForcePileCount());
		assertEquals(reserveDeck - 6, scn.GetDSReserveDeckCount());
		assertInZone(Zone.USED_PILE, apology);
	}

	@Test
	public void ApologyAcceptedActivatesUpToBattleDamageWhenThatIsHigher() {
		var scn = GetScenario();
		var apology = scn.GetDSCard("apology");
		var trooper = scn.GetDSCard("trooper");

		StartBattlePhase(scn);
		//power 1 against 6: battle damage 5, forfeit 2
		FinishBattle(scn, scn.GetLSCard("luke"), scn.GetLSCard("han"), trooper);
		EndBattlePhase(scn);

		scn.DSPlayCard(apology);
		scn.DSChooseCard(trooper);
		scn.PassAllResponses();
		assertEquals(5, scn.DSGetChoiceMax());
		int force = scn.GetDSForcePileCount();
		scn.DSDecided(3);
		scn.PassAllResponses();
		assertEquals(force + 3, scn.GetDSForcePileCount());
		assertInZone(Zone.LOST_PILE, trooper);
	}

	@Test
	public void ApologyAcceptedTargetsOnlyYourImperialsOfAbilityLessThanSixWhoWereInTheLostBattle() {
		var scn = GetScenario();
		var apology = scn.GetDSCard("apology");
		var trooper = scn.GetDSCard("trooper");
		var trooper2 = scn.GetDSCard("trooper2");
		var tarkin = scn.GetDSCard("tarkin");
		var vader = scn.GetDSCard("vader");
		var evazan = scn.GetDSCard("evazan");
		var luke = scn.GetLSCard("luke");
		var han = scn.GetLSCard("han");

		StartBattlePhase(scn);
		FinishBattle(scn, luke, han, trooper, evazan);
		//these arrive after the battle
		scn.MoveCardsToLocation(scn.GetLSCard("cantina"), trooper2, tarkin, vader);
		EndBattlePhase(scn);

		scn.DSPlayCard(apology);
		assertTrue(scn.DSHasCardChoiceAvailable(trooper));
		assertFalse(scn.DSHasCardChoiceAvailable(tarkin));
		assertFalse(scn.DSHasCardChoiceAvailable(trooper2));
		assertFalse(scn.DSHasCardChoiceAvailable(vader));
		assertFalse(scn.DSHasCardChoiceAvailable(evazan));
		assertFalse(scn.DSHasCardChoiceAvailable(luke));
	}

	@Test
	public void ApologyAcceptedAbilitySixImperialIsNotEligible() {
		var scn = GetScenario();
		var vader = scn.GetDSCard("vader");

		StartBattlePhase(scn);
		scn.LSActivateForceCheat(1);
		FinishBattle(scn, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSFiller(1), vader);
		EndBattlePhase(scn);
		assertFalse(ApologyAcceptedAvailable(scn));
	}

	@Test
	public void ApologyAcceptedAbilityFiveImperialIsEligible() {
		var scn = GetScenario();
		var trooper = scn.GetDSCard("trooper");

		StartBattlePhase(scn);
		FinishBattle(scn, scn.GetLSCard("luke"), trooper);
		scn.ApplyAdHocModifier(new ResetAbilityModifier(trooper, Filters.sameCardId(trooper), 5));
		EndBattlePhase(scn);
		assertTrue(ApologyAcceptedAvailable(scn));
	}

	@Test
	public void ApologyAcceptedNotPlayableAfterWonBattle() {
		var scn = GetScenario();

		StartBattlePhase(scn);
		scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("luke"), scn.GetDSCard("tarkin"));
		scn.SkipToPhase(Phase.BATTLE);
		scn.DSInitiateBattle(scn.GetLSCard("cantina"));
		scn.PassBattleStartResponses();
		scn.SkipToDamageSegment(false);
		scn.LSPayRemainingBattleDamageFromReserveDeck();
		scn.PassAllResponses();
		EndBattlePhase(scn);
		assertFalse(ApologyAcceptedAvailable(scn));
	}

	@Test
	public void ApologyAcceptedNotPlayableWithoutBattle() {
		var scn = GetScenario();

		StartBattlePhase(scn);
		scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
		scn.SkipToPhase(Phase.BATTLE);
		EndBattlePhase(scn);
		assertFalse(ApologyAcceptedAvailable(scn));
	}

	@Test
	public void ApologyAcceptedPlayableAtEndOfOpponentsBattlePhase() {
		var scn = GetScenario();
		var trooper = scn.GetDSCard("trooper");

		StartBattlePhase(scn);
		scn.SkipToLSTurn(Phase.DEPLOY);
		FinishBattle(scn, scn.GetLSCard("luke"), trooper);
		EndBattlePhase(scn);
		assertTrue(ApologyAcceptedAvailable(scn));
	}

	@Test
	public void ApologyAcceptedNeedsReserveDeckUnlessForfeitIsZero() {
		var scn = GetScenario();
		var apology = scn.GetDSCard("apology");
		var trooper = scn.GetDSCard("trooper");

		//test1: forfeit 2 and no Reserve Deck to activate from
		StartBattlePhase(scn);
		FinishBattle(scn, scn.GetLSCard("luke"), trooper);
		while (scn.GetDSReserveDeckCount() > 0) {
			scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSReserveDeck());
		}
		EndBattlePhase(scn);
		assertFalse(ApologyAcceptedAvailable(scn));

		//test2: with forfeit 0, 'up to 0' is 0
		scn = GetScenario();
		apology = scn.GetDSCard("apology");
		trooper = scn.GetDSCard("trooper");
		StartBattlePhase(scn);
		FinishBattle(scn, scn.GetLSCard("luke"), trooper);
		scn.ApplyAdHocModifier(new ResetForfeitModifier(trooper, Filters.sameCardId(trooper), 0));
		while (scn.GetDSReserveDeckCount() > 0) {
			scn.MoveCardsToTopOfDSUsedPile(scn.GetTopOfDSReserveDeck());
		}
		EndBattlePhase(scn);
		scn.PassResponses("FORFEIT_REDUCED_TO_ZERO");
		int force = scn.GetDSForcePileCount();
		scn.DSPlayCard(apology);
		scn.DSChooseCard(trooper);
		scn.PassAllResponses();
		assertInZone(Zone.LOST_PILE, trooper);
		assertInZone(Zone.USED_PILE, apology);
		assertEquals(force, scn.GetDSForcePileCount());
	}

	@Test
	public void ApologyAcceptedCanceledBySenseStillLosesImperialAndActivatesNothing() {
		var scn = GetScenario();
		var apology = scn.GetDSCard("apology");
		var trooper = scn.GetDSCard("trooper");
		var luke = scn.GetLSCard("luke");
		var sense = scn.GetLSCard("sense");

		StartBattlePhase(scn);
		scn.MoveCardsToLSHand(sense);
		scn.LSActivateForceCheat(3);
		FinishBattle(scn, luke, trooper);
		EndBattlePhase(scn);
		int force = scn.GetDSForcePileCount();
		scn.DSPlayCard(apology);
		scn.DSChooseCard(trooper);
		scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
		scn.PassResponses("LOST_FROM_TABLE");
		scn.PrepareLSDestiny(1);
		scn.LSPlayCard(sense);
		scn.LSChooseCard(luke);
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, trooper);
		assertInZone(Zone.LOST_PILE, apology);
		assertEquals(force, scn.GetDSForcePileCount());
	}

	@Test
	public void ApologyAcceptedImperialChosenAsCostIsLostDespiteRetargeting() {
		var scn = GetScenario();
		var apology = scn.GetDSCard("apology");
		var trooper = scn.GetDSCard("trooper");
		var trooper2 = scn.GetDSCard("trooper2");
		var badFeeling = scn.GetLSCard("badFeeling");

		StartBattlePhase(scn);
		scn.MoveCardsToLSHand(badFeeling);
		scn.LSActivateForceCheat(5);
		FinishBattle(scn, scn.GetLSCard("luke"), trooper, trooper2);
		EndBattlePhase(scn);
		scn.DSPlayCard(apology);
		scn.DSChooseCard(trooper);
		scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
		scn.PassResponses("LOST_FROM_TABLE");
		scn.LSPlayCard(badFeeling);
		scn.PassAllResponses();
		assertInZone(Zone.LOST_PILE, trooper);
		assertInZone(Zone.AT_LOCATION, trooper2);
	}
}
