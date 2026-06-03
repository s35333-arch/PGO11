import java.util.Scanner;
public class Main {
    public static void main(String[] args) {
        ReservationService service = new ReservationService(new LoyaltyDiscountPolicy());
        initializeData(service);
        runMenu(service);
    }
    private static void initializeData(ReservationService service) {
        service.addStudent(new Student("S001", "Anna Kowalska", "12c", 120));
        service.addStudent(new Student("S002", "Marek Nowak", "12c", 40));
        service.addStudent(new Student("S003", "Julia Zielińska", "13a", 0));
        service.addEquipment(new LaptopSet("E001", "Lenovo ThinkPad Lab", 80.0, 32, true));
        service.addEquipment(new LaptopSet("E002", "Dell XPS Demo", 100.0, 16, false));
        service.addEquipment(new CameraKit("E003", "Sony Content Kit", 90.0, 3, true));
        service.addEquipment(new CameraKit("E004", "Canon Interview Kit", 70.0, 1, true));
    }
    private static void runMenu(ReservationService service) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        while (running) {
            System.out.println("\n=== MediaLab - System Rezerwacji ===");
            System.out.println("1. Wyświetl listę studentów");
            System.out.println("2. Wyświetl sprzęt");
            System.out.println("3. Utwórz rezerwację");
            System.out.println("4. Zwróć sprzęt");
            System.out.println("5. Pokaż aktywne rezerwacje");
            System.out.println("6. Pokaż raport");
            System.out.println("0. Zakończ");
            System.out.print("Wybór: ");
            String choice = scanner.nextLine();
            try {
                switch (choice) {
                    case "1":
                        service.getStudents().forEach(s -> System.out.println(s.getDisplayText()));
                        break;
                    case "2":
                        service.getEquipmentList().forEach(e -> System.out.println(e.getDisplayText()));
                        break;
                    case "3":
                        System.out.print("Podaj id studenta: ");
                        String sId = scanner.nextLine();
                        System.out.print("Podaj id sprzętu: ");
                        String eId = scanner.nextLine();
                        System.out.print("Podaj liczbę dni: ");
                        int days = Integer.parseInt(scanner.nextLine());
                        Reservation res = service.createReservation(sId, eId, days);
                        System.out.println("\nUtworzono rezerwację " + res.getId() + ".");
                        System.out.println("Sprzęt: " + res.getEquipment().getName());
                        System.out.println("Koszt: " + String.format("%.2f", res.getFinalCost()) + " PLN");
                        System.out.println("Status: " + res.getStatus());
                        break;
                    case "4":
                        System.out.print("Podaj id rezerwacji: ");
                        String rId = scanner.nextLine();
                        service.returnEquipment(rId);
                        break;
                    case "5":
                        service.printActiveReservations();
                        break;
                    case "6":
                        service.printReport();
                        break;
                    case "0":
                        running = false;
                        System.out.println("Zamykanie programu...");
                        break;
                    default:
                        System.out.println("Nieznana opcja. Spróbuj ponownie.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Błąd: Oczekiwano liczby całkowitej dla liczby dni.");
            } catch (ReservationException e) {
                System.out.println("Błąd: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Wystąpił nieoczekiwany błąd: " + e.getMessage());
            }
        }
        scanner.close();
    }
}