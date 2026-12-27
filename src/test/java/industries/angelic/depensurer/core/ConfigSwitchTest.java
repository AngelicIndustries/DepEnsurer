package industries.angelic.depensurer.core;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ConfigSwitchTest {

    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private File config;

    @Before
    public void setUp() throws Exception {
        config = temp.getRoot();
        Files.write(
            new File(config, "mod.cfg").toPath(),
            ("# Configuration file\n\n" + "general {\n"
                + "    B:giraffe=false\n"
                + "}\n\n"
                + "mobs {\n"
                + "    # A comment\n"
                + "    B:giraffe=true\n"
                + "    B:\"spaced key\"=TRUE\n"
                + "    I:giraffeWeight=8\n\n"
                + "    \"inner part\" {\n"
                + "        B:deep=true\n"
                + "    }\n\n"
                + "    B:after=false\n"
                + "}\n").getBytes(StandardCharsets.UTF_8));
    }

    @Test
    public void readsTheKeyInItsCategory() {
        assertTrue(ConfigSwitch.isOn(config, "mod.cfg:mobs.giraffe"));
        assertFalse(ConfigSwitch.isOn(config, "mod.cfg:general.giraffe"));
    }

    @Test
    public void handlesQuotesCaseAndNesting() {
        assertTrue(ConfigSwitch.isOn(config, "mod.cfg:MOBS.spaced key"));
        assertTrue(ConfigSwitch.isOn(config, "mod.cfg:mobs.inner part.deep"));
        assertFalse(ConfigSwitch.isOn(config, "mod.cfg:mobs.deep"));
        assertFalse(ConfigSwitch.isOn(config, "mod.cfg:mobs.after"));
    }

    @Test
    public void missingOrMalformedIsOff() {
        assertFalse(ConfigSwitch.isOn(config, "other.cfg:mobs.giraffe"));
        assertFalse(ConfigSwitch.isOn(config, "mod.cfg:mobs.missing"));
        assertFalse(ConfigSwitch.isOn(config, "mod.cfg:mobs.giraffeWeight"));
        assertFalse(ConfigSwitch.isOn(config, "mod.cfg"));
        assertFalse(ConfigSwitch.isOn(config, "mod.cfg:giraffe"));
        assertFalse(ConfigSwitch.isOn(config, ":mobs.giraffe"));
    }
}
