import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Modal dialog used for both "Add Employee" and "Edit Employee".
 * If an existing Employee is passed in, the fields are pre-filled and the
 * ID field is locked (IDs are not editable once created).
 */
public class EmployeeFormDialog extends JDialog {

    private final JTextField idField = new JTextField(20);
    private final JTextField nameField = new JTextField(20);
    private final JTextField fatherField = new JTextField(20);
    private final JTextField contactField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField positionField = new JTextField(20);
    private final JTextField salaryField = new JTextField(20);

    private final boolean editMode;
    private Employee result;

    public EmployeeFormDialog(Frame owner, String title, Employee existing) {
        super(owner, title, true);
        this.editMode = existing != null;

        setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(16, 16, 16, 16));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, c, 0, "Employee ID:", idField);
        addRow(form, c, 1, "Name:", nameField);
        addRow(form, c, 2, "Father's Name:", fatherField);
        addRow(form, c, 3, "Contact:", contactField);
        addRow(form, c, 4, "Email:", emailField);
        addRow(form, c, 5, "Position:", positionField);
        addRow(form, c, 6, "Salary:", salaryField);

        if (editMode) {
            idField.setText(existing.getId());
            idField.setEditable(false);
            nameField.setText(existing.getName());
            fatherField.setText(existing.getFatherName());
            contactField.setText(existing.getContact());
            emailField.setText(existing.getEmail());
            positionField.setText(existing.getPosition());
            salaryField.setText(String.valueOf(existing.getSalary()));
        }

        JButton saveBtn = new JButton(editMode ? "Save Changes" : "Add Employee");
        JButton cancelBtn = new JButton("Cancel");
        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancelBtn);
        buttons.add(saveBtn);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(saveBtn);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label, JTextField field) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        form.add(field, c);
    }

    private void onSave() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String father = fatherField.getText().trim();
        String contact = contactField.getText().trim();
        String email = emailField.getText().trim();
        String position = positionField.getText().trim();
        String salaryText = salaryField.getText().trim();

        if (id.isEmpty() || name.isEmpty()) {
            showError("Employee ID and Name are required.");
            return;
        }

        double salary;
        try {
            salary = salaryText.isEmpty() ? 0.0 : Double.parseDouble(salaryText);
            if (salary < 0) {
                showError("Salary cannot be negative.");
                return;
            }
        } catch (NumberFormatException ex) {
            showError("Salary must be a valid number, e.g. 45000 or 45000.50");
            return;
        }

        result = new Employee(id, name, father, contact, email, position, salary);
        dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    /** Returns the built Employee if the user saved, or null if cancelled. */
    public Employee getResult() {
        return result;
    }
}