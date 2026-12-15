
package by.bsut.staris.stations;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.stream.Collectors;

/** Справочник станций Гомельского отделения Белорусской железной дороги. */
public final class StationRegistry {

    private final List<Station> stations;

    /** Создаёт справочник с заданным набором станций. */
    public StationRegistry(List<Station> stations) {
        this.stations = List.copyOf(stations);
    }

    /** Создаёт справочник со стандартным набором станций. */
    public StationRegistry() {
        this.stations = List.of(
                new Station("Гомель-Пассажирский", Line.GOMEL_ZHLOBIN,
                        StationType.PASSENGER, 0),
                new Station("Ельск", Line.GOMEL_ELSK,
                        StationType.FREIGHT, 165),
                new Station("Костюковка", Line.GOMEL_ZHLOBIN,
                        StationType.INTERMEDIATE, 12),
                new Station("Словечно", Line.KALINKOVICHI_SLOVECHNO,
                        StationType.FREIGHT, 199),
                new Station("Речица", Line.GOMEL_KALINKOVICHI,
                        StationType.INTERMEDIATE, 44),
                new Station("Гомель-Сортировочный", Line.GOMEL_ZHLOBIN,
                        StationType.MARSHALLING, 2),
                new Station("Рогачёв", Line.GOMEL_ZHLOBIN,
                        StationType.INTERMEDIATE, 113),
                new Station("Новобелицкая", Line.GOMEL_HORNOSTAIVKA,
                        StationType.INTERMEDIATE, 49),
                new Station("Красный Берег", Line.GOMEL_MINSK,
                        StationType.INTERMEDIATE, 104),
                new Station("Тереховка", Line.GOMEL_BAKHMACH,
                        StationType.INTERMEDIATE, 42),
                new Station("Демехи", Line.GOMEL_KALINKOVICHI,
                        StationType.INTERMEDIATE, 25),
                new Station("Житковичи", Line.LUNINETS_KALINKOVICHI,
                        StationType.INTERMEDIATE, 215),
                new Station("Добруш", Line.GOMEL_BRYANSK,
                        StationType.FREIGHT, 25),
                new Station("Мозырь", Line.GOMEL_KALINKOVICHI,
                        StationType.FREIGHT, 138)
        );
    }

    /** Возвращает все станции справочника. */
    public List<Station> all() {
        return stations;
    }

    /** Возвращает все станции по расстоянию от Гомеля. */
    public List<Station> getAll() {
        return sortedByDistance();
    }

    /** Ищет станцию по названию без учёта регистра. */
    public Optional<Station> findByName(String name) {
        if (name == null) {
            return Optional.empty();
        }

        String searchName = name.trim();

        return stations.stream()
                .filter(station ->
                        station.name().equalsIgnoreCase(searchName))
                .findFirst();
    }

    /** Возвращает расстояние между двумя станциями одного направления. */
    public int distanceBetween(String firstName, String secondName) {
        if (firstName == null || secondName == null) {
            throw new IllegalArgumentException(
                    "Название станции не может быть null");
        }

        Station first = findByName(firstName)
                .orElseThrow(() ->
                        new IllegalArgumentException("Первая станция не найдена"));

        Station second = findByName(secondName)
                .orElseThrow(() ->
                        new IllegalArgumentException("Вторая станция не найдена"));

        if (first.line() != second.line()) {
            throw new IllegalArgumentException(
                    "Станции находятся на разных направлениях");
        }

        return Math.abs(
                first.distanceFromGomelKm()
                        - second.distanceFromGomelKm());
    }

    /** Возвращает станции указанного направления. */
    public List<Station> findByLine(Line line) {
        if (line == null) {
            throw new IllegalArgumentException(
                    "Направление не может быть null");
        }

        return stations.stream()
                .filter(station -> station.line() == line)
                .toList();
    }

    /** Возвращает станции заданного типа. */
    public List<Station> findByType(StationType type) {
        if (type == null) {
            throw new IllegalArgumentException(
                    "Тип станции не может быть null");
        }

        return stations.stream()
                .filter(station -> station.type() == type)
                .toList();
    }

    /** Возвращает самую удалённую от Гомеля станцию. */
    public Optional<Station> farthest() {
        return stations.stream()
                .max(Comparator.comparingInt(
                        Station::distanceFromGomelKm));
    }

    /** Формирует таблицу станций в формате файла STATIONS.md. */
    public String toMarkdownTable() {
        StringBuilder sb = new StringBuilder();

        sb.append("| Станция | Направление | Тип | Расстояние от Гомеля, км |\n");
        sb.append("| --- | --- | --- | --- |\n");

        for (Station station : stations) {
            sb.append("| ").append(station.name())
                    .append(" | ").append(station.line())
                    .append(" | ").append(station.type())
                    .append(" | ").append(station.distanceFromGomelKm())
                    .append(" |\n");
        }

        return sb.toString().trim();
    }

    /** Возвращает названия станций с заданным префиксом. */
    public List<String> namesStartingWith(String prefix) {
        if (prefix == null) {
            throw new IllegalArgumentException(
                    "Префикс не может быть null");
        }

        String searchPrefix = prefix.trim().toLowerCase();

        return stations.stream()
                .map(Station::name)
                .filter(name -> name.toLowerCase().startsWith(searchPrefix))
                .sorted()
                .toList();
    }

    /** Возвращает станции по расстоянию, при равенстве — по наименованию. */
    public List<Station> sortedByDistance() {
        return stations.stream()
                .sorted(Comparator
                        .comparingInt(Station::distanceFromGomelKm)
                        .thenComparing(Station::name))
                .toList();
    }
    public Map<Line, Long> countByLine() {
        return stations.stream()
                .collect(Collectors.groupingBy(Station::line, Collectors.counting()));
    }
}
