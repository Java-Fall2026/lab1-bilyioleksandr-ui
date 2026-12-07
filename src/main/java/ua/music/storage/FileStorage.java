package ua.music.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class FileStorage<T> {

    private final Class<T> type;
    private final ObjectMapper jsonMapper;
    private final ObjectMapper yamlMapper;

    public FileStorage(Class<T> type) {
        this.type = Objects.requireNonNull(type, "Target entity type must not be null");
        this.jsonMapper = configureMapper(JsonMapper.builder().build());
        this.yamlMapper = configureMapper(YAMLMapper.builder().build());
    }

    public List<T> load(Path file) throws IOException {
        Objects.requireNonNull(file, "File path must not be null");
        ObjectMapper mapper = mapperFor(DataFormat.fromPath(file));
        var collectionType = mapper.getTypeFactory().constructCollectionType(List.class, type);
        return mapper.readValue(file.toFile(), collectionType);
    }

    public void save(Path file, List<T> items) throws IOException {
        Objects.requireNonNull(file, "File path must not be null");
        Objects.requireNonNull(items, "Items list must not be null");
        ObjectMapper mapper = mapperFor(DataFormat.fromPath(file));
        mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), items);
    }

    private ObjectMapper mapperFor(DataFormat format) {
        return switch (format) {
            case JSON -> jsonMapper;
            case YAML -> yamlMapper;
        };
    }

    private static ObjectMapper configureMapper(ObjectMapper mapper) {
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}