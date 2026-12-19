package velrondevs.megacells.integration;

import java.util.function.Supplier;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.moddiscovery.ModInfo;
import net.neoforged.neoforge.common.util.Lazy;

import velrondevs.megacells.definition.MEGATranslations;
import velrondevs.megacells.integration.ae2wt.AE2WTIntegration;
import velrondevs.megacells.integration.appex.AppExIntegration;
import velrondevs.megacells.integration.appflux.AppFluxIntegration;
import velrondevs.megacells.integration.appmek.AppMekIntegration;

@SuppressWarnings("Convert2MethodRef")
public enum Addons {
    AE2WTLIB("AE2WTLib", () -> new AE2WTIntegration()),
    APPMEK("Applied Mekanistics", () -> new AppMekIntegration()),
    // No 26.1.2 release for these yet: their integration code is kept in the repo but excluded from the build
    APPBOT("Applied Botanics"),
    ARSENG("Ars Énergistique"),
    APPEX("Applied Experienced", () -> new AppExIntegration()),
    APPFLUX("Applied Flux", () -> new AppFluxIntegration()),
    APPLIEDE("AppliedE"),
    APPLIEDSOUL("Applied Soul"),
// APPELEM("Applied Elemental"),
;

    private final String modName;
    private final Supplier<IntegrationHelper> helper;
    private final boolean enabled; // TODO: Needs a more dynamic approach than this...

    Addons(String modName) {
        this(modName, () -> new IntegrationHelper() {}, false);
    }

    Addons(String modName, Supplier<IntegrationHelper> helper) {
        this(modName, helper, true);
    }

    Addons(String modName, Supplier<IntegrationHelper> helper, boolean enabled) {
        this.modName = modName;
        this.helper = Lazy.of(helper);
        this.enabled = enabled;
    }

    public String getModId() {
        return name().toLowerCase();
    }

    public IntegrationHelper getHelper() {
        return helper.get();
    }

    public boolean isLoaded() {
        return enabled
                && (ModList.get() != null
                        ? ModList.get().isLoaded(getModId())
                        : LoadingModList.get().getMods().stream()
                                .map(ModInfo::getModId)
                                .anyMatch(getModId()::equals));
    }

    public Component getUnavailableTooltip() {
        return (enabled ? MEGATranslations.NotInstalled.text(modName) : MEGATranslations.NotYetAvailable.text())
                .withStyle(ChatFormatting.GRAY);
    }
}
