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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_052_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("impressive", "5_52");
					put("nice", "3_46");
					put("luke", "1_19");
					put("han", "1_11");
				}},
				new HashMap<>() {{
					put("carbonFreezing", "5_114");
					put("chamber", "5_166");
					put("boba", "5_91");
					put("allTooEasy", "5_112");
					put("vader", "1_168");
					put("lightsaber", "1_324");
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
	public void ImpressiveMostImpressiveStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("impressive").getBlueprint();
		assertEquals(Title.Impressive_Most_Impressive, card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.INTERRUPT);
		}});
		assertEquals(CardSubtype.LOST, card.getCardSubtype());
		assertEquals(6, card.getDestiny(), scn.epsilon);
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.CLOUD_CITY);
			add(Icon.INTERRUPT);
		}});
		assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
		assertEquals(Rarity.R, card.getRarity());
	}

	/** Dark Side targets the captive Luke with Carbon-Freezing and Light Side may respond. */
	private void AttemptCarbonFreezing(VirtualTableScenario scn) {
		var luke = scn.GetLSCard("luke");
		var boba = scn.GetDSCard("boba");
		var chamber = scn.GetDSCard("chamber");
		var carbonFreezing = scn.GetDSCard("carbonFreezing");

		scn.StartGame();
		scn.MoveCardsToLSHand(scn.GetLSCard("impressive"), scn.GetLSCard("nice"));
		scn.MoveLocationToTable(chamber);
		scn.MoveCardsToLocation(chamber, boba, luke, scn.GetLSCard("han"));
		scn.CaptureCardWith(boba, luke);
		scn.AttachCardsTo(chamber, carbonFreezing);
		scn.SkipToDSTurn(Phase.CONTROL);
		scn.DSUseCardAction(carbonFreezing, "Perform Carbon-Freezing");
		scn.DSChooseCard(luke);
	}

	/** Dark Side fires a lightsaber at Luke in battle and responds to the coming hit with All Too Easy. */
	private void AttemptAllTooEasy(VirtualTableScenario scn) {
		var luke = scn.GetLSCard("luke");
		var vader = scn.GetDSCard("vader");
		var lightsaber = scn.GetDSCard("lightsaber");
		var allTooEasy = scn.GetDSCard("allTooEasy");
		var chamber = scn.GetDSCard("chamber");

		scn.StartGame();
		scn.MoveCardsToLSHand(scn.GetLSCard("impressive"));
		scn.MoveCardsToDSHand(allTooEasy);
		scn.MoveLocationToTable(chamber);
		scn.MoveCardsToLocation(chamber, vader, luke, scn.GetLSCard("han"));
		scn.AttachCardsTo(vader, lightsaber);
		scn.SkipToDSTurn(Phase.BATTLE);
		scn.DSInitiateBattle(chamber);
		scn.PassBattleStartResponses();
		scn.PrepareDSDestiny(7);
		scn.PrepareDSDestiny(7);
		scn.DSUseCardAction(lightsaber);
		scn.DSChooseCard(luke);
		scn.PassDestinyDrawResponses();
		for (int i = 0; i < 40 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(allTooEasy)); i++) {
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		scn.DSPlayCard(allTooEasy);
		scn.DSChooseCard(luke);
	}

	@Test
	public void ImpressiveMostImpressiveNotPlayableWithoutFreezeAttempt() {
		var scn = GetScenario();
		var impressive = scn.GetLSCard("impressive");

		scn.StartGame();
		scn.MoveCardsToLSHand(impressive);
		scn.MoveLocationToTable(scn.GetDSCard("chamber"));
		scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetLSCard("luke"));
		scn.SkipToLSTurn(Phase.CONTROL);
		assertFalse(scn.LSCardPlayAvailable(impressive));
	}

	@Test
	public void ImpressiveMostImpressiveReleasesAndHidesCaptiveFromCarbonFreezing() {
		var scn = GetScenario();
		var impressive = scn.GetLSCard("impressive");
		var luke = scn.GetLSCard("luke");
		var han = scn.GetLSCard("han");
		var chamber = scn.GetDSCard("chamber");

		AttemptCarbonFreezing(scn);
		//ability 4 + destiny 4 > 7
		scn.PrepareLSDestiny(4);
		scn.LSPlayCard(impressive);
		scn.PassAllResponses();
		scn.LSChooseRally();
		scn.PassAllResponses();

		//test1: released at the site; the attempt draws no destiny for Dark Side
		assertFalse(luke.isCaptive());
		assertFalse(luke.isFrozen());
		assertAtLocation(chamber, luke);
		assertInZone(Zone.LOST_PILE, impressive);
		//"Effect canceled": Carbon-Freezing itself is gone, not only this attempt
		assertInZone(Zone.LOST_PILE, scn.GetDSCard("carbonFreezing"));

		//test2: he is not in a battle there this turn
		scn.SkipToPhase(Phase.BATTLE);
		scn.DSInitiateBattle(chamber);
		assertTrue(scn.IsParticipatingInBattle(han));
		assertFalse(scn.IsParticipatingInBattle(luke));
	}

	@Test
	public void ImpressiveMostImpressiveHidesCharacterOnlyForRemainderOfTurn() {
		var scn = GetScenario();
		var luke = scn.GetLSCard("luke");
		var chamber = scn.GetDSCard("chamber");

		AttemptCarbonFreezing(scn);
		scn.PrepareLSDestiny(4);
		scn.LSPlayCard(scn.GetLSCard("impressive"));
		scn.PassAllResponses();
		scn.LSChooseRally();
		scn.PassAllResponses();

		scn.SkipToLSTurn(Phase.BATTLE);
		scn.LSInitiateBattle(chamber);
		assertTrue(scn.IsParticipatingInBattle(luke));
	}

	@Test
	public void ImpressiveMostImpressiveHasNoEffectWhenTotalIsSeven() {
		var scn = GetScenario();
		var impressive = scn.GetLSCard("impressive");
		var luke = scn.GetLSCard("luke");

		AttemptCarbonFreezing(scn);
		//ability 4 + destiny 3 = 7; then Dark Side draws a destiny that neither freezes nor loses the captive
		scn.PrepareLSDestiny(3);
		scn.PrepareDSDestiny(7);
		scn.LSPlayCard(impressive);
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, impressive);
		assertTrue(luke.isCaptive());
		assertFalse(luke.isFrozen());
	}

	@Test
	public void ImpressiveMostImpressiveNotPlayingItLetsTheFreezeAttemptContinue() {
		var scn = GetScenario();
		var luke = scn.GetLSCard("luke");

		AttemptCarbonFreezing(scn);
		scn.PrepareDSDestiny(1);
		scn.PassAllResponses();
		assertInZone(Zone.LOST_PILE, luke);
	}

	@Test
	public void ImpressiveMostImpressiveCancelsAllTooEasySoThatTheHitStands() {
		var scn = GetScenario();
		var impressive = scn.GetLSCard("impressive");
		var luke = scn.GetLSCard("luke");
		var allTooEasy = scn.GetDSCard("allTooEasy");

		AttemptAllTooEasy(scn);
		scn.PrepareLSDestiny(4);
		scn.LSPlayCard(impressive);
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, allTooEasy);
		assertInZone(Zone.LOST_PILE, impressive);
		assertFalse(luke.isCaptive());
		//the lightsaber's hit was no longer replaced by capture, and he is out of the battle
		assertInZone(Zone.LOST_PILE, luke);
		assertTrue(scn.IsActiveBattle());
	}

	@Test
	public void ImpressiveMostImpressiveFailingAgainstAllTooEasyLeavesCharacterFrozen() {
		var scn = GetScenario();
		var impressive = scn.GetLSCard("impressive");
		var luke = scn.GetLSCard("luke");
		var allTooEasy = scn.GetDSCard("allTooEasy");

		AttemptAllTooEasy(scn);
		scn.PrepareLSDestiny(3);
		scn.LSPlayCard(impressive);
		scn.PassAllResponses();

		assertTrue(luke.isCaptive());
		assertTrue(luke.isFrozen());
		assertTrue(scn.IsAttachedTo(luke, allTooEasy));
	}

	@Test
	public void ImpressiveMostImpressiveHidingMayBeCanceled() {
		var scn = GetScenario();
		var impressive = scn.GetLSCard("impressive");
		var nice = scn.GetLSCard("nice");
		var luke = scn.GetLSCard("luke");
		var chamber = scn.GetDSCard("chamber");

		AttemptCarbonFreezing(scn);
		scn.PrepareLSDestiny(4);
		scn.LSPlayCard(impressive);
		scn.PassAllResponses();
		scn.LSChooseRally();
		for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(nice)); i++) {
			scn.PlayerPass(scn.GetDecidingPlayer());
		}
		scn.LSPlayCard(nice);
		scn.PassAllResponses();

		assertFalse(luke.isCaptive());
		scn.SkipToPhase(Phase.BATTLE);
		scn.DSInitiateBattle(chamber);
		assertTrue(scn.IsParticipatingInBattle(luke));
	}
}
