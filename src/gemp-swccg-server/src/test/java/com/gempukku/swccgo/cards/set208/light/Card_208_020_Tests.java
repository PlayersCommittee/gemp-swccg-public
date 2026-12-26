package com.gempukku.swccgo.cards.set208.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_020_Tests {
    protected VirtualTableScenario GetSpaceScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mishap", "208_020");
                    put("artoo", "14_003"); //Artoo, Brave Little Droid
                    put("ywing", "1_147");
                }},
                new HashMap<>() {{
                    put("devastator", "1_301");
                    put("boba", "13_059"); //Boba Fett, Bounty Hunter
                    put("vader", "1_168");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    protected VirtualTableScenario GetGroundScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "108_002"); //Leia With Blaster Rifle
                    put("han", "108_001"); //Han With Heavy Blaster Pistol
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("takeel", "1_269");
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
    public void MandalorianMishapVStatsAndIconsAreCorrect() {
        var scn = GetSpaceScenario();
        var card = scn.GetLSCard("mishap").getBlueprint();
        assertEquals("Mandalorian Mishap", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_8);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void CancelBattleDestinyWithArtoo(VirtualTableScenario scn) {
        var artoo = scn.GetLSCard("artoo");

        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(artoo, "Cancel");
        scn.PassResponses("ABOUT_TO_BE_PLACE_IN_CARD_PILE_FROM_TABLE");
        scn.PassResponses("PUT_IN_USED_PILE");
        assertInZone(Zone.USED_PILE, artoo);
        scn.PassResponses("DESTINY_DRAWN");
    }

    @Test
    public void MandalorianMishapVMayBePlayedWhenOneOfThreeBattleDestiniesDrawnWasCanceled() {
        var scn = GetSpaceScenario();

        var mishap = scn.GetLSCard("mishap");
        var artoo = scn.GetLSCard("artoo");
        var ywing = scn.GetLSCard("ywing");
        var devastator = scn.GetDSCard("devastator");
        var boba = scn.GetDSCard("boba");
        var system = scn.GetLSStartingLocation();
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveCardsToLSHand(mishap);
        scn.MoveCardsToLocation(system, ywing, devastator);
        scn.BoardAsPassenger(ywing, artoo);
        scn.BoardAsPilot(devastator, boba, vader);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToPowerSegment();
        assertEquals(3, scn.GetDSBattleDestinyCount());
        scn.DSChooseYes();
        CancelBattleDestinyWithArtoo(scn);
        scn.PassDestinyDrawResponses();
        assertFalse(scn.LSCardPlayAvailable(mishap));
        scn.PassDestinyDrawResponses();

        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(mishap, "Cancel a battle destiny"));
    }

    @Test
    public void MandalorianMishapVMayNotBePlayedWhenOnlyTwoBattleDestiniesDrawn() {
        var scn = GetSpaceScenario();

        var mishap = scn.GetLSCard("mishap");
        var ywing = scn.GetLSCard("ywing");
        var devastator = scn.GetDSCard("devastator");
        var boba = scn.GetDSCard("boba");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(mishap);
        scn.MoveCardsToLocation(system, ywing, devastator);
        scn.BoardAsPilot(devastator, boba, scn.GetDSFiller(1));

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToPowerSegment();
        assertEquals(2, scn.GetDSBattleDestinyCount());
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassDestinyDrawResponses();

        scn.DSPass();
        assertTrue(scn.LSDecisionAvailable("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER"));
        assertFalse(scn.LSCardPlayAvailable(mishap));
    }

    @Test
    public void ArtooCancelingOnlyBattleDestinyDrawnMeansNoAttrition() {
        var scn = GetSpaceScenario();

        var artoo = scn.GetLSCard("artoo");
        var ywing = scn.GetLSCard("ywing");
        var devastator = scn.GetDSCard("devastator");
        var system = scn.GetLSStartingLocation();
        var vader = scn.GetDSCard("vader");

        scn.StartGame();

        scn.MoveCardsToLocation(system, ywing, devastator);
        scn.BoardAsPassenger(ywing, artoo);
        scn.BoardAsPilot(devastator, vader);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.SkipToPowerSegment();
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.DSChooseYes();
        CancelBattleDestinyWithArtoo(scn);
        scn.PassAllResponses();

        assertTrue(scn.AwaitingLSBattleDamagePayment());
        assertEquals(0, scn.GetUnpaidLSAttrition());
    }

    @Test
    public void TakeelMayNotBePlayedWhenOneOfTwoBattleDestiniesDrawnWasCanceled() {
        var scn = GetGroundScenario();

        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var takeel = scn.GetDSCard("takeel");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToDSHand(takeel);
        scn.MoveCardsToLocation(site, leia, han, vader, tarkin);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");

        assertEquals(2, scn.GetLSBattleDestinyCount());
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSUseCardAction(tarkin, "Cancel");
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");

        scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_BOTH_PLAYERS"));
        assertFalse(scn.DSCardPlayAvailable(takeel));
    }

    @Test
    public void TakeelMayBePlayedWhenBothPlayersDrewOneBattleDestiny() {
        var scn = GetGroundScenario();

        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var takeel = scn.GetDSCard("takeel");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToDSHand(takeel);
        scn.MoveCardsToLocation(site, leia, vader);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");

        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(takeel));
    }
}
