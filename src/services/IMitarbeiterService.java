package services;

import models.Mitarbeiter;
import java.util.List;
import java.util.function.Predicate;

//Hier definiere ich alle MEthoden, die jeder Service haben muss um View zu bedienen
public interface IMitarbeiterService {
    List<String> readDepartments();
    List<Mitarbeiter> readAll();
    List<Mitarbeiter> readbyFilter(Predicate<Mitarbeiter> filter);
    void delete(int index);
    void create(Mitarbeiter mitarbeiter);

    void update(int row, String feldNamen, Object wert);
}
