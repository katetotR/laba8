import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class Main {
    JFrame window = new JFrame("Библиотека");
    DefaultTableModel model = new DefaultTableModel(Library.columns, 0);
    JTable table = new JTable(model);
    JComboBox<String> filter = new JComboBox<>(Library.filters);
    JTextField query = new JTextField(16);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().start());
    }

    void start() {
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        table.setDefaultEditor(Object.class, null);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] widths = {40, 230, 180, 60, 70, 160, 65, 90};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        window.add(new JScrollPane(table));

        JPanel photos = new JPanel(new GridLayout(2, 1, 0, 8));
        photos.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        for (int i = 1; i <= 2; i++) {
            Image image = new ImageIcon("photos/" + i + ".png").getImage();
            photos.add(new JLabel(new ImageIcon(image.getScaledInstance(144, -1, Image.SCALE_SMOOTH))));
        }
        window.add(photos, BorderLayout.EAST);

        JPanel panel = new JPanel();
        panel.add(filter);
        panel.add(query);
        String[] actions = {"Найти", "Все книги", "Добавить", "Изменить цену", "Выдать"};
        JMenuBar bar = new JMenuBar();
        JMenu menu = new JMenu("Книги");
        for (String action : actions) {
            JMenuItem item = new JMenuItem(action);
            item.addActionListener(e -> run(action));
            menu.add(item);
            JButton button = new JButton(action);
            button.addActionListener(e -> run(action));
            panel.add(button);
        }
        bar.add(menu);
        window.setJMenuBar(bar);
        query.addActionListener(e -> run("Найти"));
        window.add(panel, BorderLayout.NORTH);
        window.setSize(1100, 520);
        window.setMinimumSize(new Dimension(900, 510));
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        run("Все книги");
    }

    void run(String action) {
        try {
            Library library = new Library();
            switch (action) {
                case "Добавить" -> {
                    String[] values = askBook();
                    if (values == null) return;
                    library.add(values);
                    query.setText("");
                }
                case "Изменить цену" -> {
                    String id = selectedId();
                    String price = JOptionPane.showInputDialog(window, "Новая цена");
                    if (price == null) return;
                    library.changePrice(id, price);
                }
                case "Выдать" -> {
                    String title = library.issue(selectedId());
                    JOptionPane.showMessageDialog(window, "Выдана книга «" + title + "»");
                }
                case "Все книги" -> query.setText("");
            }
            model.setRowCount(0);
            for (String[] row : library.search((String) filter.getSelectedItem(), query.getText())) {
                model.addRow(row);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(window, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    String selectedId() {
        int row = table.getSelectedRow();
        if (row == -1) throw new IllegalArgumentException("Сначала выберите книгу в таблице");
        return (String) table.getValueAt(row, 0);
    }

    String[] askBook() {
        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        JTextField[] inputs = new JTextField[Library.fields.length];
        for (int i = 0; i < inputs.length; i++) {
            form.add(new JLabel(Library.fields[i]));
            inputs[i] = new JTextField(18);
            form.add(inputs[i]);
        }
        int answer = JOptionPane.showConfirmDialog(window, form, "Новая книга", JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) return null;
        String[] values = new String[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            values[i] = inputs[i].getText();
        }
        return values;
    }
}
