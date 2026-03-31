package services;

import models.Mitarbeiter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class MitarbeiterListService implements IMitarbeiterService {
    private List<Mitarbeiter> listMitarbeiter;

    public MitarbeiterListService() {
        listMitarbeiter = new ArrayList<>();
        listMitarbeiter.add(new Mitarbeiter("Anna Müller", "IT", 105000, 30, true));
        listMitarbeiter.add(new Mitarbeiter("Tom Meier", "Buchhaltung", 41000, 40, false));
        listMitarbeiter.add(new Mitarbeiter("Tatjana Schulz", "IT", 45000, 30, true));
        listMitarbeiter.add(new Mitarbeiter("Tim Müller", "Management", 135000, 50, true));
        listMitarbeiter.add(new Mitarbeiter("Sarah Müller", "Buchhaltung", 35000, 30, true));
        listMitarbeiter.add(new Mitarbeiter("Berta Lehmann", "Marketing", 50000, 33, false));
    }



    @Override
    public List<String> readDepartments() {
        return listMitarbeiter.stream()
                .map(Mitarbeiter::getAbteilung)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public List<Mitarbeiter> readAll(){
        //Defense Copy besser als direkt
        //List<Mitarbeiter> liste = service.readAll();
        //liste.clear
        return new ArrayList<>(listMitarbeiter);
    }

    @Override
    public List<Mitarbeiter> readbyFilter(Predicate<Mitarbeiter> filter) {
        if(filter == null) {
            return readAll();
        }

        return listMitarbeiter.stream()
                .filter(filter)
                .toList();

    }
    @Override
    public void delete(int index){
        listMitarbeiter.remove(index);
    }

    @Override
    public void create(Mitarbeiter mitarbeiter) {
        if(mitarbeiter == null) {
            throw new IllegalArgumentException("Mitarbeiter darf nicht null sein!");
        }
        listMitarbeiter.add(mitarbeiter);
    }

    @Override
    public void update(int row, String feldNamen, Object wert) {
        Mitarbeiter aktMa = listMitarbeiter.get(row);
        switch(feldNamen){
            case "name": aktMa.setName((String) wert); break;
            case "abteilung": aktMa.setAbteilung((String) wert); break;
            case "gehalt": aktMa.setGehalt((Double) wert); break;
            case "alter": aktMa.setAlter((Integer) wert); break;
            case "aktiv": aktMa.setAktiv((Boolean) wert); break;
        }
    }

}
