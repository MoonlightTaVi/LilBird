package com.github.tavi.lilbird.api.pub;

import java.util.List;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.BindParam;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.tavi.lilbird.api.models.TaxonCard;
import com.github.tavi.lilbird.api.models.TaxonGroup;
import com.github.tavi.lilbird.services.TaxonService;
import com.github.tavi.lilbird.util.enums.TaxonType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


/**
 * @see com.github.tavi.lilbird.models.entities.Taxon
 * @see TaxonomyService
 */
@Validated 
@RestController
@RequestMapping("api/v1/taxons")
public class TaxonsPublicAPI {

    @Autowired
    TaxonService service;


    @GetMapping("/filter/{taxonType}")
    public ResponseEntity<List<TaxonCard>> filterBySpecies(@Valid TaxonFilterParams params) {
        return ResponseEntity.ok(filterBySpeciesRange(params));
    }

    @GetMapping("/filter/{taxonType}/group")
    public ResponseEntity<List<TaxonGroup>> groupBySpecies(@Valid TaxonFilterParams params) {
        List<TaxonCard> cards = filterBySpeciesRange(params);
        return ResponseEntity.ok(TaxonGroup.createGroups(cards));
    }


    private List<TaxonCard> filterBySpeciesRange(TaxonFilterParams params) {
        return service.filterBySpeciesRange(
            params.taxonType, 
            params.species, 
            params.range, 
            params.locale
        );
    }

 
    /** 
     * This data class contains the common request parameters for taxon filtering.
     * 
     * @see org.springframework.web.bind.annotation.ModelAttribute
     */
    @Data
    public static class TaxonFilterParams {

        @BindParam("taxonType")
        @NotNull(message = "Must be a valid taxon type (e.g. family).")
        public TaxonType taxonType = null;
        @BindParam("species")
        @Min(value = 1, message = "Species count is required and must be greater than 0.")
        public Integer species = null;
        @BindParam("range")
        @Min(value = 0, message = "Species range is optional, but must be positive or 0.")
        public int range = 0;
        @BindParam("locale")
        @NotNull(message = "Locale is optional (defaults to 'en'), but must be a valid language tag")
        public Locale locale = Locale.ENGLISH;

    }

}
