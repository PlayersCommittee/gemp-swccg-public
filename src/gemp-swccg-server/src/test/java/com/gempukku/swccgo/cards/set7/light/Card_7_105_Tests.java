package com.gempukku.swccgo.cards.set7.light;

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

public class Card_7_105_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("steadyAim", "7_105");
                    put("sense", "1_109");
                    put("luke", "1_019");
                    put("falcon", "1_143");
                    put("qlc", "1_159"); //Quad Laser Cannon
                }},
                new HashMap<>() {{
                    put("devastator", "1_301");
                    put("vader", "1_168");
                    put("senseDS", "1_267");
                    put("closeCallV", "200_116");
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

    /** Luke fires a Quad Laser Cannon at Devastator, up to the 'about to draw weapon destiny' responses. */
    private void FireAtDevastator(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var falcon = scn.GetLSCard("falcon");
        var qlc = scn.GetLSCard("qlc");
        var devastator = scn.GetDSCard("devastator");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(scn.GetLSCard("steadyAim"), scn.GetLSCard("sense"));
        scn.MoveCardsToDSHand(scn.GetDSCard("senseDS"), scn.GetDSCard("closeCallV"));
        scn.MoveCardsToLocation(system, falcon, devastator);
        scn.BoardAsPilot(falcon, luke);
        scn.BoardAsPassenger(devastator, scn.GetDSCard("vader"));
        scn.AttachCardsTo(falcon, qlc);

        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.LSUseCardAction(qlc, "Fire");
        scn.LSChooseCard(devastator);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("steadyAim")));
    }

    @Test
    public void SteadyAimStatsAndKeywordsAreCorrect() {
        /**
         * Title: Steady Aim
         * Uniqueness: Unique
         * Side: Light
         * Type: Interrupt
         * Subtype: Used Or Lost
         * Destiny: 3
         * Icons: Special Edition
         * Game Text: Add X to one starship weapon destiny (before destiny is drawn) when targeting opponent's
         *         starship. USED: X=2. LOST: X=4.
         * Lore: Although unfamiliar with the quad laser turrets on the Falcon, Luke quickly scored two hits.
         * Set: Special Edition
         * Rarity: C
         */

        var scn = GetScenario();

        var card = scn.GetLSCard("steadyAim").getBlueprint();

        assertEquals("Steady Aim", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.SPECIAL_EDITION);
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void SteadyAimLostAddsFourToWeaponDestiny() {
        var scn = GetScenario();
        FireAtDevastator(scn);
        scn.PrepareLSDestiny(3); //drawn for weapon destiny (Devastator's armor is 6)

        scn.LSPlayLostInterrupt(scn.GetLSCard("steadyAim"));
        scn.PassAllResponses(); //DS does not cancel; weapon destiny is drawn

        assertTrue(scn.GetDSCard("devastator").isHit());
    }

    @Test
    public void SteadyAimLostDoesNotAddToDestinyDrawnInResponseToWeaponDestiny() {
        //test1: Sense destiny of 3 (not 7) is less than Luke's ability of 4, so Close Call is canceled
        //test2: weapon destiny still has 4 added
        var scn = GetScenario();
        var steadyAim = scn.GetLSCard("steadyAim");
        var sense = scn.GetLSCard("sense");
        var closeCallV = scn.GetDSCard("closeCallV");

        FireAtDevastator(scn);
        scn.PrepareLSDestiny(3); //drawn for Sense
        scn.PrepareLSDestiny(3); //drawn for weapon destiny

        scn.LSPlayLostInterrupt(steadyAim);
        scn.PassCardPlayResponses();
        scn.PassResponses("PUT_IN_CARD_PILE_FROM_OFF_TABLE");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");

        assertTrue(scn.DSPlayLostInterruptAvailable(closeCallV));
        scn.DSPlayLostInterrupt(closeCallV);
        scn.LSPlayCard(sense);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, closeCallV); //test1
        assertTrue(scn.GetDSCard("devastator").isHit()); //test2
    }

    @Test
    public void SteadyAimLostAddsFourToWeaponDestinyWhenSenseFailsToCancelIt() {
        var scn = GetScenario();
        var steadyAim = scn.GetLSCard("steadyAim");
        var senseDS = scn.GetDSCard("senseDS");

        FireAtDevastator(scn);
        scn.PrepareDSDestiny(7); //drawn for Sense (not less than Vader's ability of 6)
        scn.PrepareLSDestiny(3); //drawn for weapon destiny

        scn.LSPlayLostInterrupt(steadyAim);
        scn.DSPlayCard(senseDS);
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();

        assertTrue(scn.GetDSCard("devastator").isHit());
    }
}
