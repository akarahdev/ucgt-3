package dev.akarah.ucgt.web.registry;

import dev.akarah.ucgt.web.registry.types.Banner;
import dev.akarah.ucgt.web.registry.types.ItemType;
import dev.akarah.ucgt.web.registry.types.MobType;
import dev.akarah.ucgt.web.registry.types.Region;
import org.jspecify.annotations.Nullable;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Component
public class RegistryResource {
    public Registry<ItemType> itemTypes;
    public Registry<MobType> mobTypes;
    public Registry<Banner> banners;
    public Registry<Region> regions;

    public Registry<Registry<?>> allRegistries = new Registry<Registry<?>>() {
        @Override
        public @Nullable Registry<?> getOrNull(String key) {
            return switch (key) {
                case "registries" -> allRegistries;
                case "item_type" -> itemTypes;
                case "mob_type" -> mobTypes;
                case "banner" -> banners;
                case "region" -> regions;
                default -> null;
            };
        }

        @Override
        public List<String> keys() {
            return List.of("item_type", "mob_type");
        }
    };

    private static final ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
    private static final JsonMapper mapper = new JsonMapper();

    public void reload() {
        this.itemTypes = loadFromClasspath(ItemType.class, "item_type");
        this.mobTypes = loadFromClasspath(MobType.class, "mob_type");
        this.banners = loadFromClasspath(Banner.class, "banner");
        this.regions = loadFromClasspath(Region.class, "region");
    }

    public RegistryResource() {
        this.reload();
    }

    private static <T> MappedRegistry<T> loadFromClasspath(Class<T> clazz, String registry) {
        try {
            Map<String, T> out = new HashMap<>();



            String leadingDir = "./src/main/resources/" + registry + "/";

            try(Stream<Path> stream = Files.walk(Path.of(leadingDir))) {
                stream.filter(Files::isRegularFile)
                        .forEach(path -> {
                            try (InputStream in = Files.newInputStream(path)) {
                                String inputData = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                                T data = mapper.readValue(inputData, clazz);
                                out.put(
                                        path.toString().replace(leadingDir, "").replace(".json", ""),
                                        data
                                );
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        });
            }

            System.out.println(out.keySet());

            return new MappedRegistry<>(out);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
