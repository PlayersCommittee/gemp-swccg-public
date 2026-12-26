package com.gempukku.swccgo.cards.set13.dark;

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

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_13_095_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("levitation", "6_79"); // Weapon Levitation (Jabba's Palace)
                    put("obiwan", "1_21"); // Obi-Wan Kenobi ability 6
                }},
                new HashMap<>() {{
                    put("woas", "13_95"); // Weapon Of A Sith
                    put("vader", "1_168"); // Darth Vader ability 6
                    put("saber", "1_324"); // Vader's Lightsaber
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
    public void WeaponOfASithStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("woas").getBlueprint();
        assertEquals("Weapon Of A Sith", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.EPISODE_I);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    private void StealSaberWithWeaponLevitation(VirtualTableScenario scn, boolean weaponOfASithOnTable) {
        var levitation = scn.GetLSCard("levitation");
        var obiwan = scn.GetLSCard("obiwan");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        if (weaponOfASithOnTable) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("woas"));
        }
        scn.MoveCardsToLSHand(levitation);
        scn.MoveCardsToLocation(site, obiwan, vader);
        scn.AttachCardsTo(vader, saber);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        assertTrue(scn.LSPlayLostInterruptAvailable(levitation));
        scn.LSPlayLostInterrupt(levitation);
        scn.LSChooseCard(saber);
        scn.LSChooseCard(obiwan);
    }

    @Test
    public void WeaponOfASithPlacesStealingCardOutOfPlayWhenDestinyTooLow() {
        //5 + 1 is not greater than Vader's ability of 6
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");

        StealSaberWithWeaponLevitation(scn, true);
        scn.PrepareLSDestiny(5);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), saber));
        assertEquals(scn.DS, saber.getOwner());
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("levitation").getZone());
    }

    @Test
    public void WeaponOfASithAllowsStealWhenDestinyHighEnough() {
        //6 + 1 is greater than Vader's ability of 6
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");

        StealSaberWithWeaponLevitation(scn, true);
        scn.PrepareLSDestiny(6);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(scn.GetLSCard("obiwan"), saber));
        assertEquals(scn.LS, saber.getOwner());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("levitation").getZone());
    }

    @Test
    public void WeaponOfASithNotOnTableLetsWeaponBeStolenWithoutDestiny() {
        var scn = GetScenario();
        var saber = scn.GetDSCard("saber");

        StealSaberWithWeaponLevitation(scn, false);
        scn.PrepareLSDestiny(0);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(scn.GetLSCard("obiwan"), saber));
        assertEquals(scn.LS, saber.getOwner());
    }
}
