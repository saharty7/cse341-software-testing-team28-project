import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;

public final class AmbBankingApp {
    private static final String TITLE = "AMB Banking System";
    private static final String ACCOUNT_FORMAT = "ACC-[0-9]{4}";
    private final AmbDemoSession session = new AmbDemoSession();
    private final JFrame frame = new JFrame(TITLE);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AmbBankingApp().start());
    }

    private void start() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        showLogin();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void showLogin() {
        showLogin("");
    }

    private void showLogin(String assignedId) {
        JPanel form = AmbStyle.stack();
        append(form, AmbStyle.label("Login", 32, true, AmbStyle.INK), 4);
        append(form, AmbStyle.label("Enter your credentials to continue", 15, false, AmbStyle.MUTED), 20);
        JTextField number = new JTextField(assignedId);
        number.setName("loginClientId");
        JPasswordField password = new JPasswordField();
        password.setName("loginPassword");
        JComboBox<AmbDemoSession.Role> role = new JComboBox<>(AmbDemoSession.Role.values());
        role.setName("loginRole");
        role.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focused) {
                return super.getListCellRendererComponent(list, value == null ? "Select a role" : value,
                        index, selected, focused);
            }
        });
        role.setSelectedItem(assignedId.isEmpty() ? null : AmbDemoSession.Role.CLIENT);
        append(form, AmbStyle.field("Client ID", number, "Example: ACC-1001"), 11);
        append(form, AmbStyle.field("Password / PIN", password, "4–8 letters or numbers"), 11);
        append(form, AmbStyle.field("Role", role, null), 16);
        JButton login = AmbStyle.button("Login", AmbStyle.BLUE, AmbStyle.WHITE);
        login.setName("loginButton");
        JButton register = AmbStyle.button("Create Account", AmbStyle.PALE_BLUE, AmbStyle.BLUE);
        register.setName("registerButton");
        register.addActionListener(event -> showRegistration());
        append(form, formButtons(login, register), 9);
        JLabel error = AmbStyle.label(" ", 13, false, AmbStyle.RED);
        error.setName("loginError");
        append(form, error, 0);

        login.addActionListener(event -> {
            String accountNumber = number.getText().strip();
            String secret = new String(password.getPassword());
            AmbDemoSession.Role selected = (AmbDemoSession.Role) role.getSelectedItem();
            if (!accountNumber.matches(ACCOUNT_FORMAT)) {
                error.setText("Use ACC- followed by four digits.");
                number.requestFocusInWindow();
            } else if (!secret.matches("[a-zA-Z0-9]{4,8}")) {
                error.setText("Enter 4–8 letters or numbers.");
                password.requestFocusInWindow();
            } else if (selected == null) {
                error.setText("Select your role.");
                role.requestFocusInWindow();
            } else if (!session.authenticates(accountNumber, secret, selected)) {
                error.setText("Credentials do not match the selected role.");
                password.selectAll();
                password.requestFocusInWindow();
            } else if (selected == AmbDemoSession.Role.ADMIN) {
                showAdmin();
            } else {
                showClient(session.findClient(accountNumber));
            }
        });
        showAccessPage(form, login, 520);
        (assignedId.isEmpty() ? number : password).requestFocusInWindow();
    }

    private void showRegistration() {
        JPanel form = AmbStyle.stack();
        append(form, AmbStyle.label("Create Account", 32, true, AmbStyle.INK), 4);
        append(form, AmbStyle.label("Register a client account for the demo.", 15, false, AmbStyle.MUTED), 20);
        JTextField name = new JTextField();
        name.setName("regName");
        String nextId = session.nextClientId();
        JTextField id = new JTextField(nextId == null ? "No IDs available" : nextId);
        id.setName("regClientId");
        id.setEditable(false);
        JPasswordField pin = new JPasswordField();
        pin.setName("regPin");
        JPasswordField confirmation = new JPasswordField();
        confirmation.setName("regConfirmPin");
        append(form, AmbStyle.field("Full Name", name, null), 11);
        append(form, AmbStyle.field("Client ID", id, "Assigned automatically"), 11);
        append(form, AmbStyle.field("PIN", pin, "Exactly four digits"), 11);
        append(form, AmbStyle.field("Confirm PIN", confirmation, null), 16);
        JButton create = AmbStyle.button("Create Account", AmbStyle.BLUE, AmbStyle.WHITE);
        create.setName("regCreateButton");
        JButton back = AmbStyle.button("Back to Login", AmbStyle.PALE_BLUE, AmbStyle.BLUE);
        back.setName("regBackButton");
        create.setEnabled(nextId != null);
        append(form, formButtons(create, back), 9);
        JLabel message = AmbStyle.label(" ", 13, false, AmbStyle.RED);
        message.setName("regMessage");
        append(form, message, 0);

        back.addActionListener(event -> showLogin());
        create.addActionListener(event -> {
            try {
                AmbDemoSession.Client client = session.register(name.getText(), new String(pin.getPassword()),
                        new String(confirmation.getPassword()));
                showRegistrationResult(client.account());
            } catch (IllegalArgumentException invalid) {
                message.setText(invalid.getMessage());
            }
        });
        showAccessPage(form, create, 600);
        name.requestFocusInWindow();
    }

    private void showRegistrationResult(Account account) {
        JPanel form = AmbStyle.stack();
        String id = account.getAccountNumber();
        append(form, AmbStyle.label("Account created", 32, true, AmbStyle.GREEN), 12);
        append(form, AmbStyle.label("Client ID · " + id, 18, true, AmbStyle.INK), 8);
        append(form, AmbStyle.label("Initial balance · " + AmbStyle.money(account.getBalance()),
                18, true, AmbStyle.INK), 12);
        append(form, AmbStyle.label("Status · " + account.getStatus(), 14, false, AmbStyle.MUTED), 22);
        JButton back = AmbStyle.button("Back to Login", AmbStyle.BLUE, AmbStyle.WHITE);
        back.addActionListener(event -> showLogin(id));
        append(form, formButtons(back), 0);
        showAccessPage(form, back, 520);
        back.requestFocusInWindow();
    }

    private static JPanel formButtons(JButton... buttons) {
        JPanel row = new JPanel(new GridLayout(1, 0, 9, 0));
        row.setOpaque(false);
        for (JButton button : buttons) {
            row.add(button);
        }
        return row;
    }

    private void showAccessPage(JPanel form, JButton primary, int height) {
        JPanel page = new JPanel(new GridLayout(1, 2));
        JPanel brand = AmbStyle.wavePanel(new GridBagLayout(), true);
        JPanel wordmark = AmbStyle.stack();
        append(wordmark, new JLabel(AmbStyle.logoMark(82)), 16);
        append(wordmark, AmbStyle.label("AMB", 49, true, AmbStyle.WHITE), 1);
        append(wordmark, AmbStyle.label("Banking System", 27, true, AmbStyle.WHITE), 20);
        append(wordmark, AmbStyle.label("Account Management & Banking", 15, false, AmbStyle.TURQUOISE), 44);
        brand.add(wordmark);
        page.add(brand);
        JPanel formPanel = new JPanel(new BorderLayout());
        formPanel.setBackground(AmbStyle.WHITE);
        formPanel.setBorder(new EmptyBorder(33, 32, 25, 32));
        formPanel.add(form, BorderLayout.CENTER);
        page.add(formPanel);
        show(page, new Dimension(790, height));
        frame.getRootPane().setDefaultButton(primary);
    }

    private void showClient(AmbDemoSession.Client client) {
        Account account = client.account();
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        JPanel overview = AmbStyle.stack();
        JLabel badge = AmbStyle.statusBadge();
        AmbStyle.status(badge, account.getStatus());
        badge.setName("statusLabel");
        JPanel heading = heading(client.owner(), "Account " + account.getAccountNumber());
        JPanel status = new JPanel(new GridBagLayout());
        status.setOpaque(false);
        status.add(badge);
        heading.add(status, BorderLayout.EAST);
        append(overview, heading, 15);

        JPanel balanceCard = AmbStyle.wavePanel(new BorderLayout(), false);
        balanceCard.setBorder(new EmptyBorder(15, 21, 16, 21));
        balanceCard.add(AmbStyle.label("Current balance", 14, true, AmbStyle.INK), BorderLayout.NORTH);
        JLabel balance = AmbStyle.label(AmbStyle.money(account.getBalance()), 37, true, AmbStyle.NAVY);
        balance.setName("balanceLabel");
        balanceCard.add(balance, BorderLayout.CENTER);
        append(overview, balanceCard, 13);

        JPanel transactionCard = AmbStyle.card(new BorderLayout(0, 14), 15);
        JPanel inputs = new JPanel(new GridLayout(1, 2, 15, 0));
        inputs.setOpaque(false);
        JTextField amount = new JTextField();
        amount.setName("txAmount");
        JTextField target = new JTextField();
        target.setName("txTarget");
        inputs.add(AmbStyle.field("Amount (USD)", amount, "Example: 50.00"));
        inputs.add(AmbStyle.field("Target account for transfer", target, "Example: ACC-1002"));
        transactionCard.add(inputs, BorderLayout.NORTH);

        JButton deposit = AmbStyle.button("Deposit", AmbStyle.PALE_GREEN, AmbStyle.GREEN);
        deposit.setName("depositButton");
        JButton withdraw = AmbStyle.button("Withdraw", AmbStyle.PALE_BLUE, AmbStyle.BLUE);
        withdraw.setName("withdrawButton");
        JButton transfer = AmbStyle.button("Transfer", new Color(0xEAE6FF), new Color(0x4B3297));
        transfer.setName("transferButton");
        JButton statement = AmbStyle.button("View Statement", AmbStyle.CANVAS, AmbStyle.INK);
        statement.setName("statementButton");
        boolean verified = account.getStatus().equals("Verified");
        deposit.setEnabled(verified);
        withdraw.setEnabled(verified);
        transfer.setEnabled(verified);
        amount.setEnabled(verified);
        target.setEnabled(verified);
        // The state model leaves Unverified unspecified. This session statement is read-only.
        statement.setEnabled(!account.getStatus().equals("Closed"));
        JPanel actions = new JPanel(new GridLayout(1, 4, 9, 0));
        actions.setOpaque(false);
        actions.add(deposit);
        actions.add(withdraw);
        actions.add(transfer);
        actions.add(statement);
        transactionCard.add(actions, BorderLayout.CENTER);
        append(overview, transactionCard, 0);
        body.add(overview, BorderLayout.NORTH);

        DefaultListModel<AmbDemoSession.Entry> notifications = new DefaultListModel<>();
        notifications.addElement(new AmbDemoSession.Entry("Welcome, " + client.owner() + ".", true));
        body.add(logPanel("Notifications", null, notifications), BorderLayout.CENTER);

        deposit.addActionListener(event -> transact(client, AmbDemoSession.Transaction.DEPOSIT,
                amount, target, balance, notifications));
        withdraw.addActionListener(event -> transact(client, AmbDemoSession.Transaction.WITHDRAW,
                amount, target, balance, notifications));
        transfer.addActionListener(event -> transact(client, AmbDemoSession.Transaction.TRANSFER,
                amount, target, balance, notifications));
        statement.addActionListener(event -> showStatement(client));
        show(dashboard("Dashboard", body), new Dimension(915, 650));
    }

    private void transact(AmbDemoSession.Client client, AmbDemoSession.Transaction transaction,
                          JTextField amountInput, JTextField targetInput, JLabel balance,
                          DefaultListModel<AmbDemoSession.Entry> notifications) {
        if (!client.account().getStatus().equals("Verified")) {
            return;
        }
        double amount;
        try {
            amount = new BigDecimal(amountInput.getText().strip()).doubleValue();
            if (!Double.isFinite(amount) || amount <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            notifications.add(0, new AmbDemoSession.Entry("Enter a positive numeric amount.", false));
            amountInput.requestFocusInWindow();
            return;
        }
        String target = targetInput.getText().strip();
        if (transaction == AmbDemoSession.Transaction.TRANSFER && !target.matches(ACCOUNT_FORMAT)) {
            notifications.add(0, new AmbDemoSession.Entry("Use ACC- followed by four digits for the target account.", false));
            targetInput.requestFocusInWindow();
            return;
        }
        AmbDemoSession.Entry result = session.transact(client, transaction, amount, target);
        notifications.add(0, result);
        balance.setText(AmbStyle.money(client.account().getBalance()));
        if (result.success()) {
            amountInput.setText("");
        }
    }

    private void showStatement(AmbDemoSession.Client client) {
        Account account = client.account();
        if (account.getStatus().equals("Closed")) {
            return;
        }
        DefaultListModel<AmbDemoSession.Entry> entries = new DefaultListModel<>();
        entries.addAll(client.entries());
        JPanel statement = logPanel("Session transactions",
                "Current balance " + AmbStyle.money(account.getBalance()), entries);
        if (entries.isEmpty()) {
            entries.addElement(new AmbDemoSession.Entry("No transactions in this session.", true));
        }
        JDialog dialog = new JDialog(frame, "Statement · " + account.getAccountNumber(), true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(AmbStyle.CANVAS);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));
        content.add(statement, BorderLayout.CENTER);
        JButton done = AmbStyle.button("Done", AmbStyle.BLUE, AmbStyle.WHITE);
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 10));
        footer.setOpaque(false);
        footer.add(done);
        content.add(footer, BorderLayout.SOUTH);
        done.addActionListener(event -> dialog.dispose());
        dialog.setContentPane(content);
        dialog.getRootPane().setDefaultButton(done);
        dialog.setSize(680, 355);
        dialog.setMinimumSize(new Dimension(570, 270));
        dialog.setLocationRelativeTo(frame);
        dialog.setVisible(true);
    }

    private void showAdmin() {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        JPanel overview = AmbStyle.stack();
        append(overview, heading("Admin Dashboard", "Client account management"), 15);

        JTable table = new JTable(new AccountsTableModel());
        table.setName("accountsTable");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(37);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(AmbStyle.BORDER);
        table.setBackground(AmbStyle.WHITE);
        table.setForeground(AmbStyle.INK);
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        table.setSelectionBackground(AmbStyle.PALE_BLUE);
        table.setSelectionForeground(AmbStyle.INK);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(AmbStyle.PALE_BLUE);
        table.getTableHeader().setForeground(AmbStyle.INK);
        table.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(AmbStyle.PALE_BLUE);
        headerRenderer.setForeground(AmbStyle.INK);
        headerRenderer.setFont(table.getTableHeader().getFont());
        table.getTableHeader().setDefaultRenderer((component, value, selected, focused, row, column) -> {
            headerRenderer.setText(value.toString());
            headerRenderer.setBorder(new EmptyBorder(0, 10, 0, 0));
            return headerRenderer;
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable component, Object value, boolean selected,
                                                           boolean focused, int row, int column) {
                super.getTableCellRendererComponent(component, value, selected, focused, row, column);
                setForeground(AmbStyle.INK);
                setBackground(selected ? AmbStyle.PALE_BLUE : AmbStyle.WHITE);
                setBorder(new EmptyBorder(0, 10, 0, 0));
                return this;
            }
        });
        table.getColumnModel().getColumn(0).setPreferredWidth(135);
        table.getColumnModel().getColumn(1).setPreferredWidth(175);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(2).setCellRenderer(statusRenderer());
        JScrollPane accounts = new JScrollPane(table, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        accounts.setBorder(BorderFactory.createLineBorder(AmbStyle.BORDER));
        accounts.setPreferredSize(new Dimension(420, 220));

        JPanel tools = new JPanel(new BorderLayout(13, 0));
        tools.setOpaque(false);
        tools.add(accounts, BorderLayout.CENTER);
        JPanel actions = AmbStyle.card(new BorderLayout(0, 10), 13);
        actions.add(AmbStyle.label("Account actions", 16, true, AmbStyle.INK), BorderLayout.NORTH);
        JPanel buttons = new JPanel(new GridLayout(3, 2, 7, 7));
        buttons.setOpaque(false);
        JPanel actionArea = new JPanel(new BorderLayout(0, 8));
        actionArea.setOpaque(false);
        actionArea.add(buttons, BorderLayout.CENTER);
        JLabel selection = AmbStyle.label("Select an account", 12, false, AmbStyle.MUTED);
        actionArea.add(selection, BorderLayout.SOUTH);
        actions.add(actionArea, BorderLayout.CENTER);
        tools.add(actions, BorderLayout.EAST);
        append(overview, tools, 12);

        JPanel demo = AmbStyle.card(new BorderLayout(12, 0), 12);
        JPanel demoHeading = AmbStyle.stack();
        append(demoHeading, AmbStyle.label("Demo Controls", 16, true, AmbStyle.INK), 2);
        append(demoHeading, AmbStyle.label("Academic testing only", 12, false, AmbStyle.MUTED), 0);
        demo.add(demoHeading, BorderLayout.WEST);
        JButton undo = AmbStyle.button("Undo", AmbStyle.PALE_BLUE, AmbStyle.BLUE);
        JButton redo = AmbStyle.button("Redo", AmbStyle.PALE_BLUE, AmbStyle.BLUE);
        JButton reset = AmbStyle.button("Reset Demo", AmbStyle.PALE_RED, AmbStyle.RED);
        JPanel demoButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        demoButtons.setOpaque(false);
        demoButtons.add(undo);
        demoButtons.add(redo);
        demoButtons.add(reset);
        demo.add(demoButtons, BorderLayout.EAST);
        append(overview, demo, 0);
        body.add(overview, BorderLayout.NORTH);

        DefaultListModel<AmbDemoSession.Entry> activity = new DefaultListModel<>();
        JPanel log = logPanel("Activity Log", null, activity);
        JLabel emptyLog = AmbStyle.label("No activity in this session.", 13, false, AmbStyle.MUTED);
        log.add(emptyLog, BorderLayout.SOUTH);
        body.add(log, BorderLayout.CENTER);

        Runnable refreshDetails = () -> {
            activity.clear();
            activity.addAll(session.audit());
            emptyLog.setVisible(activity.isEmpty());
            undo.setEnabled(session.canUndo());
            redo.setEnabled(session.canRedo());
        };
        Runnable refreshSnapshot = () -> {
            int selected = table.getSelectedRow();
            ((AccountsTableModel) table.getModel()).fireTableDataChanged();
            // Registration only appends rows, so a retained row still has the same account ID.
            if (selected >= 0 && selected < table.getRowCount()) {
                table.setRowSelectionInterval(selected, selected);
            }
            refreshDetails.run();
        };
        undo.addActionListener(event -> {
            session.undo();
            refreshSnapshot.run();
        });
        redo.addActionListener(event -> {
            session.redo();
            refreshSnapshot.run();
        });
        reset.addActionListener(event -> {
            int choice = JOptionPane.showConfirmDialog(frame,
                    "Restore the ten demo accounts and clear registrations, statements, activity, and history?",
                    "Reset Demo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                session.reset();
                refreshSnapshot.run();
            }
        });

        addAdminButton(buttons, table, refreshDetails, AmbDemoSession.AdminAction.VERIFY,
                AmbStyle.PALE_GREEN, AmbStyle.GREEN);
        addAdminButton(buttons, table, refreshDetails, AmbDemoSession.AdminAction.REJECT,
                AmbStyle.PALE_RED, AmbStyle.RED);
        addAdminButton(buttons, table, refreshDetails, AmbDemoSession.AdminAction.SUSPEND,
                AmbStyle.PALE_ORANGE, AmbStyle.ORANGE);
        addAdminButton(buttons, table, refreshDetails, AmbDemoSession.AdminAction.APPEAL,
                AmbStyle.PALE_BLUE, AmbStyle.BLUE);
        addAdminButton(buttons, table, refreshDetails, AmbDemoSession.AdminAction.CLOSE,
                AmbStyle.PALE_RED, AmbStyle.RED);
        table.getSelectionModel().addListSelectionListener(event -> {
            AmbDemoSession.Client client = selectedClient(table);
            selection.setText(client == null ? "Select an account" : client.account().getAccountNumber());
        });
        refreshDetails.run();
        show(dashboard("Accounts", body), new Dimension(915, 700));
    }

    private void addAdminButton(JPanel buttons, JTable table, Runnable refreshDetails,
                                AmbDemoSession.AdminAction action, Color background, Color color) {
        JButton button = AmbStyle.button(action.label, background, color);
        button.setName(action.name().toLowerCase() + "Button");
        button.setEnabled(false);
        table.getSelectionModel().addListSelectionListener(event -> refreshAdminButton(button, table, action));
        table.getModel().addTableModelListener(event -> refreshAdminButton(button, table, action));
        button.addActionListener(event -> {
            int viewRow = table.getSelectedRow();
            AmbDemoSession.Client client = selectedClient(table);
            if (client == null || !action.availableFor(client.account())) {
                return;
            }
            session.apply(client, action);
            int modelRow = table.convertRowIndexToModel(viewRow);
            ((AccountsTableModel) table.getModel()).fireTableRowsUpdated(modelRow, modelRow);
            refreshDetails.run();
        });
        buttons.add(button);
    }

    private void refreshAdminButton(JButton button, JTable table, AmbDemoSession.AdminAction action) {
        AmbDemoSession.Client client = selectedClient(table);
        button.setEnabled(client != null && action.availableFor(client.account()));
    }

    private AmbDemoSession.Client selectedClient(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0 || row >= table.getModel().getRowCount()) {
            return null;
        }
        return session.clients().get(table.convertRowIndexToModel(row));
    }

    private final class AccountsTableModel extends AbstractTableModel {
        @Override public int getRowCount() { return session.clients().size(); }
        @Override public int getColumnCount() { return 3; }
        @Override public String getColumnName(int column) {
            return switch (column) {
                case 0 -> "Account";
                case 1 -> "Owner";
                default -> "Status";
            };
        }

        @Override
        public Object getValueAt(int row, int column) {
            AmbDemoSession.Client client = session.clients().get(row);
            return switch (column) {
                case 0 -> client.account().getAccountNumber();
                case 1 -> client.owner();
                default -> client.account().getStatus();
            };
        }
    }

    private static TableCellRenderer statusRenderer() {
        JLabel badge = AmbStyle.statusBadge();
        JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 4));
        cell.add(badge);
        return (table, value, selected, focused, row, column) -> {
            cell.setBackground(selected ? AmbStyle.PALE_BLUE : AmbStyle.WHITE);
            AmbStyle.status(badge, value.toString());
            return cell;
        };
    }

    private JPanel dashboard(String tab, JPanel body) {
        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(AmbStyle.CANVAS);
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(AmbStyle.NAVY);
        bar.setBorder(new EmptyBorder(10, 22, 10, 22));
        JLabel brand = AmbStyle.label(TITLE, 21, true, AmbStyle.WHITE);
        brand.setIcon(AmbStyle.logoMark(41));
        brand.setIconTextGap(11);
        bar.add(brand, BorderLayout.WEST);
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        navigation.setOpaque(false);
        JLabel current = AmbStyle.label(tab, 14, true, AmbStyle.TURQUOISE);
        current.setBorder(new EmptyBorder(11, 0, 0, 0));
        navigation.add(current);
        JButton logout = AmbStyle.button("Logout", new Color(0x19456C), AmbStyle.WHITE);
        logout.setName("logoutButton");
        logout.addActionListener(event -> showLogin());
        navigation.add(logout);
        bar.add(navigation, BorderLayout.EAST);
        page.add(bar, BorderLayout.NORTH);
        body.setBorder(new EmptyBorder(18, 22, 21, 22));
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(AmbStyle.CANVAS);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        page.add(scroll, BorderLayout.CENTER);
        return page;
    }

    private static JPanel heading(String title, String subtitle) {
        JPanel heading = new JPanel(new BorderLayout(15, 0));
        heading.setOpaque(false);
        JPanel text = AmbStyle.stack();
        append(text, AmbStyle.label(title, 27, true, AmbStyle.INK), 3);
        append(text, AmbStyle.label(subtitle, 14, false, AmbStyle.MUTED), 0);
        heading.add(text, BorderLayout.CENTER);
        return heading;
    }

    private static JPanel logPanel(String title, String subtitle, DefaultListModel<AmbDemoSession.Entry> entries) {
        JPanel panel = AmbStyle.card(new BorderLayout(0, 9), 12);
        JPanel header = new JPanel(new BorderLayout(8, 0));
        header.setBackground(AmbStyle.PALE_BLUE);
        header.setBorder(new EmptyBorder(7, 9, 7, 9));
        header.add(AmbStyle.label(title, 16, true, AmbStyle.INK), BorderLayout.WEST);
        if (subtitle != null) {
            header.add(AmbStyle.label(subtitle, 14, true, AmbStyle.BLUE), BorderLayout.EAST);
        }
        panel.add(header, BorderLayout.NORTH);
        panel.add(AmbStyle.entryList(entries, 115), BorderLayout.CENTER);
        return panel;
    }

    private static void append(JPanel stack, JComponent component, int gap) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        stack.add(component);
        if (gap > 0) {
            stack.add(Box.createVerticalStrut(gap));
        }
    }

    private void show(JPanel page, Dimension size) {
        frame.getRootPane().setDefaultButton(null);
        frame.setContentPane(page);
        frame.setMinimumSize(new Dimension(size.width - 65, size.height - 15));
        frame.setSize(size);
        if (frame.isShowing()) {
            frame.setLocationRelativeTo(null);
        }
        frame.revalidate();
        frame.repaint();
    }
}