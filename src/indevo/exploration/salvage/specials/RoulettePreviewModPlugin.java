package indevo.exploration.salvage.specials;

import com.fs.starfarer.api.BaseModPlugin;
import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.LocationAPI;
import com.fs.starfarer.api.campaign.SectorEntityToken;
import com.fs.starfarer.api.util.Misc;
import indevo.exploration.salvage.specials.ShipRouletteSpecial.ShipRouletteSpecialData;

/**
 * Swaps IndEvo's factory data for the preview-enabled subclass while the game runs,
 * and puts the original back around every save so saves never depend on this mod.
 */
public class RoulettePreviewModPlugin extends BaseModPlugin {

    @Override
    public void onGameLoad(boolean newGame) {
        swapAll(true);
    }

    @Override
    public void beforeGameSave() {
        swapAll(false);
    }

    @Override
    public void afterGameSave() {
        swapAll(true);
    }

    @Override
    public void onGameSaveFailed() {
        // beforeGameSave already restored the originals
        swapAll(true);
    }

    private static void swapAll(boolean toPreview) {
        if (Global.getSector() == null) return;

        for (LocationAPI location : Global.getSector().getAllLocations()) {
            for (SectorEntityToken entity : location.getAllEntities()) {
                Object special = Misc.getSalvageSpecial(entity);
                Object swapped = convert(special, toPreview);
                if (swapped != special) Misc.setSalvageSpecial(entity, swapped);

                // the game can park the special in a second memory slot, which gets saved too
                Object prev = Misc.getPrevSalvageSpecial(entity);
                Object swappedPrev = convert(prev, toPreview);
                if (swappedPrev != prev) Misc.setPrevSalvageSpecial(entity, swappedPrev);
            }
        }
    }

    private static Object convert(Object o, boolean toPreview) {
        if (toPreview) {
            if (o instanceof ShipRouletteSpecialData && !(o instanceof PreviewShipRouletteSpecialData)) {
                return new PreviewShipRouletteSpecialData((ShipRouletteSpecialData) o);
            }
        } else if (o instanceof PreviewShipRouletteSpecialData) {
            return ((PreviewShipRouletteSpecialData) o).original;
        }
        return o;
    }
}