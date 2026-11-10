package dev.matswuuu.simulator.beeswarm.flower;

import com.google.gson.annotations.SerializedName;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum FlowerColor {

    @SerializedName("RED")
    RED("¨a91925"),
    @SerializedName("BLUE")
    BLUE("¨2a66bd"),
    @SerializedName("WHITE")
    WHITE("¨ffffff");

    private final String textColor;

}
