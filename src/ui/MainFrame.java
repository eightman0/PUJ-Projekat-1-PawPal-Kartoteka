package ui;

import models.Dog;
import models.DogDAO;
import service.ActivityLogger;
import service.ExportService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private final DogDAO dao;
    private final ActivityLogger logger;

    private final DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Ime", "Dob", "Pasmina", "Status", "Veličina"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JTextField nameField = new JTextField(14);
    private final JTextField ageField = new JTextField(14);
    private final JTextField breedField = new JTextField(14);
    private final JComboBox<String> statusBox = new JComboBox<>(Dog.STATUSES);
    private final JComboBox<String> sizeBox = new JComboBox<>(Dog.SIZES);

    private List<Dog> dogs = new ArrayList<>();

    public MainFrame(DogDAO dao, ActivityLogger logger) {
        super("PawPal Kartoteka");
        this.dao = dao;
        this.logger = logger;
        buildUi();
        refreshTable();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 520);
        setLocationRelativeTo(null);
    }

    private void buildUi() {
        setLayout(new BorderLayout(8, 8));

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedIntoFields();
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Karton psa"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.anchor = GridBagConstraints.WEST;
        addRow(form, c, 0, "Ime:", nameField);
        addRow(form, c, 1, "Dob:", ageField);
        addRow(form, c, 2, "Pasmina:", breedField);
        addRow(form, c, 3, "Status:", statusBox);
        addRow(form, c, 4, "Veličina:", sizeBox);

        JButton insertBtn = new JButton("Upiši psa");
        JButton updateBtn = new JButton("Ažuriraj");
        JButton deleteBtn = new JButton("Briši");
        JButton adoptBtn = new JButton("Udomi psa");
        JButton exportBtn = new JButton("Export");
        JButton clearBtn = new JButton("Očisti polja");

        insertBtn.addActionListener(e -> insertDog());
        updateBtn.addActionListener(e -> updateDog());
        deleteBtn.addActionListener(e -> deleteDog());
        adoptBtn.addActionListener(e -> adoptDog());
        exportBtn.addActionListener(e -> exportReport());
        clearBtn.addActionListener(e -> {
            table.clearSelection();
            clearFields();
        });

        JPanel buttons = new JPanel(new GridLayout(0, 1, 6, 6));
        for (JButton b : new JButton[]{insertBtn, updateBtn, deleteBtn, adoptBtn, exportBtn, clearBtn}) {
            buttons.add(b);
        }

        JPanel side = new JPanel(new BorderLayout(8, 8));
        side.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        side.add(form, BorderLayout.NORTH);
        side.add(buttons, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0;
        c.gridy = row;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        p.add(field, c);
    }

    private void refreshTable() {
        dogs = dao.findAll();
        tableModel.setRowCount(0);
        for (Dog d : dogs) {
            tableModel.addRow(new Object[]{d.getName(), d.getAge(), d.getBreed(), d.getStatus(), d.getSize()});
        }
        clearFields();
    }

    private void clearFields() {
        nameField.setText("");
        ageField.setText("");
        breedField.setText("");
        statusBox.setSelectedIndex(0);
        sizeBox.setSelectedIndex(0);
    }

    private Dog selectedDog() {
        int row = table.getSelectedRow();
        return row >= 0 && row < dogs.size() ? dogs.get(row) : null;
    }

    private void loadSelectedIntoFields() {
        Dog d = selectedDog();
        if (d == null) return;
        nameField.setText(d.getName());
        ageField.setText(String.valueOf(d.getAge()));
        breedField.setText(d.getBreed());
        statusBox.setSelectedItem(d.getStatus());
        sizeBox.setSelectedItem(d.getSize());
    }

    private Dog readForm(String id) {
        int age;
        try {
            age = Integer.parseInt(ageField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Dob mora biti cijeli broj.");
        }
        return new Dog(id, nameField.getText(), age, breedField.getText(),
                (String) statusBox.getSelectedItem(), (String) sizeBox.getSelectedItem());
    }

    private void insertDog() {
        run(() -> {
            dao.insert(readForm(null));
            refreshTable();
        });
    }

    private void updateDog() {
        Dog selected = requireSelection();
        if (selected == null) return;
        run(() -> {
            dao.update(readForm(selected.getId()));
            refreshTable();
        });
    }

    private void deleteDog() {
        Dog selected = requireSelection();
        if (selected == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Jeste li sigurni da želite izbrisati ovaj karton?",
                "Potvrda brisanja", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) return;
        run(() -> {
            dao.delete(selected);
            refreshTable();
        });
    }

    private void adoptDog() {
        Dog selected = requireSelection();
        if (selected == null) return;
        if (Dog.STATUSES[1].equals(selected.getStatus())) {
            JOptionPane.showMessageDialog(this, selected.getName() + " je već udomljen.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Potvrđujete li udomljenje psa " + selected.getName() + "?",
                "Potvrda udomljenja", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        run(() -> {
            dao.adopt(selected);
            refreshTable();
        });
    }

    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("izvjestaj.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        Path file = chooser.getSelectedFile().toPath();
        run(() -> {
            try {
                ExportService.export(dao.findAll(), file);
            } catch (IOException e) {
                throw new RuntimeException("Export nije uspio: " + e.getMessage(), e);
            }
            logger.log("EXPORT: izvještaj zapisan u " + file);
            JOptionPane.showMessageDialog(this, "Izvještaj je spremljen:\n" + file);
        });
    }

    private Dog requireSelection() {
        Dog d = selectedDog();
        if (d == null) {
            JOptionPane.showMessageDialog(this, "Prvo odaberite red u tabeli.",
                    "Nema odabira", JOptionPane.INFORMATION_MESSAGE);
        }
        return d;
    }

    private void run(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Greška", JOptionPane.WARNING_MESSAGE);
            refreshIfStale(ex);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Greška baze", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshIfStale(RuntimeException ex) {
        if (ex instanceof IllegalStateException) refreshTable();
    }
}
