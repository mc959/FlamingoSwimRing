package mc959.flamingo;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FlamingoSwimRing implements ModInitializer {
    public static final String MOD_ID = "flamingoswimring";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Flamingo Swim Ring initialized.");
    }
}
