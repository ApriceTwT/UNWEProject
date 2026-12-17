import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

// Main window: input fields, menu, buttons and table.
public class GameCollection extends JFrame implements ActionListener {
    private static final String STUDENT_NAME = "Iliya Chavdarov Sarafov";
    private static final String STUDENT_ID = "24180119";
    private static final String TOPIC = "Video Game Collection Manager";

    private final JTextField titleField = new JTextField();
    private final JTextField platformField = new JTextField();
    private final JTextField ratingField = new JTextField();
    private final JLabel status = new JLabel("Click Display games to load the collection.");
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Title", "Platform", "Rating (1-10)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(model);

    public GameCollection() {
        super(TOPIC);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 420);
        setLocationRelativeTo(null);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Enter game details"));
        form.add(new JLabel("Game title:"));
        form.add(titleField);
        form.add(new JLabel("Platform:"));
        form.add(platformField);
        form.add(new JLabel("Rating (1-10):"));
        form.add(ratingField);

        JPanel buttons = new JPanel();
        addButton(buttons, "Add game", "add");
        addButton(buttons, "Display games", "display");
        addButton(buttons, "Delete selected", "delete");
        addButton(buttons, "Clear fields", "clear");

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        status.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(status, BorderLayout.SOUTH);

        JMenuBar menuBar = new JMenuBar();
        JMenu games = new JMenu("Games");
        addMenuItem(games, "Add game", "add");
        addMenuItem(games, "Display games", "display");
        addMenuItem(games, "Delete selected", "delete");
        addMenuItem(games, "Clear fields", "clear");
        addMenuItem(games, "Exit", "exit");
        JMenu help = new JMenu("Help");
        addMenuItem(help, "About", "about");
        menuBar.add(games);
        menuBar.add(help);
        setJMenuBar(menuBar);
    }

    private void addButton(JPanel panel, String text, String command) {
        JButton button = new JButton(text);
        button.setActionCommand(command);
        button.addActionListener(this);
        panel.add(button);
    }

    private void addMenuItem(JMenu menu, String text, String command) {
        JMenuItem item = new JMenuItem(text);
        item.setActionCommand(command);
        item.addActionListener(this);
        menu.add(item);
    }

    @Override
    public void actionPerformed(ActionEvent event) {
        String command = event.getActionCommand();
        if (command.equals("add")) addGame();
        else if (command.equals("display")) displayGames();
        else if (command.equals("delete")) deleteGame();
        else if (command.equals("clear")) clearFields();
        else if (command.equals("exit")) dispose();
        else if (command.equals("about")) {
            JOptionPane.showMessageDialog(this, "Topic: " + TOPIC
                    + "\nFull name: " + STUDENT_NAME + "\nStudent ID: " + STUDENT_ID,
                    "About", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // INSERT: read and validate the user's input, then save it to SQL Server.
    private void addGame() {
        String title = titleField.getText().trim();
        String platform = platformField.getText().trim();
        int rating;
        if (title.isEmpty() || platform.isEmpty() || title.length() > 100 || platform.length() > 50) {
            showError("Enter a title (1-100 characters) and platform (1-50 characters).");
            return;
        }
        try {
            rating = Integer.parseInt(ratingField.getText().trim());
            if (rating < 1 || rating > 10) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showError("Rating must be a whole number from 1 to 10.");
            return;
        }
        String sql = "INSERT INTO dbo.Games (Title, Platform, Rating) VALUES (?, ?, ?)";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            statement.setString(2, platform);
            statement.setInt(3, rating);
            statement.executeUpdate();
        } catch (SQLException ex) {
            showError("Could not add game: " + ex.getMessage());
            return;
        }
        clearFields();
        if (displayGames()) status.setText("Game added. " + model.getRowCount() + " game(s) in collection.");
    }

    // SELECT: read rows from the database into the Swing table.
    private boolean displayGames() {
        String sql = "SELECT GameID, Title, Platform, Rating FROM dbo.Games ORDER BY GameID";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            model.setRowCount(0);
            while (results.next()) {
                model.addRow(new Object[]{results.getInt("GameID"), results.getString("Title"),
                        results.getString("Platform"), results.getInt("Rating")});
            }
            status.setText(model.getRowCount() + " game(s) in collection.");
            return true;
        } catch (SQLException ex) {
            model.setRowCount(0);
            showError("Could not display games: " + ex.getMessage());
            return false;
        }
    }

    // DELETE: use the primary key of the selected row to delete exactly one game.
    private void deleteGame() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showError("Select a game in the table first.");
            return;
        }
        int id = (Integer) model.getValueAt(row, 0);
        int answer = JOptionPane.showConfirmDialog(this, "Delete the selected game?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        String sql = "DELETE FROM dbo.Games WHERE GameID = ?";
        int deleted;
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            deleted = statement.executeUpdate();
        } catch (SQLException ex) {
            showError("Could not delete game: " + ex.getMessage());
            return;
        }
        if (displayGames()) status.setText(deleted == 1 ? "Game deleted." : "Game was already removed.");
    }

    private void clearFields() {
        titleField.setText("");
        platformField.setText("");
        ratingField.setText("");
    }

    private void showError(String message) {
        status.setText("Operation failed. See the message for details.");
        JOptionPane.showMessageDialog(this, message, "Message", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new GameCollection().setVisible(true);
            }
        });
    }
}
