package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for Endor 8_18 Lieutenant Greeve.
 * Doc scenarios + Mouse-style edges.
 */
public class Card_8_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("greeve", "8_18");
                    put("a280", "8_84");
                    put("blaster", "1_153");
                    put("janse", "8_6");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("tarkin", "1_179");
                    put("speeder", "1_309");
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
    public void LieutenantGreeveStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("greeve").getBlueprint();

        assertEquals("Lieutenant Greeve", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    /**
     * Light Side battles at Tatooine: Cantina with Greeve holding the given weapon (Lieutenant Greeve is alone).
     */
    private void BattleWithWeapon(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl... darkSide) {
        var cantina = scn.GetLSCard("cantina");
        var greeve = scn.GetLSCard("greeve");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, greeve);
        scn.MoveCardsToLocation(cantina, darkSide);
        scn.AttachCardsTo(greeve, weapon);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(cantina);
    }

    private void FireAt(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl target, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(weapon, "Fire");
        scn.LSChooseCard(target);
        scn.PassAllResponses();
    }

    @Test
    public void LieutenantGreeveAddsOneToWeaponDestinyDraw() {
        var scn = GetScenario();
        var a280 = scn.GetLSCard("a280");
        var tarkin = scn.GetDSCard("tarkin");
        BattleWithWeapon(scn, a280, tarkin);
        assertEquals(3, scn.GetDefense(tarkin));
        FireAt(scn, a280, tarkin, 3);
        assertTrue(tarkin.isHit());
    }

    @Test
    public void LieutenantGreeveAddsOnlyOneToWeaponDestinyDraw() {
        var scn = GetScenario();
        var a280 = scn.GetLSCard("a280");
        var tarkin = scn.GetDSCard("tarkin");
        BattleWithWeapon(scn, a280, tarkin);
        FireAt(scn, a280, tarkin, 2);
        assertFalse(tarkin.isHit());
        assertEquals(6, scn.GetForfeit(tarkin));
    }

    @Test
    public void LieutenantGreeveCharactersHitAreForfeitMinusThree() {
        var scn = GetScenario();
        var a280 = scn.GetLSCard("a280");
        var tarkin = scn.GetDSCard("tarkin");
        BattleWithWeapon(scn, a280, tarkin);
        assertEquals(6, scn.GetForfeit(tarkin));
        FireAt(scn, a280, tarkin, 7);
        assertTrue(tarkin.isHit());
        assertEquals(3, scn.GetForfeit(tarkin));
    }

    @Test
    public void LieutenantGreeveOtherCharacterWithA280DoesNotGetHisBonuses() {
        var scn = GetScenario();
        var a280 = scn.GetLSCard("a280");
        var tarkin = scn.GetDSCard("tarkin");
        var janse = scn.GetLSCard("janse");
        var cantina = scn.GetLSCard("cantina");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("greeve"), janse, tarkin);
        scn.AttachCardsTo(janse, a280);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(cantina);
        FireAt(scn, a280, tarkin, 5);

        assertTrue(tarkin.isHit());
        assertEquals(6, scn.GetForfeit(tarkin));
        assertFalse(scn.LSDecisionAvailable("repeatedly fire"));
    }

    @Test
    public void LieutenantGreeveNonCharactersHitAreNotForfeitMinusThree() {
        var scn = GetScenario();
        var a280 = scn.GetLSCard("a280");
        var speeder = scn.GetDSCard("speeder");
        BattleWithWeapon(scn, a280, speeder, scn.GetDSCard("trooper"));
        int forfeit = scn.GetForfeit(speeder);
        FireAt(scn, a280, speeder, 7);
        assertTrue(speeder.isHit());
        assertEquals(forfeit, scn.GetForfeit(speeder));
    }

    @Test
    public void LieutenantGreeveMayFireA280RepeatedlyAtSameTargetForTwoForceEachTime() {
        var scn = GetScenario();
        var a280 = scn.GetLSCard("a280");
        var tarkin = scn.GetDSCard("tarkin");
        var trooper = scn.GetDSCard("trooper");
        BattleWithWeapon(scn, a280, tarkin, trooper);
        int forcePile = scn.GetLSForcePileCount();

        FireAt(scn, a280, tarkin, 0);
        assertFalse(tarkin.isHit());
        assertEquals(forcePile, scn.GetLSForcePileCount());

        // second shot: Tarkin is the only legal target, so there is nothing to choose
        assertTrue(scn.LSDecisionAvailable("repeatedly fire"));
        scn.PrepareLSDestiny(0);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertFalse(tarkin.isHit());
        assertEquals(forcePile - 2, scn.GetLSForcePileCount());

        // third shot
        assertTrue(scn.LSDecisionAvailable("repeatedly fire"));
        scn.PrepareLSDestiny(5);
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertTrue(tarkin.isHit());
        assertFalse(trooper.isHit());
        assertEquals(forcePile - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void LieutenantGreeveMayDeclineToFireAgain() {
        var scn = GetScenario();
        var a280 = scn.GetLSCard("a280");
        var tarkin = scn.GetDSCard("tarkin");
        BattleWithWeapon(scn, a280, tarkin);
        int forcePile = scn.GetLSForcePileCount();
        FireAt(scn, a280, tarkin, 0);
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertEquals(forcePile, scn.GetLSForcePileCount());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(a280, "Fire"));
    }

    @Test
    public void LieutenantGreeveMayNotFireA280AgainWithoutTwoForce() {
        var scn = GetScenario();
        var a280 = scn.GetLSCard("a280");
        var tarkin = scn.GetDSCard("tarkin");
        BattleWithWeapon(scn, a280, tarkin);
        scn.LSUseForceCheat(scn.GetLSForcePileCount() - 1);
        FireAt(scn, a280, tarkin, 0);
        assertFalse(scn.LSDecisionAvailable("repeatedly fire"));
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void LieutenantGreeveMayNotFireNonA280Repeatedly() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        var tarkin = scn.GetDSCard("tarkin");
        BattleWithWeapon(scn, blaster, tarkin);
        assertTrue(scn.GetLSForcePileCount() >= 4);
        FireAt(scn, blaster, tarkin, 0);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }
}
