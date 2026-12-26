package com.gempukku.swccgo.cards.set13.light;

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

public class Card_13_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("woafm", "13_045");
                    put("luke", "1_019");
                    put("obiwan", "1_021");
                    put("saber", "9_090"); //Luke's Lightsaber
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("levitation", "5_160");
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
    public void WeaponOfAFallenMentorStatsAndKeywordsAreCorrect() {
        /**
         * Title: Weapon Of A Fallen Mentor
         * Uniqueness: Unique
         * Side: Light
         * Type: Effect
         * Subtype: Immediate
         * Destiny: 6
         * Icons: Reflections III, Episode I
         * Game Text: If your non-[Permanent Weapon] lightsaber was just lost (or stolen) from a site, deploy on your
         *         character of ability > 4 at same site. Relocate that lightsaber to this character, who may use that
         *         lightsaber, and it may not be stolen. (Immune to Control.)
         * Set: Reflections III
         * Rarity: PM
         */

        var scn = GetScenario();

        var card = scn.GetLSCard("woafm").getBlueprint();

        assertEquals("Weapon Of A Fallen Mentor", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertTrue(card.isImmuneToCardTitle("Control"));
    }

    @Test
    public void WeaponOfAFallenMentorRelocatedStolenLightsaberMayBeUsedSameBattle() {
        var scn = GetScenario();

        var woafm = scn.GetLSCard("woafm");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var levitation = scn.GetDSCard("levitation");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(woafm);
        scn.MoveCardsToDSHand(levitation);
        scn.MoveCardsToLocation(site, luke, obiwan, vader);
        scn.AttachCardsTo(luke, saber);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSPlayLostInterrupt(levitation);
        scn.DSChooseCard(saber);
        scn.DSChooseCard(vader);
        scn.PassCardPlayResponses();
        scn.PassResponses("ABOUT_TO_BE_STOLEN");
        assertTrue(scn.IsAttachedTo(vader, saber));
        assertEquals(scn.DS, saber.getOwner());

        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(woafm));
        scn.LSPlayCard(woafm);
        scn.LSChooseCard(obiwan);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(obiwan, woafm));
        assertTrue(scn.IsAttachedTo(obiwan, saber));
        assertEquals(scn.LS, saber.getOwner());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(saber));
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(saber, "Fire"));
    }

    @Test
    public void WeaponOfAFallenMentorRelocatesJustLostLightsaber() {
        var scn = GetScenario();

        var woafm = scn.GetLSCard("woafm");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(woafm);
        scn.MoveCardsToLocation(site, luke, obiwan, vader);
        scn.AttachCardsTo(luke, saber);

        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(0);
        scn.PrepareDSDestiny(7);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        assertTrue(scn.AwaitingLSAttritionPayment());
        scn.LSChooseCard(luke);
        scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
        scn.LSChooseCard(luke); //saber is placed on Lost Pile last
        scn.DSPass();

        assertInZone(Zone.LOST_PILE, saber);
        assertTrue(scn.LSCardPlayAvailable(woafm));
        scn.LSPlayCard(woafm);
        scn.LSChooseCard(obiwan);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(obiwan, woafm));
        assertTrue(scn.IsAttachedTo(obiwan, saber));
    }
}
