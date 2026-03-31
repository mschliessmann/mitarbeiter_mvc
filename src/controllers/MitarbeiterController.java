package controllers;

import models.Mitarbeiter;
import services.IMitarbeiterService;
import views.SwingView;

import java.util.List;
import java.util.function.Predicate;

public class MitarbeiterController {
    private IMitarbeiterService service;
    private SwingView view;

    public MitarbeiterController(IMitarbeiterService service, SwingView view) {
        this.service = service;
        this.view = view;
        this.view.setController(this);

        updateAbteilungsfilter();
        updateTable();
    }

    private void updateAbteilungsfilter(){
        //MVC: Controller: holt Daten, update View
        List<String> abteilungen = service.readDepartments();
        this.view.updateAbteilungsFilter(abteilungen);
    }
    public void updateTable() {
        List<Mitarbeiter> mitarbeiter = service.readAll();
        this.view.updateTable(mitarbeiter);
    }

    public void deleteMitarbeiter(int index){
        service.delete(index);
        updateAbteilungsfilter();
        updateTable();
    }

    public void addMitarbeiter (Mitarbeiter mitarbeiter) {
        service.create(mitarbeiter);
        updateAbteilungsfilter();
        updateTable();
    }

    public void updateMitarbeiter(int row, int column, Object wert) {
        String[] feldNamen = {"name", "abteilung", "gehalt", "alter", "aktiv"};
        service.update(row, feldNamen[column], wert);
        updateAbteilungsfilter();
        updateTable();
    }

    public void filter(String abteilung, double minGehalt, boolean isAktiv) {
        Predicate<Mitarbeiter> filter = mitarbeiter -> {
            boolean matchAbteilung = abteilung.equals(mitarbeiter.getAbteilung())
                || abteilung.equals("Alle Abteilungen");
            boolean matchGehalt = mitarbeiter.getGehalt() >= minGehalt;
            boolean matchAktiv = mitarbeiter.isAktiv() || !isAktiv;
            return matchAbteilung && matchGehalt && matchAktiv;
        };
        List<Mitarbeiter> gefiltert = service.readbyFilter(filter);
        this.view.updateTable(gefiltert);
    }


}
