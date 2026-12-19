package indevo.exploration.salvage.specials;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.combat.ShipHullSpecAPI;
import com.fs.starfarer.api.combat.ShipVariantAPI;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * IndEvo's factory dialogue plus a preview of the four possible rewards.
 * Everything the original does (picker, reward logic, D-mod roll) is inherited unchanged.
 */
public class PreviewShipRouletteSpecial extends ShipRouletteSpecial {

    private static final float ICON_SIZE = 88f;

    @Override
    public void init(InteractionDialogAPI dialog, Object specialData) {
        inIntro = true;
        try {
            super.init(dialog, specialData);
        } finally {
            inIntro = false;
        }

        ShipRouletteSpecialData data = (ShipRouletteSpecialData) specialData;
        if (!data.hullIdDpMap.isEmpty()) showPreview(data);
    }

    /** True only while IndEvo's own init() prints the intro text. */
    private boolean inIntro = false;

    /** A sentence containing "no indication": group 1 = what precedes it, 2 = first letter, 3 = rest up to the phrase. */
    private static final Pattern NO_INDICATION = Pattern.compile("(^|[.!?]\\s+)([A-Z])([^.!?]*\\bno indication\\b)");

    /**
     * The original intro says there is no indication of what the factory can build, which the preview
     * contradicts. During the intro only, prefix that sentence with "At first glance,".
     * Anything that doesn't match, and every later text, passes through unchanged.
     */
    @Override
    public void addText(String format) {
        if (inIntro && format != null) {
            format = NO_INDICATION.matcher(format).replaceAll(m -> Matcher.quoteReplacement(
                    m.group(1) + "At first glance, " + m.group(2).toLowerCase() + m.group(3)));
        }
        super.addText(format);
    }

    private void showPreview(ShipRouletteSpecialData data) {
        // sorted by required DP, lowest first
        List<Map.Entry<String, Float>> entries = new ArrayList<>(data.hullIdDpMap.entrySet());
        Collections.sort(entries, new Comparator<Map.Entry<String, Float>>() {
            @Override
            public int compare(Map.Entry<String, Float> a, Map.Entry<String, Float> b) {
                return Float.compare(a.getValue(), b.getValue());
            }
        });

        List<FleetMemberAPI> members = new ArrayList<>();
        List<ShipHullSpecAPI> specs = new ArrayList<>();
        List<Float> dpValues = new ArrayList<>();

        for (Map.Entry<String, Float> e : entries) {
            ShipHullSpecAPI spec = Global.getSettings().getHullSpec(e.getKey());
            if (spec == null) continue;

            ShipVariantAPI variant = Global.getSettings().createEmptyVariant(Misc.genUID(), spec);
            members.add(Global.getFactory().createFleetMember(FleetMemberType.SHIP, variant));
            specs.add(spec);
            dpValues.add(e.getValue());
        }

        if (members.isEmpty()) return;

        text.addPara("However, the machine's dormant control interface is still readable, and lists the hulls it retains " +
                "the data to build. It will fabricate the most demanding hull whose requirement is exceeded by the " +
                "combined deployment points of the ships you feed it:");

        TooltipMakerAPI tooltip = text.beginTooltip();
        tooltip.addShipList(members.size(), 1, ICON_SIZE, Misc.getBasePlayerColor(), members, 0f);
        text.addTooltip();

        for (int i = 0; i < specs.size(); i++) {
            String dp = Misc.getRoundedValueMaxOneAfterDecimal(dpValues.get(i));
            text.addPara("%s - %s DP or more",
                    Misc.getTextColor(), Misc.getHighlightColor(),
                    specs.get(i).getHullNameWithDashClass(), dp);
        }

        text.addPara("The exact variant and its condition are only decided once the ship is fabricated.",
                Misc.getGrayColor());
    }
}