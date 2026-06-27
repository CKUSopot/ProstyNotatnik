import javax.swing.*;
import javax.swing.event.*;
import java.awt.*;
import java.io.*;

public class ProstyNotatnik extends JFrame {

    // Wieloliniowy obszar tekstowy służący jako główny panel edytora notatek
    private final JTextArea obszarTekstowy = new JTextArea(15, 40);
    // Etykieta informująca na bieżąco o liczbie znaków i wierszy tekstu
    private final JLabel etykietaLiczbyZnakow = new JLabel("Znaki: 0 | Linie: 1");
    // Przycisk zapisujący zawartość edytora do pliku tekstowego
    private final JButton przyciskZapisz = new JButton("Zapisz");
    // Przycisk wczytujący zawartość pliku tekstowego do edytora
    private final JButton przyciskWczytaj = new JButton("Wczytaj");
    // Przycisk czyszczący cały obszar edycji tekstu
    private final JButton przyciskWyczysc = new JButton("Wyczyść");
    // Pole tekstowe do podania własnej nazwy pliku
    private final JTextField poleNazwyPliku = new JTextField("notatka.txt", 15);
    // Domyślna nazwa pliku tekstowego dla zapisu i odczytu notatek
    private static final String DOMYSLNY_PLIK = "notatka.txt";

    public ProstyNotatnik() {
        setTitle("Prosty notatnik");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(550, 420);
        setLocationRelativeTo(null);

        // Konfiguracja automatycznego zawijania wierszy na granicach słów
        obszarTekstowy.setLineWrap(true);
        obszarTekstowy.setWrapStyleWord(true);
        obszarTekstowy.setFont(new Font("Monospaced", Font.PLAIN, 14));

        // Rejestracja DocumentListenera na modelu tekstu w celu śledzenia zmian w czasie rzeczywistym
        obszarTekstowy.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { aktualizujLicznik(); }
            public void removeUpdate(DocumentEvent e) { aktualizujLicznik(); }
            public void changedUpdate(DocumentEvent e) { aktualizujLicznik(); }
        });

        // Umieszczenie obszaru tekstowego w przewijanym panelu (JScrollPane)
        JScrollPane panelPrzewijany = new JScrollPane(obszarTekstowy);

        JPanel panelGorny = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelGorny.add(new JLabel("Nazwa pliku:"));
        panelGorny.add(poleNazwyPliku);
        panelGorny.add(przyciskZapisz);
        panelGorny.add(przyciskWczytaj);
        panelGorny.add(przyciskWyczysc);

        JPanel panelDolny = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelDolny.add(etykietaLiczbyZnakow);

        setLayout(new BorderLayout());
        add(panelGorny, BorderLayout.NORTH);
        add(panelPrzewijany, BorderLayout.CENTER);
        add(panelDolny, BorderLayout.SOUTH);

        przyciskZapisz.addActionListener(e -> zapiszPlik());
        przyciskWczytaj.addActionListener(e -> wczytajPlik());
        przyciskWyczysc.addActionListener(e -> {
            obszarTekstowy.setText("");
            aktualizujLicznik();
        });
    }

    // Aktualizuje etykietę podając łączną liczbę znaków oraz linii w dokumencie
    private void aktualizujLicznik() {
        int znaki = obszarTekstowy.getText().length();
        int linie = obszarTekstowy.getLineCount();
        etykietaLiczbyZnakow.setText("Znaki: " + znaki + " | Linie: " + linie);
    }

    // Zapisuje treść notatnika do wybranego pliku
    private void zapiszPlik() {
        String nazwaPliku = poleNazwyPliku.getText().trim();
        if (nazwaPliku.isEmpty()) nazwaPliku = DOMYSLNY_PLIK;

        try (BufferedWriter zapisywacz = new BufferedWriter(new FileWriter(nazwaPliku))) {
            zapisywacz.write(obszarTekstowy.getText());
            JOptionPane.showMessageDialog(this, "Zapisano do pliku: " + nazwaPliku);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd zapisu: " + wyjatek.getMessage(),
                    "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Odczytuje treść wybranego pliku i umieszcza ją w obszarze edycji
    private void wczytajPlik() {
        String nazwaPliku = poleNazwyPliku.getText().trim();
        if (nazwaPliku.isEmpty()) nazwaPliku = DOMYSLNY_PLIK;

        try (BufferedReader czytnik = new BufferedReader(new FileReader(nazwaPliku))) {
            StringBuilder buforTekstu = new StringBuilder();
            String linia;
            while ((linia = czytnik.readLine()) != null) {
                buforTekstu.append(linia).append("\n");
            }
            obszarTekstowy.setText(buforTekstu.toString());
            obszarTekstowy.setCaretPosition(0);
        } catch (FileNotFoundException wyjatek) {
            JOptionPane.showMessageDialog(this, "Plik nie istnieje: " + nazwaPliku,
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd odczytu: " + wyjatek.getMessage(),
                    "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Standardowe utworzenie i wyświetlenie okna notatnika
        ProstyNotatnik przyklad = new ProstyNotatnik();
        przyklad.setVisible(true);
    }
}