package dev.akarah.ucgt.web.registry.types;

import dev.akarah.ucgt.web.util.Vec3;

public record MobSpawnRule(
        Vec3 pos,
        String type
) {
}
