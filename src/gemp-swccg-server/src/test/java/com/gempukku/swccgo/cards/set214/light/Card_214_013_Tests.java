package com.gempukku.swccgo.cards.set214.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_214_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ff", "214_013");
                    put("ff2", "214_013");
                    put("luke", "1_019");
                }},
                new HashMap<>() {{
                    put("oso", "3_130"); // Oh, Switch Off
                    put("nute", "12_112");
                    put("droid1", "12_104");
                    put("droid2", "12_104");
                    put("droid3", "12_104");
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
    public void AlterAndFriendlyFireStatsAndKeywordsAreCorrect() {
        /**
         * Title: Alter & Friendly Fire
         * Uniqueness: Unrestricted
         * Side: Light
         * Type: Interrupt
         * Destiny: 4
         * Icons: Reflections II, Virtual Set 14, Interrupt
         * Set: Set 14
         * Rarity: V
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ff").getBlueprint();

        assertEquals("Alter & Friendly Fire", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.VIRTUAL_SET_14);
            add(Icon.INTERRUPT);
        }});
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AlterAndFriendlyFireDoesNotTargetTheCountedCharactersToBeLost() {
        var scn = GetScenario();

        PlayFriendlyFire(scn);

        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("oso")));
    }

    @Test
    public void AlterAndFriendlyFireOpponentChoosesTheCharacterToBeLost() {
        var scn = GetScenario();
        var nute = scn.GetDSCard("nute");
        var droid1 = scn.GetDSCard("droid1");
        var droid2 = scn.GetDSCard("droid2");
        var droid3 = scn.GetDSCard("droid3");

        PlayFriendlyFire(scn);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("Choose card to be lost"));
        assertTrue(scn.DSHasCardChoicesAvailable(nute, droid1, droid2, droid3));
        scn.DSChooseCard(nute);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, nute);
        assertAtLocation(scn.GetLSStartingLocation(), droid1, droid2, droid3);
    }

    @Test
    public void AlterAndFriendlyFireOhSwitchOffProtectsOnlyTheChosenDroid() {
        var scn = GetScenario();
        var oso = scn.GetDSCard("oso");
        var droid1 = scn.GetDSCard("droid1");
        var droid2 = scn.GetDSCard("droid2");
        var ff2 = scn.GetLSCard("ff2");
        var site = scn.GetLSStartingLocation();

        PlayFriendlyFire(scn);
        scn.PassAllResponses();
        scn.DSChooseCard(droid1);
        assertTrue(scn.DSCardPlayAvailable(oso));
        scn.DSPlayCard(oso);
        scn.PassCardPlayResponses();
        while (!scn.LSAnyActionsAvailable()) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.USED_PILE, oso);
        assertAtLocation(site, droid1);
        assertTrue(scn.LSCardPlayAvailable(ff2));

        // A second Friendly Fire in the same battle may not make that droid lost, but may make another lost
        scn.PrepareLSDestiny(1);
        scn.LSPlayCard(ff2);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("Choose card to be lost"));
        assertFalse(scn.DSHasCardChoiceAvailable(droid1));
        scn.DSChooseCard(droid2);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, droid2);
        assertAtLocation(site, droid1);
    }

    /** Light battles four characters and plays Alter & Friendly Fire (V) with destiny 1 coming up. */
    private void PlayFriendlyFire(VirtualTableScenario scn) {
        var ff = scn.GetLSCard("ff");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(ff, scn.GetLSCard("ff2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("oso"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("nute"), scn.GetDSCard("droid1"), scn.GetDSCard("droid2"), scn.GetDSCard("droid3"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSPlayCard(ff);
    }
}
