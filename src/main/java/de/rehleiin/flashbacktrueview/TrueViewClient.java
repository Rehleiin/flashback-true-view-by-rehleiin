package de.rehleiin.flashbacktrueview;

import com.moulberry.flashback.action.ActionRegistry;
import net.fabricmc.api.ClientModInitializer;

public class TrueViewClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ActionRegistry.register(TrueViewAction.INSTANCE);
        ActionRegistry.register(BoatAction.INSTANCE);
    }
}
