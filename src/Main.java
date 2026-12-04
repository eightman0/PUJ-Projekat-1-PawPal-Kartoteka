import com.mongodb.client.MongoDatabase;
import controllers.MongoDBController;
import models.DogDAO;
import service.ActivityLogger;
import ui.MainFrame;

import javax.swing.*;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        ActivityLogger logger = new ActivityLogger(Path.of("pawpal.log"));
        DogDAO dao;
        try {
            MongoDatabase database = MongoDBController.getInstance().getDatabase();
            dao = new DogDAO(database, logger);
            dao.seedIfEmpty();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "PawPal Kartoteka", JOptionPane.ERROR_MESSAGE);
            return;
        }
        logger.log("START: aplikacija pokrenuta");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.log("KRAJ: aplikacija zatvorena");
            MongoDBController.getInstance().closeConnection();
        }));

        SwingUtilities.invokeLater(() -> new MainFrame(dao, logger).setVisible(true));
    }
}
