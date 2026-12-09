package in.begh.util;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.Strings;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Stream;

@UtilityClass
public class Inputs {
    @SneakyThrows
    public String string(String filename) {
        return IOUtils.resourceToString(cleanFilename(filename), StandardCharsets.UTF_8);
    }

    @SneakyThrows
    public Stream<String> stream(String filename) {
        return string(filename).lines();
    }

    @SneakyThrows
    public List<String> lines(String filename) {
        return string(filename).lines().toList();
    }

    private String cleanFilename(String filename) {
        return Strings.CI.prependIfMissing(filename, "/");
    }
}
