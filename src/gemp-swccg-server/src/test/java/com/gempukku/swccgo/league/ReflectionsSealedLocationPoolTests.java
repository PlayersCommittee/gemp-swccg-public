package com.gempukku.swccgo.league;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.game.CardCollection;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class ReflectionsSealedLocationPoolTests {
    @Test
    public void ReflectionsSealedNeverIssuesAnEpisodeILocation() {
        var library = new SwccgCardBlueprintLibrary();
        var product = new SealedLeagueProduct();

        // Each location is drawn at random from a pool, so draw often enough to see every card in all four pools
        for (int i = 0; i < 500; i++) {
            var firstWeek = product.getCollectionForSeries(SealedLeagueType.REFLECTIONS_SEALED.getSealedCode(), 0);
            int locations = 0;
            for (CardCollection.Item item : firstWeek.getAll().values()) {
                if (item.getType() == CardCollection.Item.Type.CARD) {
                    var blueprint = library.getSwccgoCardBlueprint(item.getBlueprintId());
                    if (blueprint.getCardCategory() == CardCategory.LOCATION) {
                        locations++;
                        assertFalse(blueprint.hasIcon(Icon.EPISODE_I));
                    }
                }
            }
            assertEquals(4, locations);
        }
    }
}
