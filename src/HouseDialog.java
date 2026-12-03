import java.awt.*;
import java.text.*;
import java.util.*;
import javax.swing.*;

public class HouseDialog extends JDialog {

    private JTextField idField = new JTextField(15);
    private JTextField modelField = new JTextField(15);
    private JComboBox<String> typeBox = new JComboBox<>(new String[]{"Коттедж", "Шале", "Таунхаус", "Вилла", "Сруб"});
    private JTextField floorsField = new JTextField(15);
    private JTextField areaField = new JTextField(15);
    private JTextField dateField = new JTextField(15);
    private JTextField priceField = new JTextField(15);

    private House resultHouse = null;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public HouseDialog(JFrame parent, String title, House existing) {
        super(parent, title, true);
        dateFormat.setLenient(false);

        setLayout(new BorderLayout(10, 10));
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 8, 8));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Модель:"));
        formPanel.add(modelField);
        formPanel.add(new JLabel("Тип:"));
        formPanel.add(typeBox);
        formPanel.add(new JLabel("Этажи:"));
        formPanel.add(floorsField);
        formPanel.add(new JLabel("Площадь:"));
        formPanel.add(areaField);
        formPanel.add(new JLabel("Дата (ДД.ММ.ГГГГ):"));
        formPanel.add(dateField);
        formPanel.add(new JLabel("Цена:"));
        formPanel.add(priceField);

        if (existing != null) {
            idField.setText(String.valueOf(existing.getId()));
            idField.setEditable(false);
            modelField.setText(existing.getModel());
            typeBox.setSelectedItem(existing.getType());
            floorsField.setText(String.valueOf(existing.getFloors()));
            areaField.setText(String.valueOf(existing.getArea()));
            dateField.setText(dateFormat.format(existing.getBuildDate()));
            priceField.setText(String.valueOf(existing.getPrice()));
        } else {
            dateField.setText(dateFormat.format(new Date()));
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton okButton = new JButton("Сохранить");
        JButton cancelButton = new JButton("Отмена");

        okButton.addActionListener(e -> onSave());
        cancelButton.addActionListener(e -> dispose());

        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(parent);
    }

    private void onSave() {
        try {
            int id = Integer.parseInt(idField.getText().trim());
            String model = modelField.getText().trim();
            String type = (String) typeBox.getSelectedItem();
            int floors = Integer.parseInt(floorsField.getText().trim());
            double area = Double.parseDouble(areaField.getText().trim().replace(',', '.'));
            Date date = dateFormat.parse(dateField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim().replace(',', '.'));

            if (id <= 0 || floors <= 0 || area <= 0 || price < 0 || model.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Проверьте корректность введенных значений.", "Ошибка", JOptionPane.ERROR_MESSAGE);
                return;
            }

            HouseDirector director = new HouseDirector();
            HouseBuilder builder = new StandardHouseBuilder();
            resultHouse = director.buildCustomHouse(builder, id, model, type, floors, area, date, price);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка формата: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    public House getResultHouse() {
        return resultHouse;
    }
}
