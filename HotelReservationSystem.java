import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

class Booking {
    String name;
    String roomType;
    int nights;

    Booking(String name, String roomType, int nights) {
        this.name = name;
        this.roomType = roomType;
        this.nights = nights;
    }

    public String toString() {
        return name + "," + roomType + "," + nights;
    }
}

public class HotelReservationSystem {

    static final String FILE_NAME = "bookings.txt";

    public static void main(String[] args) {

        JFrame frame = new JFrame("Hotel Reservation System");
        frame.setSize(500, 420);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // ===== Heading =====
        JLabel heading = new JLabel("Hotel Reservation System", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        frame.add(heading, BorderLayout.NORTH);

        // ===== Center Panel =====
        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JTextField nameField = new JTextField();

        JComboBox<String> roomBox =
                new JComboBox<>(new String[]{"Standard", "Deluxe", "Suite"});

        JTextField nightsField = new JTextField();

        JLabel priceLabel = new JLabel("Total: ₹0");
        JLabel statusLabel = new JLabel("");

        JButton bookBtn = new JButton("Book Room");
        JButton cancelBtn = new JButton("Cancel Booking");
        JButton viewBtn = new JButton("View Bookings");

        panel.add(new JLabel("Customer Name:"));
        panel.add(nameField);

        panel.add(new JLabel("Room Type:"));
        panel.add(roomBox);

        panel.add(new JLabel("Number of Nights:"));
        panel.add(nightsField);

        panel.add(priceLabel);
        panel.add(statusLabel);

        panel.add(bookBtn);
        panel.add(cancelBtn);

        panel.add(viewBtn);

        frame.add(panel, BorderLayout.CENTER);

        // ===== Book Room =====
        bookBtn.addActionListener(e -> {

            try {
                String name = nameField.getText();
                String room = (String) roomBox.getSelectedItem();
                int nights = Integer.parseInt(nightsField.getText());

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Enter customer name!");
                    return;
                }

                int price = calculatePrice(room, nights);

                int pay = JOptionPane.showConfirmDialog(frame,
                        "Total Amount ₹" + price + "\nProceed to payment?",
                        "Payment", JOptionPane.YES_NO_OPTION);

                if (pay == JOptionPane.YES_OPTION) {

                    Booking b = new Booking(name, room, nights);
                    saveBooking(b);

                    priceLabel.setText("Total: ₹" + price);
                    statusLabel.setText("Booking Successful!");

                    nameField.setText("");
                    nightsField.setText("");
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame,
                        "Enter valid nights!");
            }
        });

        // ===== Cancel Booking =====
        cancelBtn.addActionListener(e -> {

            String name = JOptionPane.showInputDialog(frame,
                    "Enter customer name to cancel:");

            if (name != null && !name.isEmpty()) {

                boolean removed = removeBooking(name);

                if (removed)
                    JOptionPane.showMessageDialog(frame,
                            "Booking cancelled!");
                else
                    JOptionPane.showMessageDialog(frame,
                            "Booking not found!");
            }
        });

        // ===== View Bookings =====
        viewBtn.addActionListener(e -> {

            java.util.List<String> data = loadBookings();

            JTextArea area = new JTextArea();
            area.setEditable(false);

            if (data.isEmpty()) {
                area.setText("No bookings found.");
            } else {
                for (String s : data) {
                    area.append(s + "\n");
                }
            }

            JOptionPane.showMessageDialog(frame,
                    new JScrollPane(area),
                    "All Bookings",
                    JOptionPane.INFORMATION_MESSAGE);
        });

        frame.setVisible(true);
    }

    // ===== Price Calculation =====
    static int calculatePrice(String room, int nights) {

        int rate = 0;

        if (room.equals("Standard"))
            rate = 1500;
        else if (room.equals("Deluxe"))
            rate = 2500;
        else if (room.equals("Suite"))
            rate = 4000;

        return rate * nights;
    }

    // ===== Save Booking to File =====
    static void saveBooking(Booking b) {

        try (FileWriter fw = new FileWriter(FILE_NAME, true)) {
            fw.write(b.toString() + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ===== Load All Bookings =====
    static java.util.List<String> loadBookings() {

        java.util.List<String> list = new ArrayList<>();

        File f = new File(FILE_NAME);

        if (!f.exists())
            return list;

        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                list.add(sc.nextLine());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // ===== Remove Booking =====
    static boolean removeBooking(String customerName) {

        java.util.List<String> all = loadBookings();
        boolean found = false;

        try (FileWriter fw = new FileWriter(FILE_NAME)) {

            for (String s : all) {

                if (!s.startsWith(customerName + ",")) {
                    fw.write(s + "\n");
                } else {
                    found = true;
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return found;
    }
}
