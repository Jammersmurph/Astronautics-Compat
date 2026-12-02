package com.encdata.astronautics.space;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SpaceDataLoaderTest {
    @Test
    void replacementPrecedesMergeAtDefaultPriority() {
        var merge = patch("a_merge", "merge", 0);
        var replace = patch("z_base", "replace", 0);
        var patches = new ArrayList<>(List.of(merge, replace));
        patches.sort(SpaceDataLoader.PATCH_ORDER);
        assertEquals(List.of(replace, merge), patches);
    }

    @Test
    void priorityTakesPrecedenceAndPathsBreakTies() {
        var early = patch("z_early", "replace", -1);
        var first = patch("a_merge", "merge", 0);
        var second = patch("b_merge", "merge", 0);
        var late = patch("a_late", "replace", 1);
        var patches = new ArrayList<>(List.of(late, second, early, first));
        patches.sort(SpaceDataLoader.PATCH_ORDER);
        assertEquals(List.of(early, first, second, late), patches);
    }

    @Test
    void mergeUpdatesBodiesByIdWithoutMutatingInputs() {
        JsonObject base = json("""
                {"stars":[{"id":"test:sun","bodies":[
                  {"id":"test:earth","radius":10,"environment":{"oxygen":true}},
                  {"id":"test:mars","radius":5}]}]}
                """);
        JsonObject patch = json("""
                {"stars":[{"id":"test:sun","bodies":[
                  {"id":"test:earth","radius":20},
                  {"id":"test:moon","radius":1}]}]}
                """);
        JsonObject originalBase = base.deepCopy();
        JsonObject originalPatch = patch.deepCopy();

        JsonObject merged = SpaceDataLoader.mergeObjects(base, patch);
        var bodies = merged.getAsJsonArray("stars").get(0).getAsJsonObject().getAsJsonArray("bodies");
        assertEquals(3, bodies.size());
        assertEquals(20, bodies.get(0).getAsJsonObject().get("radius").getAsInt());
        assertTrue(bodies.get(0).getAsJsonObject().getAsJsonObject("environment").get("oxygen").getAsBoolean());
        assertEquals("test:mars", bodies.get(1).getAsJsonObject().get("id").getAsString());
        assertEquals("test:moon", bodies.get(2).getAsJsonObject().get("id").getAsString());
        assertEquals(originalBase, base);
        assertEquals(originalPatch, patch);
    }

    @Test
    void malformedBodyPatchIsRejected() {
        assertThrows(RuntimeException.class, () -> SpaceDataLoader.mergeObjects(
                json("{\"stars\":[]}"), json("{\"stars\":[{\"radius\":10}]}")));
    }

    private static SpaceDataLoader.Patch patch(String path, String mode, int priority) {
        return new SpaceDataLoader.Patch(ResourceLocation.parse("test:" + path),
                ResourceLocation.parse("test:galaxy"), mode, priority, new JsonObject(), List.of());
    }

    private static JsonObject json(String value) {
        return JsonParser.parseString(value).getAsJsonObject();
    }
}
