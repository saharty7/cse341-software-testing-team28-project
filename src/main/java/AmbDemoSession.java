import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Demo credentials and session records around the supplied banking classes. */
final class AmbDemoSession {
    private static final int ADMIN_NUMBER = 9000;
    private static final int LAST_ACCOUNT_NUMBER = 9999;

    enum Role {
        CLIENT("Client"), ADMIN("Administrator");

        private final String label;

        Role(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    record Entry(LocalDateTime time, String message, boolean success) {
        Entry(String message, boolean success) {
            this(LocalDateTime.now(), message, success);
        }
    }

    record Client(Account account, String owner, String password, List<Entry> entries) {}

    private record ClientSnapshot(String number, String owner, String password, double balance, String status,
                                  List<Entry> entries) {
        ClientSnapshot(String number, String owner, String password, double balance, String status) {
            this(number, owner, password, balance, status, List.of());
        }

        ClientSnapshot(Client client) {
            this(client.account().getAccountNumber(), client.owner(), client.password(),
                    client.account().getBalance(), client.account().getStatus(), List.copyOf(client.entries()));
        }

        Client restore() {
            return new Client(new Account(number, balance, status), owner, password, new ArrayList<>(entries));
        }
    }

    private record Snapshot(List<ClientSnapshot> clients, List<Entry> audit, int nextAccountNumber) {}

    private record Change(Snapshot before, Snapshot after) {}

    enum Transaction {
        DEPOSIT, WITHDRAW, TRANSFER
    }

    enum AdminAction {
        VERIFY("Verify", "Verify", "Verified"),
        REJECT("Reject", "AdminReject", "Closed"),
        SUSPEND("Suspend", "Violation", "Suspended"),
        APPEAL("Appeal / Reinstate", "Appeal", "Verified"),
        CLOSE("Close", "AdminAction", "Closed");

        final String label;
        final String trigger;
        final String expectedStatus;

        AdminAction(String label, String trigger, String expectedStatus) {
            this.label = label;
            this.trigger = trigger;
            this.expectedStatus = expectedStatus;
        }

        boolean availableFor(Account account) {
            return switch (this) {
                case VERIFY, REJECT -> account.getStatus().equals("Unverified");
                case SUSPEND -> account.getStatus().equals("Verified");
                case APPEAL -> account.getStatus().equals("Suspended");
                case CLOSE -> account.getStatus().equals("Verified")
                        || account.getStatus().equals("Suspended");
            };
        }
    }

    private static final Snapshot INITIAL = new Snapshot(List.of(
            new ClientSnapshot("ACC-1001", "Ahmed Mohamed", "1001", 1500, "Verified"),
            new ClientSnapshot("ACC-1002", "Mohamed Ali", "1002", 500, "Unverified"),
            new ClientSnapshot("ACC-1003", "Ali Hassan", "1003", 800, "Suspended"),
            new ClientSnapshot("ACC-1004", "Omar Khaled", "1004", 0, "Closed"),
            new ClientSnapshot("ACC-1005", "Amr Semary", "1005", 5000, "Verified"),
            new ClientSnapshot("ACC-1006", "Beshoy Emad", "1006", 2500, "Unverified"),
            new ClientSnapshot("ACC-1007", "Mostafa Mobasher", "1007", 3000, "Verified"),
            new ClientSnapshot("ACC-1008", "Ahmed Elsharty", "1008", 2000, "Suspended"),
            new ClientSnapshot("ACC-1009", "Abdelrhman Salah", "1009", 1000, "Unverified"),
            new ClientSnapshot("ACC-1010", "Aly Badra", "1010", 4000, "Verified")), List.of(), 1011);

    private final List<Client> clients = new ArrayList<>();
    private final List<Entry> audit = new ArrayList<>();
    private final Deque<Change> undo = new ArrayDeque<>();
    private final Deque<Change> redo = new ArrayDeque<>();
    private AccountService accounts;
    private ClientController controller;
    private int nextAccountNumber;

    AmbDemoSession() {
        restore(INITIAL);
    }

    List<Client> clients() {
        return Collections.unmodifiableList(clients);
    }

    List<Entry> audit() {
        return Collections.unmodifiableList(audit);
    }

    String nextClientId() {
        return nextAccountNumber <= LAST_ACCOUNT_NUMBER ? "ACC-" + nextAccountNumber : null;
    }

    Client register(String name, String pin, String confirmation) {
        String owner = name.strip();
        if (owner.isEmpty()) {
            throw new IllegalArgumentException("Enter your full name.");
        }
        if (!pin.matches("[0-9]{4}")) {
            throw new IllegalArgumentException("Enter a PIN with exactly four digits.");
        }
        if (!pin.equals(confirmation)) {
            throw new IllegalArgumentException("PIN and confirmation must match.");
        }
        String id = nextClientId();
        if (id == null) {
            throw new IllegalArgumentException("There are no more demo account IDs.");
        }

        Snapshot before = snapshot();
        double balance = ThreadLocalRandom.current().nextInt(50_000, 500_001) / 100.0;
        Client client = new ClientSnapshot(id, owner, pin, balance, "Unverified").restore();
        addClient(client);
        nextAccountNumber++;
        if (nextAccountNumber == ADMIN_NUMBER) {
            nextAccountNumber++;
        }
        audit.addFirst(new Entry(id + " · Account registered · Unverified", true));
        remember(before);
        return client;
    }

    private void addClient(Client client) {
        clients.add(client);
        accounts.addAccount(client.account());
    }

    boolean canUndo() {
        return !undo.isEmpty();
    }

    boolean canRedo() {
        return !redo.isEmpty();
    }

    void undo() {
        if (canUndo()) {
            Change change = undo.pop();
            restore(change.before());
            redo.push(change);
        }
    }

    void redo() {
        if (canRedo()) {
            Change change = redo.pop();
            restore(change.after());
            undo.push(change);
        }
    }

    void reset() {
        restore(INITIAL);
        undo.clear();
        redo.clear();
    }

    private Snapshot snapshot() {
        return new Snapshot(clients.stream().map(ClientSnapshot::new).toList(), List.copyOf(audit), nextAccountNumber);
    }

    private void remember(Snapshot before) {
        undo.push(new Change(before, snapshot()));
        redo.clear();
    }

    private void restore(Snapshot snapshot) {
        // Recreate the supplied service so it contains exactly the accounts in this snapshot.
        accounts = new AccountService();
        controller = new ClientController(accounts);
        clients.clear();
        snapshot.clients().forEach(client -> addClient(client.restore()));
        audit.clear();
        audit.addAll(snapshot.audit());
        nextAccountNumber = snapshot.nextAccountNumber();
    }

    Client findClient(String number) {
        return clients.stream()
                .filter(client -> client.account().getAccountNumber().equals(number))
                .findFirst()
                .orElse(null);
    }

    boolean authenticates(String number, String password, Role role) {
        if (role == Role.ADMIN) {
            return ("ACC-" + ADMIN_NUMBER).equals(number) && "admin123".equals(password);
        }
        Client client = findClient(number);
        return role == Role.CLIENT && client != null && client.password().equals(password);
    }

    Entry transact(Client client, Transaction type, double amount, String targetNumber) {
        Snapshot before = snapshot();
        Account account = client.account();
        String number = account.getAccountNumber();
        String result = switch (type) {
            case DEPOSIT -> controller.handleDeposit(number, amount);
            case WITHDRAW -> controller.handleWithdrawal(number, amount);
            case TRANSFER -> controller.handleTransfer(number, targetNumber, amount);
        };

        // ClientController exposes its operation result as a message.
        boolean success = result.endsWith(" successful");
        if (success) {
            String detail = result + " · " + AmbStyle.money(amount);
            if (type == Transaction.TRANSFER) {
                detail += " to " + targetNumber;
                Client target = findClient(targetNumber);
                if (target != client) {
                    recordTransaction(target, "Transfer received · " + AmbStyle.money(amount) + " from " + number);
                }
            }
            recordTransaction(client, detail);
            remember(before);
        }
        return new Entry(result, success);
    }

    private void recordTransaction(Client client, String detail) {
        client.entries().addFirst(new Entry(detail + " · Balance " + AmbStyle.money(client.account().getBalance()), true));
    }

    void apply(Client client, AdminAction action) {
        Account account = client.account();
        if (!action.availableFor(account)) {
            return;
        }
        Snapshot before = snapshot();
        String previousStatus = account.getStatus();
        account.updateStatus(action.trigger);
        String after = account.getStatus();
        boolean success = action.expectedStatus.equals(after);
        String description = success ? previousStatus + " → " + after : "account remains " + after;
        audit.addFirst(new Entry(account.getAccountNumber() + " · " + action.label + " · " + description, success));
        if (!previousStatus.equals(after)) {
            remember(before);
        }
    }
}
