package com.github.tavi.lilbird.api.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import lombok.NoArgsConstructor;


/** A group of {@link TaxonCard}s that fit into a specific species range. */
@Data @NoArgsConstructor
public class TaxonGroup {

    /** Compares two taxons by their species count, in ascending order. */
    public static int compareBySpecies(TaxonCard a, TaxonCard b) {
        return Integer.compare(a.getSpeciesCount(), b.getSpeciesCount());
    }

    /**
     * Groups the given cards by species count. <p>
     * If the total species range of cards ({@code max - min})
     * is less than 10, groups by the exact number of species. <p>
     * If the range doesn't have a proper start (such as 1, 11, 21, ...), 
     * groups by the exact number of species until this condition is met; 
     * then groups by ranges of ten (e.g. 10+, 20+, 30+, ...). <p>
     * In all other cases groups by ranges of ten right away.
     */
    public static List<TaxonGroup> createGroups(List<TaxonCard> fromCards) {
        fromCards.sort(TaxonGroup::compareBySpecies);

        int rangeStart = fromCards.get(0).getSpeciesCount();
        int rangeEnd = fromCards.get(fromCards.size() - 1).getSpeciesCount();
        int rangeSize = rangeEnd - rangeStart;

        boolean rangeIsTiny = (rangeSize < 10);
        boolean newRangeStartReached = (rangeStart < 10) ? (rangeStart % 10 == 1) : (rangeStart % 10 == 0);

        Map<Integer,List<TaxonCard>> groupedByTen = new TreeMap<>();
        for (TaxonCard card : fromCards) {
            int key = card.getSpeciesCount();
            if (!newRangeStartReached)
                newRangeStartReached = (key / 10 != rangeStart / 10);
            // Group by 10 if:
            if (!rangeIsTiny && newRangeStartReached) {
                key /= 10;
                key *= 10;
                newRangeStartReached = newRangeStartReached || (key % 10 == 1);
            }
            // Else group by exact species count
            groupedByTen
                .computeIfAbsent(key, k -> new ArrayList<>())
                .add(card);
        }

        return groupedByTen.entrySet()
            .stream()
            .map(e -> new TaxonGroup(e.getValue()))
            .toList();
    }
    


    List<TaxonCard> cardsInGroup;

    /** Calls {@link #setCardsInGroup(List)} on initialization. */
    private TaxonGroup(List<TaxonCard> fromCards) {
        setCardsInGroup(fromCards);
    }


    /** 
     * Sets the contained cards and sorts the list by species count.
     * <p>
     * <b>Note</b>: This method is only for the Jackson library.
     * Prefer using {@link #compareBySpecies(TaxonCard, TaxonCard)} instead.
     */
    @JsonProperty("cards_in_group")
    public void setCardsInGroup(List<TaxonCard> cards) {
        cardsInGroup = cards;
        cardsInGroup.sort(TaxonGroup::compareBySpecies);
    }

    /** @return The minimum number of taxon species in this group. */
    @JsonProperty(
        value = "min_species",
        access = JsonProperty.Access.READ_ONLY
    )
    public int getMinSpecies() {
        TaxonCard first = cardsInGroup.get(0);
        return first.getSpeciesCount();
    }

    /** @return The maximum number of taxon species in this group. */
    @JsonProperty(
        value = "max_species",
        access = JsonProperty.Access.READ_ONLY
    )
    public int getMaxSpecies() {
        TaxonCard last = cardsInGroup.get(cardsInGroup.size() - 1);
        return last.getSpeciesCount();
    }

    /** @return {@code true} if all of the taxons in this group share the same species count. */
    public boolean isSharedSpeciesCount() {
        return getMinSpecies() == getMaxSpecies();
    }

}
