package lumenraku.classicdragonbreath.config;

import com.electronwill.nightconfig.core.CommentedConfig;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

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
