package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_124_Tests {
	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>()
				{{
					put("luke", "1_19");
				}},
				new HashMap<>()
				{{
					put("trap", "2_124");
					put("septoid", "2_109");
					put("vader", "1_168");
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
	public void ProgramTrapStatsAndKeywordsAreCorrect() {
		/**
		 * Title: Program Trap
		 * Uniqueness: UNIQUE
		 * Side: Dark
		 * Type: Effect
		 * Destiny: 4
		 * Game Text: Use 2 Force to deploy on an opponent's droid (except R2-D2 and C-3PO), 1 on your droid. When either
		 * 		player draws a destiny matching the number of characters at same site, droid 'explodes' (all characters
		 * 		present are lost).
		 * Set: A New Hope
		 * Rarity: U1
		 */
		var scn = GetScenario();
		var card = scn.GetDSCard("trap").getBlueprint();
		assertEquals("Program Trap", card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.DARK, card.getSide());
		assertEquals(4, card.getDestiny(), scn.epsilon);
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.EFFECT);
		}});
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.EFFECT);
			add(Icon.A_NEW_HOPE);
		}});
		assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
		assertEquals(Rarity.U1, card.getRarity());
	}

	@Test
	public void ProgramTrapExplodingDuringPowerSegmentStopsFurtherBattleDestinyDraws() {
		var scn = GetScenario();

		var luke = scn.GetLSCard("luke");
		var site = scn.GetLSStartingLocation();

		var trap = scn.GetDSCard("trap");
		var septoid = scn.GetDSCard("septoid");
		var vader = scn.GetDSCard("vader");

		scn.StartGame();

		// 3 characters present: Vader, Septoid, Luke
		scn.MoveCardsToLocation(site, luke, vader, septoid);
		scn.AttachCardsTo(septoid, trap);

		scn.SkipToPhase(Phase.BATTLE);
		scn.DSInitiateBattle(site);
		scn.SkipToPowerSegment();

		assertTrue(scn.IsActiveBattle());
		assertTrue(scn.IsReachedPowerSegment());

		// Printed destiny 2 + Vader's +1 battle destiny = 3, matching character count → Program Trap explodes
		scn.PrepareDSDestiny(2);
		assertTrue(scn.DSDecisionAvailable("battle destiny?"));
		scn.DSChooseYes();

		scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
		scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
		scn.PassResponses("EXPLODING_PROGRAM_TRAP");

		scn.PassAllResponses();
		assertTrue(scn.DSDecisionAvailable("Choose card to be lost"));
		scn.DSChooseCard(vader);
		scn.PassAllResponses();
		scn.DSChooseCard(septoid);
		scn.PassAllResponses();
		assertTrue(scn.DSDecisionAvailable("Choose card to put on Lost Pile"));
		scn.DSChooseCard(septoid);
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, luke, vader, septoid, trap);

		assertFalse(scn.LSDecisionAvailable("battle destiny?"));
		assertFalse(scn.IsActiveBattle());
	}
}
