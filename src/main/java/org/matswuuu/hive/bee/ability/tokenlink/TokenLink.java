package org.matswuuu.hive.bee.ability.tokenlink;

import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.utils.annotations.JsonCache;

@JsonCache(files = "tokenLink")
public class TokenLink extends AbstractAbility {

    public TokenLink(String name, String localizedName, String description) {
        super(name, localizedName, description, AbilityType.POLLEN, 0);
    }

}
