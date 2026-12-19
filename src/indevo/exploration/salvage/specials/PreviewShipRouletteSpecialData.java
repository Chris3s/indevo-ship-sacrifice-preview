package indevo.exploration.salvage.specials;

import com.fs.starfarer.api.impl.campaign.rulecmd.salvage.SalvageSpecialInteraction;
import indevo.exploration.salvage.specials.ShipRouletteSpecial;

/**
 * Stand-in for IndEvo's ShipRouletteSpecialData that hands out the preview-enabled plugin.
 *
 * Instances only exist while the game is running: RoulettePreviewModPlugin swaps them in on load
 * and swaps the untouched original back in before every save, so save files never reference this class.
 */
public class PreviewShipRouletteSpecialData extends ShipRouletteSpecial.ShipRouletteSpecialData {

    /** The original data object, restored before saving. */
    public final ShipRouletteSpecial.ShipRouletteSpecialData original;

    public PreviewShipRouletteSpecialData(ShipRouletteSpecial.ShipRouletteSpecialData original) {
        // The super constructor rolls a fresh hull selection; we discard it and copy the real one over.
        super(original.qualityLevel);
        this.original = original;

        hullIdDpMap.clear();
        hullIdDpMap.putAll(original.hullIdDpMap);
    }

    @Override
    public SalvageSpecialInteraction.SalvageSpecialPlugin createSpecialPlugin() {
        return new PreviewShipRouletteSpecial();
    }
}