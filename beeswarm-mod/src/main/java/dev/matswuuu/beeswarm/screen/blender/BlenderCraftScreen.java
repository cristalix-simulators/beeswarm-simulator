package dev.matswuuu.beeswarm.screen.blender;

import ru.cristalix.enginex.element.GuiScreen;

public class BlenderCraftScreen extends GuiScreen {

    public boolean isLoaded() {
        return false;
    }

    @Override
    public GuiScreen clone() {
        return copy(new BlenderCraftScreen());
    }

}
