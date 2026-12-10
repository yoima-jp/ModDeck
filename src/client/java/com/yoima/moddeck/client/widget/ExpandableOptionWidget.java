package com.yoima.moddeck.client.widget;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shared interaction contract for widgets that render a popup outside their row. */
public interface ExpandableOptionWidget {
    boolean handleExpandedClick(double mouseX, double mouseY);
    void collapseIfOutside(double mouseX, double mouseY);
    void setPopupViewport(int top, int bottom);
    boolean isExpanded();
    /** Restores the open state when the owning option survives a screen rebuild. */
    default void setExpanded(boolean expanded) {}
    void extractPopupRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta);
    default boolean handleExpandedDrag(double mouseX, double mouseY) { return false; }
    default void handleExpandedRelease() {}
    default boolean handleExpandedScroll(double mouseX, double mouseY, double scrollY) { return false; }
}
