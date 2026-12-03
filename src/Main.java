import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;


class Main {
    static void main(String[] args) {
        Path path = Path.of("src/students.csv");
        String url = "jdbc:mysql://localhost:3306/studenti_soubory";
        String user = "root";
        String password = "";

        int firstLine = 0;


        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Připojení k databázi bylo úspěšné!");
            try (BufferedReader buffer = Files.newBufferedReader(path)) {
                String radek;
                while ((radek = buffer.readLine()) != null) {
                    if (firstLine != 0) {
                        String[] casti = radek.split(",");
                        String jmeno = casti[0];
                        int vek = Integer.parseInt(casti[1]);
                        String trida = casti[2];


                        String prikazINSERT = "INSERT INTO Student (Jmeno, Vek, Trida) VALUES (?, ?, ?)";
                        try (PreparedStatement insertStmt = conn.prepareStatement(prikazINSERT)) {
                            insertStmt.setString(1, jmeno);
                            insertStmt.setInt(2, vek);
                            insertStmt.setString(3, trida);
                            int pocetRadek = insertStmt.executeUpdate();
                            System.out.println("Počet přidaných řádků: " + pocetRadek);
                        }

                    } else {
                        firstLine++;
                    }
                }
            } catch (IOException e) {
                System.err.println("Chyba pri praci se souborem.");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }





        try (Connection conn2 = DriverManager.getConnection(url, user, password)) {
            System.out.println("Připojení k databázi bylo úspěšné!");

            String dotazSELECT = "SELECT * FROM Student ORDER BY id_student";
            try (PreparedStatement stmt = conn2.prepareStatement(dotazSELECT);
                 ResultSet rs = stmt.executeQuery()) {
                System.out.println("Studenti nad 17:");
                int kolik=0;
                while (rs.next()) {
                    int vek = Integer.parseInt(rs.getString("vek")) ;

                    if(vek == 17) {
                        kolik++;
                    }
                }
                System.out.println("Nad 17: " +kolik);
            } catch (SQLException e) {
                System.out.println(e.getMessage());
            }

        }catch (SQLException e){
            System.out.println(e.getMessage());
        }


    }
}