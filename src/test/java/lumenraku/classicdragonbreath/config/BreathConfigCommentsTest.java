package lumenraku.classicdragonbreath.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The descriptions in the generated config file must be plain ASCII. */
class BreathConfigCommentsTest {
    @Test
    void generatedConfigCommentsAreEnglish() {
        CommentedConfig generated = CommentedConfig.inMemory();
        BreathConfig.SPEC.correct(generated);
        List<String> comments = new ArrayList<>();
        collect(generated, comments);
        assertFalse(comments.isEmpty());
        assertEquals(List.of(), comments.stream().filter(c -> !c.chars().allMatch(ch -> ch < 128)).toList());
    }

    /** Every option comment starts with the Ice and Fire version it works with. */
    @Test
    void everyOptionSaysWhichIceAndFireItWorksWith() {
        CommentedConfig generated = CommentedConfig.inMemory();
        BreathConfig.SPEC.correct(generated);
        for (CommentedConfig.Entry section : generated.entrySet()) {
            String expected = switch (section.getKey()) {
                case "lightning" -> "[RLCraft Modern only]";
                case "official" -> "[Official only]";
                default -> "[Both]";
            };
            for (CommentedConfig.Entry option : ((CommentedConfig) section.getValue()).entrySet()) {
                assertTrue(option.getComment().startsWith(expected), section.getKey() + "." + option.getKey());
            }
        }
    }

    private static void collect(CommentedConfig config, List<String> comments) {
        for (CommentedConfig.Entry entry : config.entrySet()) {
            if (entry.getComment() != null) {
                comments.add(entry.getComment());
            }
            if (entry.getValue() instanceof CommentedConfig child) {
                collect(child, comments);
            }
        }
    }
}
