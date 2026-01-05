import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.Naming;
import java.util.List;

public class BookingClientGUI extends JFrame {
    private BookingService bookingService;
    private String userId;

    // GUI Components
    private JTextField userIdField;
    private JTextField dateField;
    private JTextField timeField;
    private JTextArea outputArea;
    private JButton connectButton;
    private JButton listSlotsButton;
    private JButton bookButton;
    private JButton cancelButton;
    private JButton listBookingsButton;
    private JButton auditLogButton;
    private JButton clearButton;
    private JButton closeButton;

    public BookingClientGUI() {
        initializeGUI();
        setupActions();
    }

    private void initializeGUI() {
        setTitle("Sistema de Agendamento Distribuído - Cliente");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                int result = JOptionPane.showConfirmDialog(
                        BookingClientGUI.this,
                        "Tem certeza que deseja fechar a aplicação?\nOs dados serão preservados.",
                        "Confirmar Fechamento",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                if (result == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });
        setLayout(new BorderLayout());

        // Connection Panel
        JPanel connectionPanel = new JPanel(new FlowLayout());
        connectionPanel.setBorder(BorderFactory.createTitledBorder("Conexão"));
        connectionPanel.add(new JLabel("User ID:"));
        userIdField = new JTextField(10);
        connectionPanel.add(userIdField);
        connectButton = new JButton("Conectar");
        connectionPanel.add(connectButton);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Dados da Reserva"));
        inputPanel.add(new JLabel("Data (YYYY-MM-DD):"));
        dateField = new JTextField();
        inputPanel.add(dateField);
        inputPanel.add(new JLabel("Hora (HH:00):"));
        timeField = new JTextField();
        inputPanel.add(timeField);

        // Buttons Panel
        JPanel buttonsPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        buttonsPanel.setBorder(BorderFactory.createTitledBorder("Operações"));
        listSlotsButton = new JButton("Listar Slots Disponíveis");
        bookButton = new JButton("Reservar Slot");
        cancelButton = new JButton("Cancelar Reserva");
        listBookingsButton = new JButton("Minhas Reservas");
        auditLogButton = new JButton("Log de Auditoria");
        clearButton = new JButton("Limpar");
        closeButton = new JButton("Fechar Aplicação");

        buttonsPanel.add(listSlotsButton);
        buttonsPanel.add(bookButton);
        buttonsPanel.add(cancelButton);
        buttonsPanel.add(listBookingsButton);
        buttonsPanel.add(auditLogButton);
        buttonsPanel.add(clearButton);
        buttonsPanel.add(closeButton);

        // Initially disable operation buttons
        setOperationButtonsEnabled(false);

        // Output Area
        outputArea = new JTextArea(15, 50);
        outputArea.setEditable(false);
        outputArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(outputArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Resultado"));

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(connectionPanel, BorderLayout.NORTH);
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

    private void setupActions() {
        connectButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                connectToServer();
            }
        });

        listSlotsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listAvailableSlots();
            }
        });

        bookButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                bookSlot();
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cancelBooking();
            }
        });

        listBookingsButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listUserBookings();
            }
        });

        auditLogButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showAuditLog();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                outputArea.setText("");
            }
        });

        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int result = JOptionPane.showConfirmDialog(
                        BookingClientGUI.this,
                        "Tem certeza que deseja fechar a aplicação?\nOs dados não serão preservados.",
                        "Confirmar Fechamento",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                if (result == JOptionPane.YES_OPTION) {
                    try {
                        if (bookingService != null) {
                            bookingService.clearAllData();
                            outputArea.append("✅ Todos os dados foram apagados.\n");
                        }
                    } catch (Exception ex) {
                        outputArea.append("❌ Erro ao apagar dados: " + ex.getMessage() + "\n");
                    }
                    System.exit(0);
                }
            }
        });
    }

    private void connectToServer() {
        try {
            userId = userIdField.getText().trim();
            if (userId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor, insira um User ID.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            bookingService = (BookingService) Naming.lookup("rmi://localhost:1099/BookingService");
            outputArea.append("✅ Conectado ao servidor com sucesso!\n");
            outputArea.append("👤 User ID: " + userId + "\n\n");
            setOperationButtonsEnabled(true);
            connectButton.setEnabled(false);
            userIdField.setEditable(false);

        } catch (Exception ex) {
            outputArea.append("❌ Erro ao conectar: " + ex.getMessage() + "\n");
            JOptionPane.showMessageDialog(this, "Erro ao conectar ao servidor: " + ex.getMessage(),
                    "Erro de Conexão", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void listAvailableSlots() {
        try {
            String date = dateField.getText().trim();
            if (date.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor, insira uma data.", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<String> slots = bookingService.listSlots(date);
            outputArea.append("📅 Slots disponíveis para " + date + ":\n");
            if (slots.isEmpty()) {
                outputArea.append("   Nenhum slot disponível\n");
            } else {
                for (String slot : slots) {
                    outputArea.append("   ✅ " + slot + "\n");
                }
            }
            outputArea.append("\n");

        } catch (Exception ex) {
            outputArea.append("❌ Erro ao listar slots: " + ex.getMessage() + "\n\n");
        }
    }

    private void bookSlot() {
        try {
            String date = dateField.getText().trim();
            String time = timeField.getText();

            if (date.isEmpty() || time.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor, insira data e hora.", "Erro",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = bookingService.book(date, time, userId);
            if (success) {
                outputArea.append("✅ Reserva realizada com sucesso!\n");
                outputArea.append("   📅 " + date + " às " + time + "\n");
            } else {
                outputArea.append("❌ Falha na reserva - slot já ocupado ou indisponível\n");
            }
            outputArea.append("\n");

        } catch (Exception ex) {
            outputArea.append("❌ Erro ao reservar: " + ex.getMessage() + "\n\n");
        }
    }

    private void cancelBooking() {
        try {
            String date = dateField.getText().trim();
            String time = timeField.getText();

            if (date.isEmpty() || time.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor, insira data e hora.", "Erro",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success = bookingService.cancel(date, time, userId);
            if (success) {
                outputArea.append("✅ Reserva cancelada com sucesso!\n");
                outputArea.append("   📅 " + date + " às " + time + "\n");
            } else {
                outputArea.append("❌ Falha no cancelamento - reserva não encontrada\n");
            }
            outputArea.append("\n");

        } catch (Exception ex) {
            outputArea.append("❌ Erro ao cancelar: " + ex.getMessage() + "\n\n");
        }
    }

    private void listUserBookings() {
        try {
            List<String> bookings = bookingService.listUserBookings(userId);
            outputArea.append("📋 Minhas reservas:\n");
            if (bookings.isEmpty()) {
                outputArea.append("   Nenhuma reserva encontrada\n");
            } else {
                for (String booking : bookings) {
                    outputArea.append("   📅 " + booking + "\n");
                }
            }
            outputArea.append("\n");

        } catch (Exception ex) {
            outputArea.append("❌ Erro ao listar reservas: " + ex.getMessage() + "\n\n");
        }
    }

    private void showAuditLog() {
        try {
            List<String> logs = bookingService.getAuditLog();
            outputArea.append("📊 Log de Auditoria:\n");
            for (String log : logs) {
                outputArea.append("   " + log + "\n");
            }
            outputArea.append("\n");

        } catch (Exception ex) {
            outputArea.append("❌ Erro ao obter log: " + ex.getMessage() + "\n\n");
        }
    }

    private void setOperationButtonsEnabled(boolean enabled) {
        listSlotsButton.setEnabled(enabled);
        bookButton.setEnabled(enabled);
        cancelButton.setEnabled(enabled);
        listBookingsButton.setEnabled(enabled);
        auditLogButton.setEnabled(enabled);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new BookingClientGUI().setVisible(true);
            }
        });
    }
}
