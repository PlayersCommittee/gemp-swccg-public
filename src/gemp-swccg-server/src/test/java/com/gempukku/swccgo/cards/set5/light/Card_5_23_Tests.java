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
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_23_Tests {

	protected VirtualTableScenario GetScenario() {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("frozenAssets", "5_23");
					put("luke", "1_19");
					put("han", "1_11");
					put("leia", "1_17");
				}},
				new HashMap<>() {{
					put("boba", "5_91");
					put("vader", "1_168");
					put("alter", "1_234");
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
	public void FrozenAssetsStatsAndKeywordsAreCorrect() {
		var scn = GetScenario();
		var card = scn.GetLSCard("frozenAssets").getBlueprint();
		assertEquals(Title.Frozen_Assets, card.getTitle());
		assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
		assertEquals(Side.LIGHT, card.getSide());
		scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
			add(CardType.EFFECT);
		}});
		assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
		assertEquals(5, card.getDestiny(), scn.epsilon);
		scn.BlueprintIconCheck(card, new ArrayList<>() {{
			add(Icon.CLOUD_CITY);
			add(Icon.EFFECT);
		}});
		assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
		assertEquals(Rarity.R, card.getRarity());
	}

	@Test
	public void FrozenAssetsTableModeDeploysToYourSideOfTable() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.SkipToLSTurn(Phase.DEPLOY);

		assertTrue(scn.LSCardPlayAvailable(frozenAssets, "side of table"));
		scn.LSPlayCard(frozenAssets, "side of table");
		scn.PassAllResponses();

		assertEquals(Zone.SIDE_OF_TABLE, frozenAssets.getZone());
		assertEquals(scn.LS, frozenAssets.getZoneOwner());
	}

	@Test
	public void FrozenAssetsTableModeRebelPowerPlus2InBattleAtFrozenCaptiveSite() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var luke = scn.GetLSCard("luke");
		var han = scn.GetLSCard("han");
		var site = scn.GetLSStartingLocation();
		var boba = scn.GetDSCard("boba");
		var vader = scn.GetDSCard("vader");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToLocation(site, luke, boba, han, vader);
		scn.FreezeCard(han);
		assertTrue(han.isFrozen());

		scn.SkipToLSTurn(Phase.DEPLOY);
		assertTrue(scn.LSCardPlayAvailable(frozenAssets, "side of table"));
		scn.LSPlayCard(frozenAssets, "side of table");
		scn.PassAllResponses();
		assertEquals(Zone.SIDE_OF_TABLE, frozenAssets.getZone());

		float basePower = luke.getBlueprint().getPower();
		scn.SkipToPhase(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		scn.PassAllResponses();

		assertTrue(scn.IsParticipatingInBattle(luke));
		assertEquals(basePower + 2, scn.GetPower(luke), scn.epsilon);
	}

	@Test
	public void FrozenAssetsTableModeRebelDeployCostReducedAtFrozenCaptiveSite() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var luke = scn.GetLSCard("luke");
		var han = scn.GetLSCard("han");
		var site = scn.GetLSStartingLocation();
		var boba = scn.GetDSCard("boba");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets, luke);
		scn.MoveCardsToLocation(site, boba, han);
		scn.FreezeCard(han);

		float base = luke.getBlueprint().getDeployCost();

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSPlayCard(frozenAssets, "side of table");
		scn.PassAllResponses();

		float toSite = scn.game().getModifiersQuerying().getDeployCost(
				scn.gameState(), luke, luke, site, false, null, false, 0, null, false);
		assertEquals(base - 2, toSite, scn.epsilon);
	}

	@Test
	public void FrozenAssetsForcePileModeDeploysAndFreezesOpponentsForcePile() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");
		var luke = scn.GetLSCard("luke");
		var han = scn.GetLSCard("han");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba, luke, han);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int priorForce = scn.GetDSForcePileCount();
		assertTrue(priorForce >= 4);
		int lifeBefore = scn.gameState().getPlayerLifeForce(scn.DS);
		assertTrue(scn.LSCardPlayAvailable(frozenAssets, "Force Pile"));
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		assertTrue(frozenAssets.getZone() == Zone.FROZEN_PILE || frozenAssets.getZone() == Zone.TOP_OF_FROZEN_PILE);
		assertEquals(scn.DS, frozenAssets.getZoneOwner());
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals(priorForce, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(priorForce + 1, scn.GetDSFrozenPileCount()); // FA + frozen Force
		assertEquals(0, scn.GetDSForcePileCount());
		assertEquals(0, scn.game().getModifiersQuerying().getForceAvailableToUse(scn.gameState(), scn.DS));
		assertEquals(lifeBefore, scn.gameState().getPlayerLifeForce(scn.DS));
	}

	@Test
	public void FrozenAssetsForcePileModeCannotUseFrozenForce() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int frozenExpected = scn.GetDSForcePileCount();
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		assertEquals(frozenExpected, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals(0, scn.GetDSForcePileCount());
		assertEquals(0, scn.game().getModifiersQuerying().getForceAvailableToUse(scn.gameState(), scn.DS));

		scn.DSUseForceCheat(1);
		assertEquals(frozenExpected, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(0, scn.GetDSForcePileCount());
	}

	@Test
	public void FrozenAssetsForcePileModeEmptyForcePileDeployStillOk() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		// Skip first - activation during SkipToLSTurn would refill Force Pile
		scn.SkipToLSTurn(Phase.DEPLOY);
		// Drain DS Force Pile empty after skip (AR: may still place under empty pile)
		while (scn.GetDSForcePileCount() > 0) {
			scn.DSUseForceCheat(1);
		}
		assertEquals(0, scn.GetDSForcePileCount());

		assertTrue(scn.LSCardPlayAvailable(frozenAssets, "Force Pile"));
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		assertTrue(frozenAssets.getZone() == Zone.FROZEN_PILE || frozenAssets.getZone() == Zone.TOP_OF_FROZEN_PILE);
		assertEquals(scn.DS, frozenAssets.getZoneOwner());
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals(0, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(1, scn.GetDSFrozenPileCount()); // FA only
		assertEquals(0, scn.GetDSForcePileCount());
		assertEquals(0, scn.game().getModifiersQuerying().getForceAvailableToUse(scn.gameState(), scn.DS));
	}

	@Test
	public void FrozenAssetsForcePileModeLoseFromFrozenOnlyWhenUsableEmpty() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");
		var luke = scn.GetLSCard("luke");
		var han = scn.GetLSCard("han");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba, luke, han);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int frozenExpected = scn.GetDSForcePileCount();
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();
		assertEquals(frozenExpected, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals(0, scn.game().getModifiersQuerying().getForceAvailableToUse(scn.gameState(), scn.DS));

		// Activate usable Force (Force Pile only - FA stays on FROZEN_PILE top)
		scn.DSActivateForceCheat(2);
		assertEquals(2, scn.game().getModifiersQuerying().getForceAvailableToUse(scn.gameState(), scn.DS));
		assertEquals(frozenExpected, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));

		int frozenBefore = scn.gameState().getFrozenForceSize(scn.DS);
		int usableBefore = scn.GetDSForcePileCount();
		var topUsable = scn.gameState().getTopOfForcePile(scn.DS);
		assertTrue(topUsable != null && !"Frozen Assets".equals(topUsable.getTitle()));
		var topFrozenForce = scn.gameState().getTopFrozenForce(scn.DS);
		assertTrue(topFrozenForce != null && !"Frozen Assets".equals(topFrozenForce.getTitle()));

		// Usable empty again - frozen Force (beneath FA) becomes loseable life force
		scn.DSUseForceCheat(usableBefore);
		assertEquals(0, scn.game().getModifiersQuerying().getForceAvailableToUse(scn.gameState(), scn.DS));
		assertEquals(frozenBefore, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals(topFrozenForce, scn.gameState().getTopFrozenForce(scn.DS));
	}

	@Test
	public void FrozenAssetsForcePileModeStaysOnFrozenTopNotInForcePile() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");
		var luke = scn.GetLSCard("luke");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba, luke);

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		// Activate Force - FA remains top of FROZEN_PILE, never enters Force Pile
		scn.DSActivateForceCheat(3);
		assertEquals(3, scn.GetDSForcePileCount());
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertTrue(scn.GetDSForcePile().stream().noneMatch(c -> "Frozen Assets".equals(c.getTitle())));
		var bottom = scn.gameState().getBottomOfCardPile(scn.DS, Zone.FORCE_PILE);
		assertTrue(bottom != null);
		assertTrue(!"Frozen Assets".equals(bottom.getTitle()));
	}

	@Test
	public void FrozenAssetsForcePileModeShuffleDoesNotTouchFrozenAssetsOnFrozenPile() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");
		var luke = scn.GetLSCard("luke");
		var han = scn.GetLSCard("han");
		var leia = scn.GetLSCard("leia");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba);

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		scn.DSActivateForceCheat(3);
		int frozenForce = scn.gameState().getFrozenForceSize(scn.DS);
		assertEquals(3, scn.GetDSForcePileCount());
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));

		scn.gameState().shufflePile(scn.DS, Zone.FORCE_PILE);

		// FA never enters Force Pile shuffle/draw paths; stays top of FROZEN_PILE
		assertTrue(scn.GetDSForcePile().stream().noneMatch(c -> "Frozen Assets".equals(c.getTitle())));
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals(frozenForce, scn.gameState().getFrozenForceSize(scn.DS));
	}

	@Test
	public void FrozenAssetsForcePileModeBeggarMayNotUseFrozenForce() {
		// Beggar needs exterior Tatooine (DS Marketplace) + MayUseOpponentsForce active
		var scn = new VirtualTableScenario(
				new HashMap<>() {{
					put("frozenAssets", "5_23");
					put("beggar", "1_44");
					put("luke", "1_19");
					put("han", "1_11");
					put("leia", "1_17");
				}},
				new HashMap<>() {{
					put("boba", "5_91");
					put("vader", "1_168");
					put("alter", "1_234");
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
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var beggar = scn.GetLSCard("beggar");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");
		var luke = scn.GetLSCard("luke");

		scn.StartGame();
		scn.AttachCardsTo(scn.GetDSStartingLocation(), beggar);
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba, luke);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int frozenExpected = scn.GetDSForcePileCount();
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		// With only frozen Force (no usable), Beggar pool must be 0
		assertEquals(0, scn.GetDSForcePileCount());
		assertEquals(0, scn.game().getModifiersQuerying().getOpponentsForceAvailableToUse(scn.gameState(), scn.LS));

		scn.DSActivateForceCheat(1);
		int usable = scn.GetDSForcePileCount();
		assertEquals(1, usable);
		// Beggar may use only Force that is not frozen
		assertEquals(usable, scn.game().getModifiersQuerying().getOpponentsForceAvailableToUse(scn.gameState(), scn.LS));
		assertEquals(frozenExpected, scn.gameState().getFrozenForceSize(scn.DS));
	}

	@Test
	public void FrozenAssetsForcePileModeGameStatsExposeFrozenAndUsableForSandwichUi() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");
		var luke = scn.GetLSCard("luke");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba, luke);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int frozenExpected = scn.GetDSForcePileCount();
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();
		scn.DSActivateForceCheat(2);

		var stats = new com.gempukku.swccgo.logic.timing.GameStats();
		stats.updateGameStats(scn.game());
		var zones = stats.getZoneSizes().get(scn.DS);
		assertEquals(2, (int) zones.get(Zone.FORCE_PILE));
		assertEquals(frozenExpected, (int) zones.get(Zone.FROZEN_PILE)); // excludes FA marker
		assertEquals(1, (int) zones.get(Zone.TOP_OF_FROZEN_PILE)); // FA marker present
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
	}

	@Test
	public void FrozenAssetsForcePileModeEmptyFrozenStillExposesMarkerForSandwichUi() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.SkipToLSTurn(Phase.DEPLOY);
		while (scn.GetDSForcePileCount() > 0) {
			scn.DSUseForceCheat(1);
		}
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();
		scn.DSActivateForceCheat(2);

		assertEquals(0, scn.gameState().getFrozenForceSize(scn.DS));
		assertTrue(scn.gameState().hasFrozenAssetsMarker(scn.DS));

		var stats = new com.gempukku.swccgo.logic.timing.GameStats();
		stats.updateGameStats(scn.game());
		var zones = stats.getZoneSizes().get(scn.DS);
		assertEquals(2, (int) zones.get(Zone.FORCE_PILE));
		assertEquals(0, (int) zones.get(Zone.FROZEN_PILE));
		assertEquals(1, (int) zones.get(Zone.TOP_OF_FROZEN_PILE));
	}

	@Test
	public void FrozenAssetsThawsForceWhenSlippedToBottomOfFrozenPile() {
		var scn = new VirtualTableScenario(
				new HashMap<>() {{
					put("frozenAssets", "5_23");
					put("luke", "1_19");
				}},
				new HashMap<>() {{
					put("slipSliding", "5_154");
					put("vader", "1_168");
					put("alter", "1_234");
					put("boba", "5_91");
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
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var slipSliding = scn.GetDSCard("slipSliding");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToDSHand(slipSliding);
		scn.MoveCardsToTopOfDSForcePile(vader, boba);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int frozenExpected = scn.GetDSForcePileCount();
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();
		assertEquals(0, scn.GetDSForcePileCount());
		assertEquals(frozenExpected, scn.gameState().getFrozenForceSize(scn.DS));

		scn.SkipToDSTurn(Phase.CONTROL);
		while (scn.GetDSForcePileCount() > 0) {
			scn.DSUseForceCheat(1);
		}
		assertEquals(0, scn.GetDSForcePileCount());
		assertTrue(scn.DSCardPlayAvailable(slipSliding));
		scn.DSPlayCard(slipSliding);
		assertTrue(scn.DSHasCardChoiceAvailable(frozenAssets));
		scn.DSChooseCard(frozenAssets);
		scn.PassAllResponses();

		assertEquals(0, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals(frozenExpected, scn.GetDSForcePileCount());
		assertEquals(frozenExpected, scn.game().getModifiersQuerying().getForceAvailableToUse(scn.gameState(), scn.DS));
		assertTrue(scn.GetDSForcePile().stream().noneMatch(c -> Title.Frozen_Assets.equals(c.getTitle())));
	}

	@Test
	public void FrozenAssetsCannotBeSlippedToBottomWhenForcePileHasCards() {
		var scn = new VirtualTableScenario(
				new HashMap<>() {{
					put("frozenAssets", "5_23");
					put("luke", "1_19");
				}},
				new HashMap<>() {{
					put("slipSliding", "5_154");
					put("vader", "1_168");
					put("alter", "1_234");
					put("boba", "5_91");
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
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var slipSliding = scn.GetDSCard("slipSliding");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToDSHand(slipSliding);
		scn.MoveCardsToTopOfDSForcePile(vader, boba);

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		scn.SkipToDSTurn(Phase.CONTROL);
		assertTrue(scn.GetDSForcePileCount() > 0);
		assertTrue(scn.DSCardPlayAvailable(slipSliding));
		scn.DSPlayCard(slipSliding);
		assertFalse(scn.DSHasCardChoiceAvailable(frozenAssets));
		scn.DSChooseCard((PhysicalCardImpl) scn.gameState().getTopOfReserveDeck(scn.DS));
		scn.PassAllResponses();

		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertTrue(scn.gameState().getFrozenForceSize(scn.DS) > 0);
	}

	@Test
	public void FrozenAssetsForcePileModeLostAtEndOfOpponentsNextTurn() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int frozenExpected = scn.GetDSForcePileCount();
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals(frozenExpected, scn.gameState().getFrozenForceSize(scn.DS));

		scn.SkipToLSTurn(Phase.DEPLOY);

		assertTrue(frozenAssets.getZone() == Zone.LOST_PILE || frozenAssets.getZone() == Zone.TOP_OF_LOST_PILE);
		assertEquals(0, scn.gameState().getFrozenForceSize(scn.DS));
		assertFalse(scn.gameState().hasFrozenAssetsMarker(scn.DS));
		assertTrue(scn.GetDSForcePileCount() >= frozenExpected);
		assertTrue(scn.GetDSForcePile().stream().noneMatch(c -> Title.Frozen_Assets.equals(c.getTitle())));
	}

	@Test
	public void FrozenAssetsForcePileModeLostGoesOnTopOfLostPile() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var leia = scn.GetLSCard("leia");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba);
		scn.MoveCardsToTopOfOwnLostPile(leia);

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));

		scn.SkipToLSTurn(Phase.DEPLOY);

		assertInZone(Zone.LOST_PILE, frozenAssets);
		assertEquals(frozenAssets, scn.GetTopOfLSLostPile());
		assertTrue(scn.GetLSLostPile().contains(leia));
	}

	@Test
	public void FrozenAssetsOnFrozenPileIsFaceUp() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba);

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals("5_23", frozenAssets.getBlueprintId(scn.gameState(), false));
		// Frozen Force under it stays face down.
		var topFrozenForce = scn.gameState().getTopFrozenForce(scn.DS);
		String frozenForceBlueprint = topFrozenForce.getBlueprintId(scn.gameState(), false);
		assertTrue("-1_1".equals(frozenForceBlueprint) || "-1_2".equals(frozenForceBlueprint));
	}

	@Test
	public void FrozenAssetsOnFrozenPileCanBeAltered() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var alter = scn.GetDSCard("alter");
		var vader = scn.GetDSCard("vader");
		var site = scn.GetDSStartingLocation();

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToDSHand(alter);
		scn.MoveCardsToLocation(site, vader);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int frozenExpected = scn.GetDSForcePileCount();
		assertTrue(frozenExpected > 0);
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));

		scn.SkipToDSTurn(Phase.DEPLOY);
		int usableBefore = scn.GetDSForcePileCount();
		scn.PrepareDSDestiny(2);
		assertTrue(scn.DSCardPlayAvailable(alter));
		scn.DSPlayCard(alter);
		scn.DSChooseCard(frozenAssets);
		scn.DSChooseCard(vader);
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, frozenAssets);
		assertEquals(0, scn.gameState().getFrozenForceSize(scn.DS));
		assertFalse(scn.gameState().hasFrozenAssetsMarker(scn.DS));
		assertEquals(usableBefore + frozenExpected, scn.GetDSForcePileCount());
	}

	@Test
	public void FrozenAssetsOnFrozenPileStaysWhenAlterDestinyFails() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var alter = scn.GetDSCard("alter");
		var vader = scn.GetDSCard("vader");
		var site = scn.GetDSStartingLocation();

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToDSHand(alter);
		scn.MoveCardsToLocation(site, vader);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int frozenExpected = scn.GetDSForcePileCount();
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		scn.SkipToDSTurn(Phase.DEPLOY);
		scn.PrepareDSDestiny(7);
		assertTrue(scn.DSCardPlayAvailable(alter));
		scn.DSPlayCard(alter);
		scn.DSChooseCard(frozenAssets);
		scn.DSChooseCard(vader);
		scn.PassAllResponses();

		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
		assertEquals(frozenExpected, scn.gameState().getFrozenForceSize(scn.DS));
	}

	@Test
	public void FrozenAssetsIsResentWithFullGameState() {
		// Revert and reconnect rebuild the client from the full game state.
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var vader = scn.GetDSCard("vader");
		var boba = scn.GetDSCard("boba");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToTopOfDSForcePile(vader, boba);

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		for (String player : new String[] {scn.LS, scn.DS}) {
			var channel = new GameCommunicationChannel(player, 1);
			scn.gameState().sendStateToPlayer(player, channel, scn.game().getGameStats(), true);
			boolean sent = channel.consumeGameEvents().stream().anyMatch(e ->
					Integer.valueOf(frozenAssets.getCardId()).equals(e.getCardId())
							&& "5_23".equals(e.getBlueprintId())
							&& e.getZone() == Zone.TOP_OF_FROZEN_PILE);
			assertTrue(player + " should get Frozen Assets face up on the Frozen Pile", sent);
		}
	}

	private VirtualTableScenario GetScenarioWithDSCard(String name, String id) {
		return new VirtualTableScenario(
				new HashMap<>() {{
					put("frozenAssets", "5_23");
					put("luke", "1_19");
				}},
				new HashMap<>() {{
					put(name, id);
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

	private void DeployOnOpponentsForcePile(VirtualTableScenario scn, PhysicalCardImpl frozenAssets) {
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();
		assertInZone(Zone.FROZEN_PILE, frozenAssets);
	}

	@Test
	public void FrozenAssetsFrozenForceIsLostToForceLossOnlyWhenNoOtherForceRemains() {
		var scn = new VirtualTableScenario(
				new HashMap<>() {{
					put("frozenAssets", "5_23");
					put("disorder", "5_20");
				}},
				new HashMap<>(),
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
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var disorder = scn.GetLSCard("disorder");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);

		scn.SkipToLSTurn(Phase.DEPLOY);
		DeployOnOpponentsForcePile(scn, frozenAssets);
		scn.MoveCardsToDSSideOfTable(disorder);
		int frozen = scn.gameState().getFrozenForceSize(scn.DS);
		var topFrozenForce = (PhysicalCardImpl) scn.gameState().getTopFrozenForce(scn.DS);

		scn.SkipToDSTurn(Phase.DEPLOY);
		scn.DSUseForceCheat(scn.GetDSForcePileCount() - 1);
		var otherForce = scn.GetTopOfDSForcePile();
		scn.DSPass();
		scn.LSPass();
		scn.PassAllResponses();

		//test1: while other Force remains in Force Pile, frozen Force may not be lost
		assertTrue(scn.AwaitingDSForceLossPayment());
		assertTrue(scn.DSHasCardChoiceAvailable(otherForce));
		assertFalse(scn.DSHasCardChoiceAvailable(frozenAssets));
		scn.DSPayForceLossFromForcePile();
		assertInZone(Zone.LOST_PILE, otherForce);
		assertEquals(frozen, scn.gameState().getFrozenForceSize(scn.DS));

		//test2: with no other Force there, choosing the visible Frozen Assets loses the Force right below it
		assertTrue(scn.DSHasCardChoiceAvailable(frozenAssets));
		assertFalse(scn.DSHasCardChoiceAvailable(topFrozenForce));
		scn.DSChooseCard(frozenAssets);
		scn.PassAllResponses();
		assertInZone(Zone.LOST_PILE, topFrozenForce);
		assertEquals(scn.GetTopOfDSLostPile(), topFrozenForce);
		assertEquals(frozen - 1, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
	}

	@Test
	public void FrozenAssetsFrozenForceMayBeLostToBattleDamage() {
		var scn = GetScenarioWithDSCard("trooper", "1_194");
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var luke = scn.GetLSCard("luke");
		var trooper = scn.GetDSCard("trooper");
		var site = scn.GetLSStartingLocation();

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToLocation(site, luke, trooper);

		scn.SkipToLSTurn(Phase.DEPLOY);
		DeployOnOpponentsForcePile(scn, frozenAssets);
		int frozen = scn.gameState().getFrozenForceSize(scn.DS);
		var topFrozenForce = (PhysicalCardImpl) scn.gameState().getTopFrozenForce(scn.DS);

		scn.SkipToPhase(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		scn.SkipToDamageSegment(false);
		int damage = scn.GetUnpaidDSBattleDamage();
		assertTrue(damage > 1);

		assertTrue(scn.DSHasCardChoiceAvailable(frozenAssets));
		scn.DSChooseCard(frozenAssets);
		scn.PassCardLeavingTable();
		assertInZone(Zone.LOST_PILE, topFrozenForce);
		assertEquals(frozen - 1, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(damage - 1, scn.GetUnpaidDSBattleDamage());
		assertEquals(frozenAssets, scn.gameState().getTopOfFrozenPile(scn.DS));
	}

	@Test
	public void FrozenAssetsFrozenForceMayNotBeDrawnAndReturnsBelowOtherForceInTheSameOrder() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);

		scn.SkipToLSTurn(Phase.DEPLOY);
		List<PhysicalCard> frozenForce = new ArrayList<>(scn.gameState().getForcePile(scn.DS));
		DeployOnOpponentsForcePile(scn, frozenAssets);

		scn.SkipToDSTurn(Phase.DRAW);
		//test1: only Force above Frozen Assets may be drawn
		scn.DSUseForceCheat(scn.GetDSForcePileCount() - 1);
		assertTrue(scn.DSActionAvailable("Draw card into hand from Force Pile"));
		scn.DSChooseAction("Draw card into hand from Force Pile");
		scn.PassAllResponses();
		scn.LSPass();
		assertFalse(scn.DSActionAvailable("Draw card into hand from Force Pile"));

		//test2: at end of turn the frozen Force rejoins Force Pile below any other Force, order kept
		scn.DSActivateForceCheat(1);
		var otherForce = scn.GetTopOfDSForcePile();
		scn.SkipToLSTurn();
		assertInZone(Zone.LOST_PILE, frozenAssets);
		List<PhysicalCard> expected = new ArrayList<>();
		expected.add(otherForce);
		expected.addAll(frozenForce);
		assertEquals(expected, new ArrayList<PhysicalCard>(scn.GetDSForcePile()));
	}

	@Test
	public void FrozenAssetsSecondCopyMayNotDeployWhileFirstIsOnForcePile() {
		var scn = new VirtualTableScenario(
				new HashMap<>() {{
					put("frozenAssets", "5_23");
					put("secondCopy", "5_23");
				}},
				new HashMap<>(),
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
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var secondCopy = scn.GetLSCard("secondCopy");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets, secondCopy);

		scn.SkipToLSTurn(Phase.DEPLOY);
		assertTrue(scn.LSCardPlayAvailable(secondCopy));
		DeployOnOpponentsForcePile(scn, frozenAssets);
		scn.DSPass();
		assertTrue(scn.AwaitingLSDeployPhaseActions());
		assertFalse(scn.LSCardPlayAvailable(secondCopy));

		//once the first copy has been lost, the second may be deployed
		scn.SkipToLSTurn(Phase.DEPLOY);
		assertInZone(Zone.LOST_PILE, frozenAssets);
		DeployOnOpponentsForcePile(scn, secondCopy);
	}

	@Test
	public void FrozenAssetsMayBeDeployedAgainAfterBeingLost() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.SkipToLSTurn(Phase.DEPLOY);
		DeployOnOpponentsForcePile(scn, frozenAssets);
		scn.SkipToLSTurn();
		assertInZone(Zone.LOST_PILE, frozenAssets);

		scn.MoveCardsToLSHand(frozenAssets);
		scn.SkipToPhase(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		DeployOnOpponentsForcePile(scn, frozenAssets);
		assertEquals(force, scn.gameState().getFrozenForceSize(scn.DS));
		assertEquals(0, scn.GetDSForcePileCount());
	}

	@Test
	public void FrozenAssetsOnYourSideOfTableIsNotLostAtEndOfOpponentsTurn() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSPlayCard(frozenAssets, "side of table");
		scn.PassAllResponses();
		assertEquals(0, scn.GetDSFrozenPileCount());

		scn.SkipToLSTurn(Phase.DEPLOY);
		assertInZone(Zone.SIDE_OF_TABLE, frozenAssets);
	}

	@Test
	public void FrozenAssetsRebelPaysTwoLessOnlyToSiteWithFrozenCaptive() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var leia = scn.GetLSCard("leia");
		var han = scn.GetLSCard("han");
		var luke = scn.GetLSCard("luke");
		var boba = scn.GetDSCard("boba");
		var frozenSite = scn.GetLSStartingLocation();
		var otherSite = scn.GetDSStartingLocation();

		scn.StartGame();
		scn.MoveCardsToLSHand(leia, luke);
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToLocation(frozenSite, boba, han);
		scn.FreezeCard(han);

		scn.SkipToLSTurn(Phase.DEPLOY);
		scn.LSActivateForceCheat(10);
		scn.LSPlayCard(frozenAssets, "side of table");
		scn.PassAllResponses();
		scn.DSPass();

		//test1: -2 where a captive is frozen
		int force = scn.GetLSForcePileCount();
		scn.LSDeployCardAndPassResponses(leia, frozenSite);
		assertEquals(force - (scn.GetDeployCost(leia) - 2), scn.GetLSForcePileCount());
		scn.DSPass();

		//test2: printed cost elsewhere
		force = scn.GetLSForcePileCount();
		scn.LSDeployCardAndPassResponses(luke, otherSite);
		assertEquals(force - scn.GetDeployCost(luke), scn.GetLSForcePileCount());
	}

	@Test
	public void FrozenAssetsDoesNotAddPowerWithoutFrozenCaptiveOrOutsideBattleOrToOpponent() {
		var scn = GetScenario();
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var luke = scn.GetLSCard("luke");
		var han = scn.GetLSCard("han");
		var boba = scn.GetDSCard("boba");
		var vader = scn.GetDSCard("vader");
		var site = scn.GetLSStartingLocation();

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToLocation(site, luke, boba, han, vader);
		scn.CaptureCardWith(boba, han);

		scn.SkipToLSTurn(Phase.DEPLOY);
		int lukePower = scn.GetPower(luke);
		int vaderPower = scn.GetPower(vader);
		scn.LSPlayCard(frozenAssets, "side of table");
		scn.PassAllResponses();

		scn.SkipToPhase(Phase.BATTLE);
		scn.LSInitiateBattle(site);
		//test1: the captive is not frozen
		assertEquals(lukePower, scn.GetPower(luke));
		scn.FreezeCard(han);
		//test2: frozen captive during battle: your Rebel only
		assertEquals(lukePower + 2, scn.GetPower(luke));
		assertEquals(vaderPower, scn.GetPower(vader));
		scn.SkipToDamageSegment(false);
		scn.PassAllResponses();
	}

	@Test
	public void FrozenAssetsOnFrozenPileCanBeCanceledByMainCourse() {
		var scn = GetScenarioWithDSCard("mainCourse", "8_149");
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var mainCourse = scn.GetDSCard("mainCourse");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToDSHand(mainCourse);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		DeployOnOpponentsForcePile(scn, frozenAssets);

		assertTrue(scn.DSCardPlayAvailable(mainCourse));
		scn.DSPlayCard(mainCourse);
		scn.DSChooseCard(frozenAssets);
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, frozenAssets);
		assertEquals(0, scn.GetDSFrozenPileCount());
		assertEquals(force, scn.GetDSForcePileCount());
		assertInZone(Zone.USED_PILE, mainCourse);
	}

	@Test
	public void FrozenAssetsOnFrozenPileIsCanceledWhenTelevanKoreyyDeploys() {
		var scn = GetScenarioWithDSCard("televan", "12_120");
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var televan = scn.GetDSCard("televan");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToDSHand(televan);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		DeployOnOpponentsForcePile(scn, frozenAssets);

		scn.SkipToDSTurn(Phase.DEPLOY);
		assertEquals(force, scn.gameState().getFrozenForceSize(scn.DS));
		scn.DSDeployCard(televan);
		scn.DSChooseCard(scn.GetDSStartingLocation());
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, frozenAssets);
		assertEquals(0, scn.GetDSFrozenPileCount());
		assertTrue(scn.GetDSForcePileCount() >= force);
	}

	@Test
	public void FrozenAssetsDeployingOnForcePileIsCanceledByWellLetFateaDecideHuh() {
		var scn = GetScenarioWithDSCard("fate", "13_96");
		var frozenAssets = scn.GetLSCard("frozenAssets");
		var fate = scn.GetDSCard("fate");

		scn.StartGame();
		scn.MoveCardsToLSHand(frozenAssets);
		scn.MoveCardsToDSSideOfTable(fate);
		scn.SkipToLSTurn(Phase.DEPLOY);
		int force = scn.GetDSForcePileCount();
		scn.LSPlayCard(frozenAssets, "Force Pile");
		scn.PassAllResponses();

		assertInZone(Zone.LOST_PILE, frozenAssets);
		assertEquals(0, scn.GetDSFrozenPileCount());
		assertEquals(force, scn.GetDSForcePileCount());
	}
}
