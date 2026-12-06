package lilbird.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.github.tavi.lilbird.api.models.TaxonCard;
import com.github.tavi.lilbird.api.models.TaxonGroup;


/** @see TaxonGroup#createGroups(List) */
public class TaxonGroupsTest {

    static TaxonCard createCard(String name, int speciesCount) {
        TaxonCard card = new TaxonCard(name);
        card.setSpeciesCount(speciesCount);
        return card;
    }
    
    static void print(List<TaxonGroup> groups) {
        int i = 1;
        for (TaxonGroup group : groups) {
            System.out.printf("Group #%d%n", i++);
            group.getCardsInGroup().forEach(System.out::println);
        }
    }


    @Test
    public void tinyRangeTest() {
        List<TaxonCard> cards = cardsOfTinyRange();
        List<TaxonGroup> groups = TaxonGroup.createGroups(cards);
        assertEquals(cards.size(), groups.size());
    }
    
    /** Each group should contain only 1 taxon. */
    private List<TaxonCard> cardsOfTinyRange() {
        return new ArrayList<>(
            List.of(
                createCard("Donacobiidae", 1),
                createCard("Buphagidae", 2),
                createCard("Hyliotidae", 4)
            )
        );
    }

    @Test
    public void improperRangeStartTest() {
        List<TaxonGroup> groups = TaxonGroup.createGroups(cardsWithImproperRangeStart());
        assertEquals(3, groups.size());
        int taxonsInFirstGroup = groups.get(0).getCardsInGroup().size();
        assertEquals(taxonsInFirstGroup, 2);
    }

    /** 
     * Creates a list that doesn't start at {@code N % 10 == 1}. 
     * The result should contain 3 groups.
     */
    private List<TaxonCard> cardsWithImproperRangeStart() {
        return new ArrayList<>(
            List.of(
                // First group
                createCard("Regulidae", 6),
                createCard("Psophodidae", 6),
                // Second group
                createCard("Climacteridae", 7),
                // Third group
                createCard("Alcippeidae", 10),
                createCard("Macrosphenidae", 18)
            )
        );
    }
    
    @Test
    public void basicTaxonGroupTest() {
        int expected = 4;
        List<TaxonGroup> groups = TaxonGroup.createGroups(usualCards(expected));
        assertEquals(expected, groups.size()); 
    }

    /** Creates a list of cards that should contain the specified number of groups. */
    private List<TaxonCard> usualCards(int groups) {
        List<TaxonCard> randomResult = new ArrayList<>();
        for (int i = 1; i < groups * 10; i++) {
            randomResult.add(createCard("FooSpam", i));
        }
        return randomResult;
    }

    @Test
    public void sharedSpeciesCountTest() {
        List<TaxonGroup> groups = TaxonGroup.createGroups(sharedSpeciesCount());
        assertEquals(2, groups.size());
        assertTrue(groups.get(0).isSharedSpeciesCount()); 
    }

    /** Creates 4 cards of large range, grouped into pairs with the shared species count. */
    private List<TaxonCard> sharedSpeciesCount() {
        return new ArrayList<>(
            List.of(
                createCard("AAA", 6),
                createCard("BBB", 6),
                createCard("CCC", 26),
                createCard("DDD", 26)
            )
        );
    }
    
}
