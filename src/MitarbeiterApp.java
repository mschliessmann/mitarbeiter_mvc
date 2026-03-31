import controllers.MitarbeiterController;
import services.IMitarbeiterService;
import services.MitarbeiterListService;
import views.SwingView;

import javax.swing.*;

public class MitarbeiterApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            IMitarbeiterService service = new MitarbeiterListService();
            SwingView view = new SwingView();
            MitarbeiterController controller = new MitarbeiterController(service, view);
        });
    }
}
