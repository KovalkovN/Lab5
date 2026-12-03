import java.awt.*;
import java.text.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.*;

public class MainFrame extends JFrame {

    private DatabaseManager db = DatabaseManager.getInstance();
    private FileThreadHelper threadHelper = new FileThreadHelper();
    private SecurityAndZipHelper securityHelper = new SecurityAndZipHelper();
    private HouseDirector director = new HouseDirector();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    private DefaultTableModel tableModel;
    private JTable table;
    private DefaultListModel<String> logListModel = new DefaultListModel<>();
    private JList<String> logList = new JList<>(logListModel);
    private JTextField searchField = new JTextField(15);
    private JComboBox<String> sortBox = new JComboBox<>(new String[]{
            "По цене (возрастание)",
            "По цене (убывание)",
            "По площади",
            "По дате сборки",
            "По модели"
    });

    public MainFrame() {
        setTitle("Фабрика сборки домов");
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        initTopPanel();
        initCenterTable();
        initRightLogPanel();
        initBottomButtons();

        loadInitialData();
    }

    private void initTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));

        topPanel.add(new JLabel("Поиск по модели:"));
        topPanel.add(searchField);

        JButton searchButton = new JButton("Найти");
        searchButton.addActionListener(e -> refreshTable(searchField.getText().trim()));
        topPanel.add(searchButton);

        JButton resetButton = new JButton("Сбросить");
        resetButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable("");
        });
        topPanel.add(resetButton);

        topPanel.add(new JLabel("Сортировка:"));
        topPanel.add(sortBox);

        JButton sortButton = new JButton("Сортировать");
        sortButton.addActionListener(e -> sortHouses());
        topPanel.add(sortButton);

        add(topPanel, BorderLayout.NORTH);
    }

    private void initCenterTable() {
        String[] columns = {"ID", "Модель", "Тип", "Этажи", "Площадь", "Дата сборки", "Цена"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);
    }

    private void initRightLogPanel() {
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setPreferredSize(new Dimension(250, 0));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Журнал событий"));
        rightPanel.add(new JScrollPane(logList), BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
    }

    private void initBottomButtons() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));

        JButton addButton = new JButton("Добавить дом");
        JButton cottageButton = new JButton("Типовой коттедж");
        JButton editButton = new JButton("Редактировать");
        JButton deleteButton = new JButton("Удалить");
        JButton saveThreadsButton = new JButton("Сохранить XML/JSON");
        JButton loadXmlButton = new JButton("Загрузить XML");
        JButton loadJsonButton = new JButton("Загрузить JSON");
        JButton securityButton = new JButton("MD5 / Шифрование / ZIP");

        addButton.addActionListener(e -> addHouse());
        cottageButton.addActionListener(e -> addPresetCottage());
        editButton.addActionListener(e -> editHouse());
        deleteButton.addActionListener(e -> deleteHouse());
        saveThreadsButton.addActionListener(e -> saveParallel());
        loadXmlButton.addActionListener(e -> loadXmlParallel());
        loadJsonButton.addActionListener(e -> loadJsonParallel());
        securityButton.addActionListener(e -> showSecurityDialog());

        bottomPanel.add(addButton);
        bottomPanel.add(cottageButton);
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(saveThreadsButton);
        bottomPanel.add(loadXmlButton);
        bottomPanel.add(loadJsonButton);
        bottomPanel.add(securityButton);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void loadInitialData() {
        try {
            db.loadFromTxt();
            refreshTable("");
            addLog("Загружено домов из TXT: " + db.getListStorage().size());
        } catch (Exception e) {
            addLog("Ошибка загрузки TXT: " + e.getMessage());
        }
    }

    private void refreshTable(String filter) {
        tableModel.setRowCount(0);
        String lowerFilter = filter.toLowerCase();
        for (House h : db.getListStorage()) {
            if (lowerFilter.isEmpty() || h.getModel().toLowerCase().contains(lowerFilter)) {
                tableModel.addRow(new Object[]{
                        h.getId(),
                        h.getModel(),
                        h.getType(),
                        h.getFloors(),
                        h.getArea(),
                        dateFormat.format(h.getBuildDate()),
                        h.getPrice()
                });
            }
        }
    }

    private void addLog(String message) {
        logListModel.addElement(message);
    }

    private void addHouse() {
        HouseDialog dialog = new HouseDialog(this, "Добавление дома", null);
        dialog.setVisible(true);
        House created = dialog.getResultHouse();
        if (created != null) {
            if (db.getMapStorage().getById(created.getId()) != null) {
                JOptionPane.showMessageDialog(this, "Дом с таким ID уже существует.", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            db.getListStorage().add(created);
            db.getMapStorage().add(created);
            saveTxtSilently();
            refreshTable(searchField.getText().trim());
            addLog("Добавлен дом id=" + created.getId());
        }
    }

    private void addPresetCottage() {
        String idStr = JOptionPane.showInputDialog(this, "Введите ID для типового коттеджа:");
        if (idStr == null || idStr.trim().isEmpty()) {
            return;
        }
        try {
            int id = Integer.parseInt(idStr.trim());
            if (db.getMapStorage().getById(id) != null) {
                JOptionPane.showMessageDialog(this, "Дом с таким ID уже существует.", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }
            House house = director.buildPresetHouse(new CottageHouseBuilder(), id, new Date());
            db.getListStorage().add(house);
            db.getMapStorage().add(house);
            saveTxtSilently();
            refreshTable(searchField.getText().trim());
            addLog("Собран типовой коттедж id=" + id);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Введите целое число.", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editHouse() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите дом в таблице.", "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        House existing = db.getMapStorage().getById(id);
        if (existing == null) {
            return;
        }

        HouseDialog dialog = new HouseDialog(this, "Редактирование дома", existing);
        dialog.setVisible(true);
        House updated = dialog.getResultHouse();
        if (updated != null) {
            db.getListStorage().update(id, updated);
            db.getMapStorage().update(id, updated);
            saveTxtSilently();
            refreshTable(searchField.getText().trim());
            addLog("Обновлен дом id=" + id);
        }
    }

    private void deleteHouse() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Выберите дом в таблице.", "Внимание", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Удалить дом с ID " + id + "?", "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            db.getListStorage().remove(id);
            db.getMapStorage().remove(id);
            saveTxtSilently();
            refreshTable(searchField.getText().trim());
            addLog("Удален дом id=" + id);
        }
    }

    private void sortHouses() {
        int index = sortBox.getSelectedIndex();
        switch (index) {
            case 0:
                db.getListStorage().sort((h1, h2) -> Double.compare(h1.getPrice(), h2.getPrice()));
                break;
            case 1:
                db.getListStorage().sort((h1, h2) -> Double.compare(h2.getPrice(), h1.getPrice()));
                break;
            case 2:
                db.getListStorage().sort((h1, h2) -> Double.compare(h1.getArea(), h2.getArea()));
                break;
            case 3:
                db.getListStorage().sort((h1, h2) -> h1.getBuildDate().compareTo(h2.getBuildDate()));
                break;
            case 4:
                db.getListStorage().sort((h1, h2) -> h1.getModel().compareToIgnoreCase(h2.getModel()));
                break;
        }
        refreshTable(searchField.getText().trim());
        addLog("Сортировка: " + sortBox.getSelectedItem());
    }

    private void saveParallel() {
        new Thread(() -> {
            try {
                db.saveToTxt();
                threadHelper.saveXmlAndJsonParallel(db.getListStorage().getAll(), db.getXmlPath(), db.getJsonPath());
                SwingUtilities.invokeLater(() -> {
                    addLog("XML и JSON сохранены в потоках");
                    JOptionPane.showMessageDialog(this, "Файлы TXT, XML и JSON сохранены.", "Успех", JOptionPane.INFORMATION_MESSAGE);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }

    private void loadXmlParallel() {
        new Thread(() -> {
            try {
                List<House> loaded = threadHelper.readXmlInThread(db.getXmlPath());
                SwingUtilities.invokeLater(() -> {
                    replaceStorageData(loaded);
                    refreshTable("");
                    addLog("Загружено из XML в потоке: " + loaded.size());
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Ошибка чтения XML: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }

    private void loadJsonParallel() {
        new Thread(() -> {
            try {
                List<House> loaded = threadHelper.readJsonInThread(db.getJsonPath());
                SwingUtilities.invokeLater(() -> {
                    replaceStorageData(loaded);
                    refreshTable("");
                    addLog("Загружено из JSON в потоке: " + loaded.size());
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(this, "Ошибка чтения JSON: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE));
            }
        }).start();
    }

    private void showSecurityDialog() {
        String password = JOptionPane.showInputDialog(this, "Введите пароль для хеширования MD5:");
        if (password == null) {
            return;
        }
        String md5 = securityHelper.hashPasswordMd5(password);

        String key = JOptionPane.showInputDialog(this, "Введите ключ для шифрования:");
        if (key == null || key.isEmpty()) {
            return;
        }
        String sample = "Данные фабрики домов";
        String encrypted = securityHelper.xorEncryptDecrypt(sample, key);
        String decrypted = securityHelper.xorEncryptDecrypt(encrypted, key);

        try {
            securityHelper.zipFile(db.getTxtPath(), db.getZipPath());
            addLog("Создан архив " + db.getZipPath());
        } catch (Exception ex) {
            addLog("Ошибка архивации: " + ex.getMessage());
        }

        String info = "MD5 пароля: " + md5 + "\n"
                + "Зашифровано: " + encrypted + "\n"
                + "Расшифровано: " + decrypted + "\n"
                + "Архив: " + db.getZipPath();
        JOptionPane.showMessageDialog(this, info, "Шифрование и архивация", JOptionPane.INFORMATION_MESSAGE);
    }

    private void replaceStorageData(List<House> loaded) {
        db.getListStorage().clear();
        db.getMapStorage().clear();
        for (House h : loaded) {
            db.getListStorage().add(h);
            db.getMapStorage().add(h);
        }
    }

    private void saveTxtSilently() {
        try {
            db.saveToTxt();
        } catch (Exception e) {
            addLog("Ошибка сохранения TXT: " + e.getMessage());
        }
    }
}
