package service;

import models.Dog;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

public class ExportService {

    public static String buildReport(List<Dog> dogs) {
        StringBuilder sb = new StringBuilder();
        sb.append("Ukupno pasa: ").append(dogs.size()).append('\n');
        sb.append("U skloništu: ").append(count(dogs, "U skloništu", true)).append('\n');
        sb.append("Udomljeni: ").append(count(dogs, "Udomljen", true)).append('\n');
        sb.append("Na liječenju: ").append(count(dogs, "Na liječenju", true)).append('\n');
        sb.append('\n');
        sb.append("Po veličini:\n");
        sb.append("Mali: ").append(count(dogs, "Mali", false)).append('\n');
        sb.append("Srednji: ").append(count(dogs, "Srednji", false)).append('\n');
        sb.append("Veliki: ").append(count(dogs, "Veliki", false)).append('\n');
        return sb.toString();
    }

    private static long count(List<Dog> dogs, String value, boolean byStatus) {
        return dogs.stream()
                .filter(d -> value.equals(byStatus ? d.getStatus() : d.getSize()))
                .count();
    }

    public static void export(List<Dog> dogs, Path file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file.toFile(), StandardCharsets.UTF_8))) {
            writer.write(buildReport(dogs));
        }
    }
}
