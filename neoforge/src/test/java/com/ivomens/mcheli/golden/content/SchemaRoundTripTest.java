package com.ivomens.mcheli.golden.content;

import com.ivomens.mcheli.content.bind.HudYamlReader;
import com.ivomens.mcheli.content.bind.YamlReader;
import com.ivomens.mcheli.core.content.def.hud.HudOp;
import com.ivomens.mcheli.core.content.def.hud.HudProgram;
import com.ivomens.mcheli.core.content.def.throwable.ThrowableDefinition;
import com.ivomens.mcheli.core.content.def.throwable.ThrowableSchema;
import com.ivomens.mcheli.content.def.vehicle.VehicleFile;
import com.ivomens.mcheli.content.def.vehicle.VehicleSchema;
import com.ivomens.mcheli.content.def.weapon.WeaponDefinition;
import com.ivomens.mcheli.content.def.weapon.WeaponSchema;
import com.ivomens.mcheli.content.emit.HudEmitter;
import com.ivomens.mcheli.content.emit.SchemaEmitter;
import com.ivomens.mcheli.content.registry.LoadedContent;
import com.ivomens.mcheli.core.content.schema.ContentDefinition;
import com.ivomens.mcheli.core.content.schema.Schema;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Content read through a schema survives conversion exactly: definition, emitted YAML, definition again
 * gives an equal record, for the legacy TXT corpus and for every bundled file. This is stricter than the
 * dump comparison of {@link EmitterRoundTripTest}, which only sees the values run-time code reads.
 * HUD programs, which are not one schema, go through the HUD emitter and reader; they compare equal apart
 * from the TXT line numbers YAML has no place for.
 */
class SchemaRoundTripTest {

    private static Schema<?> schemaOf(ContentDefinition definition) {
        if (definition instanceof ThrowableDefinition throwable) {
            return ThrowableSchema.SCHEMA;
        } else if (definition instanceof WeaponDefinition weapon) {
            return WeaponSchema.SCHEMA;
        } else if (definition instanceof VehicleFile vehicle) {
            return VehicleSchema.forKind(vehicle.kind());
        }
        throw new IllegalArgumentException("no schema for " + definition.getClass());
    }

    @TestFactory
    List<DynamicTest> txtCorpus() {
        return roundTrips(TxtFixtures.load());
    }

    @TestFactory
    List<DynamicTest> bundledYaml() {
        return roundTrips(ContentPipeline.load(ContentPipeline.bundledPack()));
    }

    private static List<DynamicTest> roundTrips(Map<String, LoadedContent<?, ?>> parsed) {
        List<DynamicTest> tests = new ArrayList<>();
        parsed.forEach((file, loaded) -> tests.add(DynamicTest.dynamicTest(file,
                () -> checkRoundTrip(file, loaded.entry().definition()))));
        return tests;
    }

    private static void checkRoundTrip(String file, ContentDefinition definition) {
        if (definition instanceof HudProgram program) {
            checkHudRoundTrip(file, program);
            return;
        }
        @SuppressWarnings("unchecked")
        Schema<ContentDefinition> schema = (Schema<ContentDefinition>) schemaOf(definition);
        String yaml = SchemaEmitter.emit(schema, definition);
        ContentDefinition again = YamlReader.read(schema, definition.name(), file, yaml.lines().toList());
        assertEquals(definition, again, () -> "the YAML emitted for " + file + " reads back differently:\n" + yaml);
    }

    private static void checkHudRoundTrip(String file, HudProgram program) {
        String yaml = HudEmitter.emit(program);
        HudProgram again = HudYamlReader.read(program.name(), file, yaml.lines().toList());
        assertEquals(withoutLines(program), withoutLines(again),
                () -> "the YAML emitted for " + file + " reads back differently:\n" + yaml);
    }

    private static HudProgram withoutLines(HudProgram program) {
        return new HudProgram(program.name(), program.ignoreAutoScale(), withoutLines(program.ops()),
                program.formatVersion());
    }

    private static List<HudOp> withoutLines(List<HudOp> ops) {
        return ops.stream().map(SchemaRoundTripTest::withoutLine).toList();
    }

    private static HudOp withoutLine(HudOp op) {
        if (op instanceof HudOp.If block) {
            return new HudOp.If(0, block.condition(), withoutLines(block.body()), withoutLines(block.otherwise()), 0);
        } else if (op instanceof HudOp.Exit exit) {
            return new HudOp.Exit(0);
        } else if (op instanceof HudOp.Call call) {
            return new HudOp.Call(0, call.hud());
        } else if (op instanceof HudOp.Color color) {
            return new HudOp.Color(0, color.argb());
        } else if (op instanceof HudOp.DrawString text) {
            return new HudOp.DrawString(0, text.position(), text.format(), text.variables(), text.centered());
        } else if (op instanceof HudOp.DrawRect rect) {
            return new HudOp.DrawRect(0, rect.position(), rect.size());
        } else if (op instanceof HudOp.DrawLine line) {
            return new HudOp.DrawLine(0, line.points(), line.striped(), line.pattern(), line.factor());
        } else if (op instanceof HudOp.DrawTexture texture) {
            return new HudOp.DrawTexture(0, texture.texture(), texture.position(), texture.size(),
                    texture.uvPosition(), texture.uvSize(), texture.rotation());
        } else if (op instanceof HudOp.DrawRadar radar) {
            return new HudOp.DrawRadar(0, radar.entityRadar(), radar.position(), radar.size(), radar.rotation());
        } else if (op instanceof HudOp.DrawGraduation scale) {
            return new HudOp.DrawGraduation(0, scale.type(), scale.position(), scale.rotation(), scale.roll());
        } else if (op instanceof HudOp.CameraRotation camera) {
            return new HudOp.CameraRotation(0, camera.position());
        }
        throw new IllegalArgumentException("unexpected: " + op);
    }
}
