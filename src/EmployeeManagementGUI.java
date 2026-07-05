import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;

/**
 * Employee Management System - Swing GUI edition.
 *
 * Same CRUD idea as the original console program (add / view / update /
 * delete employees) but presented as a proper desktop application:
 *   - a live table of all employees
 *   - a search box that filters the table as you type
 *   - dialog-based forms (with validation) for adding and editing
 *   - a single persisted data file behind the scenes (see EmployeeStore)
 */
public class EmployeeManagementGUI extends JFrame {

    private final EmployeeStore store = new EmployeeStore();

    private final String[] columns = {
            "ID", "Name", "Father's Name", "Contact", "Email", "Position", "Salary"
    };

    private DefaultTableModel tableModel;
    private JTable table;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField searchField;
    private JLabel statusLabel;

    public EmployeeManagementGUI() {
        super("Employee Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 560);
        setMinimumSize(new Dimension(760, 420));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(0, 0));
        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildTablePanel(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        refreshTable();
    }

    // ---------------------------------------------------------------
    // UI construction
    // ---------------------------------------------------------------

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Employee Management System");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton addBtn = new JButton("Add Employee");
        JButton editBtn = new JButton("Edit Selected");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
        refreshBtn.addActionListener(e -> refreshTable());

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(refreshBtn);

        JPanel searchPanel = new JPanel(new BorderLayout(6, 0));
        searchPanel.add(new JLabel("Search:"), BorderLayout.WEST);
        searchField = new JTextField();
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                applyFilter();
            }
        });
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.setBorder(new EmptyBorder(8, 0, 0, 0));

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(toolbar, BorderLayout.EAST);

        header.add(top, BorderLayout.NORTH);
        header.add(searchPanel, BorderLayout.SOUTH);
        return header;
    }

    private JScrollPane buildTablePanel() {
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onEdit();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 12, 0, 12));
        return scroll;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(new EmptyBorder(6, 12, 8, 12));
        statusLabel = new JLabel(" ");
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    // ---------------------------------------------------------------
    // Table refresh / filter
    // ---------------------------------------------------------------

    private void refreshTable() {
        tableModel.setRowCount(0);
        List<Employee> all = store.getAll();
        for (Employee e : all) {
            tableModel.addRow(new Object[]{
                    e.getId(), e.getName(), e.getFatherName(), e.getContact(),
                    e.getEmail(), e.getPosition(), String.format("%.2f", e.getSalary())
            });
        }
        setStatus(all.size() + " employee(s) on record.");
    }

    private void applyFilter() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
        }
    }

    private void setStatus(String message) {
        statusLabel.setText(message);
    }

    // ---------------------------------------------------------------
    // CRUD actions
    // ---------------------------------------------------------------

    private void onAdd() {
        EmployeeFormDialog dialog = new EmployeeFormDialog(this, "Add Employee", null);
        dialog.setVisible(true);
        Employee result = dialog.getResult();
        if (result == null) return;

        try {
            store.add(result);
            refreshTable();
            setStatus("Added employee " + result.getId() + ".");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Add Employee", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEdit() {
        String id = getSelectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Employee existing = store.get(id);
        EmployeeFormDialog dialog = new EmployeeFormDialog(this, "Edit Employee", existing);
        dialog.setVisible(true);
        Employee result = dialog.getResult();
        if (result == null) return;

        try {
            store.update(result);
            refreshTable();
            setStatus("Updated employee " + result.getId() + ".");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Update Employee", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onDelete() {
        String id = getSelectedId();
        if (id == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete employee '" + id + "'? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            store.remove(id);
            refreshTable();
            setStatus("Deleted employee " + id + ".");
        }
    }

    private String getSelectedId() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return null;
        int modelRow = table.convertRowIndexToModel(viewRow);
        return (String) tableModel.getValueAt(modelRow, 0);
    }

    // ---------------------------------------------------------------
    // main
    // ---------------------------------------------------------------

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) { }
            new EmployeeManagementGUI().setVisible(true);
        });
    }
}