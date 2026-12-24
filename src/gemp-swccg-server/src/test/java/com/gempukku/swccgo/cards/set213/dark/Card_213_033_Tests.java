package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pao", "214_017"); // Corporal Pao
                }},
                new HashMap<>() {{
                    put("blaster", "213_033");
                    put("vigo", "10_053"); // Vigo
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
    public void BlackSunBlasterStatsAndKeywordsAreCorrect() {
        /**
         * Title: Black Sun Blaster
         * Uniqueness: Unrestricted
         * Side: Dark
         * Type: Weapon
         * Subtype: Character
         * Destiny: 4
         * Icons: Special Edition, Set 13
         * Keyword: Blaster
         * Game Text: Use 1 Force to deploy on your alien warrior (free if your Black Sun agent leader on table).
         *         May target a character or vehicle for free. Draw destiny. If destiny +1 > defense value, target hit
         *         and you may activate 1 Force.
         * Set: Set 13
         * Rarity: V
         */

        var scn = GetScenario();

        var card = scn.GetDSCard("blaster").getBlueprint();

        assertEquals(Title.Black_Sun_Blaster, card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_13);
        }});
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BlackSunBlasterMissCanBeReverted() {
        var scn = GetScenario();
        var pao = scn.GetLSCard("pao");
        var site = scn.GetLSStartingLocation();

        FireAtPao(scn, 0);
        assertFalse(pao.isHit());
        assertFalse(scn.DSDecisionAvailable("activate 1 Force"));
        scn.IssueRevert("Start of Dark Side Player's battle phase #1");

        pao = scn.GetPostRevertCard(pao);
        site = scn.GetPostRevertCard(site);
        assertFalse(scn.IsActiveBattle());
        assertFalse(pao.isHit());
        assertAtLocation(site, pao, scn.GetPostRevertCard(scn.GetDSCard("vigo")));
        assertTrue(scn.DSCanInitiateBattle(site));
    }

    @Test
    public void BlackSunBlasterHitMayActivate1Force() {
        var scn = GetScenario();
        var pao = scn.GetLSCard("pao");

        FireAtPao(scn, 7);
        assertTrue(pao.isHit());
        assertTrue(scn.DSDecisionAvailable("activate 1 Force"));
        int forcePile = scn.GetDSForcePileCount();
        scn.DSChooseYes();
        scn.PassAllResponses();

        assertEquals(forcePile + 1, scn.GetDSForcePileCount());
    }

    /** Dark battles Corporal Pao and fires Black Sun Blaster at him with the given destiny. */
    private void FireAtPao(VirtualTableScenario scn, int destiny) {
        var blaster = scn.GetDSCard("blaster");
        var vigo = scn.GetDSCard("vigo");
        var pao = scn.GetLSCard("pao");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, vigo, pao);
        scn.AttachCardsTo(vigo, blaster);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(blaster, "Fire");
        scn.DSChooseCard(pao);
        scn.PassAllResponses();
    }
}
