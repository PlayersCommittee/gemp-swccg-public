package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_104_Tests {
    private static final String ADD_TWO = "Add 2 to total weapon destiny";
    private static final String REDRAW = "Cancel destiny and cause re-draw";

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("stay_sharp", "7_104");
                    put("htb", "9_089");
                    put("cruiser", "9_079");
                    put("han", "1_011");
                    put("concentrate_all_fire", "9_3");
                }},
                new HashMap<>()
                {{
                    put("destroyer", "1_302");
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

    @Test
    public void StaySharpStatsAndKeywordsAreCorrect() {
        /**
         * Title: Stay Sharp!
         * Uniqueness: Unique
         * Side: Light
         * Type: Interrupt
         * Subtype: Used
         * Destiny: 4
         * Icons: Special Edition
         * Game Text: During your control phase, fire one of your starship weapons (for free). If Han or any gunner
         *      is aboard that starship, may add 2 to the total weapon destiny. 'Hit' target is lost. OR If you just
         *      fired a weapon in battle, add that weapon's destiny number to your total power.
         * Lore: 'Ha haaaaaa!'
         * Set: Special Edition
         * Rarity: U
         */
        var scn = GetScenario();

        var card = scn.GetLSCard("stay_sharp").getBlueprint();

        assertEquals("Stay Sharp!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    /**
     * Plays Stay Sharp! to fire Heavy Turbolaser Battery (two destinies, -1 against a capital starship) at a starship with
     * armor 6, and stops when Light Side responds to the first weapon destiny about to be drawn.
     * @param destinies the destinies to be drawn, in order
     */
    private void FireHeavyTurbolaserBattery(VirtualTableScenario scn, boolean hanAboard, int... destinies) {
        var staySharp = scn.GetLSCard("stay_sharp");
        var htb = scn.GetLSCard("htb");
        var cruiser = scn.GetLSCard("cruiser");
        var han = scn.GetLSCard("han");
        var destroyer = scn.GetDSCard("destroyer");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, cruiser, destroyer);
        if (hanAboard) {
            scn.BoardAsPilot(cruiser, han);
        }
        scn.AttachCardsTo(cruiser, htb);
        scn.MoveCardsToLSHand(staySharp);

        scn.SkipToLSTurn(Phase.CONTROL);
        for (int i = destinies.length - 1; i >= 0; i--) {
            scn.PrepareLSDestiny(destinies[i]);
        }

        assertTrue(scn.LSCardPlayAvailable(staySharp));
        scn.LSPlayCard(staySharp);
        scn.LSChooseCard(htb);
        scn.PassResponses("Playing");
        scn.PassResponses("Fire");
        SkipToAboutToDrawDestiny(scn);
    }

    private void SkipToAboutToDrawDestiny(VirtualTableScenario scn) {
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        assertTrue(scn.DSDecisionAvailable("ABOUT_TO_DRAW_DESTINY_CARD"));
        scn.DSPass();
    }

    private void SkipToSecondDestiny(VirtualTableScenario scn) {
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("DESTINY_DRAWN");
        scn.PassResponses("COMPLETE_DESTINY_DRAW");
        SkipToAboutToDrawDestiny(scn);
    }

    @Test
    public void StaySharpAddsTwoOnlyOnceToTotalWeaponDestiny() {
        //test1: may add 2 before the first destiny
        //test2: not offered again before the second destiny
        //test3: 1 + 3 - 1 + 2 = 5 does not hit armor 6 (adding 2 to each destiny would)
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");
        FireHeavyTurbolaserBattery(scn, true, 1, 3);

        assertTrue(scn.LSActionAvailable(ADD_TWO)); //test1
        scn.LSChooseAction(ADD_TWO);
        SkipToSecondDestiny(scn);
        assertFalse(scn.LSActionAvailable(ADD_TWO)); //test2
        scn.PassAllResponses();

        assertEquals(6, scn.GetArmor(destroyer));
        assertFalse(destroyer.isHit()); //test3
        assertEquals(Zone.AT_LOCATION, destroyer.getZone()); //test3
    }

    @Test
    public void StaySharpAddingTwoMakesHitTargetLost() {
        //2 + 4 - 1 + 2 = 7 hits armor 6
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");
        FireHeavyTurbolaserBattery(scn, true, 2, 4);

        scn.LSChooseAction(ADD_TWO);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, destroyer.getZone());
    }

    @Test
    public void StaySharpMayDeclineToAddTwoAndIsNotOfferedAgain() {
        //2 + 4 - 1 = 5 does not hit armor 6
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");
        FireHeavyTurbolaserBattery(scn, true, 2, 4);

        assertTrue(scn.LSActionAvailable(ADD_TWO));
        scn.LSPass();
        SkipToSecondDestiny(scn);
        assertFalse(scn.LSActionAvailable(ADD_TWO));
        scn.PassAllResponses();

        assertEquals(Zone.AT_LOCATION, destroyer.getZone());
    }

    @Test
    public void StaySharpCannotAddTwoWithoutHanOrGunnerAboard() {
        var scn = GetScenario();
        FireHeavyTurbolaserBattery(scn, false, 2, 4);

        assertFalse(scn.LSActionAvailable(ADD_TWO));
    }

    @Test
    public void StaySharpAddsTwoToTotalAfterDestinyIsRedrawn() {
        //1 is canceled and redrawn: 2 + 4 - 1 + 2 = 7 hits armor 6
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");
        FireHeavyTurbolaserBattery(scn, true, 1, 2, 4);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("concentrate_all_fire"));

        scn.LSChooseAction(ADD_TWO);
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        assertTrue(scn.LSActionAvailable(REDRAW));
        scn.LSChooseAction(REDRAW);
        scn.PassAllResponses();

        assertEquals(Zone.TOP_OF_LOST_PILE, destroyer.getZone());
    }
}
